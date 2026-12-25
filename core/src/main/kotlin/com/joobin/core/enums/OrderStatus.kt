package com.joobin.core.enums

enum class OrderStatus(val description: String) {
    PENDING("결제대기"),
    PAID("결제완료"),
    SHIPPING("배송중"),
    DELIVERED("배송완료"),
    CANCELING("취소처리중"),
    CANCELED("취소"),
}
