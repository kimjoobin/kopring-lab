package com.joobin.shop.controller

import com.joobin.core.common.ApiResponse
import com.joobin.core.common.SliceResponse
import com.joobin.core.dto.response.ProductListResponse
import com.joobin.core.dto.response.ProductResponse
import com.joobin.core.enums.ProductSort
import com.joobin.shop.service.ProductService
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/products")
class ProductController(val productService: ProductService) {

    @GetMapping
    fun getProducts(
        @RequestParam name: String?,
        @PageableDefault(size = 10) pageable: Pageable,
        @RequestParam(defaultValue = "LATEST") sortType: ProductSort
    ): ApiResponse<SliceResponse<ProductListResponse>> {
        val result = productService.getProducts(name, pageable, sortType)
        return ApiResponse.ok(result)
    }

    @GetMapping("/{id}")
    fun getProduct(
        @PathVariable id: Long,
    ): ApiResponse<ProductResponse> {
        val result = productService.getProduct(id)
        return ApiResponse.ok(result)
    }
}