package com.joobin.core.repository.product

import com.joobin.core.domain.QProduct.Companion.product
import com.joobin.core.domain.QProductOption.Companion.productOption
import com.joobin.core.dto.response.ProductListResponse
import com.joobin.core.enums.ProductSort
import com.joobin.core.enums.SellStatus
import com.querydsl.core.types.OrderSpecifier
import com.querydsl.core.types.Projections
import com.querydsl.core.types.dsl.BooleanExpression
import com.querydsl.jpa.JPAExpressions
import com.querydsl.jpa.impl.JPAQueryFactory
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Slice
import org.springframework.data.domain.SliceImpl
import org.springframework.stereotype.Repository


@Repository
class ProductRepositoryImpl(
    private val queryFactory: JPAQueryFactory
) : ProductRepositoryCustom {

    override fun getProducts(
        name: String?,
        pageable: Pageable,
        sortType: ProductSort
    ): Slice<ProductListResponse> {
        val exprs = isSoldOut()
        val list = queryFactory.select(
            Projections.constructor(
                ProductListResponse::class.java,
                product.id,
                product.productName,
                product.price,
                product.imageUrl,
                exprs
            )
        )
            .from(product)
            .where(
                nameContains(name),
                product.sellStatus.eq(SellStatus.ON_SALE)
            )
            .orderBy(
                orderSpecifier(sortType),
                product.id.desc()
            )
            .offset(pageable.offset)
            .limit(pageable.pageSize + 1L) // 다음이 있는지 알려고 하나 더 가져온다
            .fetch()

        val hasNext = list.size > pageable.pageSize
        return SliceImpl(list.take(pageable.pageSize), pageable, hasNext)
    }

    private fun isSoldOut(): BooleanExpression? = JPAExpressions.selectOne()
        .from(productOption)
        .where(
            productOption.product.eq(product),
            productOption.quantity.gt(0)
        )
        .notExists()

    private fun nameContains(prefix: String?): BooleanExpression? {
        return if (prefix.isNullOrBlank()) null else product.productName.containsIgnoreCase(prefix)
    }

    private fun orderSpecifier(type: ProductSort): OrderSpecifier<*> = when (type) {
        ProductSort.LATEST -> product.createdAt.desc()
        ProductSort.HIGH_PRICE -> product.price.desc()
        ProductSort.LOW_PRICE -> product.price.asc()
    }

}