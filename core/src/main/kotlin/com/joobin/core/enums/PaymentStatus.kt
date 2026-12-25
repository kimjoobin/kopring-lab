package com.joobin.core.enums

enum class PaymentStatus(val description: String) {
    READY("결제요청"),
    PAID("결제성공"),
    FAILED("결제실패"),
    REFUNDED("환불완료"),
}
