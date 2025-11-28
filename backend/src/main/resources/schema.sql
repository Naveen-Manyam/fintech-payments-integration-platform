-- ==================================================
-- UNIFIED PAYMENT MIDDLEWARE DATABASE SCHEMA
-- ==================================================
-- Database: PostgreSQL 16+
-- Total Tables: 30
-- Last Updated: 2025-11-26
-- ==================================================
-- CHANGES:
-- - Fixed UNIQUE constraint on edc_initialize_transaction_request.merchant_id (removed)
-- - Added created_at timestamps to all response tables
-- - Standardized amount fields to BIGINT across all tables
-- - Added NOT NULL constraints to critical fields
-- - Renamed edc_transactions_status_* to edc_transaction_status_* (singular)
-- - Changed static_qr_callback_request.response from VARCHAR(255) to TEXT
-- - Added indexes for performance optimization
-- - Consolidated payment_service_config table and sample data
-- - Standardized timestamp defaults to CURRENT_TIMESTAMP
-- ==================================================

-- ==================================================
-- COMMON ENTITIES (11 tables)
-- ==================================================

-- Table: service_status_request
CREATE TABLE IF NOT EXISTS service_status_request (
    id BIGSERIAL PRIMARY KEY,
    transaction_id VARCHAR(255) NOT NULL,
    merchant_id VARCHAR(255) NOT NULL,
    provider VARCHAR(255),
    service_type VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: service_status_response
CREATE TABLE IF NOT EXISTS service_status_response (
    id BIGSERIAL PRIMARY KEY,
    success BOOLEAN,
    code VARCHAR(255),
    message VARCHAR(255),
    transaction_id VARCHAR(255),
    merchant_id VARCHAR(255),
    amount BIGINT,
    payment_state VARCHAR(255),
    payment_instrument VARCHAR(255),
    service_type VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: service_cancel_request
CREATE TABLE IF NOT EXISTS service_cancel_request (
    id BIGSERIAL PRIMARY KEY,
    transaction_id VARCHAR(255) NOT NULL,
    provider VARCHAR(255),
    merchant_id VARCHAR(255) NOT NULL,
    reason VARCHAR(255),
    service_type VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: service_cancel_response
CREATE TABLE IF NOT EXISTS service_cancel_response (
    id BIGSERIAL PRIMARY KEY,
    success BOOLEAN,
    code VARCHAR(255),
    message VARCHAR(255),
    service_type VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: service_refund_request
CREATE TABLE IF NOT EXISTS service_refund_request (
    id BIGSERIAL PRIMARY KEY,
    merchant_id VARCHAR(255) NOT NULL,
    original_transaction_id VARCHAR(255) NOT NULL,
    transaction_id VARCHAR(255) NOT NULL,
    merchant_order_id VARCHAR(255),
    amount BIGINT NOT NULL,
    message VARCHAR(255),
    provider VARCHAR(255),
    service_type VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: service_refund_response
CREATE TABLE IF NOT EXISTS service_refund_response (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(255),
    message VARCHAR(255),
    refund_transaction_id VARCHAR(255),
    merchant_id VARCHAR(255),
    amount BIGINT,
    status VARCHAR(255),
    service_type VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: phonepe_callback_request
CREATE TABLE IF NOT EXISTS phonepe_callback_request (
    id BIGSERIAL PRIMARY KEY,
    response TEXT,
    x_verify_header VARCHAR(255),
    x_verify_valid BOOLEAN,
    error_message VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: phonepe_callback_response
CREATE TABLE IF NOT EXISTS phonepe_callback_response (
    id BIGSERIAL PRIMARY KEY,
    success BOOLEAN,
    code VARCHAR(255),
    message VARCHAR(255),
    transaction_id VARCHAR(255),
    merchant_id VARCHAR(255),
    provider_reference_id VARCHAR(255),
    amount BIGINT,
    payment_state VARCHAR(255),
    pay_response_code VARCHAR(255),
    mobile_number VARCHAR(255),
    phone_number VARCHAR(255),
    customer_name VARCHAR(255),
    raw_json_data TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: phonepe_callback_transaction_context (supporting table for callback_response)
CREATE TABLE IF NOT EXISTS phonepe_callback_transaction_context (
    response_id BIGINT NOT NULL,
    context_key VARCHAR(255),
    context_value VARCHAR(255),
    FOREIGN KEY (response_id) REFERENCES phonepe_callback_response(id) ON DELETE CASCADE
);

-- Table: phonepe_callback_payment_modes (supporting table for callback_response)
CREATE TABLE IF NOT EXISTS phonepe_callback_payment_modes (
    response_id BIGINT NOT NULL,
    mode_type VARCHAR(255),
    mode_details TEXT,
    FOREIGN KEY (response_id) REFERENCES phonepe_callback_response(id) ON DELETE CASCADE
);

-- Table: payment_service_config
-- Stores PhonePe API credentials and configuration for all payment services
CREATE TABLE IF NOT EXISTS payment_service_config (
    id BIGSERIAL PRIMARY KEY,
    service_name VARCHAR(255) NOT NULL UNIQUE,
    salt_key VARCHAR(255) NOT NULL,
    salt_index VARCHAR(255) NOT NULL,
    base_url VARCHAR(255) NOT NULL,
    numeric_value VARCHAR(255) NOT NULL,
    callback_url VARCHAR(255) NOT NULL,
    config JSONB NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    connection_timeout INTEGER NOT NULL DEFAULT 30000,
    read_timeout INTEGER NOT NULL DEFAULT 30000,
    write_timeout INTEGER NOT NULL DEFAULT 30000,
    pool_max_connections INTEGER NOT NULL DEFAULT 500,
    pool_pending_acquire_max INTEGER NOT NULL DEFAULT 1000,
    pool_max_idle_time INTEGER NOT NULL DEFAULT 20000,
    pool_max_life_time INTEGER NOT NULL DEFAULT 60000,
    pool_evict_interval INTEGER NOT NULL DEFAULT 30000
);

-- ==================================================
-- COLLECT CALL ENTITIES (2 tables)
-- ==================================================

-- Table: collect_call_request
CREATE TABLE IF NOT EXISTS collect_call_request (
    id BIGSERIAL PRIMARY KEY,
    merchant_id VARCHAR(255) NOT NULL,
    provider VARCHAR(255),
    transaction_id VARCHAR(255) NOT NULL UNIQUE,
    merchant_order_id VARCHAR(255) NOT NULL,
    amount BIGINT NOT NULL,
    instrument_type VARCHAR(255) NOT NULL,
    instrument_reference VARCHAR(255) NOT NULL,
    message VARCHAR(255),
    email VARCHAR(255),
    expires_in INTEGER,
    short_name VARCHAR(255),
    store_id VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: collect_call_response
CREATE TABLE IF NOT EXISTS collect_call_response (
    id BIGSERIAL PRIMARY KEY,
    success BOOLEAN,
    code VARCHAR(255),
    message VARCHAR(255),
    transaction_id VARCHAR(255),
    merchant_order_id VARCHAR(255),
    amount BIGINT,
    merchant_id VARCHAR(255),
    provider_reference_id VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ==================================================
-- DQR ENTITIES (2 tables)
-- ==================================================

-- Table: dqr_initialize_transaction_request
CREATE TABLE IF NOT EXISTS dqr_initialize_transaction_request (
    id BIGSERIAL PRIMARY KEY,
    merchant_id VARCHAR(255) NOT NULL,
    transaction_id VARCHAR(255) NOT NULL UNIQUE,
    merchant_order_id VARCHAR(255),
    amount BIGINT NOT NULL,
    expires_in INTEGER,
    store_id VARCHAR(255),
    provider VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: dqr_initialize_transaction_response
CREATE TABLE IF NOT EXISTS dqr_initialize_transaction_response (
    id BIGSERIAL PRIMARY KEY,
    success BOOLEAN,
    code VARCHAR(255),
    message VARCHAR(255),
    transaction_id VARCHAR(255),
    amount BIGINT,
    merchant_id VARCHAR(255),
    qr_string VARCHAR(5000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ==================================================
-- EDC ENTITIES (4 tables)
-- ==================================================

-- Table: edc_initialize_transaction_request
-- FIXED: Removed UNIQUE constraint from merchant_id (one merchant has many transactions)
CREATE TABLE IF NOT EXISTS edc_initialize_transaction_request (
    id BIGSERIAL PRIMARY KEY,
    merchant_id VARCHAR(255) NOT NULL,
    store_id VARCHAR(255),
    order_id VARCHAR(255),
    transaction_id VARCHAR(255) NOT NULL UNIQUE,
    merchant_order_id VARCHAR(255),
    terminal_id VARCHAR(255),
    integration_mapping_type VARCHAR(255),
    payment_modes TEXT,
    amount BIGINT NOT NULL,
    provider VARCHAR(255),
    time_allowed_for_handover_to_terminal_seconds INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: edc_initialize_transaction_response
CREATE TABLE IF NOT EXISTS edc_initialize_transaction_response (
    id BIGSERIAL PRIMARY KEY,
    success BOOLEAN,
    code VARCHAR(255),
    message VARCHAR(255),
    merchant_id VARCHAR(255),
    transaction_id VARCHAR(255),
    amount BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: edc_transaction_status_request (renamed from edc_transactions_status_request)
CREATE TABLE IF NOT EXISTS edc_transaction_status_request (
    id BIGSERIAL PRIMARY KEY,
    transaction_id VARCHAR(255) NOT NULL,
    merchant_id VARCHAR(255) NOT NULL,
    provider VARCHAR(255),
    checked_status_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: edc_transaction_status_response (renamed from edc_transactions_status_response)
CREATE TABLE IF NOT EXISTS edc_transaction_status_response (
    id BIGSERIAL PRIMARY KEY,
    success BOOLEAN,
    code VARCHAR(255),
    message VARCHAR(255),
    merchant_id VARCHAR(255),
    store_id VARCHAR(255),
    terminal_id VARCHAR(255),
    order_id VARCHAR(255),
    transaction_id VARCHAR(255),
    reference_number VARCHAR(255),
    payment_mode VARCHAR(255),
    amount BIGINT,
    status VARCHAR(255),
    response_code VARCHAR(255),
    timestamp BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ==================================================
-- PAYMENT LINK ENTITIES (2 tables)
-- ==================================================

-- Table: payment_link_request
CREATE TABLE IF NOT EXISTS payment_link_request (
    id BIGSERIAL PRIMARY KEY,
    merchant_id VARCHAR(255) NOT NULL,
    transaction_id VARCHAR(255) NOT NULL UNIQUE,
    merchant_order_id VARCHAR(255),
    amount BIGINT NOT NULL,
    mobile_number VARCHAR(255),
    message VARCHAR(255),
    expires_in INTEGER,
    store_id VARCHAR(255),
    provider VARCHAR(255),
    short_name VARCHAR(255),
    sub_merchant_id VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: payment_link_response
CREATE TABLE IF NOT EXISTS payment_link_response (
    id BIGSERIAL PRIMARY KEY,
    success BOOLEAN,
    code VARCHAR(255),
    message VARCHAR(255),
    transaction_id VARCHAR(255),
    amount BIGINT,
    merchant_id VARCHAR(255),
    merchant_order_id VARCHAR(255),
    upi_intent VARCHAR(255),
    pay_link VARCHAR(255),
    mobile_number VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ==================================================
-- STATIC QR ENTITIES (8 tables)
-- ==================================================

-- Table: static_qr_metadata_request
CREATE TABLE IF NOT EXISTS static_qr_metadata_request (
    id BIGSERIAL PRIMARY KEY,
    merchant_id VARCHAR(255) NOT NULL,
    provider VARCHAR(255),
    phonepe_transaction_id VARCHAR(255) NOT NULL,
    schema_version_number VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: static_qr_metadata_request_metadata (supporting table)
CREATE TABLE IF NOT EXISTS static_qr_metadata_request_metadata (
    request_id BIGINT NOT NULL,
    metadata_key VARCHAR(255),
    metadata_value VARCHAR(255),
    FOREIGN KEY (request_id) REFERENCES static_qr_metadata_request(id) ON DELETE CASCADE
);

-- Table: static_qr_metadata_response
CREATE TABLE IF NOT EXISTS static_qr_metadata_response (
    id BIGSERIAL PRIMARY KEY,
    success BOOLEAN,
    code VARCHAR(255),
    message VARCHAR(255),
    merchant_id VARCHAR(255),
    phonepe_transaction_id VARCHAR(255),
    schema_version_number VARCHAR(255),
    result_count INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: static_qr_metadata (supporting table)
CREATE TABLE IF NOT EXISTS static_qr_metadata (
    response_id BIGINT NOT NULL,
    metadata_key VARCHAR(255),
    metadata_value VARCHAR(255),
    FOREIGN KEY (response_id) REFERENCES static_qr_metadata_response(id) ON DELETE CASCADE
);

-- Table: static_qr_callback_request
-- FIXED: Changed response from VARCHAR(255) to TEXT for large payloads
CREATE TABLE IF NOT EXISTS static_qr_callback_request (
    id BIGSERIAL PRIMARY KEY,
    response TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: static_qr_callback_response
CREATE TABLE IF NOT EXISTS static_qr_callback_response (
    id BIGSERIAL PRIMARY KEY,
    success BOOLEAN,
    code VARCHAR(255),
    message VARCHAR(255),
    transaction_id VARCHAR(255),
    merchant_id VARCHAR(255),
    provider_reference_id VARCHAR(255),
    amount BIGINT,
    payment_state VARCHAR(255),
    pay_response_code VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: static_qr_callback_payment_mode (supporting table)
CREATE TABLE IF NOT EXISTS static_qr_callback_payment_mode (
    id BIGSERIAL PRIMARY KEY,
    callback_response_id BIGINT,
    mode VARCHAR(255),
    amount BIGINT,
    utr VARCHAR(255),
    FOREIGN KEY (callback_response_id) REFERENCES static_qr_callback_response(id) ON DELETE CASCADE
);

-- Table: static_qr_callback_transaction_context (supporting table)
CREATE TABLE IF NOT EXISTS static_qr_callback_transaction_context (
    response_id BIGINT NOT NULL,
    context_key VARCHAR(255),
    context_value VARCHAR(255),
    FOREIGN KEY (response_id) REFERENCES static_qr_callback_response(id) ON DELETE CASCADE
);

-- Table: static_qr_transaction_list_request
CREATE TABLE IF NOT EXISTS static_qr_transaction_list_request (
    id BIGSERIAL PRIMARY KEY,
    provider VARCHAR(255),
    size INTEGER,
    merchant_id VARCHAR(255) NOT NULL,
    store_id VARCHAR(255),
    amount BIGINT,
    start_timestamp BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table: transaction_history_data (supporting table for static_qr_transaction_list_response)
CREATE TABLE IF NOT EXISTS transaction_history_data (
    id BIGSERIAL PRIMARY KEY,
    result_count INTEGER,
    start_timestamp BIGINT,
    end_timestamp BIGINT
);

-- Table: static_qr_transaction_list_response
CREATE TABLE IF NOT EXISTS static_qr_transaction_list_response (
    id BIGSERIAL PRIMARY KEY,
    success BOOLEAN,
    code VARCHAR(255),
    message VARCHAR(255),
    transaction_history_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (transaction_history_id) REFERENCES transaction_history_data(id) ON DELETE CASCADE
);

-- Table: transaction_context (supporting table for transactions)
CREATE TABLE IF NOT EXISTS transaction_context (
    id BIGSERIAL PRIMARY KEY,
    qr_code_id VARCHAR(255),
    pos_device_id VARCHAR(255),
    store_id VARCHAR(255),
    terminal_id VARCHAR(255)
);

-- Table: transactions (supporting table for transaction_history_data)
CREATE TABLE IF NOT EXISTS transactions (
    id BIGSERIAL PRIMARY KEY,
    transaction_history_id BIGINT,
    transaction_id VARCHAR(255),
    provider_reference_id VARCHAR(255),
    amount BIGINT,
    payment_state VARCHAR(255),
    transaction_date VARCHAR(255),
    pay_response_code VARCHAR(255),
    transaction_context_id BIGINT,
    mobile_number VARCHAR(255),
    phone_number VARCHAR(255),
    name VARCHAR(255),
    FOREIGN KEY (transaction_history_id) REFERENCES transaction_history_data(id) ON DELETE CASCADE,
    FOREIGN KEY (transaction_context_id) REFERENCES transaction_context(id) ON DELETE CASCADE
);

-- Table: payment_modes (supporting table for transactions)
CREATE TABLE IF NOT EXISTS payment_modes (
    id BIGSERIAL PRIMARY KEY,
    transaction_id BIGINT,
    type VARCHAR(255),
    amount BIGINT,
    utr VARCHAR(255),
    FOREIGN KEY (transaction_id) REFERENCES transactions(id) ON DELETE CASCADE
);

-- ==================================================
-- EXCEPTION TRACKING (1 table)
-- ==================================================

-- Table: exception_track
CREATE TABLE IF NOT EXISTS exception_track (
    id BIGSERIAL PRIMARY KEY,
    message TEXT,
    service_name VARCHAR(100),
    exception TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ==================================================
-- PERFORMANCE INDEXES
-- ==================================================

-- Common request/response tables - frequently queried by transaction_id
CREATE INDEX IF NOT EXISTS idx_service_status_request_transaction_id ON service_status_request(transaction_id);
CREATE INDEX IF NOT EXISTS idx_service_status_request_merchant_id ON service_status_request(merchant_id);
CREATE INDEX IF NOT EXISTS idx_service_status_request_created_at ON service_status_request(created_at DESC);

CREATE INDEX IF NOT EXISTS idx_service_cancel_request_transaction_id ON service_cancel_request(transaction_id);
CREATE INDEX IF NOT EXISTS idx_service_cancel_request_merchant_id ON service_cancel_request(merchant_id);

CREATE INDEX IF NOT EXISTS idx_service_refund_request_transaction_id ON service_refund_request(transaction_id);
CREATE INDEX IF NOT EXISTS idx_service_refund_request_original_transaction_id ON service_refund_request(original_transaction_id);
CREATE INDEX IF NOT EXISTS idx_service_refund_request_merchant_id ON service_refund_request(merchant_id);

-- Collect Call
CREATE INDEX IF NOT EXISTS idx_collect_call_request_transaction_id ON collect_call_request(transaction_id);
CREATE INDEX IF NOT EXISTS idx_collect_call_request_merchant_id ON collect_call_request(merchant_id);
CREATE INDEX IF NOT EXISTS idx_collect_call_request_created_at ON collect_call_request(created_at DESC);

CREATE INDEX IF NOT EXISTS idx_collect_call_response_transaction_id ON collect_call_response(transaction_id);
CREATE INDEX IF NOT EXISTS idx_collect_call_response_merchant_order_id ON collect_call_response(merchant_order_id);

-- DQR
CREATE INDEX IF NOT EXISTS idx_dqr_initialize_request_transaction_id ON dqr_initialize_transaction_request(transaction_id);
CREATE INDEX IF NOT EXISTS idx_dqr_initialize_request_merchant_id ON dqr_initialize_transaction_request(merchant_id);
CREATE INDEX IF NOT EXISTS idx_dqr_initialize_request_created_at ON dqr_initialize_transaction_request(created_at DESC);

CREATE INDEX IF NOT EXISTS idx_dqr_initialize_response_transaction_id ON dqr_initialize_transaction_response(transaction_id);

-- EDC
CREATE INDEX IF NOT EXISTS idx_edc_initialize_request_transaction_id ON edc_initialize_transaction_request(transaction_id);
CREATE INDEX IF NOT EXISTS idx_edc_initialize_request_merchant_id ON edc_initialize_transaction_request(merchant_id);
CREATE INDEX IF NOT EXISTS idx_edc_initialize_request_created_at ON edc_initialize_transaction_request(created_at DESC);

CREATE INDEX IF NOT EXISTS idx_edc_initialize_response_transaction_id ON edc_initialize_transaction_response(transaction_id);

CREATE INDEX IF NOT EXISTS idx_edc_status_request_transaction_id ON edc_transaction_status_request(transaction_id);
CREATE INDEX IF NOT EXISTS idx_edc_status_request_merchant_id ON edc_transaction_status_request(merchant_id);

CREATE INDEX IF NOT EXISTS idx_edc_status_response_transaction_id ON edc_transaction_status_response(transaction_id);

-- Payment Link
CREATE INDEX IF NOT EXISTS idx_payment_link_request_transaction_id ON payment_link_request(transaction_id);
CREATE INDEX IF NOT EXISTS idx_payment_link_request_merchant_id ON payment_link_request(merchant_id);
CREATE INDEX IF NOT EXISTS idx_payment_link_request_mobile_number ON payment_link_request(mobile_number);
CREATE INDEX IF NOT EXISTS idx_payment_link_request_created_at ON payment_link_request(created_at DESC);

CREATE INDEX IF NOT EXISTS idx_payment_link_response_transaction_id ON payment_link_response(transaction_id);
CREATE INDEX IF NOT EXISTS idx_payment_link_response_merchant_order_id ON payment_link_response(merchant_order_id);

-- Static QR
CREATE INDEX IF NOT EXISTS idx_static_qr_metadata_request_phonepe_transaction_id ON static_qr_metadata_request(phonepe_transaction_id);
CREATE INDEX IF NOT EXISTS idx_static_qr_metadata_request_merchant_id ON static_qr_metadata_request(merchant_id);

CREATE INDEX IF NOT EXISTS idx_static_qr_metadata_response_phonepe_transaction_id ON static_qr_metadata_response(phonepe_transaction_id);

CREATE INDEX IF NOT EXISTS idx_static_qr_callback_response_transaction_id ON static_qr_callback_response(transaction_id);
CREATE INDEX IF NOT EXISTS idx_static_qr_callback_response_merchant_id ON static_qr_callback_response(merchant_id);

CREATE INDEX IF NOT EXISTS idx_static_qr_transaction_list_request_merchant_id ON static_qr_transaction_list_request(merchant_id);
CREATE INDEX IF NOT EXISTS idx_static_qr_transaction_list_request_store_id ON static_qr_transaction_list_request(store_id);
CREATE INDEX IF NOT EXISTS idx_static_qr_transaction_list_request_created_at ON static_qr_transaction_list_request(created_at DESC);

-- PhonePe Callback
CREATE INDEX IF NOT EXISTS idx_phonepe_callback_response_transaction_id ON phonepe_callback_response(transaction_id);
CREATE INDEX IF NOT EXISTS idx_phonepe_callback_response_merchant_id ON phonepe_callback_response(merchant_id);
CREATE INDEX IF NOT EXISTS idx_phonepe_callback_response_created_at ON phonepe_callback_response(created_at DESC);

-- Exception tracking
CREATE INDEX IF NOT EXISTS idx_exception_track_service_name ON exception_track(service_name);
CREATE INDEX IF NOT EXISTS idx_exception_track_created_at ON exception_track(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_exception_track_service_created ON exception_track(service_name, created_at DESC);

-- ==================================================
-- SAMPLE DATA FOR PAYMENT_SERVICE_CONFIG
-- ==================================================
-- NOTE: Update salt_key, salt_index, merchant_id, and callback_url with your actual values

INSERT INTO payment_service_config (service_name, salt_key, salt_index, base_url, numeric_value, callback_url, config, connection_timeout, read_timeout, write_timeout, pool_max_connections, pool_pending_acquire_max, pool_max_idle_time, pool_max_life_time, pool_evict_interval) VALUES
('DYNAMIC_QR', 'd07b3506-be23-44eb-95e8-2c4ab57bde62', '1', 'https://mercury-uat.phonepe.com/enterprise-sandbox', '0123456789', 'https://payment-middleware-backend.onrender.com/api/v1/s2s-callback', '{
  "endpoint": "/v3/qr/init",
  "expiresIn": 1000,
  "refundEndPoint": "/v3/credit/backToSource",
  "cancelEndPoint": "/v3/charge/",
  "cancelEndPointPath": "/cancel",
  "checkPaymentStatusEndPoint": "/v3/transaction/",
  "checkPaymentStatusEndPointPath": "/status"
}', 30000, 30000, 30000, 500, 1000, 20000, 60000, 30000)
ON CONFLICT (service_name) DO NOTHING;

INSERT INTO payment_service_config (service_name, salt_key, salt_index, base_url, numeric_value, callback_url, config, connection_timeout, read_timeout, write_timeout, pool_max_connections, pool_pending_acquire_max, pool_max_idle_time, pool_max_life_time, pool_evict_interval) VALUES
('EDC', 'd07b3506-be23-44eb-95e8-2c4ab57bde62', '1', 'https://mercury-uat.phonepe.com/enterprise-sandbox', '0123456789', 'https://payment-middleware-backend.onrender.com/api/v1/s2s-callback', '{
  "merchantType": "OFFLINE_ORGANISED",
  "endpoint": "/v1/edc/transaction/init",
  "expiresIn": 1000,
  "checkPaymentStatusEndPoint": "/v1/edc/transaction/",
  "checkPaymentStatusEndPointPath": "/status"
}', 30000, 30000, 30000, 500, 1000, 20000, 60000, 30000)
ON CONFLICT (service_name) DO NOTHING;

INSERT INTO payment_service_config (service_name, salt_key, salt_index, base_url, numeric_value, callback_url, config, connection_timeout, read_timeout, write_timeout, pool_max_connections, pool_pending_acquire_max, pool_max_idle_time, pool_max_life_time, pool_evict_interval) VALUES
('PAYMENT_LINK', 'd07b3506-be23-44eb-95e8-2c4ab57bde62', '1', 'https://mercury-uat.phonepe.com/enterprise-sandbox', '0123456789', 'https://payment-middleware-backend.onrender.com/api/v1/s2s-callback', '{
  "endpoint": "/v3/payLink/init",
  "expiresIn": 1000,
  "refundEndPoint": "/v3/credit/backToSource",
  "cancelEndPoint": "/v3/charge/",
  "cancelEndPointPath": "/cancel",
  "checkPaymentStatusEndPoint": "/v3/transaction/",
  "checkPaymentStatusEndPointPath": "/status"
}', 30000, 30000, 30000, 500, 1000, 20000, 60000, 30000)
ON CONFLICT (service_name) DO NOTHING;

INSERT INTO payment_service_config (service_name, salt_key, salt_index, base_url, numeric_value, callback_url, config, connection_timeout, read_timeout, write_timeout, pool_max_connections, pool_pending_acquire_max, pool_max_idle_time, pool_max_life_time, pool_evict_interval) VALUES
('STATIC_QR', 'd07b3506-be23-44eb-95e8-2c4ab57bde62', '1', 'https://mercury-uat.phonepe.com/enterprise-sandbox', '0123456789', 'https://payment-middleware-backend.onrender.com/api/v1/s2s-callback', '{
  "endpoint": "/v3/qr/transaction/list",
  "metadataEndpoint": "/v1/merchant/transaction/metadata"
}', 30000, 30000, 30000, 500, 1000, 20000, 60000, 30000)
ON CONFLICT (service_name) DO NOTHING;

INSERT INTO payment_service_config (service_name, salt_key, salt_index, base_url, numeric_value, callback_url, config, connection_timeout, read_timeout, write_timeout, pool_max_connections, pool_pending_acquire_max, pool_max_idle_time, pool_max_life_time, pool_evict_interval) VALUES
('COLLECT_CALL', 'd07b3506-be23-44eb-95e8-2c4ab57bde62', '1', 'https://mercury-uat.phonepe.com/enterprise-sandbox', '0123456789', 'https://payment-middleware-backend.onrender.com/api/v1/s2s-callback', '{
  "endpoint": "/v3/charge",
  "expiresIn": 1000,
  "refundEndPoint": "/v3/credit/backToSource",
  "cancelEndPoint": "/v3/charge/",
  "cancelEndPointPath": "/cancel",
  "checkPaymentStatusEndPoint": "/v3/transaction/",
  "checkPaymentStatusEndPointPath": "/status"
}', 30000, 30000, 30000, 500, 1000, 20000, 60000, 30000)
ON CONFLICT (service_name) DO NOTHING;

-- ==================================================
-- END OF SCHEMA
-- ==================================================
