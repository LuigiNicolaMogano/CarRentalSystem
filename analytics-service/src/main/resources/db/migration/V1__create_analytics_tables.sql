-- ========================
-- Sequences
-- ========================
CREATE SEQUENCE IF NOT EXISTS fleet_utilization_by_model_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS maintenance_ranking_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS gps_trip_analysis_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS revenue_by_vehicle_model_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS seasonal_revenue_trend_seq START WITH 1 INCREMENT BY 50;

-- ========================
-- Tables
-- ========================

-- Fleet Utilization by Model
CREATE TABLE IF NOT EXISTS fleet_utilization_by_model (
                                                          id BIGINT NOT NULL,
                                                          model_name VARCHAR(100) NOT NULL,
    utilization_percentage DOUBLE PRECISION NOT NULL,
    avg_km_per_rental_day DOUBLE PRECISION,
    total_active_rental_days BIGINT,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    created_at TIMESTAMP DEFAULT NOW(),
    CONSTRAINT pk_fleet_utilization_by_model PRIMARY KEY (id)
    );

-- Maintenance Ranking
CREATE TABLE IF NOT EXISTS maintenance_ranking (
                                                   id BIGINT NOT NULL,
                                                   model_name VARCHAR(100) NOT NULL,
    maintenance_count BIGINT NOT NULL,
    avg_maintenance_interval DOUBLE PRECISION,
    last_maintenance_date DATE,
    created_at TIMESTAMP DEFAULT NOW(),
    CONSTRAINT pk_maintenance_ranking PRIMARY KEY (id)
    );

-- GPS Trip Analysis
CREATE TABLE IF NOT EXISTS gps_trip_analysis (
                                                 id BIGINT NOT NULL,
                                                 license_plate VARCHAR(50),
    total_trips BIGINT NOT NULL,
    avg_trip_duration INTERVAL,
    avg_trip_distance DOUBLE PRECISION,
    total_distance DOUBLE PRECISION,
    longest_trip DOUBLE PRECISION,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    created_at TIMESTAMP DEFAULT NOW(),
    CONSTRAINT pk_gps_trip_analysis PRIMARY KEY (id)
    );

-- Revenue by Vehicle Model
CREATE TABLE IF NOT EXISTS revenue_by_vehicle_model (
                                                        id BIGINT NOT NULL,
                                                        model_name VARCHAR(100) NOT NULL,
    total_revenue NUMERIC(15,2) NOT NULL,
    avg_revenue_per_rental NUMERIC(15,2),
    rental_count BIGINT NOT NULL,
    revenue_percentage DOUBLE PRECISION,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    created_at TIMESTAMP DEFAULT NOW(),
    CONSTRAINT pk_revenue_by_vehicle_model PRIMARY KEY (id)
    );

-- Seasonal Revenue Trend
CREATE TABLE IF NOT EXISTS seasonal_revenue_trend (
                                                      id BIGINT NOT NULL,
                                                      year INT NOT NULL,
                                                      quarter VARCHAR(2) NOT NULL CHECK (quarter IN ('Q1', 'Q2', 'Q3', 'Q4')),
    total_revenue NUMERIC(15,2) NOT NULL,
    growth_percentage DOUBLE PRECISION,
    top_performing_model VARCHAR(100),
    created_at TIMESTAMP DEFAULT NOW(),
    CONSTRAINT pk_seasonal_revenue_trend PRIMARY KEY (id)
    );
