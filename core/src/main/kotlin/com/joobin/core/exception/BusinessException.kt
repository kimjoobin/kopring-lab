package com.joobin.core.exception

// message는 로그용이다. 고객에게는 errorCode.description을 보여준다
class BusinessException(
    val errorCode: ErrorCode,
    message: String = errorCode.description,
    cause: Throwable? = null,
) : RuntimeException(message, cause)
