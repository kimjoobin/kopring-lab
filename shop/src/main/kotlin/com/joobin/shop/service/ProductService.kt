package com.joobin.shop.service

import com.joobin.core.common.SliceResponse
import com.joobin.core.repository.product.ProductRepository
import com.joobin.core.dto.response.ProductListResponse
import com.joobin.core.dto.response.ProductOptionResponse
import com.joobin.core.dto.response.ProductResponse
import com.joobin.core.enums.ProductSort
import com.joobin.core.enums.SellStatus
import com.joobin.core.exception.BusinessException
import com.joobin.core.exception.ErrorCode
import com.joobin.core.repository.product.ProductOptionRepository
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ProductService(
    private val productRepository: ProductRepository,
    private val productOptionRepository: ProductOptionRepository
) {

    @Transactional(readOnly = true)
    fun getProducts(
        name: String?,
        pageable: Pageable,
        sortType: ProductSort
    ): SliceResponse<ProductListResponse> {
        val result = productRepository.getProducts(name, pageable, sortType)
        return SliceResponse.from(result)
    }

    @Transactional(readOnly = true)
    fun getProduct(id: Long): ProductResponse {
        val product = productRepository.findById(id).orElseThrow {
            BusinessException(
                ErrorCode.PRODUCT_NOT_FOUND,
                "Product with id $id not found"
            )
        }

        if (product.sellStatus == SellStatus.STOPPED) {
            throw BusinessException(ErrorCode.PRODUCT_STOPPED)
        }

        val options = productOptionRepository.findAllByProductId(id)

        return ProductResponse.from(product, options.map { ProductOptionResponse.from(it) })
    }
}