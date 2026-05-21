CREATE TABLE reservation_time
(
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    start_at VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE theme
(
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    name         VARCHAR(255) NOT NULL,
    description  VARCHAR(255) NOT NULL,
    image_url    VARCHAR(255) NOT NULL,
    running_time BIGINT       NOT NULL,
    PRIMARY KEY (id)
);
CREATE TABLE member
(
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    name      VARCHAR(255) NOT NULL,
    member_id BIGINT       NOT NULL,
    password  VARCHAR(255) NOT NULL,
    role      VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE (member_id)
);
CREATE TABLE branch
(
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    name              VARCHAR(255) NOT NULL,
    manager_member_id BIGINT       NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (manager_member_id) REFERENCES member (id)
);
CREATE TABLE reservation
(
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    branch_id BIGINT       NOT NULL,
    member_id BIGINT       NOT NULL,
    name      VARCHAR(255) NOT NULL,
    date      DATE         NOT NULL,
    time_id   BIGINT       NOT NULL,
    theme_id  BIGINT       NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (member_id) REFERENCES member (id),
    FOREIGN KEY (time_id) REFERENCES reservation_time (id),
    FOREIGN KEY (theme_id) REFERENCES theme (id),
    FOREIGN KEY (branch_id) REFERENCES branch (id),
    UNIQUE (branch_id, date, time_id, theme_id)
);
