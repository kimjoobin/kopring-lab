-- 로컬 테스트 데이터. 다시 실행하면 아래 회원, 상품, 재고가 처음 값으로 돌아간다 (주문은 건드리지 않는다)
-- docker compose exec -T mysql mysql -ushop -pshop shop < db/seed.sql
SET NAMES utf8mb4;
SET time_zone = '+09:00'; -- 컨테이너는 UTC라서 앱이 저장하는 시각(KST)에 맞춘다

START TRANSACTION;

INSERT INTO member (id, name, phone, created_at, updated_at) VALUES
    (1, '테스트 회원 1', '010-0000-0001', NOW(6), NOW(6)),
    (2, '테스트 회원 2', '010-0000-0002', NOW(6), NOW(6)),
    (3, '테스트 회원 3', '010-0000-0003', NOW(6), NOW(6))
AS new ON DUPLICATE KEY UPDATE name = new.name, phone = new.phone, updated_at = new.updated_at;

-- 등록일을 하루씩 다르게 둬서 최신순 정렬을 확인할 수 있다
INSERT INTO product (id, product_name, price, description, image_url, sell_status, created_at, updated_at) VALUES
    (1, '기본 반팔 티셔츠', 19000, '매일 입기 좋은 면 100% 반팔 티셔츠예요.', 'https://placehold.co/600', 'ON_SALE', NOW(6) - INTERVAL 1 DAY, NOW(6)),
    (2, '코튼 후드티',      49000, '도톰한 면으로 만든 후드티예요.',           'https://placehold.co/600', 'ON_SALE', NOW(6) - INTERVAL 2 DAY, NOW(6)),
    (3, '와이드 데님 팬츠', 59000, '통이 넓은 데님 팬츠예요.',                 'https://placehold.co/600', 'ON_SALE', NOW(6) - INTERVAL 3 DAY, NOW(6)),
    (4, '캔버스 토트백',    25000, '튼튼한 캔버스 소재 토트백이에요.',         'https://placehold.co/600', 'ON_SALE', NOW(6) - INTERVAL 4 DAY, NOW(6)),
    (5, '러닝 양말 3팩',    12000, '발목을 잡아 주는 러닝 양말이에요.',        'https://placehold.co/600', 'ON_SALE', NOW(6) - INTERVAL 5 DAY, NOW(6)),
    (6, '코튼 볼캡',        22000, '계절 없이 쓰는 면 볼캡이에요.',            'https://placehold.co/600', 'ON_SALE', NOW(6) - INTERVAL 6 DAY, NOW(6)),
    (7, '울 머플러',        35000, '판매 중지 확인용 상품이에요.',             'https://placehold.co/600', 'STOPPED', NOW(6) - INTERVAL 7 DAY, NOW(6))
AS new ON DUPLICATE KEY UPDATE product_name = new.product_name, price = new.price, description = new.description,
    image_url = new.image_url, sell_status = new.sell_status, updated_at = new.updated_at;

INSERT INTO product_option (id, product_id, color, size, extra_price, quantity, created_at, updated_at) VALUES
    (1,  1, '검정',   'M',    0,    12,  NOW(6), NOW(6)),
    (2,  1, '검정',   'XL',   1000, 3,   NOW(6), NOW(6)), -- 추가 금액
    (3,  1, '흰색',   'M',    0,    0,   NOW(6), NOW(6)), -- 일부 옵션만 품절
    (4,  2, '회색',   'L',    0,    20,  NOW(6), NOW(6)),
    (5,  2, '회색',   'XL',   2000, 10,  NOW(6), NOW(6)),
    (6,  3, '청색',   '30',   0,    0,   NOW(6), NOW(6)), -- 상품 전체 품절
    (7,  3, '청색',   '32',   0,    0,   NOW(6), NOW(6)),
    (8,  4, '아이보리', 'FREE', 0,  1,   NOW(6), NOW(6)), -- 마지막 1개: 동시 주문 확인용
    (9,  5, '흰색',   'FREE', 0,    100, NOW(6), NOW(6)),
    (10, 6, '남색',   'FREE', 0,    30,  NOW(6), NOW(6)),
    (11, 7, '빨강',   'FREE', 0,    5,   NOW(6), NOW(6))  -- 재고는 있지만 판매 중지
AS new ON DUPLICATE KEY UPDATE product_id = new.product_id, color = new.color, size = new.size,
    extra_price = new.extra_price, quantity = new.quantity, updated_at = new.updated_at;

COMMIT;
