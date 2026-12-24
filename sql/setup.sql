-- Run this script in MySQL if you prefer creating the database manually.
-- Note: The JDBC URL in application.properties also includes createDatabaseIfNotExist=true,
-- and Hibernate (ddl-auto=update) creates the `users` and `books` tables automatically.

CREATE DATABASE IF NOT EXISTS library_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE library_db;
