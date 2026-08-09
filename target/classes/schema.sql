-- TradeAlert Database Schema

CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50) UNIQUE NOT NULL,
    email       VARCHAR(100) UNIQUE NOT NULL,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS tickers (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    symbol          VARCHAR(20) UNIQUE NOT NULL,
    last_price      DECIMAL(12, 4),
    last_updated_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_symbol ON tickers(symbol);

CREATE TABLE IF NOT EXISTS alerts (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    ticker_id       BIGINT NOT NULL,
    condition_type  VARCHAR(20) NOT NULL,
    threshold       DECIMAL(12, 4) NOT NULL,
    status          VARCHAR(20) DEFAULT 'ACTIVE',
    one_time        BOOLEAN DEFAULT TRUE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    triggered_at    TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (ticker_id) REFERENCES tickers(id)
);

CREATE INDEX IF NOT EXISTS idx_ticker_threshold ON alerts(ticker_id, threshold);

CREATE TABLE IF NOT EXISTS notifications (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    alert_id        BIGINT NOT NULL,
    user_id         BIGINT NOT NULL,
    channel         VARCHAR(20) NOT NULL,
    status          VARCHAR(20) DEFAULT 'PENDING',
    sent_at         TIMESTAMP,
    FOREIGN KEY (alert_id) REFERENCES alerts(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

