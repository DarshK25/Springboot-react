-- ====================================
-- V1__init_schema.sql
-- Initial database schema with indexes
-- ====================================

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- User roles table (ElementCollection)
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Tasks table
CREATE TABLE IF NOT EXISTS tasks (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(500) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ====================================
-- Performance Indexes
-- ====================================

-- User lookups by email (login, JWT validation)
CREATE INDEX IF NOT EXISTS idx_user_email ON users(email);

-- Task queries by user
CREATE INDEX IF NOT EXISTS idx_task_user_id ON tasks(user_id);

-- Task queries ordered by creation time
CREATE INDEX IF NOT EXISTS idx_task_created_at ON tasks(created_at DESC);

-- Task filtering by status
CREATE INDEX IF NOT EXISTS idx_task_status ON tasks(status);

-- Composite index for user tasks with status filter
CREATE INDEX IF NOT EXISTS idx_task_user_status ON tasks(user_id, status);

-- Active users filter
CREATE INDEX IF NOT EXISTS idx_user_active ON users(active) WHERE active = TRUE;
