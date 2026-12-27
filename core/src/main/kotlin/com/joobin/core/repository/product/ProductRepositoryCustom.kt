package com.joobin.core.repository.product

import com.joobin.core.dto.response.ProductListResponse
import com.joobin.core.enums.ProductSort
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Slice

interface ProductRepositoryCustom {
    fun getProducts(name: String?,
                    pageable: Pageable,
                    sortType: ProductSort): Slice<ProductListResponse>
}