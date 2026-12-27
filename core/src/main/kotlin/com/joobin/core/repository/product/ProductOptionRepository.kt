package com.joobin.core.repository.product

import com.joobin.core.domain.ProductOption
import org.springframework.data.jpa.repository.JpaRepository

interface ProductOptionRepository: JpaRepository<ProductOption, Long> {
    fun findAllByProductId(productId: Long): List<ProductOption>
}