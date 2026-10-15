-- =============================================================================
-- Wanderly Travel Booking Platform Database Schema
-- Database: MySQL 8.0+
-- Persistence Strategy: Spring Boot + Spring JDBC (JdbcTemplate)
-- =============================================================================

CREATE DATABASE IF NOT EXISTS `wanderly_db`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `wanderly_db`;

-- Drop existing tables in reverse dependency order (safe script execution)
DROP TABLE IF EXISTS `reviews`;
DROP TABLE IF EXISTS `bookings`;
DROP TABLE IF EXISTS `tour_packages`;
DROP TABLE IF EXISTS `destinations`;
DROP TABLE IF EXISTS `users`;

-- -----------------------------------------------------------------------------
-- 1. Users Table (Authentication & Customer Accounts)
-- -----------------------------------------------------------------------------
CREATE TABLE `users` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `email` VARCHAR(100) NOT NULL UNIQUE,
    `password_hash` VARCHAR(255) NOT NULL,
    `full_name` VARCHAR(100) NOT NULL,
    `phone` VARCHAR(30) DEFAULT NULL,
    `role` VARCHAR(20) NOT NULL DEFAULT 'USER',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_users_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 2. Destinations Table (Featured Travel Destinations)
-- -----------------------------------------------------------------------------
CREATE TABLE `destinations` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(100) NOT NULL,
    `country` VARCHAR(100) NOT NULL,
    `starting_price` DECIMAL(12, 2) NOT NULL,
    `image_url` VARCHAR(500) NOT NULL,
    `description` TEXT DEFAULT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_destinations_name` (`name`),
    INDEX `idx_destinations_country` (`country`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 3. Tour Packages Table (Curated Vacation & Holiday Packages)
-- -----------------------------------------------------------------------------
CREATE TABLE `tour_packages` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `destination_id` BIGINT DEFAULT NULL,
    `title` VARCHAR(150) NOT NULL,
    `location` VARCHAR(150) NOT NULL,
    `days` VARCHAR(50) NOT NULL,
    `price` DECIMAL(12, 2) NOT NULL,
    `image_url` VARCHAR(500) NOT NULL,
    `tag` VARCHAR(50) DEFAULT NULL,
    `description` TEXT DEFAULT NULL,
    `available_slots` INT NOT NULL DEFAULT 20,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `fk_packages_destination`
        FOREIGN KEY (`destination_id`)
        REFERENCES `destinations` (`id`)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    INDEX `idx_packages_location` (`location`),
    INDEX `idx_packages_price` (`price`),
    INDEX `idx_packages_tag` (`tag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 4. Bookings Table (Customer Reservations & Itineraries)
-- -----------------------------------------------------------------------------
CREATE TABLE `bookings` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `booking_reference` VARCHAR(20) NOT NULL UNIQUE,
    `package_id` BIGINT NOT NULL,
    `customer_name` VARCHAR(100) NOT NULL,
    `customer_email` VARCHAR(100) NOT NULL,
    `customer_phone` VARCHAR(30) NOT NULL,
    `travel_date` DATE NOT NULL,
    `travelers_count` INT NOT NULL DEFAULT 1,
    `total_price` DECIMAL(12, 2) NOT NULL,
    `payment_method` VARCHAR(50) NOT NULL,
    `payment_status` VARCHAR(30) NOT NULL DEFAULT 'PAID',
    `status` VARCHAR(30) NOT NULL DEFAULT 'CONFIRMED',
    `special_requests` TEXT DEFAULT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `fk_bookings_package`
        FOREIGN KEY (`package_id`)
        REFERENCES `tour_packages` (`id`)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    INDEX `idx_bookings_reference` (`booking_reference`),
    INDEX `idx_bookings_email` (`customer_email`),
    INDEX `idx_bookings_date` (`travel_date`),
    INDEX `idx_bookings_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 5. Reviews Table (Traveler Ratings & Feedback)
-- -----------------------------------------------------------------------------
CREATE TABLE `reviews` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `package_id` BIGINT NOT NULL,
    `reviewer_name` VARCHAR(100) NOT NULL,
    `reviewer_email` VARCHAR(100) NOT NULL,
    `rating` INT NOT NULL,
    `comment` TEXT NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `chk_rating_range` CHECK (`rating` >= 1 AND `rating` <= 5),
    CONSTRAINT `fk_reviews_package`
        FOREIGN KEY (`package_id`)
        REFERENCES `tour_packages` (`id`)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    INDEX `idx_reviews_package` (`package_id`),
    INDEX `idx_reviews_rating` (`rating`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
