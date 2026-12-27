package com.joobin.core.repository.product

import com.joobin.core.domain.Product
import org.springframework.data.jpa.repository.JpaRepository

interface ProductRepository: JpaRepository<Product, Long>, ProductRepositoryCustom {
}