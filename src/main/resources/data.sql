INSERT INTO times(start_at) VALUES ('10:00');
INSERT INTO times(start_at) VALUES ('12:00');
INSERT INTO times(start_at) VALUES ('14:00');
INSERT INTO times(start_at) VALUES ('16:00');
INSERT INTO times(start_at) VALUES ('18:00');
INSERT INTO times(start_at) VALUES ('20:00');

-- member (id 순서: 1=admin, 2~4=manager, 5~6=user)
INSERT INTO member(name, password, role) VALUES ('admin',    'Admin1234!',   'admin');
INSERT INTO member(name, password, role) VALUES ('manager1', 'Manager1234!', 'manager');
INSERT INTO member(name, password, role) VALUES ('manager2', 'Manager1234!', 'manager');
INSERT INTO member(name, password, role) VALUES ('manager3', 'Manager1234!', 'manager');
INSERT INTO member(name, password, role) VALUES ('user1',    'User1234!',    'user');
INSERT INTO member(name, password, role) VALUES ('user2',    'User1234!',    'user');

-- store (매장마다 manager 1명)
INSERT INTO store(name, member_id) VALUES ('강남점', 2);
INSERT INTO store(name, member_id) VALUES ('홍대점', 3);
INSERT INTO store(name, member_id) VALUES ('신촌점', 4);

-- themes
INSERT INTO themes(name, thumbnail_url, description)
VALUES ('냥이 점집', 'https://i.postimg.cc/3JRp43dK/1553676990.jpg', '난이도 NORMAL 3/5');
INSERT INTO themes(name, thumbnail_url, description)
VALUES ('어느 구두쇠의 전시회장', 'https://i.postimg.cc/4yrMrRfQ/image.jpg', '난이도: NORMAL 3/5');
INSERT INTO themes(name, thumbnail_url, description)
VALUES ('준단화:몸을 잘라낸 꽃',
        'https://www.seoul-escape.com/storage/episode/2024_11/06/qnAHwzCVuvRU7x62epGGSUciARX22w08CsrMSBb9.png',
        '난이도: NORMAL 3/5');
INSERT INTO themes(name, thumbnail_url, description)
VALUES ('팩토리', 'https://www.seoul-escape.com/storage/episode/2024_11/06/qnAHwzCVuvRU7x62epGGSUciARX22w08CsrMSBb9.png',
        '난이도: NORMAL 3/5');
INSERT INTO themes(name, thumbnail_url, description)
VALUES ('고문실', 'https://www.seoul-escape.com/storage/episode/2022_11/09/hFa2HaQPrHERgVtstgwsVfdMGT69AGxRMRXpolRe.png',
        '난이도: NORMAL 3/5');
INSERT INTO themes(name, thumbnail_url, description)
VALUES ('엘리베이터', 'https://www.seoul-escape.com/storage/episode/2022_11/09/ZEiSp4KjRt6L47SroX8ikS0OoeR99nftI4ndeS2r.png',
        '난이도: NORMAL 3/5');
INSERT INTO themes(name, thumbnail_url, description)
VALUES ('접견', 'https://www.seoul-escape.com/storage/episode/2026_04/11/mbAc3GHBTmF9mWtXh6JJ1DW2lyioqzt5ih68Pnie.png',
        '난이도: NORMAL 3/5');
INSERT INTO themes(name, thumbnail_url, description)
VALUES ('오시리스', 'https://www.seoul-escape.com/storage/episode/2026_02/20/m9gnxCTeS22AbuXCNRJ4SKLzLtzk8NMEwuJzebb4.png',
        '난이도: NORMAL 3/5');
INSERT INTO themes(name, thumbnail_url, description)
VALUES ('만찬', 'https://www.seoul-escape.com/storage/episode/2026_02/20/m9gnxCTeS22AbuXCNRJ4SKLzLtzk8NMEwuJzebb4.png',
        '난이도: NORMAL 3/5');
INSERT INTO themes(name, thumbnail_url, description)
VALUES ('오모테나시', 'https://www.seoul-escape.com/storage/episode/2024_11/06/qnAHwzCVuvRU7x62epGGSUciARX22w08CsrMSBb9.png',
        '난이도: NORMAL 3/5');

-- 테마 10 (많이 예약)
INSERT INTO reservations(name, date, theme_id, time_id, store_id) VALUES ('A', CURRENT_DATE, 10, 2, 1);
INSERT INTO reservations(name, date, theme_id, time_id, store_id) VALUES ('B', CURRENT_DATE, 10, 3, 2);
INSERT INTO reservations(name, date, theme_id, time_id, store_id) VALUES ('C', CURRENT_DATE, 10, 1, 3);
INSERT INTO reservations(name, date, theme_id, time_id, store_id) VALUES ('D', CURRENT_DATE, 10, 4, 1);

-- 테마 9 (중간)
INSERT INTO reservations(name, date, theme_id, time_id, store_id) VALUES ('E', CURRENT_DATE, 9, 3, 1);
INSERT INTO reservations(name, date, theme_id, time_id, store_id) VALUES ('F', CURRENT_DATE, 9, 1, 2);

-- 테마 8 (적게)
INSERT INTO reservations(name, date, theme_id, time_id, store_id) VALUES ('G', CURRENT_DATE, 8, 2, 3);

-- 다양한 날짜 테스트용
INSERT INTO reservations(name, date, theme_id, time_id, store_id) VALUES ('H', '2026-10-01', 10, 5, 1);
INSERT INTO reservations(name, date, theme_id, time_id, store_id) VALUES ('I', '2026-06-02', 9, 6, 2);
