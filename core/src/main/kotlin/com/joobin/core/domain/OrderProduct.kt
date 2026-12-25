package com.joobin.core.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne

@Entity
class OrderProduct(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, comment = "주문 ID")
    val order: Order,

    // 재고를 되돌릴 때 쓴다. 화면에는 아래에 복사해 둔 값을 보여준다
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_option_id", nullable = false, comment = "상품 옵션 ID(재고 복구용)")
    val productOption: ProductOption,

    @Column(nullable = false, comment = "주문 수량")
    val quantity: Int,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(comment = "주문 상품 ID")
    val id: Long? = null

    // 주문 당시 값. 나중에 상품이 바뀌어도 주문 내역은 그대로다
    @Column(nullable = false, length = 100, comment = "주문 당시 상품명")
    val productName: String = productOption.product.productName

    @Column(nullable = false, length = 30, comment = "주문 당시 색상")
    val color: String = productOption.color

    @Column(nullable = false, length = 30, comment = "주문 당시 사이즈")
    val size: String = productOption.size

    @Column(nullable = false, comment = "주문 당시 단가(원), 옵션 추가 금액 포함")
    val unitPrice: Int = productOption.price

    val amount: Int
        get() = unitPrice * quantity
}
