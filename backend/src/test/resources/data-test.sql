INSERT INTO destinations (id, name, country, starting_price, image_url, description) VALUES
(1, 'Bali', 'Indonesia', 24999.00, 'https://images.unsplash.com/photo-1537996194471-e657df975ab4', 'Tropical paradise');

INSERT INTO tour_packages (id, destination_id, title, location, days, price, image_url, tag, description, available_slots) VALUES
(1, 1, 'Tropical Bali Escape', 'Bali, Indonesia', '5 days / 4 nights', 24999.00, 'https://images.unsplash.com/photo-1537996194471-e657df975ab4', 'BEST SELLER', 'Experience Bali', 20);

INSERT INTO bookings (id, booking_reference, package_id, customer_name, customer_email, customer_phone, travel_date, travelers_count, total_price, payment_method, payment_status, status, special_requests) VALUES
(1, 'TEST-REF-001', 1, 'Test Traveler', 'test@wanderly.com', '+91 9999999999', '2026-11-20', 2, 49998.00, 'Credit Card', 'PAID', 'CONFIRMED', 'Window seat');

INSERT INTO reviews (id, package_id, reviewer_name, reviewer_email, rating, comment) VALUES
(1, 1, 'Happy Traveler', 'happy@example.com', 5, 'Great vacation!');
