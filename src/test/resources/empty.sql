DELETE
FROM reservation;
DELETE
FROM member;
DELETE
FROM reservation_time;
DELETE
FROM theme;

ALTER TABLE reservation
    ALTER COLUMN id RESTART WITH 1;
ALTER TABLE member
    ALTER COLUMN id RESTART WITH 1;
ALTER TABLE reservation_time
    ALTER COLUMN id RESTART WITH 1;
ALTER TABLE theme
    ALTER COLUMN id RESTART WITH 1;

INSERT INTO member (id, name, member_id, password)
VALUES (1, '브라운', 'brown', '1234'),
       (2, '코코', 'coco', '1234');
