package com.joobin.core.domain

import com.joobin.core.enums.OrderStatus
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne

@Entity
class OrderStatusHistory(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, comment = "주문 ID")
    val order: Order,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, comment = "바뀐 뒤의 주문 상태")
    val orderStatus: OrderStatus,

    @Column(nullable = false, length = 100, comment = "상태가 바뀐 이유")
    val reason: String,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(comment = "주문 상태 이력 ID")
    val id: Long? = null
}
