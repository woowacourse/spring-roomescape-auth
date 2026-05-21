INSERT INTO store (name) VALUES ('기본 매장');
INSERT INTO store (name) VALUES ('강남점');
INSERT INTO store (name) VALUES ('홍대점');

INSERT INTO member (name, email, password, role, store_id) VALUES ('어드민', 'admin@roomescape.com', 'admin123', 'ADMIN', NULL);
INSERT INTO member (name, email, password, role, store_id) VALUES ('아이큐', 'iq@roomescape.com', 'iqpass', 'USER', NULL);
INSERT INTO member (name, email, password, role, store_id) VALUES ('브라운', 'brown@roomescape.com', 'brownpass', 'USER', NULL);
INSERT INTO member (name, email, password, role, store_id) VALUES ('강남매니저', 'gangnam@roomescape.com', 'gangnam123', 'MANAGER', 2);
INSERT INTO member (name, email, password, role, store_id) VALUES ('홍대매니저', 'hongdae@roomescape.com', 'hongdae123', 'MANAGER', 3);
