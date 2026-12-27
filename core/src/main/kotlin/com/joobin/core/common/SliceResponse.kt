package com.joobin.core.common

import org.springframework.data.domain.Slice

data class SliceResponse<T>(
    val content: List<T>,
    val hasNext: Boolean,
) {
    companion object {
        fun <T : Any> from(slice: Slice<T>): SliceResponse<T> =
            SliceResponse(content = slice.content, hasNext = slice.hasNext())
    }
}
