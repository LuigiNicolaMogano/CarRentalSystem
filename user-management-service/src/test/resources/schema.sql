DROP TABLE IF EXISTS users;
DROP SEQUENCE IF EXISTS users_seq;
CREATE SEQUENCE IF NOT EXISTS users_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE users
(
    id                BIGINT           NOT NULL,
    role              VARCHAR(31),
    email             VARCHAR(1024)    NOT NULL,
    first_name        VARCHAR(255),
    last_name         VARCHAR(255),
    phone             VARCHAR(255),
    birth_date        date,
    preferences       VARCHAR(255),
    eligibility       BOOLEAN,
    reliability_score DOUBLE PRECISION,
    position          VARCHAR(255),
    hired_date        date,
    CONSTRAINT pk_users PRIMARY KEY (id)
);

ALTER TABLE users
    ADD CONSTRAINT uc_users_email UNIQUE (email);

ALTER TABLE users
    ADD CONSTRAINT check_user_role
        CHECK (role IN ('CUSTOMER', 'STAFF', 'FLEET_MANAGER'));


-- -- Conditional insert
INSERT INTO users(id, email, first_name, last_name, phone, birth_date, role, preferences, eligibility, reliability_score, position, hired_date)
SELECT * FROM (
                  VALUES
                      (1,'alice@example.com','Alice','Rossi','',DATE '1995-05-10','CUSTOMER','eco,urban',true,4.7,null::varchar, null::date),
                      (2,'bob@example.com','Bob','Verdi','', DATE '1996-04-10','STAFF',null::varchar,null, null::float,'SALE', DATE '2024-07-10'),
                      (3,'sam@example.com','Sam','Smith','', DATE '1999-03-20','FLEET_MANAGER',null::varchar,null, null::float,'MANAGEMENT', DATE '2022-05-09'),
                      (4,'jane@example.com','Jane','Bianchi','', DATE '1990-06-15','CUSTOMER','adventure,rural',true,4.9,null::varchar, null::date),
                      (5,'mike@example.com','Mike','Neri','', DATE '1992-02-28','CUSTOMER','luxury,urban',true,4.5,null::varchar, null::date),
                      (6,'emma@example.com','Emma','Green','', DATE '1988-11-20','STAFF',null::varchar,null, null::float,'HUMAN_RESOURCES', DATE '2023-09-15'),
                      (7,'lucas@example.com','Luca','Capello','', DATE '1994-03-12','STAFF',null::varchar,null, null::float,'IT_SUPPORT', DATE '2021-12-01'),
                      (8,'oliver@example.com','Oliver','Queen','', DATE '1985-07-19','FLEET_MANAGER',null::varchar,null, null::float,'OPERATIONS', DATE '2021-03-11'),
                      (9,'sophia@example.com','Sophia','Celeste','', DATE '1989-10-05','FLEET_MANAGER',null::varchar,null, null::float,'LOGISTICS', DATE '2020-08-30'),
                      (10,'francesco@example.com','Francesco','Azzurri','', DATE '1969-04-13','CUSTOMER','eco, urban',false, 4.9,null::varchar, null::date)
              ) AS new_data(
                            id,email,first_name,last_name,phone,birth_date,role,preferences,eligibility,reliability_score,position,hired_date
    )
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE users.id = new_data.id
);

-- Riallinea la sequenza per evitare conflitti futuri
SELECT setval('users_seq', (SELECT MAX(id) FROM users));


