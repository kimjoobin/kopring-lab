package com.joobin.core.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id

@Entity
class Member(
    @Column(nullable = false, length = 50, comment = "회원 이름")
    var name: String,

    @Column(nullable = false, length = 20, comment = "연락처")
    var phone: String,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(comment = "회원 ID")
    val id: Long? = null
}
