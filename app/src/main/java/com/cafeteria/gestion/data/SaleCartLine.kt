package com.cafeteria.gestion.data

import com.cafeteria.gestion.data.local.ProductEntity

/**
 * One product line in a not-yet-confirmed point-of-sale cart.
 * This is a draft only; a sale is created after checkout succeeds.
 */
data class SaleCartLine(
    val product: ProductEntity,
    val unitQuantity: Long,
    val subunitQuantity: Long
)
