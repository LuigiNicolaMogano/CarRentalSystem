CREATE TABLE access_logs (
  id BIGSERIAL PRIMARY KEY,
  timestamp TIMESTAMPTZ NOT NULL,
  user_id BIGINT NULL,
  action VARCHAR(100) NOT NULL,
  ip_address VARCHAR(64) NULL,
  status VARCHAR(16) NOT NULL,
  service_name VARCHAR(64) NOT NULL,
  details TEXT NULL
);

CREATE INDEX idx_access_logs_timestamp ON access_logs(timestamp);
CREATE INDEX idx_access_logs_user_id ON access_logs(user_id);
CREATE INDEX idx_access_logs_service_name ON access_logs(service_name);
CREATE INDEX idx_access_logs_status ON access_logs(status);
CREATE INDEX idx_access_logs_action ON access_logs(action);
