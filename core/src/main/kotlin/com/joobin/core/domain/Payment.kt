package com.joobin.core.domain

import com.joobin.core.enums.PaymentStatus
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToOne
import java.time.LocalDateTime

// 결제에 실패하면 주문도 취소되고 새 주문을 만들므로 주문과 결제는 1:1이다
@Entity
class Payment(
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true, comment = "주문 ID")
    val order: Order,

    @Column(nullable = false, comment = "결제 금액(원), 배송비 포함")
    val amount: Int = order.totalAmount,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(comment = "결제 ID")
    val id: Long? = null

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, comment = "결제 상태")
    var paymentStatus: PaymentStatus = PaymentStatus.READY
        protected set

    @Column(unique = true, length = 200, comment = "PG 거래 번호(결제 성공 시 발급)")
    var paymentKey: String? = null
        protected set

    @Column(comment = "결제 완료 일시")
    var paidAt: LocalDateTime? = null
        protected set

    @Column(comment = "환불 완료 일시")
    var refundedAt: LocalDateTime? = null
        protected set

    fun succeed(paymentKey: String, paidAt: LocalDateTime) {
        // 실패로 정리한 뒤에 PG 성공 응답이 늦게 올 수 있다. 환불하려면 성공 사실을 남겨야 한다
        check(paymentStatus == PaymentStatus.READY || paymentStatus == PaymentStatus.FAILED) { "이미 처리된 결제입니다" }
        this.paymentKey = paymentKey
        this.paidAt = paidAt
        paymentStatus = PaymentStatus.PAID
    }

    fun fail() {
        check(paymentStatus == PaymentStatus.READY) { "이미 처리된 결제입니다" }
        paymentStatus = PaymentStatus.FAILED
    }

    fun refund(refundedAt: LocalDateTime) {
        check(paymentStatus == PaymentStatus.PAID) { "결제된 건만 환불할 수 있습니다" }
        this.refundedAt = refundedAt
        paymentStatus = PaymentStatus.REFUNDED
    }
}
