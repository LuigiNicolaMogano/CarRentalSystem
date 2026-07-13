-- Car models
INSERT INTO car_model(id, air_conditioning, brand, category, daily_price, description, door_number, drivetrain, engine_type, image, infotainment_options, luggage_capacity, model, model_year, motor_displacement, safety_features, seating_capacity, segment, transmission_type)
SELECT * FROM (
                  VALUES
                      (1, true, 'FIAT', 'economic', 23.0,
                       'Crafted for those who crave both adventure and everyday convenience, this car offers the perfect balance of power and practicality. With its spacious cabin, state-of-the-art technology, and top-tier safety features, it ensures every drive is comfortable and secure. Whether tackling rugged trails or cruising through urban streets, this vehicle promises a premium driving experience.',
                       4, 'FWD', 'Petrol', 'punto.jpg', 'Radio,USB', 3, 'Punto', 2015, 1600, 'Airbag', 5, 'compact', 'Manual'),

                      (2, true, 'Toyota', 'medium', 35.0,
                       'Designed for explorers and families on the go, this vehicle merges style, innovation, and capability. From its spacious seating to its intelligent infotainment system, it''s engineered to make every journey effortless. Whether you''re navigating busy city roads or heading off the beaten path, this car''s dynamic performance and advanced features will keep you connected and in control.',
                       5, 'AWD', 'Diesel','corolla.jpg', 'Bluetooth,Radio,USB', 4, 'Corolla', 2018, 2000, 'ABS,Airbag', 5, 'compact', 'Automatic'),

                      (3, false, 'Ford', 'luxury', 55.0,
                       'This sleek and sophisticated muscle car is built for modern lifestyles, offering the ideal mix of comfort, functionality, and cutting-edge technology. With a spacious interior, innovative safety systems, and a responsive infotainment setup, it''s ready for anything: from weekday commutes to weekend getaways. Drive with confidence, style, and the latest in automotive technology.',
                       4, 'RWD', 'Petrol','mustang.jpg', 'Radio,Navigation', 5, 'Mustang', 2020, 5000, 'Airbag,Parking Sensors', 4, 'luxury', 'Manual'),

                      (4, true, 'BMW', 'medium', 75.0,
                       'Designed for modern families and adventurous drivers alike, this versatile SUV combines comfort, performance, and cutting-edge technology. With its spacious interior, advanced safety features, and seamless infotainment system, every journey feels smooth and connected. Whether you''re navigating city streets or exploring new landscapes, this model delivers reliability, style, and a driving experience you''ll love.',
                       2, 'RWD', 'Petrol','x3.jpg', 'Bluetooth,Navigation,USB', 2, 'X3', 2022, 3000, 'ABS,Airbag,Stability Control', 2, 'sports', 'Automatic'),

                      (5, true, 'Audi', 'luxury', 80.0,
                       'Perfectly blending luxury and practicality, this versatile crossover offers a superior driving experience for both city dwellers and adventure seekers. Its roomy interior, advanced tech features, and impressive safety ratings make it a perfect fit for families and individuals alike. Whether you''re on a long road trip or a quick errand, this SUV delivers efficiency and comfort every mile of the way.',
                       4, 'AWD', 'Diesel','a6.jpg', 'Bluetooth,Navigation,USB', 4, 'A6', 2021, 3000, 'Airbag,ABS,Parking Sensors', 5, 'luxury', 'Automatic'),

                      (6, true, 'FIAT', 'economic', 28.0,
                       'With an eye for design and performance, this modern city-car is made for those who demand both style and substance. Its roomy cabin, powerful engine options, and seamless connectivity options provide the ultimate driving experience. Whether you''re cruising downtown or venturing off-road, this car guarantees a smooth, powerful, and connected ride.',
                       4, 'FWD', 'Hybrid','panda.jpg', 'Bluetooth,USB,Radio', 3, 'Panda', 2019, 1500, 'Airbag,ABS', 5, 'compact', 'Automatic')
                  ) AS new_data (id, air_conditioning, brand, category, daily_price, description, door_number, drivetrain, engine_type, image, infotainment_options, luggage_capacity, model, model_year, motor_displacement, safety_features, seating_capacity, segment, transmission_type)
WHERE NOT EXISTS (SELECT 1 FROM car_model WHERE car_model.id = new_data.id);
SELECT setval('car_model_seq', (SELECT MAX(id) FROM car_model));

-- Vehicles
INSERT INTO vehicle (id, kilometers_travelled, license_plate, remaining_fuel, total_fuel, vin, car_model_id)
SELECT * FROM (
                  VALUES
                      (1, 150, 'AB000CD', 5.0, 25.0,'1HGCM82633A123456', 1),
                      (2,120, 'CD123EF', 7.5, 30.0, '2HGCM82633A654321', 2),
                      (3, 200, 'EF456GH', 3.0, 25.0,'3HGCM82633A234567', 3),
                      (4, 85, 'GH789IJ', 10.0, 40.0,'4HGCM82633A345678', 4),
                      (5, 50, 'IJ012KL', 4.5, 20.0, '5HGCM82633A456789', 5),
                      (6, 160, 'KL345MN', 6.0, 30.0, '6HGCM82633A567890', 6),
                      (7, 100, 'AT000CE', 20.0, 25.0,'5HGCM82634A123456', 1),
                      (8, 250, 'AA000BB', 20.0, 30.0,'5HGCM82634A213456', 2)
              ) AS new_data(id, kilometers_travelled, license_plate, remaining_fuel, total_fuel, vin, car_model_id)
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE vehicle.id = new_data.id);
SELECT setval('vehicle_seq', (SELECT MAX(id) FROM vehicle));

-- Notes
INSERT INTO note (id, content, author, date, vehicle_id)
SELECT * FROM (
                  VALUES
                      (1,'Routine check completed. No issues found.', 'Sophia Celeste', '2024-03-01 10:15:30'::timestamp, 1),
                      (2,'Customer reported unusual noise from the engine.', 'Luca Capello', '2024-03-02 14:30:45'::timestamp, 5),
                      (3,'Oil and filter changed during scheduled maintenance.', 'Sam Smith', '2024-03-03 09:20:15'::timestamp, 6)
              ) AS new_data (id, content, author, date, vehicle_id)
WHERE NOT EXISTS (SELECT 1 FROM note);
SELECT setval('note_seq', (SELECT MAX(id) FROM note));

-- Maintenance
INSERT INTO maintenance (id, description,  start_date, end_date, status, vehicle_id)
SELECT * FROM (
                  VALUES
                      (1, 'Brake Replacement', '2025-03-15'::DATE, '2025-03-20'::DATE, 'COMPLETED', 1),
                      (2, 'Oil Change', '2025-03-18'::DATE, '2025-03-19'::DATE, 'COMPLETED', 2),
                      (3, 'Battery Replacement', '2026-01-03'::DATE, null, 'IN_PROGRESS', 3),
                      (4, 'Tire Alignment', '2025-03-23'::DATE, '2025-03-24'::DATE, 'COMPLETED', 4),
                      (5, 'Air Filter Replacement', '2026-01-10'::DATE, null, 'IN_PROGRESS', 5),
                      (6, 'Suspension Check', '2026-01-12'::DATE, '2025-03-30'::DATE, 'SCHEDULED', 6)
              ) AS new_data(id, description, start_date,end_date, status, vehicle_id)
WHERE NOT EXISTS (SELECT 1 FROM maintenance WHERE maintenance.id = new_data.id);
SELECT setval('maintenance_seq', (SELECT MAX(id) FROM maintenance));


-- Reservation
INSERT INTO reservation (id, customer_id, vehicle_id, start_date, end_date, status, created_at, updated_at, pickup_deadline, actual_end_date, cleanliness, damage_description)
SELECT * FROM (
                  VALUES
                      (1, 1, 1, '2025-09-01 10:00:00'::timestamp, '2025-09-03 10:00:00'::timestamp, 'CREATED', '2025-03-25 09:00:00'::timestamp, NULL, NULL::timestamp, NULL::timestamp, 'EXCELLENT', ''),
                      (2, 4, 2, '2025-04-05 14:00:00'::timestamp, '2025-12-10 14:00:00'::timestamp, 'DELIVERABLE', '2025-03-28 11:00:00'::timestamp, '2025-04-05 14:05:00'::timestamp, NULL::timestamp, NULL::timestamp, 'EXCELLENT', ''),
                      (3, 1, 6, '2025-04-07 08:00:00'::timestamp, '2025-04-12 08:00:00'::timestamp, 'CANCELLED', '2025-04-01 15:00:00'::timestamp, '2025-04-04 09:30:00'::timestamp, NULL::timestamp,NULL::timestamp, 'EXCELLENT', ''),
                      (4, 5, 4, '2025-10-15 09:30:00'::timestamp, '2025-10-25 09:30:00'::timestamp, 'CREATED', '2025-04-10 08:00:00'::timestamp, NULL, NULL::timestamp, NULL::timestamp, 'EXCELLENT', ''),
                      (5, 4, 5, '2025-03-18 13:00:00'::timestamp, '2025-03-23 13:00:00'::timestamp, 'RETURNED', '2025-03-12 10:00:00'::timestamp, '2025-03-23 15:00:00'::timestamp, NULL::timestamp, '2025-03-23 13:00:00'::timestamp, 'GOOD', '')
              ) AS new_data(id, customer_id, vehicle_id, start_date, end_date, status, created_at, updated_at, pickup_deadline, actual_end_date, cleanliness, damage_description)
WHERE NOT EXISTS (SELECT 1 FROM reservation WHERE reservation.id = new_data.id);


SELECT setval('reservation_seq', (SELECT MAX(id) FROM reservation));
