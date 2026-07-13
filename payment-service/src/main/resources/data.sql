-- Payments
INSERT INTO payment_orders (id, status, amount, currency, reservation_id, customer_id, paypal_order_id, created_at, updated_at, approval_payment_url)
SELECT * FROM (
                  VALUES
                      (1, 'PENDING', 150.00, 'EUR', 2, 4,'PAYPAL001',  '2025-03-28 11:00:00'::timestamp, NULL, NULL),
                      (2, 'PAID', 20.00, 'EUR', 5, 4, 'PAYPAL002',  '2025-04-12 10:00:00'::timestamp, '2025-04-23 13:00:00'::timestamp, NULL),
                      (3, 'CREATED', 15.00, 'EUR', 1, 1,'PAYPAL003',  '2025-03-25 09:00:00'::timestamp, NULL, NULL)
              ) AS new_data(id, status, amount, currency, reservation_id, customer_id, paypal_order_id, created_at, updated_at)
WHERE NOT EXISTS (SELECT 1 FROM payment_orders WHERE payment_orders.id = new_data.id);
SELECT setval('payment_orders_seq', (SELECT MAX(id) FROM payment_orders));
