-- 매장
INSERT INTO store (name) VALUES ('강남점');
INSERT INTO store (name) VALUES ('홍대점');

-- 회원 (1, 3은 일반 / 2는 강남점 매니저 / 4는 홍대점 매니저)
INSERT INTO member (email, password, name, role, store_id) VALUES ('jinwoo@test.com', '1234', '박진우', 'NORMAL', NULL);
INSERT INTO member (email, password, name, role, store_id) VALUES ('admin@test.com', '1234', '어셔', 'ADMIN', 1);
INSERT INTO member (email, password, name, role, store_id) VALUES ('woowahan@test.com', '1234', '어어셔', 'NORMAL', NULL);
INSERT INTO member (email, password, name, role, store_id) VALUES ('hongdae@test.com', '1234', '홍대매니저', 'ADMIN', 2);

-- 시간
INSERT INTO reservation_time (start_at) VALUES ('08:00');
INSERT INTO reservation_time (start_at) VALUES ('10:00');
INSERT INTO reservation_time (start_at) VALUES ('12:00');
INSERT INTO reservation_time (start_at) VALUES ('14:00');
INSERT INTO reservation_time (start_at) VALUES ('16:00');
INSERT INTO reservation_time (start_at) VALUES ('18:00');
INSERT INTO reservation_time (start_at) VALUES ('20:00');
INSERT INTO reservation_time (start_at) VALUES ('22:00');

-- 테마 (1~8: 강남점, 9~15: 홍대점)
INSERT INTO theme (name, description, thumbnail, store_id) VALUES ('공포의 방', '심장이 멎을 듯한 공포 체험', 'https://example.com/horror.png', 1);
INSERT INTO theme (name, description, thumbnail, store_id) VALUES ('추리의 방', '명탐정이 되어 사건을 해결하라', 'https://example.com/mystery.png', 1);
INSERT INTO theme (name, description, thumbnail, store_id) VALUES ('SF 우주선', '미래 우주에서 살아남기', 'https://example.com/sf.png', 1);
INSERT INTO theme (name, description, thumbnail, store_id) VALUES ('판타지 왕국', '마법과 모험의 세계', 'https://example.com/fantasy.png', 1);
INSERT INTO theme (name, description, thumbnail, store_id) VALUES ('좀비 아포칼립스', '좀비로부터 도시를 탈출하라', 'https://example.com/zombie.png', 1);
INSERT INTO theme (name, description, thumbnail, store_id) VALUES ('이집트 무덤', '파라오의 저주를 풀어라', 'https://example.com/egypt.png', 1);
INSERT INTO theme (name, description, thumbnail, store_id) VALUES ('비밀 연구소', '의문의 실험실에서 탈출하기', 'https://example.com/lab.png', 1);
INSERT INTO theme (name, description, thumbnail, store_id) VALUES ('해적선', '보물을 찾아 떠나는 항해', 'https://example.com/pirate.png', 1);
INSERT INTO theme (name, description, thumbnail, store_id) VALUES ('우주정거장', '고장 난 우주정거장 탈출', 'https://example.com/space.png', 2);
INSERT INTO theme (name, description, thumbnail, store_id) VALUES ('마법학교', '마법사들의 비밀을 풀어라', 'https://example.com/magic.png', 2);
INSERT INTO theme (name, description, thumbnail, store_id) VALUES ('시간여행', '과거와 미래를 넘나드는 모험', 'https://example.com/time.png', 2);
INSERT INTO theme (name, description, thumbnail, store_id) VALUES ('고대 신전', '잃어버린 유적의 비밀', 'https://example.com/temple.png', 2);
INSERT INTO theme (name, description, thumbnail, store_id) VALUES ('닌자 마을', '그림자 속에서 임무를 완수하라', 'https://example.com/ninja.png', 2);
INSERT INTO theme (name, description, thumbnail, store_id) VALUES ('외계 행성', '미지의 행성에서 살아남기', 'https://example.com/alien.png', 2);
INSERT INTO theme (name, description, thumbnail, store_id) VALUES ('초자연 현상', '설명할 수 없는 현상을 조사하라', 'https://example.com/paranormal.png', 2);

-- 예약 (생략 없음 — 기존 그대로)
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (1, '2026-05-21', 1, 1);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (1, '2026-05-22', 2, 1);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (1, '2026-05-23', 3, 1);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (1, '2026-05-24', 4, 1);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (1, '2026-05-25', 5, 1);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (1, '2026-05-21', 2, 2);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (1, '2026-05-22', 3, 2);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (1, '2026-05-23', 4, 2);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (1, '2026-05-24', 5, 2);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (2, '2026-05-21', 3, 3);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (2, '2026-05-22', 4, 3);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (2, '2026-05-23', 5, 3);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (2, '2026-05-24', 1, 3);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (2, '2026-05-21', 4, 4);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (2, '2026-05-22', 5, 4);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (2, '2026-05-23', 1, 4);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (2, '2026-05-21', 5, 5);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (2, '2026-05-22', 1, 5);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (2, '2026-05-23', 2, 5);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (2, '2026-05-21', 1, 6);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (3, '2026-05-22', 2, 6);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (3, '2026-05-21', 2, 7);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (3, '2026-05-22', 3, 7);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (3, '2026-05-25', 3, 8);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (3, '2026-05-25', 4, 8);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (3, '2026-05-21', 4, 9);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (3, '2026-05-21', 5, 10);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (3, '2026-05-22', 1, 11);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (3, '2026-05-23', 2, 12);
INSERT INTO reservation (member_id, date, time_id, theme_id) VALUES (3, '2026-05-24', 3, 13);
