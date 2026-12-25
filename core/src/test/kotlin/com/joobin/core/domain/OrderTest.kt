package com.joobin.core.domain

import com.joobin.core.enums.OrderStatus.*
import com.joobin.core.enums.SellStatus
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class OrderTest {
    private val product = Product("티셔츠", 19_000, "설명", "url", SellStatus.ON_SALE)
    private val option = ProductOption("검정", "XL", 10, product, extraPrice = 1_000)

    private fun order() = Order("1", "key", Member("회원", "010"), DeliveryAddress("이름", "010", "주소", "상세"), 3_000)
        .apply { addProduct(option, 2) }

    @Test
    fun `주문 당시 이름과 가격이 남는다`() {
        val order = order()
        product.productName = "바뀐 이름"
        product.price = 99_000

        assertEquals("티셔츠", order.orderProducts.single().productName)
        assertEquals(40_000, order.productAmount)
        assertEquals(43_000, order.totalAmount)
    }

    @Test
    fun `정해진 상태로만 바뀌고 이력이 남는다`() {
        val canceled = order().apply { pay(); requestCancel("고객 취소"); completeCancel() }
        assertEquals(listOf(PENDING, PAID, CANCELING, CANCELED), canceled.histories.map { it.orderStatus })

        val shipping = order().apply { pay(); startShipping() }
        assertFailsWith<IllegalStateException> { shipping.requestCancel("고객 취소") }
        assertFailsWith<IllegalStateException> { order().startShipping() }
        // 환불이 끝나지 않은 주문을 미결제 취소로 처리하면 재고가 두 번 복구된다
        assertFailsWith<IllegalStateException> { order().apply { pay(); requestCancel("고객 취소") }.cancelUnpaid("시간 만료") }
    }
}
