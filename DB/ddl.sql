CREATE DATABASE IF NOT EXISTS book_system
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE book_system;

CREATE TABLE IF NOT EXISTS `user` (
    user_id           BIGINT        AUTO_INCREMENT  PRIMARY KEY,
    phone_number      VARCHAR(20)   NOT NULL        UNIQUE,
    password          VARCHAR(255)  NOT NULL,
    user_name         VARCHAR(100)  NOT NULL,
    registration_time DATETIME      NOT NULL        DEFAULT CURRENT_TIMESTAMP,
    last_login_time   DATETIME
);

CREATE TABLE IF NOT EXISTS book (
    isbn         VARCHAR(20)   PRIMARY KEY,
    name         VARCHAR(200)  NOT NULL,
    author       VARCHAR(100)  NOT NULL,
    introduction TEXT
);

CREATE TABLE IF NOT EXISTS inventory (
    inventory_id BIGINT       AUTO_INCREMENT  PRIMARY KEY,
    isbn         VARCHAR(20)  NOT NULL,
    store_time   DATETIME     NOT NULL        DEFAULT CURRENT_TIMESTAMP,
    status       ENUM('在庫','出借中','整理中(歸還後未入庫)','遺失','損毀','廢棄') NOT NULL DEFAULT '在庫',
    CONSTRAINT fk_inventory_book FOREIGN KEY (isbn) REFERENCES book(isbn)
);

CREATE TABLE IF NOT EXISTS borrowing_record (
    record_id      BIGINT   AUTO_INCREMENT  PRIMARY KEY,
    user_id        BIGINT   NOT NULL,
    inventory_id   BIGINT   NOT NULL,
    borrowing_time DATETIME NOT NULL        DEFAULT CURRENT_TIMESTAMP,
    return_time    DATETIME,
    INDEX idx_user_id (user_id),
    INDEX idx_inventory_id (inventory_id),
    CONSTRAINT fk_borrow_user      FOREIGN KEY (user_id)      REFERENCES `user`(user_id),
    CONSTRAINT fk_borrow_inventory FOREIGN KEY (inventory_id) REFERENCES inventory(inventory_id)
);

DELIMITER $$

CREATE PROCEDURE sp_register_user(
    IN  p_phone_number VARCHAR(20),
    IN  p_password     VARCHAR(255),
    IN  p_user_name    VARCHAR(100),
    OUT p_result       INT
)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        SET p_result = -1;
    END;

    IF EXISTS (SELECT 1 FROM `user` WHERE phone_number = p_phone_number) THEN
        SET p_result = 0;
    ELSE
        INSERT INTO `user` (phone_number, password, user_name, registration_time)
        VALUES (p_phone_number, p_password, p_user_name, NOW());
        SET p_result = 1;
    END IF;
END$$

CREATE PROCEDURE sp_get_user_by_phone(
    IN p_phone_number VARCHAR(20)
)
BEGIN
    SELECT user_id, phone_number, password, user_name, registration_time, last_login_time
    FROM `user`
    WHERE phone_number = p_phone_number;
END$$

CREATE PROCEDURE sp_update_last_login(
    IN p_user_id BIGINT
)
BEGIN
    UPDATE `user`
    SET last_login_time = NOW()
    WHERE user_id = p_user_id;
END$$

CREATE PROCEDURE sp_get_books_with_availability()
BEGIN
    SELECT
        b.isbn,
        b.name,
        b.author,
        b.introduction,
        COUNT(CASE WHEN i.status = '在庫' THEN 1 END) AS available_count,
        COUNT(i.inventory_id)                          AS total_count
    FROM book b
    LEFT JOIN inventory i ON b.isbn = i.isbn
    GROUP BY b.isbn, b.name, b.author, b.introduction;
END$$

CREATE PROCEDURE sp_get_book_by_isbn(
    IN p_isbn VARCHAR(20)
)
BEGIN
    SELECT
        b.isbn,
        b.name,
        b.author,
        b.introduction,
        COUNT(CASE WHEN i.status = '在庫' THEN 1 END) AS available_count,
        COUNT(i.inventory_id)                          AS total_count
    FROM book b
    LEFT JOIN inventory i ON b.isbn = i.isbn
    WHERE b.isbn = p_isbn
    GROUP BY b.isbn, b.name, b.author, b.introduction;
END$$

CREATE PROCEDURE sp_borrow_book(
    IN  p_user_id  BIGINT,
    IN  p_isbn     VARCHAR(20),
    OUT p_result   INT
)
BEGIN
    DECLARE v_inventory_id BIGINT DEFAULT NULL;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_result = -1;
    END;

    START TRANSACTION;

    SELECT inventory_id INTO v_inventory_id
    FROM inventory
    WHERE isbn = p_isbn AND status = '在庫'
    LIMIT 1
    FOR UPDATE;

    IF v_inventory_id IS NULL THEN
        ROLLBACK;
        SET p_result = 0;
    ELSE
        UPDATE inventory
        SET status = '出借中'
        WHERE inventory_id = v_inventory_id;

        INSERT INTO borrowing_record (user_id, inventory_id, borrowing_time)
        VALUES (p_user_id, v_inventory_id, NOW());

        COMMIT;
        SET p_result = 1;
    END IF;
END$$

CREATE PROCEDURE sp_return_book(
    IN  p_user_id   BIGINT,
    IN  p_record_id BIGINT,
    OUT p_result    INT
)
BEGIN
    DECLARE v_inventory_id BIGINT DEFAULT NULL;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_result = -1;
    END;

    START TRANSACTION;

    SELECT inventory_id INTO v_inventory_id
    FROM borrowing_record
    WHERE record_id   = p_record_id
      AND user_id     = p_user_id
      AND return_time IS NULL
    FOR UPDATE;

    IF v_inventory_id IS NULL THEN
        ROLLBACK;
        SET p_result = 0;
    ELSE
        UPDATE inventory
        SET status = '在庫'
        WHERE inventory_id = v_inventory_id;

        UPDATE borrowing_record
        SET return_time = NOW()
        WHERE record_id = p_record_id;

        COMMIT;
        SET p_result = 1;
    END IF;
END$$

CREATE PROCEDURE sp_get_user_borrowings(
    IN p_user_id BIGINT
)
BEGIN
    SELECT
        br.record_id,
        br.user_id,
        br.inventory_id,
        br.borrowing_time,
        br.return_time,
        b.isbn,
        b.name   AS book_name,
        b.author
    FROM borrowing_record br
    JOIN inventory i ON br.inventory_id = i.inventory_id
    JOIN book      b ON i.isbn          = b.isbn
    WHERE br.user_id = p_user_id
    ORDER BY br.borrowing_time DESC;
END$$

DELIMITER ;
