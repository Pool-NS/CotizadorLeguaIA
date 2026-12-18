import { readFileSync } from 'node:fs';
import { before, after, beforeEach, test } from 'node:test';
import {
  assertFails,
  assertSucceeds,
  initializeTestEnvironment,
} from '@firebase/rules-unit-testing';
import { doc, getDoc, serverTimestamp, setDoc, writeBatch } from 'firebase/firestore';

const projectId = 'demo-cotizador-leguia';
let environment;

before(async () => {
  environment = await initializeTestEnvironment({
    projectId,
    firestore: { rules: readFileSync(new URL('../firestore.rules', import.meta.url), 'utf8') },
  });
});

after(async () => environment?.cleanup());
beforeEach(async () => environment.clearFirestore());

async function activateMember(orgId, uid, role = 'operator') {
  await environment.withSecurityRulesDisabled(async (context) => {
    await setDoc(doc(context.firestore(), `organizations/${orgId}/members/${uid}`), { active: true, role });
  });
}

function tariffRecord(uid, baseRevision = null, revision = '00000000-0000-0000-0000-000000000001', editorUid = uid) {
  return {
    tariffId: 'tariff-0000000000000000000000000000000000000000000000000000000000000000',
    serviceId: 2,
    concept: 'MEDIDA:BASE:Tarflex 200 gramos:3x4',
    unitPrice: 120,
    unit: 'cotización',
    active: true,
    revision,
    baseRevision,
    editedByUid: editorUid,
    updatedByUid: uid,
    clientUpdatedAtMillis: 1_800_000_000_000,
    updatedAt: serverTimestamp(),
    schemaVersion: 1,
  };
}

function quoteRecord(uid, id = 'quote-001') {
  return {
    recordId: id,
    ownerUid: uid,
    serviceId: 1,
    materialId: null,
    lengthM: 3,
    widthM: 2,
    heightM: null,
    quoteStatus: 'PENDIENTE',
    assistanceMode: 'ai_assisted',
    startedAtEpochMs: 1_800_000_000_000,
    priceCommunicatedAtEpochMs: null,
    durationMillis: null,
    communicationConfirmed: false,
    appVersion: '1.5.0',
    deviceModel: 'Android test device',
    androidApiLevel: 35,
    networkTransport: 'wifi',
    source: 'android_room',
    uploadedAt: serverTimestamp(),
  };
}

function inventoryMaterial(uid, id = 'material-001', baseRevision = null, revision = '00000000-0000-0000-0000-000000000011') {
  return {
    materialId: id,
    name: 'Lino pesado',
    category: 'Carpas',
    presentation: 'rollo de 50 m',
    unit: 'm',
    active: true,
    revision,
    baseRevision,
    updatedByUid: uid,
    updatedAt: serverTimestamp(),
    schemaVersion: 1,
  };
}

function inventoryStock(uid, id = 'material-001', baseRevision = null, revision = '00000000-0000-0000-0000-000000000011') {
  return {
    materialId: id,
    quantity: 25,
    unit: 'm',
    revision,
    baseRevision,
    updatedByUid: uid,
    updatedAt: serverTimestamp(),
    schemaVersion: 1,
  };
}

function stockMovement(uid, id = 'movement-001') {
  return {
    movementId: id,
    materialId: 'a'.repeat(64),
    type: 'INGRESO',
    quantityChange: 5,
    unit: 'm',
    occurredAtMillis: 1_800_000_000_000,
    reason: 'Compra de prueba',
    actorUid: uid,
    schemaVersion: 1,
    uploadedAt: serverTimestamp(),
  };
}

test('denies unauthenticated quote writes', async () => {
  const db = environment.unauthenticatedContext().firestore();
  await assertFails(setDoc(doc(db, 'organizations/shop-a/quotes/quote-001'), quoteRecord('user-a')));
});

test('denies a signed-in user without active organization membership', async () => {
  const db = environment.authenticatedContext('user-a').firestore();
  await assertFails(setDoc(doc(db, 'organizations/shop-a/quotes/quote-001'), quoteRecord('user-a')));
});

test('allows an active member to create and read a minimized quote record', async () => {
  await activateMember('shop-a', 'user-a');
  const db = environment.authenticatedContext('user-a').firestore();
  const reference = doc(db, 'organizations/shop-a/quotes/quote-001');
  await assertSucceeds(setDoc(reference, quoteRecord('user-a')));
  await assertSucceeds(getDoc(reference));
});

test('rejects free-text personal data and immutable-record updates', async () => {
  await activateMember('shop-a', 'user-a');
  const db = environment.authenticatedContext('user-a').firestore();
  const reference = doc(db, 'organizations/shop-a/quotes/quote-001');
  await assertFails(setDoc(reference, { ...quoteRecord('user-a'), customerRequirement: 'texto personal' }));
  await assertSucceeds(setDoc(reference, quoteRecord('user-a')));
  await assertFails(setDoc(reference, quoteRecord('user-a')));
});

test('does not allow a member of another organization to read quote records', async () => {
  await activateMember('shop-a', 'user-a');
  await activateMember('shop-b', 'user-b');
  const ownerDb = environment.authenticatedContext('user-a').firestore();
  const outsiderDb = environment.authenticatedContext('user-b').firestore();
  const reference = doc(ownerDb, 'organizations/shop-a/quotes/quote-001');
  await assertSucceeds(setDoc(reference, quoteRecord('user-a')));
  await assertFails(getDoc(doc(outsiderDb, 'organizations/shop-a/quotes/quote-001')));
});

test('allows an active tariff manager to create and read a tariff', async () => {
  await activateMember('shop-a', 'manager-a', 'admin');
  const db = environment.authenticatedContext('manager-a').firestore();
  const tariff = tariffRecord('manager-a');
  const reference = doc(db, `organizations/shop-a/tariffs/${tariff.tariffId}`);
  await assertSucceeds(setDoc(reference, tariff));
  await assertSucceeds(getDoc(reference));
});

test('allows a manager to publish an offline edit made by another active member', async () => {
  await activateMember('shop-a', 'manager-a', 'admin');
  await activateMember('shop-a', 'operator-a', 'operator');
  const db = environment.authenticatedContext('manager-a').firestore();
  const tariff = tariffRecord('manager-a', null, '00000000-0000-0000-0000-000000000004', 'operator-a');
  await assertSucceeds(setDoc(doc(db, `organizations/shop-a/tariffs/${tariff.tariffId}`), tariff));
});

test('denies tariff writes to operators and unauthenticated users', async () => {
  await activateMember('shop-a', 'operator-a', 'operator');
  const operatorDb = environment.authenticatedContext('operator-a').firestore();
  const tariff = tariffRecord('operator-a');
  await assertFails(setDoc(doc(operatorDb, `organizations/shop-a/tariffs/${tariff.tariffId}`), tariff));

  const anonymous = environment.unauthenticatedContext().firestore();
  await assertFails(setDoc(doc(anonymous, `organizations/shop-a/tariffs/${tariff.tariffId}`), tariffRecord('operator-a')));
});

test('requires compare-and-set revision for tariff updates and rejects deletes', async () => {
  await activateMember('shop-a', 'manager-a', 'owner');
  const db = environment.authenticatedContext('manager-a').firestore();
  const initial = tariffRecord('manager-a');
  const reference = doc(db, `organizations/shop-a/tariffs/${initial.tariffId}`);
  await assertSucceeds(setDoc(reference, initial));
  await assertFails(setDoc(reference, tariffRecord('manager-a', null, '00000000-0000-0000-0000-000000000002')));

  await assertSucceeds(setDoc(reference, tariffRecord('manager-a', initial.revision, '00000000-0000-0000-0000-000000000002')));
  await assertFails(setDoc(reference, tariffRecord('manager-a', initial.revision, '00000000-0000-0000-0000-000000000003')));
  await assertFails(setDoc(reference, {}));
});

test('permits an active inventory manager to create, revise, archive and read stock without deleting history', async () => {
  await activateMember('shop-a', 'manager-a', 'owner');
  const db = environment.authenticatedContext('manager-a').firestore();
  const materialRef = doc(db, 'organizations/shop-a/materials/material-001');
  const stockRef = doc(db, 'organizations/shop-a/stock/material-001');
  const firstRevision = '00000000-0000-0000-0000-000000000011';
  const initialBatch = writeBatch(db);
  initialBatch.set(materialRef, inventoryMaterial('manager-a'));
  initialBatch.set(stockRef, inventoryStock('manager-a'));
  await assertSucceeds(initialBatch.commit());

  const nextRevision = '00000000-0000-0000-0000-000000000012';
  const updateBatch = writeBatch(db);
  updateBatch.set(materialRef, inventoryMaterial('manager-a', 'material-001', firstRevision, nextRevision));
  updateBatch.set(stockRef, inventoryStock('manager-a', 'material-001', firstRevision, nextRevision));
  await assertSucceeds(updateBatch.commit());
  const archiveRevision = '00000000-0000-0000-0000-000000000013';
  const archiveBatch = writeBatch(db);
  archiveBatch.set(materialRef, { ...inventoryMaterial('manager-a', 'material-001', nextRevision, archiveRevision), active: false });
  archiveBatch.set(stockRef, inventoryStock('manager-a', 'material-001', nextRevision, archiveRevision));
  await assertSucceeds(archiveBatch.commit());
  await assertFails(setDoc(doc(db, 'organizations/shop-a/materials/material-001'), {}));
  await assertFails(setDoc(stockRef, {}));
});

test('restricts inventory writes to active owner/admin and enforces the confirmed material catalog', async () => {
  await activateMember('shop-a', 'operator-a', 'operator');
  const operatorDb = environment.authenticatedContext('operator-a').firestore();
  await assertFails(setDoc(doc(operatorDb, 'organizations/shop-a/materials/material-001'), inventoryMaterial('operator-a')));
  await assertFails(setDoc(doc(operatorDb, 'organizations/shop-a/stock/material-001'), inventoryStock('operator-a')));

  await activateMember('shop-a', 'manager-a', 'admin');
  const managerDb = environment.authenticatedContext('manager-a').firestore();
  await assertFails(setDoc(doc(managerDb, 'organizations/shop-a/materials/material-bad'), {
    ...inventoryMaterial('manager-a', 'material-bad'), name: 'PVC', category: 'Carpas',
  }));
  const materialRef = doc(managerDb, 'organizations/shop-a/materials/material-awning');
  const stockRef = doc(managerDb, 'organizations/shop-a/stock/material-awning');
  const pvcBatch = writeBatch(managerDb);
  pvcBatch.set(materialRef, { ...inventoryMaterial('manager-a', 'material-awning'), name: 'PVC', category: 'Toldos' });
  pvcBatch.set(stockRef, inventoryStock('manager-a', 'material-awning'));
  await assertSucceeds(pvcBatch.commit());
});

test('stores stock movements as append-only records for authorized managers', async () => {
  await activateMember('shop-a', 'manager-a', 'admin');
  const managerDb = environment.authenticatedContext('manager-a').firestore();
  const ref = doc(managerDb, 'organizations/shop-a/stockMovements/movement-001');
  await assertSucceeds(setDoc(ref, stockMovement('manager-a')));
  await assertFails(setDoc(ref, stockMovement('manager-a')));
  await assertFails(setDoc(doc(managerDb, 'organizations/shop-a/stockMovements/movement-002'), stockMovement('operator-a', 'movement-002')));

  await activateMember('shop-a', 'operator-a', 'operator');
  const operatorDb = environment.authenticatedContext('operator-a').firestore();
  await assertFails(setDoc(doc(operatorDb, 'organizations/shop-a/stockMovements/movement-003'), stockMovement('operator-a', 'movement-003')));
});
