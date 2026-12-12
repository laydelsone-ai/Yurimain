package com.cafeteria.gestion.data

import com.cafeteria.gestion.data.local.ProductEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SaleCartCalculatorTest {
    private fun product(
        id: String,
        unitCup: Long? = 500L,
        unitTransfer: Long? = 450L,
        subunitCup: Long? = 100L,
        subunitTransfer: Long? = 90L,
        mode: String = SaleModes.BOTH
    ) = ProductEntity(
        id = id,
        name = "Producto " + id,
        categoryName = "Cafetería",
        saleMode = mode,
        unitPriceCup = unitCup,
        unitPriceTransfer = unitTransfer,
        subunitPriceCup = subunitCup,
        subunitPriceTransfer = subunitTransfer,
        stockUnits = 20L
    )

    @Test
    fun cartAddsDifferentProductsAndPaymentPricesExactly() {
        val lines = listOf(
            SaleCartLine(product("a"), 2L, 3L),
            SaleCartLine(product("b", unitCup = 700L), 1L, 0L)
        )

        assertEquals(2_000L, SaleCartCalculator.total(lines, PaymentMethods.CASH_CUP))
        assertEquals(1_620L, SaleCartCalculator.total(lines, PaymentMethods.TRANSFER_CUP))
    }

    @Test
    fun transferIsUnavailableWhenAnyUsedFormatHasNoTransferPrice() {
        val lines = listOf(
            SaleCartLine(product("a"), 1L, 0L),
            SaleCartLine(product("b", unitTransfer = null), 1L, 0L)
        )

        assertTrue(SaleCartCalculator.paymentAvailable(lines, PaymentMethods.CASH_CUP))
        assertFalse(SaleCartCalculator.paymentAvailable(lines, PaymentMethods.TRANSFER_CUP))
    }

    @Test
    fun unusedFormatDoesNotRequireAPrice() {
        val coffee = product("coffee", unitCup = null, unitTransfer = null, subunitCup = 125L, subunitTransfer = null, mode = SaleModes.SUBUNIT)

        assertEquals(250L, SaleCartCalculator.lineTotal(coffee, 0L, 2L, PaymentMethods.CASH_CUP))
        assertTrue(SaleCartCalculator.paymentAvailable(listOf(SaleCartLine(coffee, 0L, 2L)), PaymentMethods.CASH_CUP))
        assertFalse(SaleCartCalculator.paymentAvailable(listOf(SaleCartLine(coffee, 0L, 2L)), PaymentMethods.TRANSFER_CUP))
    }

    @Test
    fun transferOnlyProductsCanBeAddedAndCheckedOut() {
        val product = product("transfer-only", unitCup = null, unitTransfer = 400L)
        val lines = listOf(SaleCartLine(product, 1L, 0L))

        assertFalse(SaleCartCalculator.paymentAvailable(lines, PaymentMethods.CASH_CUP))
        assertTrue(SaleCartCalculator.paymentAvailable(lines, PaymentMethods.TRANSFER_CUP))
        assertEquals(400L, SaleCartCalculator.total(lines, PaymentMethods.TRANSFER_CUP))
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateProductLinesMustBeGrouped() {
        val product = product("same")
        SaleCartCalculator.total(
            listOf(SaleCartLine(product, 1L, 0L), SaleCartLine(product, 2L, 0L)),
            PaymentMethods.CASH_CUP
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun emptyCartCannotBeCheckedOut() {
        SaleCartCalculator.total(emptyList(), PaymentMethods.CASH_CUP)
    }
}
