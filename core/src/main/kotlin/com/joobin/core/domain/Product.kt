package com.joobin.core.domain

import com.joobin.core.enums.SellStatus
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id

@Entity
class Product(
    @Column(nullable = false, length = 100, comment = "상품명")
    var productName: String,

    @Column(nullable = false, comment = "기본 가격(원)")
    var price: Int,

    @Column(nullable = false, columnDefinition = "longtext", comment = "상품 설명")
    var description: String,

    @Column(nullable = false, length = 500, comment = "상품 이미지 URL")
    var imageUrl: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, comment = "판매 상태(판매중, 판매중지)")
    var sellStatus: SellStatus,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(comment = "상품 ID")
    val id: Long? = null
}
