-- Inserimento condizionato
INSERT INTO users(id, email, first_name, last_name, phone, birth_date, role, preferences, eligibility, avg_reliability_score, position, hired_date, department)
SELECT * FROM (
                  VALUES
                      (1,'alice@example.com','Alice','Rossi','',DATE '1995-05-10','CUSTOMER','eco,urban',true,4.0,null::varchar, null::date, null),
                      (2,'staff1@gmail.com','Bob','Verdi','', DATE '1996-04-10','STAFF',null::varchar,null, null::float,'SALE', DATE '2024-07-10', null),
                      (3,'sam@example.com','Sam','Smith','', DATE '1999-03-20','FLEET_MANAGER',null::varchar,null, null::float,'MANAGEMENT', DATE '2022-05-09', null),
                      (4,'jane@example.com','Jane','Bianchi','', DATE '1990-06-15','CUSTOMER','adventure,rural',true,5.0,null::varchar, null::date, null),
                      (5,'mike@example.com','Mike','Neri','', DATE '1992-02-28','CUSTOMER','luxury,urban',true,4.0,null::varchar, null::date, null),
                      (6,'emma@example.com','Emma','Green','', DATE '1988-11-20','STAFF',null::varchar,null, null::float,'HUMAN_RESOURCES', DATE '2023-09-15', null),
                      (7,'lucas@example.com','Luca','Capello','', DATE '1994-03-12','STAFF',null::varchar,null, null::float,'IT_SUPPORT', DATE '2021-12-01', null),
                      (8,'oliver@example.com','Oliver','Queen','', DATE '1985-07-19','FLEET_MANAGER',null::varchar,null, null::float,'OPERATIONS', DATE '2021-03-11', null),
                      (9,'fleet_manager1@gmail.com','Sophia','Celeste','', DATE '1989-10-05','FLEET_MANAGER',null::varchar,null, null::float,'LOGISTICS', DATE '2020-08-30', null),
                      (10,'francesco@example.com','Francesco','Azzurri','', DATE '1969-04-13','CUSTOMER','eco, urban',false, 2.0,null::varchar, null::date, null),
                      (12, 'giulia.ferrari@company.com', 'Giulia', 'Ferrari', '', DATE '1987-07-11', 'MANAGER', null::varchar, null, null::float, 'Business Development Manager', DATE '2020-05-20', 'FINANCE'),
                      (13, 'luca.romano@company.com', 'Luca', 'Romano', '', DATE '1982-03-27', 'MANAGER', null::varchar, null, null::float, 'Finance Manager', DATE '2018-10-10', 'MARKETING'),
                      (14,'customer1@gmail.com', 'Customer1', 'Customer1', '', DATE '1990-01-01', 'CUSTOMER', 'eco, urban', true, 5.0, null::varchar, null::date, null)
                  ) AS new_data(
                            id,email,first_name,last_name,phone,birth_date,role,preferences,eligibility,avg_reliability_score,position,hired_date, department
    )
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE users.id = new_data.id
);

-- Riallinea la sequenza per evitare conflitti futuri
SELECT setval('users_seq', (SELECT MAX(id) FROM users));

-- Popola la tabella degli score storici
INSERT INTO user_reliability_scores(user_id, score, created_at)
SELECT id, avg_reliability_score, now()
FROM users
WHERE avg_reliability_score IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM user_reliability_scores urs WHERE urs.user_id = users.id
);