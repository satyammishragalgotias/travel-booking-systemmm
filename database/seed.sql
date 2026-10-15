-- =============================================================================
-- Wanderly Travel Booking Platform Seed Data
-- =============================================================================

USE `wanderly_db`;

-- Clear existing data in reverse dependency order
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE `reviews`;
TRUNCATE TABLE `bookings`;
TRUNCATE TABLE `tour_packages`;
TRUNCATE TABLE `destinations`;
TRUNCATE TABLE `users`;
SET FOREIGN_KEY_CHECKS = 1;

-- -----------------------------------------------------------------------------
-- 1. Demo Users (BCrypt hash for 'password123': $2a$10$wO9Ww4E3dZt5x0OQvRfZ7.XG7yVfR4YqBf3vT2u3.Y2n/0XbYw.eq)
-- -----------------------------------------------------------------------------
INSERT INTO `users` (`id`, `email`, `password_hash`, `full_name`, `phone`, `role`) VALUES
(1, 'demo@wanderly.com', '$2a$10$wO9Ww4E3dZt5x0OQvRfZ7.XG7yVfR4YqBf3vT2u3.Y2n/0XbYw.eq', 'Demo Explorer', '+91 9876543210', 'USER'),
(2, 'admin@wanderly.com', '$2a$10$wO9Ww4E3dZt5x0OQvRfZ7.XG7yVfR4YqBf3vT2u3.Y2n/0XbYw.eq', 'Admin Manager', '+91 9811122233', 'ADMIN');

-- -----------------------------------------------------------------------------
-- 2. Destinations (Matching existing UI)
-- -----------------------------------------------------------------------------
INSERT INTO `destinations` (`id`, `name`, `country`, `starting_price`, `image_url`, `description`) VALUES
(1, 'Bali', 'Indonesia', 24999.00, 'https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=900&q=80', 'Tropical paradise renowned for volcanic mountains, iconic rice paddies, beaches and coral reefs.'),
(2, 'Swiss Alps', 'Switzerland', 69999.00, 'https://images.unsplash.com/photo-1531366936337-7c912a4589a7?auto=format&fit=crop&w=900&q=80', 'Dramatic Alpine scenery, world-class ski resorts, crystal lakes, and picturesque mountain railways.'),
(3, 'Maldives', 'Indian Ocean', 45999.00, 'https://images.unsplash.com/photo-1514282401047-d79a71a590e8?auto=format&fit=crop&w=900&q=80', 'Luxury overwater bungalows, turquoise lagoons, vibrant marine life and pure white sand beaches.');

-- -----------------------------------------------------------------------------
-- 3. Tour Packages (Matching existing UI cards with rich details)
-- -----------------------------------------------------------------------------
INSERT INTO `tour_packages` (`id`, `destination_id`, `title`, `location`, `days`, `price`, `image_url`, `tag`, `description`, `available_slots`) VALUES
(1, 1, 'Tropical Bali Escape', 'Bali, Indonesia', '5 days / 4 nights', 24999.00, 'https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=900&q=80', 'BEST SELLER', 'Experience serene Ubud villas, lush rice terraces, sacred monkey forest, Tanah Lot sunset, and water sports at Nusa Dua.', 18),
(2, 2, 'Alpine Adventure', 'Swiss Alps, Switzerland', '7 days / 6 nights', 69999.00, 'https://images.unsplash.com/photo-1531366936337-7c912a4589a7?auto=format&fit=crop&w=900&q=80', 'POPULAR', 'Scenic Glacier Express rail journey, Jungfraujoch top of Europe visit, Interlaken cruise, and luxury chalet stays.', 14),
(3, 3, 'Maldives Island Retreat', 'Maldives', '4 days / 3 nights', 45999.00, 'https://images.unsplash.com/photo-1514282401047-d79a71a590e8?auto=format&fit=crop&w=900&q=80', 'LUXURY', 'All-inclusive premium overwater villa with private plunge pool, sunset dolphin safari, snorkel coral reefs, and spa treatment.', 10);

-- -----------------------------------------------------------------------------
-- 4. Sample Bookings
-- -----------------------------------------------------------------------------
INSERT INTO `bookings` (`id`, `booking_reference`, `package_id`, `customer_name`, `customer_email`, `customer_phone`, `travel_date`, `travelers_count`, `total_price`, `payment_method`, `payment_status`, `status`, `special_requests`) VALUES
(1, 'WAN-BALI-101', 1, 'Demo Explorer', 'demo@wanderly.com', '+91 9876543210', '2026-11-20', 2, 49998.00, 'Credit Card', 'PAID', 'CONFIRMED', 'Vegetarian meals preferred'),
(2, 'WAN-ALPS-202', 2, 'Aarav Sharma', 'aarav.sharma@example.com', '+91 9822334455', '2026-12-15', 2, 139998.00, 'UPI / GPay', 'PAID', 'CONFIRMED', 'Window seats on scenic trains requested');

-- -----------------------------------------------------------------------------
-- 5. Sample Reviews
-- -----------------------------------------------------------------------------
INSERT INTO `reviews` (`id`, `package_id`, `reviewer_name`, `reviewer_email`, `rating`, `comment`) VALUES
(1, 1, 'Priya Mehta', 'priya.m@example.com', 5, 'The Bali trip was pure magic! Everything from airport pickup to our Ubud villa exceeded expectations.'),
(2, 2, 'Rohan Verma', 'rohan.v@example.com', 5, 'Swiss Alps in winter was breathtaking. The Glacier Express rail tour was an unforgettable experience.'),
(3, 3, 'Ananya Patel', 'ananya.p@example.com', 5, 'The water villa in Maldives was out of this world. Spotting dolphins at sunset was a highlight.');
