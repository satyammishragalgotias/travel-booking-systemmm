-- =============================================================================
-- Wanderly Travel Booking Platform Operational & Inspection Queries
-- =============================================================================

USE `wanderly_db`;

-- 1. List all active tour packages with destination details and available slots
SELECT 
    p.id AS package_id,
    p.title,
    p.location,
    p.days,
    p.price AS price_per_person,
    p.tag,
    p.available_slots,
    d.name AS destination_name,
    d.country
FROM tour_packages p
LEFT JOIN destinations d ON p.destination_id = d.id
ORDER BY p.price ASC;

-- 2. Search packages by keyword with price filter
SELECT 
    p.id,
    p.title,
    p.location,
    p.price,
    p.tag,
    p.available_slots
FROM tour_packages p
WHERE (LOWER(p.title) LIKE LOWER(CONCAT('%', 'bali', '%'))
   OR LOWER(p.location) LIKE LOWER(CONCAT('%', 'bali', '%')))
  AND p.price <= 50000.00
ORDER BY p.price ASC;

-- 3. Find booking by booking reference
SELECT 
    b.id AS booking_id,
    b.booking_reference,
    b.customer_name,
    b.customer_email,
    b.customer_phone,
    b.travel_date,
    b.travelers_count,
    b.total_price,
    b.payment_method,
    b.status,
    p.title AS package_title,
    p.location AS package_location
FROM bookings b
JOIN tour_packages p ON b.package_id = p.id
WHERE b.booking_reference = 'WAN-BALI-101';

-- 4. Retrieve all bookings for a specific customer email
SELECT 
    b.id,
    b.booking_reference,
    p.title AS package_title,
    b.travel_date,
    b.travelers_count,
    b.total_price,
    b.status,
    b.created_at
FROM bookings b
JOIN tour_packages p ON b.package_id = p.id
WHERE b.customer_email = 'demo@wanderly.com'
ORDER BY b.created_at DESC;

-- 5. Calculate total revenue and booking statistics by status
SELECT 
    status,
    COUNT(*) AS total_bookings,
    SUM(total_price) AS total_revenue,
    AVG(total_price) AS average_booking_value
FROM bookings
GROUP BY status;

-- 6. Packages with average traveler ratings and total review count
SELECT 
    p.id AS package_id,
    p.title,
    COUNT(r.id) AS total_reviews,
    ROUND(AVG(r.rating), 2) AS average_rating
FROM tour_packages p
LEFT JOIN reviews r ON p.id = r.package_id
GROUP BY p.id, p.title
ORDER BY average_rating DESC;

-- 7. Recent reviews for a specific package
SELECT 
    r.id,
    r.reviewer_name,
    r.rating,
    r.comment,
    r.created_at
FROM reviews r
WHERE r.package_id = 1
ORDER BY r.created_at DESC;

-- 8. Cancel a booking and restore slot safely (Transaction example)
START TRANSACTION;
UPDATE bookings 
SET status = 'CANCELLED', updated_at = CURRENT_TIMESTAMP 
WHERE booking_reference = 'WAN-BALI-101' AND status = 'CONFIRMED';

UPDATE tour_packages 
SET available_slots = available_slots + (
    SELECT travelers_count FROM bookings WHERE booking_reference = 'WAN-BALI-101'
)
WHERE id = (
    SELECT package_id FROM bookings WHERE booking_reference = 'WAN-BALI-101'
);
COMMIT;
