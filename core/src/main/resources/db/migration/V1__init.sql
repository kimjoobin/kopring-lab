CREATE TABLE member (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '회원 ID',
    name       VARCHAR(50) NOT NULL COMMENT '회원 이름',
    phone      VARCHAR(20) NOT NULL COMMENT '연락처',
    created_at DATETIME(6) NOT NULL COMMENT '생성 일시',
    updated_at DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id)
);

CREATE TABLE product (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '상품 ID',
    product_name VARCHAR(100) NOT NULL COMMENT '상품명',
    price        INT          NOT NULL COMMENT '기본 가격(원)',
    description  LONGTEXT     NOT NULL COMMENT '상품 설명',
    image_url    VARCHAR(500) NOT NULL COMMENT '상품 이미지 URL',
    sell_status  VARCHAR(20)  NOT NULL COMMENT '판매 상태(판매중, 판매중지)',
    created_at   DATETIME(6)  NOT NULL COMMENT '생성 일시',
    updated_at   DATETIME(6)  NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id)
);

CREATE TABLE product_option (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '상품 옵션 ID',
    product_id  BIGINT      NOT NULL COMMENT '상품 ID',
    color       VARCHAR(30) NOT NULL COMMENT '색상',
    size        VARCHAR(30) NOT NULL COMMENT '사이즈',
    extra_price INT         NOT NULL COMMENT '기본 가격에 더하는 금액(원)',
    quantity    INT         NOT NULL COMMENT '재고 수량(0이면 품절)',
    created_at  DATETIME(6) NOT NULL COMMENT '생성 일시',
    updated_at  DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    CONSTRAINT uk_product_option UNIQUE (product_id, color, size),
    CONSTRAINT ck_product_option_quantity CHECK (quantity >= 0),
    CONSTRAINT fk_product_option_product FOREIGN KEY (product_id) REFERENCES product (id)
);

CREATE TABLE cart_item (
    id                BIGINT      NOT NULL AUTO_INCREMENT COMMENT '장바구니 상품 ID',
    member_id         BIGINT      NOT NULL COMMENT '회원 ID',
    product_option_id BIGINT      NOT NULL COMMENT '상품 옵션 ID',
    quantity          INT         NOT NULL COMMENT '담은 수량',
    added_price       INT         NOT NULL COMMENT '담을 때 가격(원), 가격 변경 안내용',
    created_at        DATETIME(6) NOT NULL COMMENT '생성 일시',
    updated_at        DATETIME(6) NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    CONSTRAINT uk_cart_item UNIQUE (member_id, product_option_id),
    CONSTRAINT fk_cart_item_member FOREIGN KEY (member_id) REFERENCES member (id),
    CONSTRAINT fk_cart_item_product_option FOREIGN KEY (product_option_id) REFERENCES product_option (id)
);

CREATE TABLE orders (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '주문 ID',
    order_no        VARCHAR(30)  NOT NULL COMMENT '주문번호(화면 표시용)',
    idempotency_key VARCHAR(36)  NOT NULL COMMENT '중복 주문 방지 키(주문서를 열 때 만든 UUID)',
    member_id       BIGINT       NOT NULL COMMENT '주문한 회원 ID',
    order_status    VARCHAR(20)  NOT NULL COMMENT '주문 상태',
    product_amount  INT          NOT NULL COMMENT '상품 금액 합계(원), 배송비 제외',
    shipping_fee    INT          NOT NULL COMMENT '배송비(원)',
    receiver_name   VARCHAR(50)  NOT NULL COMMENT '받는 분 이름',
    receiver_phone  VARCHAR(20)  NOT NULL COMMENT '받는 분 연락처',
    address         VARCHAR(200) NOT NULL COMMENT '배송지 주소',
    address_detail  VARCHAR(100) NOT NULL COMMENT '배송지 상세 주소',
    delivery_memo   VARCHAR(200) NULL COMMENT '배송 요청 사항',
    version         BIGINT       NOT NULL COMMENT '동시 수정 방지용 버전',
    created_at      DATETIME(6)  NOT NULL COMMENT '생성 일시',
    updated_at      DATETIME(6)  NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    CONSTRAINT uk_orders_order_no UNIQUE (order_no),
    CONSTRAINT uk_orders_idempotency UNIQUE (member_id, idempotency_key),
    INDEX idx_orders_status_created (order_status, created_at),
    INDEX idx_orders_member_created (member_id, created_at),
    CONSTRAINT fk_orders_member FOREIGN KEY (member_id) REFERENCES member (id)
);

CREATE TABLE order_product (
    id                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '주문 상품 ID',
    order_id          BIGINT       NOT NULL COMMENT '주문 ID',
    product_option_id BIGINT       NOT NULL COMMENT '상품 옵션 ID(재고 복구용)',
    product_name      VARCHAR(100) NOT NULL COMMENT '주문 당시 상품명',
    color             VARCHAR(30)  NOT NULL COMMENT '주문 당시 색상',
    size              VARCHAR(30)  NOT NULL COMMENT '주문 당시 사이즈',
    unit_price        INT          NOT NULL COMMENT '주문 당시 단가(원), 옵션 추가 금액 포함',
    quantity          INT          NOT NULL COMMENT '주문 수량',
    created_at        DATETIME(6)  NOT NULL COMMENT '생성 일시',
    updated_at        DATETIME(6)  NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    CONSTRAINT fk_order_product_order FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT fk_order_product_product_option FOREIGN KEY (product_option_id) REFERENCES product_option (id)
);

CREATE TABLE order_status_history (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '주문 상태 이력 ID',
    order_id     BIGINT       NOT NULL COMMENT '주문 ID',
    order_status VARCHAR(20)  NOT NULL COMMENT '바뀐 뒤의 주문 상태',
    reason       VARCHAR(100) NOT NULL COMMENT '상태가 바뀐 이유',
    created_at   DATETIME(6)  NOT NULL COMMENT '생성 일시',
    updated_at   DATETIME(6)  NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    CONSTRAINT fk_order_status_history_order FOREIGN KEY (order_id) REFERENCES orders (id)
);

CREATE TABLE payment (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '결제 ID',
    order_id       BIGINT       NOT NULL COMMENT '주문 ID',
    amount         INT          NOT NULL COMMENT '결제 금액(원), 배송비 포함',
    payment_status VARCHAR(20)  NOT NULL COMMENT '결제 상태',
    payment_key    VARCHAR(200) NULL COMMENT 'PG 거래 번호(결제 성공 시 발급)',
    paid_at        DATETIME(6)  NULL COMMENT '결제 완료 일시',
    refunded_at    DATETIME(6)  NULL COMMENT '환불 완료 일시',
    created_at     DATETIME(6)  NOT NULL COMMENT '생성 일시',
    updated_at     DATETIME(6)  NOT NULL COMMENT '수정 일시',
    PRIMARY KEY (id),
    CONSTRAINT uk_payment_order UNIQUE (order_id),
    CONSTRAINT uk_payment_payment_key UNIQUE (payment_key),
    CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders (id)
);
