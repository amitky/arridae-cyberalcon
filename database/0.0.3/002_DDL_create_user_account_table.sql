CREATE TABLE user_account (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    username VARCHAR(100) NOT NULL,
    email VARCHAR(255),
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    roles VARCHAR(255) DEFAULT 'ADMIN',
    user_type VARCHAR(20) NOT NULL,
    client_id BIGINT UNSIGNED NULL,
    created_by BIGINT UNSIGNED NOT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    is_locked TINYINT(1) NOT NULL DEFAULT 0,
    last_login_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username),
    UNIQUE KEY uk_user_email (email),
    KEY idx_user_account_username (username),

    CONSTRAINT fk_user_account_client
        FOREIGN KEY (client_id) REFERENCES client(id),

    CONSTRAINT fk_user_account_created_by
        FOREIGN KEY (created_by) REFERENCES user_account(id),

    CONSTRAINT chk_user_type_client
        CHECK (
            (user_type = 'INTERNAL' AND client_id IS NULL)
         OR (user_type = 'CLIENT'   AND client_id IS NOT NULL)
        )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
