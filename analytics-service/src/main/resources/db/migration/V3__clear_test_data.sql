DELETE FROM fleet_utilization_by_model;
DELETE FROM maintenance_ranking;
DELETE FROM revenue_by_vehicle_model;
DELETE FROM seasonal_revenue_trend;
DELETE FROM gps_trip_analysis;


ALTER SEQUENCE fleet_utilization_by_model_seq RESTART WITH 1;
ALTER SEQUENCE maintenance_ranking_seq RESTART WITH 1;
ALTER SEQUENCE revenue_by_vehicle_model_seq RESTART WITH 1;
ALTER SEQUENCE seasonal_revenue_trend_seq RESTART WITH 1;
ALTER SEQUENCE gps_trip_analysis_seq RESTART WITH 1;
