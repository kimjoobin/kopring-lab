package com.joobin.core.domain

import jakarta.persistence.CheckConstraint
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint

@Entity
@Table(
    uniqueConstraints = [UniqueConstraint(name = "uk_product_option", columnNames = ["product_id", "color", "size"])],
    check = [CheckConstraint(name = "ck_product_option_quantity", constraint = "quantity >= 0")],
)
class ProductOption(
    @Column(nullable = false, length = 30, comment = "색상")
    val color: String,

    @Column(nullable = false, length = 30, comment = "사이즈")
    val size: String,

    // 재고. 등록할 때만 직접 넣고, 이후에는 "quantity = quantity - n" UPDATE 쿼리로만 바꾼다.
    // updatable = false라서 다른 필드를 수정할 때 오래된 재고 값으로 덮어쓰지 않는다
    @Column(nullable = false, updatable = false, comment = "재고 수량(0이면 품절)")
    val quantity: Int,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false, comment = "상품 ID")
    val product: Product,

    @Column(nullable = false, comment = "기본 가격에 더하는 금액(원)")
    var extraPrice: Int = 0,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(comment = "상품 옵션 ID")
    val id: Long? = null

    val price: Int
        get() = product.price + extraPrice
}
