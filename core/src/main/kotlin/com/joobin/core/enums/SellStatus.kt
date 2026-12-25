package com.joobin.core.enums

// 품절은 저장하지 않는다. 옵션 재고가 0인지로 판단한다
enum class SellStatus(val description: String) {
    ON_SALE("판매중"),
    STOPPED("판매중지"),
}
