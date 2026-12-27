package com.joobin.core.dto.response

import com.joobin.core.domain.Product
import com.joobin.core.enums.SellStatus

data class ProductResponse(
    val id: Long,
    val name: String,
    val price: Int,
    val sellStatus: SellStatus,
    val optionsList: List<ProductOptionResponse>,
    val description: String,
    val imageUrl: String,
) {
    companion object {
        fun from(product: Product, optionsList: List<ProductOptionResponse>): ProductResponse {
            return ProductResponse(
                id = product.id!!,
                name = product.productName,
                price = product.price,
                sellStatus = product.sellStatus,
                optionsList = optionsList,
                description = product.description,
                imageUrl = product.imageUrl
            )
        }
    }
}
