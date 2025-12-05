-- PostgreSQL Database Setup Script for Spring Chat Application
-- Run this script to create the database and user

-- Create database
CREATE DATABASE chatdb;

-- Connect to the database
\c chatdb;

-- The tables will be auto-created by Hibernate on application startup
-- But here's the expected schema for reference:

-- Users table (will be created automatically by Hibernate)
/*
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    is_online BOOLEAN DEFAULT FALSE,
    last_seen TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better performance
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_is_online ON users(is_online);
*/

-- Optional: Create a separate user for the application (recommended for production)
-- CREATE USER chatapp WITH PASSWORD 'your_secure_password';
-- GRANT ALL PRIVILEGES ON DATABASE chatdb TO chatapp;
-- GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO chatapp;
-- GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO chatapp;

-- Verify database creation
SELECT current_database();

-- Show tables (after running the Spring Boot application)
-- \dt
