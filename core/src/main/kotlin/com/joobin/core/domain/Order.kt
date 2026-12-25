package com.joobin.core.domain

import com.joobin.core.enums.OrderStatus
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Embedded
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import jakarta.persistence.Version

@Entity
@Table(
    name = "orders",
    // 결제 버튼을 두 번 눌러도 같은 키로는 주문이 1건만 저장된다
    uniqueConstraints = [UniqueConstraint(name = "uk_orders_idempotency", columnNames = ["member_id", "idempotency_key"])],
    indexes = [
        Index(name = "idx_orders_status_created", columnList = "order_status, created_at"), // 배치, 어드민 목록
        Index(name = "idx_orders_member_created", columnList = "member_id, created_at"), // 고객 주문 내역
    ],
)
class Order(
    @Column(nullable = false, unique = true, length = 30, comment = "주문번호(화면 표시용)")
    val orderNo: String,

    @Column(nullable = false, length = 36, comment = "중복 주문 방지 키(주문서를 열 때 만든 UUID)")
    val idempotencyKey: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false, comment = "주문한 회원 ID")
    val member: Member,

    @Embedded
    val deliveryAddress: DeliveryAddress,

    @Column(nullable = false, comment = "배송비(원)")
    val shippingFee: Int,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(comment = "주문 ID")
    val id: Long? = null

    // 배치와 결제 응답이 동시에 상태를 바꾸면 한쪽은 실패하고 롤백된다
    @Version
    @Column(comment = "동시 수정 방지용 버전")
    val version: Long = 0

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, comment = "주문 상태")
    var orderStatus: OrderStatus = OrderStatus.PENDING
        protected set

    @Column(nullable = false, comment = "상품 금액 합계(원), 배송비 제외")
    var productAmount: Int = 0
        protected set

    val totalAmount: Int
        get() = productAmount + shippingFee

    @OneToMany(mappedBy = "order", cascade = [CascadeType.PERSIST])
    val orderProducts: MutableList<OrderProduct> = mutableListOf()

    @OneToMany(mappedBy = "order", cascade = [CascadeType.PERSIST])
    val histories: MutableList<OrderStatusHistory> = mutableListOf(
        OrderStatusHistory(this, OrderStatus.PENDING, "주문 생성"),
    )

    fun addProduct(option: ProductOption, quantity: Int) {
        require(quantity > 0) { "주문 수량은 1개 이상이어야 합니다" }
        val orderProduct = OrderProduct(this, option, quantity)
        orderProducts += orderProduct
        productAmount += orderProduct.amount
    }

    fun pay() = changeStatus(OrderStatus.PENDING, OrderStatus.PAID, "결제 성공")

    /** 결제 실패나 시간 만료. 재고 복구가 필요하다 */
    fun cancelUnpaid(reason: String) = changeStatus(OrderStatus.PENDING, OrderStatus.CANCELED, reason)

    fun startShipping() = changeStatus(OrderStatus.PAID, OrderStatus.SHIPPING, "배송 시작")

    fun completeDelivery() = changeStatus(OrderStatus.SHIPPING, OrderStatus.DELIVERED, "배송 완료")

    /** 결제된 주문의 취소 요청. 재고 복구가 필요하고, 환불은 이 상태를 커밋한 뒤에 요청한다 */
    fun requestCancel(reason: String) = changeStatus(OrderStatus.PAID, OrderStatus.CANCELING, reason)

    fun completeCancel() = changeStatus(OrderStatus.CANCELING, OrderStatus.CANCELED, "환불 완료")

    private fun changeStatus(from: OrderStatus, to: OrderStatus, reason: String) {
        check(orderStatus == from) { "${orderStatus.description} 주문은 ${to.description}(으)로 바꿀 수 없습니다" }
        orderStatus = to
        histories += OrderStatusHistory(this, to, reason)
    }
}
