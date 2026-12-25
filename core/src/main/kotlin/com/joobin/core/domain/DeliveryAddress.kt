package com.joobin.core.domain

import jakarta.persistence.Column
import jakarta.persistence.Embeddable

@Embeddable
class DeliveryAddress(
    @Column(nullable = false, length = 50, comment = "받는 분 이름")
    val receiverName: String,

    @Column(nullable = false, length = 20, comment = "받는 분 연락처")
    val receiverPhone: String,

    @Column(nullable = false, length = 200, comment = "배송지 주소")
    val address: String,

    @Column(nullable = false, length = 100, comment = "배송지 상세 주소")
    val addressDetail: String,

    @Column(length = 200, comment = "배송 요청 사항")
    val deliveryMemo: String? = null,
)
