-- Create separate database for each microservice
-- Each service owns its own isolated database

CREATE DATABASE auth_db;
CREATE DATABASE account_db;
CREATE DATABASE transaction_db;
CREATE DATABASE kyc_db;
CREATE DATABASE lending_db;
CREATE DATABASE audit_db;

-- Create a user for each service
CREATE USER auth_svc WITH PASSWORD 'auth_pass_dev';
CREATE USER account_svc WITH PASSWORD 'account_pass_dev';
CREATE USER txn_svc WITH PASSWORD 'txn_pass_dev';
CREATE USER kyc_svc WITH PASSWORD 'kyc_pass_dev';
CREATE USER lending_svc WITH PASSWORD 'lending_pass_dev';
CREATE USER audit_svc WITH PASSWORD 'audit_pass_dev';

-- Grant access
GRANT ALL PRIVILEGES ON DATABASE auth_db TO auth_svc;
GRANT ALL PRIVILEGES ON DATABASE account_db TO account_svc;
GRANT ALL PRIVILEGES ON DATABASE transaction_db TO txn_svc;
GRANT ALL PRIVILEGES ON DATABASE kyc_db TO kyc_svc;
GRANT ALL PRIVILEGES ON DATABASE lending_db TO lending_svc;
GRANT ALL PRIVILEGES ON DATABASE audit_db TO audit_svc;