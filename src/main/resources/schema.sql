CREATE TABLE claims
(
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    policy_number    VARCHAR(100),
    claim_date       DATE,
    description      VARCHAR(255),
    amount_requested DECIMAL(15, 2),
    status           VARCHAR(50)
);
