package com.joobin.core.domain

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
    uniqueConstraints = [UniqueConstraint(name = "uk_cart_item", columnNames = ["member_id", "product_option_id"])],
)
class CartItem(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false, comment = "회원 ID")
    val member: Member,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_option_id", nullable = false, comment = "상품 옵션 ID")
    val productOption: ProductOption,

    @Column(nullable = false, comment = "담은 수량")
    var quantity: Int,

    // 담을 때 본 가격. 계산에는 쓰지 않고 "가격이 바뀌었어요" 안내에만 쓴다
    @Column(nullable = false, comment = "담을 때 가격(원), 가격 변경 안내용")
    var addedPrice: Int = productOption.price,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(comment = "장바구니 상품 ID")
    val id: Long? = null
}
