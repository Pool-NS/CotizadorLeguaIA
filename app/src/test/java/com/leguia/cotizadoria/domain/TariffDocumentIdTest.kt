package com.leguia.cotizadoria.domain

import com.leguia.cotizadoria.data.TariffDocumentId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TariffDocumentIdTest {
    @Test fun sameServiceAndConceptAlwaysUseSameFirestoreDocument() {
        val first = TariffDocumentId.forTariff(2, "MEDIDA:BASE:Tarflex 200 gramos:3x4")
        val second = TariffDocumentId.forTariff(2, "MEDIDA:BASE:Tarflex 200 gramos:3x4")
        assertEquals(first, second)
        assertEquals(64, first.length)
    }

    @Test fun differentTariffConceptsDoNotShareDocumentIds() {
        assertNotEquals(
            TariffDocumentId.forTariff(2, "MEDIDA:BASE:Tarflex 200 gramos:3x4"),
            TariffDocumentId.forTariff(2, "MEDIDA:BASE:Tarflex 300 gramos:3x4")
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonTariffConcepts() {
        TariffDocumentId.forTariff(2, "precio general")
    }
}
