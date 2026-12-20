CREATE TABLE IF NOT EXISTS currencies (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    code VARCHAR(3) NOT NULL UNIQUE,
    full_name VARCHAR NOT NULL,
    sign VARCHAR NOT NULL
);

CREATE TABLE IF NOT EXISTS exchange_rates (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    base_id INTEGER,
    target_id INTEGER,
    rate DECIMAL(6),
    FOREIGN KEY (base_id) REFERENCES currencies(id),
    FOREIGN KEY (target_id) REFERENCES currencies(id),
    UNIQUE (base_id, target_id)
);

INSERT OR IGNORE INTO currencies (code, full_name, sign) VALUES
    ('USD', 'US Dollar', '$'),
    ('EUR', 'Euro', '€'),
    ('CNY', 'Chinese Yuan', '¥'),
    ('RUB', 'Russian Ruble', '₽'),
    ('KZT', 'Kazakh Tenge', '₸'),
    ('KGS', 'Kyrgyz Som', '⃀'),
    ('UZS', 'Uzbek Sum', 'so''m'),
    ('BYN', 'Belarusian Ruble', 'Br'),
    ('UAH', 'Ukrainian Hryvnia', '₴'),
    ('GBP', 'British Pound', '£'),
    ('JPY', 'Japanese Yen', '¥'),
    ('TRY', 'Turkish Lira', '₺'),
    ('AZN', 'Azerbaijani Manat', '₼'),
    ('AMD', 'Armenian Dram', '֏'),
    ('GEL', 'Georgian Lari', '₾'),
    ('TJS', 'Tajik Somoni', 'SM'),
    ('TMT', 'Turkmen Manat', 'T');

INSERT OR IGNORE INTO exchange_rates (base_id, target_id, rate) VALUES
    (1, 4, 80),
    (1, 6, 90),
    (1, 2, 0.92),
    (1, 3, 7.24),
    (1, 5, 450.00),
    (1, 7, 12700),
    (1, 8, 3.27),
    (1, 9, 41.20),
    (2, 1, 1.09),
    (2, 4, 87.50),
    (2, 6, 98.00),
    (3, 1, 0.14),
    (3, 4, 11.20);