package com.joobin.core.exception

import org.springframework.http.HttpStatus

enum class ErrorCode(
    val status: HttpStatus,
    val code: String,
    val description: String,
) {
    PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "P0001", "상품을 찾을 수 없습니다."),
    PRODUCT_STOPPED(HttpStatus.NOT_FOUND, "P0002", "판매 종료된 상품입니다."),
}
