package com.joobin

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

// com.joobin에 두어야 core의 빈, 엔티티, 리포지토리까지 스캔된다
@SpringBootApplication
class AdminApplication

fun main(args: Array<String>) {
	runApplication<AdminApplication>(*args)
}
