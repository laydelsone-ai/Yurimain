package com.cafeteria.gestion.data

import com.cafeteria.gestion.data.local.ProductEntity

/**
 * Shared price arithmetic for the POS preview and the durable sale writer.
 * Stock deductions remain handled by the inventory transaction.
 */
object SaleCartCalculator {
    fun paymentAvailable(lines: List<SaleCartLine>, method: String): Boolean {
        if (lines.isEmpty()) return false
        if (method != PaymentMethods.CASH_CUP && method != PaymentMethods.TRANSFER_CUP) return false
        return lines.all { line ->
            val product = line.product
            val unitPrice = priceForUnit(product, method)
            val subunitPrice = priceForSubunit(product, method)
            (line.unitQuantity == 0L || (unitPrice != null && unitPrice > 0L)) &&
                (line.subunitQuantity == 0L || (subunitPrice != null && subunitPrice > 0L))
        }
    }

    fun lineTotal(
        product: ProductEntity,
        unitQuantity: Long,
        subunitQuantity: Long,
        method: String
    ): Long {
        require(method == PaymentMethods.CASH_CUP || method == PaymentMethods.TRANSFER_CUP) {
            "Método de pago no válido."
        }
        require(
            unitQuantity in 0..1_000_000_000L &&
                subunitQuantity in 0..1_000_000_000L &&
                (unitQuantity > 0L || subunitQuantity > 0L)
        ) { "Las cantidades deben ser válidas y alguna debe ser mayor que cero." }

        val unitPrice = priceForUnit(product, method)
        val subunitPrice = priceForSubunit(product, method)
        if (unitQuantity > 0L) require(unitPrice != null && unitPrice > 0L) {
            "El producto no tiene un precio por unidad para ese método de pago."
        }
        if (subunitQuantity > 0L) require(subunitPrice != null && subunitPrice > 0L) {
            "El producto no tiene un precio por subunidad para ese método de pago."
        }

        return try {
            Math.addExact(
                Math.multiplyExact(unitQuantity, unitPrice ?: 0L),
                Math.multiplyExact(subunitQuantity, subunitPrice ?: 0L)
            )
        } catch (_: ArithmeticException) {
            throw IllegalArgumentException("El importe de la venta supera el máximo permitido.")
        }
    }

    fun total(lines: List<SaleCartLine>, method: String): Long {
        require(lines.isNotEmpty()) { "El carrito está vacío." }
        require(lines.size <= 100) { "Una venta admite como máximo 100 productos diferentes." }
        require(lines.map { it.product.id }.distinct().size == lines.size) {
            "Agrupa las cantidades de cada producto en una sola línea."
        }
        return try {
            lines.fold(0L) { subtotal, line ->
                Math.addExact(
                    subtotal,
                    lineTotal(line.product, line.unitQuantity, line.subunitQuantity, method)
                )
            }
        } catch (_: ArithmeticException) {
            throw IllegalArgumentException("El total de la venta supera el máximo permitido.")
        }
    }

    private fun priceForUnit(product: ProductEntity, method: String): Long? =
        if (method == PaymentMethods.CASH_CUP) product.unitPriceCup else product.unitPriceTransfer

    private fun priceForSubunit(product: ProductEntity, method: String): Long? =
        if (method == PaymentMethods.CASH_CUP) product.subunitPriceCup else product.subunitPriceTransfer
}
