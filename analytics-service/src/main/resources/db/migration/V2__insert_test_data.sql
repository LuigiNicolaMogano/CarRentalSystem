-- ========================
-- Initial Data for Analytics
-- ========================

-- Fleet Utilization (sample data)
INSERT INTO fleet_utilization_by_model (id, model_name, utilization_percentage, avg_km_per_rental_day, total_active_rental_days, period_start, period_end, created_at)
VALUES
    (nextval('fleet_utilization_by_model_seq'), 'Toyota Corolla', 75.0, 120.0, 45, '2025-06-01', '2025-08-31', NOW()),
    (nextval('fleet_utilization_by_model_seq'), 'Ford Focus', 60.0, 110.0, 36, '2025-06-01', '2025-08-31', NOW()),
    (nextval('fleet_utilization_by_model_seq'), 'BMW X3', 85.0, 150.0, 51, '2025-06-01', '2025-08-31', NOW());

-- Maintenance Ranking (sample data)
INSERT INTO maintenance_ranking (id, model_name, maintenance_count, avg_maintenance_interval, last_maintenance_date, created_at)
VALUES
    (nextval('maintenance_ranking_seq'), 'Toyota Corolla', 5, 180.0, '2025-08-15', NOW()),
    (nextval('maintenance_ranking_seq'), 'Ford Focus', 3, 200.0, '2025-07-30', NOW()),
    (nextval('maintenance_ranking_seq'), 'BMW X3', 4, 150.0, '2025-08-10', NOW());

-- GPS Trip Analysis (sample data)
INSERT INTO gps_trip_analysis (id, license_plate, total_trips, avg_trip_duration, avg_trip_distance, total_distance, longest_trip, period_start, period_end, created_at)
VALUES
    (nextval('gps_trip_analysis_seq'), 'ABC123', 12, INTERVAL '45 minutes', 35.5, 426.0, 120.0, '2025-06-01', '2025-08-31', NOW()),
    (nextval('gps_trip_analysis_seq'), 'XYZ789', 8, INTERVAL '1 hour', 50.2, 401.6, 150.0, '2025-06-01', '2025-08-31', NOW());

-- Revenue by Vehicle Model (sample data)
INSERT INTO revenue_by_vehicle_model (id, model_name, total_revenue, avg_revenue_per_rental, rental_count, revenue_percentage, period_start, period_end, created_at)
VALUES
    (nextval('revenue_by_vehicle_model_seq'), 'Toyota Corolla', 15000.00, 333.33, 45, 25.0, '2025-06-01', '2025-08-31', NOW()),
    (nextval('revenue_by_vehicle_model_seq'), 'Ford Focus', 12000.00, 333.33, 36, 20.0, '2025-06-01', '2025-08-31', NOW()),
    (nextval('revenue_by_vehicle_model_seq'), 'BMW X3', 25500.00, 500.00, 51, 40.0, '2025-06-01', '2025-08-31', NOW());

-- Seasonal Revenue Trend (sample data)
INSERT INTO seasonal_revenue_trend (id, year, quarter, total_revenue, growth_percentage, top_performing_model, created_at)
VALUES
    (nextval('seasonal_revenue_trend_seq'), 2025, 'Q2', 52500.00, 8.5, 'BMW X3', NOW()),
    (nextval('seasonal_revenue_trend_seq'), 2025, 'Q3', 60000.00, 14.2, 'Toyota Corolla', NOW());
