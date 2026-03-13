CREATE TABLE IF NOT EXISTS person (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    gender VARCHAR(20),
    age INTEGER,
    identification VARCHAR(20) NOT NULL UNIQUE,
    address VARCHAR(200),
    phone VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS client (
    client_id INTEGER PRIMARY KEY,
    password VARCHAR(100) NOT NULL,
    status BOOLEAN DEFAULT TRUE,
    CONSTRAINT fk_client_person FOREIGN KEY (client_id) REFERENCES person(id)
);

CREATE TABLE IF NOT EXISTS account (
    account_number VARCHAR(20) NOT NULL PRIMARY KEY,
    account_type VARCHAR(20) NOT NULL,
    balance NUMERIC(15, 2) NOT NULL,
    status BOOLEAN DEFAULT TRUE,
    client_id INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS movement (
    id SERIAL PRIMARY KEY,
    date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    movement_type VARCHAR(50) NOT NULL,
    amount NUMERIC(15, 2) NOT NULL,
    balance NUMERIC(15, 2) NOT NULL,
    account_number VARCHAR(20) NOT NULL,
    CONSTRAINT fk_movement_account FOREIGN KEY (account_number) REFERENCES account(account_number)
);
