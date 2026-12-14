-- ========================================================================
-- DATABASE CREATION: TripTales Database Schema (MySQL)
-- Database Name: triptales_db
-- ========================================================================

CREATE DATABASE IF NOT EXISTS triptales_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE triptales_db;

-- 1. USERS TABLE
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    bio TEXT,
    profile_image_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. TRIPS TABLE
CREATE TABLE IF NOT EXISTS trips (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    starting_location VARCHAR(150) NOT NULL,
    destination VARCHAR(150) NOT NULL,
    start_date DATE,
    end_date DATE,
    duration INT NOT NULL DEFAULT 1,
    traveller_count INT NOT NULL DEFAULT 1,
    category VARCHAR(50) NOT NULL,
    transport_type VARCHAR(50) NOT NULL,
    description TEXT,
    total_cost DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    cost_per_person DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    status ENUM('DRAFT', 'PUBLISHED') NOT NULL DEFAULT 'PUBLISHED',
    best_moments TEXT,
    problems_faced TEXT,
    things_to_avoid TEXT,
    travel_tips TEXT,
    best_time_to_visit VARCHAR(100),
    cover_image_url VARCHAR(500),
    likes_count INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_trips_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_trip_destination (destination),
    INDEX idx_trip_starting_loc (starting_location),
    INDEX idx_trip_category (category),
    INDEX idx_trip_status (status),
    INDEX idx_trip_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. TRIP ROUTES TABLE (Route & Intermediate Stops)
CREATE TABLE IF NOT EXISTS trip_routes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL,
    stop_order INT NOT NULL DEFAULT 0,
    location_name VARCHAR(150) NOT NULL,
    latitude DOUBLE,
    longitude DOUBLE,
    description TEXT,
    CONSTRAINT fk_routes_trip FOREIGN KEY (trip_id) REFERENCES trips (id) ON DELETE CASCADE,
    INDEX idx_routes_trip (trip_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. PLACES VISITED TABLE
CREATE TABLE IF NOT EXISTS places (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    location_name VARCHAR(150),
    latitude DOUBLE,
    longitude DOUBLE,
    entry_fee DECIMAL(10, 2) DEFAULT 0.00,
    recommended_visiting_time VARCHAR(100),
    photo_url VARCHAR(500),
    personal_recommendations TEXT,
    CONSTRAINT fk_places_trip FOREIGN KEY (trip_id) REFERENCES trips (id) ON DELETE CASCADE,
    INDEX idx_places_trip (trip_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. EXPENSES TABLE (Categorized Breakdown)
CREATE TABLE IF NOT EXISTS expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL UNIQUE,
    transport_cost DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    accommodation_cost DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    food_cost DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    tickets_cost DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    activities_cost DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    shopping_cost DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    other_cost DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total_cost DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    cost_per_person DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_expenses_trip FOREIGN KEY (trip_id) REFERENCES trips (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. ACCOMMODATIONS TABLE
CREATE TABLE IF NOT EXISTS accommodations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL,
    hotel_name VARCHAR(150),
    stay_type VARCHAR(100),
    number_of_nights INT DEFAULT 1,
    location_name VARCHAR(150),
    cost_per_person DECIMAL(10, 2) DEFAULT 0.00,
    personal_review TEXT,
    CONSTRAINT fk_accommodations_trip FOREIGN KEY (trip_id) REFERENCES trips (id) ON DELETE CASCADE,
    INDEX idx_accommodations_trip (trip_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. TRIP IMAGES TABLE
CREATE TABLE IF NOT EXISTS trip_images (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    caption VARCHAR(255),
    is_cover BOOLEAN DEFAULT FALSE,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_images_trip FOREIGN KEY (trip_id) REFERENCES trips (id) ON DELETE CASCADE,
    INDEX idx_images_trip (trip_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. SAVED TRIPS (Bookmarks)
CREATE TABLE IF NOT EXISTS saved_trips (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    trip_id BIGINT NOT NULL,
    saved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_saved_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_saved_trip FOREIGN KEY (trip_id) REFERENCES trips (id) ON DELETE CASCADE,
    CONSTRAINT uq_user_saved_trip UNIQUE (user_id, trip_id),
    INDEX idx_saved_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. COMMENTS TABLE
CREATE TABLE IF NOT EXISTS comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comments_trip FOREIGN KEY (trip_id) REFERENCES trips (id) ON DELETE CASCADE,
    CONSTRAINT fk_comments_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_comments_trip (trip_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. LIKES TABLE (Prevent duplicate likes per user)
CREATE TABLE IF NOT EXISTS likes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    liked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_likes_trip FOREIGN KEY (trip_id) REFERENCES trips (id) ON DELETE CASCADE,
    CONSTRAINT fk_likes_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uq_user_liked_trip UNIQUE (user_id, trip_id),
    INDEX idx_likes_trip (trip_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================================================
-- PRELOADED DEMO ACCOUNTS (Password: password123, BCrypt hashed)
-- ========================================================================
INSERT IGNORE INTO users (id, full_name, email, password, bio, profile_image_url) VALUES
(1, 'Rohan Malhotra', 'explorer@triptales.com', '$2a$10$wK1FmZ7j6hYy1g0Ue8E5eOI2NqK8jYt3Yk7b5QnZfRzQY.oT9xYKi', 'Avid road-tripper, mountain lover, and landscape photographer.', 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400'),
(2, 'Aarav Sharma', 'aarav@triptales.com', '$2a$10$wK1FmZ7j6hYy1g0Ue8E5eOI2NqK8jYt3Yk7b5QnZfRzQY.oT9xYKi', 'Solo backpacker, budget traveller, and mountain trekker.', 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400'),
(3, 'Priya Patel', 'priya@triptales.com', '$2a$10$wK1FmZ7j6hYy1g0Ue8E5eOI2NqK8jYt3Yk7b5QnZfRzQY.oT9xYKi', 'Wildlife enthusiast, road-tripper, and coastal explorer.', 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400');

-- Preloaded Sample Trips
INSERT IGNORE INTO trips (id, user_id, title, starting_location, destination, duration, traveller_count, category, transport_type, description, total_cost, cost_per_person, status, cover_image_url, likes_count, best_moments, problems_faced, things_to_avoid, travel_tips, best_time_to_visit) VALUES
(1, 1, 'Spiti Valley High Altitude Expedition', 'Shimla', 'Kaza', 8, 4, 'Adventure', 'Car', 'An unforgettable 8-day overland circuit passing through Kinnaur, Nako, Tabo, Dhankar, Kaza, and Kunzum Pass.', 52000.00, 13000.00, 'PUBLISHED', 'https://images.unsplash.com/photo-1626621341517-bbf3d9990a23?w=800', 64, 'Crossing the freezing Kunzum Pass and stargazing at Hikkim, the worlds highest post office.', 'Acute Mountain Sickness on day 3 at Tabo. Proper acclimatization is essential.', 'Do not drive after dusk on treacherous cliff routes. Avoid overexertion on the first two days.', 'Keep post-paid BSNL/Jio SIM and ample cash; ATMs are frequently dry in Kaza.', 'May to October'),
(2, 2, 'Living Root Bridges & Crystal Clear Umngot', 'Guwahati', 'Cherrapunji', 5, 2, 'Trekking', 'Car', 'Exploring the wettest place on Earth, descending 3,500 stairs to the Double Decker Root Bridge in Nongriat, and boating on Umngot River.', 21000.00, 10500.00, 'PUBLISHED', 'https://images.unsplash.com/photo-1551632811-561732d1e306?w=800', 48, 'Dipping into the natural turquoise blue pools of Rainbow Falls after the root bridge hike.', 'Knee pain while ascending 3,500 stairs back from Nongriat. Trekking poles saved us.', 'Avoid plastic dumping; Khasi villages are extremely clean and eco-conscious.', 'Pack quick-dry clothing, sturdy grip shoes, and a lightweight waterproof raincoat.', 'October to April'),
(3, 3, 'Serene Shores & Hidden Coves of South Goa', 'Madgaon', 'Palolem', 4, 2, 'Beach', 'Bike', 'A laid-back tropical retreat hopping between butterfly beach, Cola beach lagoon, and peaceful sunset cliffs.', 15000.00, 7500.00, 'PUBLISHED', 'https://images.unsplash.com/photo-1512343879784-a960bf40e7f2?w=800', 92, 'Kayaking into the hidden freshwater lagoon at Cola Beach surrounded by emerald palm hills.', 'Weak mobile reception on south cliff beaches. Download offline Google Maps beforehand.', 'Swimming during red flag warnings and reckless scooter rentals without helmets.', 'Rent a scooter at Madgaon station for 350 rupees/day. Visit Cola beach during morning low tide.', 'November to March'),
(4, 1, 'Emerald Valleys & Misty Peaks of Munnar', 'Kochi', 'Munnar', 3, 3, 'Nature', 'Car', 'Winding through lush rolling tea plantations, spice gardens, and cascading waterfalls in the Western Ghats.', 18000.00, 6000.00, 'PUBLISHED', 'https://images.unsplash.com/photo-1596176530529-78163a4f7af2?w=800', 37, 'Watching early morning sunrise mist roll over Lockhart Gap with endless emerald tea carpets.', 'Narrow winding mountain roads with blind hairpin turns and intermittent heavy fog.', 'Driving in dense monsoon fog without fog lamps. Avoid trekking without local forest guide.', 'Buy fresh spices, green tea, and handmade chocolates from government-approved KDHP outlets.', 'September to March'),
(5, 2, 'Desert Forts & Starlit Dunes of Jaisalmer', 'Jodhpur', 'Jaisalmer', 4, 2, 'Historical', 'Train', 'Stepping into a living sandstone citadel, exploring havelis, and riding camels into the Thar Desert dunes.', 16000.00, 8000.00, 'PUBLISHED', 'https://images.unsplash.com/photo-1577083552431-6e5fd01aa342?w=800', 53, 'Mesmerizing Kalbelia folk dance and music performance around the bonfire under starry desert skies.', 'Extreme day-night temperature swings (scorching afternoons, chilling desert nights).', 'Touts offering unauthorized desert safaris and low-grade overnight tents.', 'Book desert safari with reputable camp providers in Sam or Khuri. Carry warm layers for night.', 'October to March'),
(6, 1, 'Manali to Leh Ladakh Trans-Himalayan Highway', 'Manali', 'Leh', 9, 4, 'Road trips', 'Car', 'The ultimate bucket-list road trip across 5 high-altitude Himalayan passes, crossing crystal lakes and cold deserts.', 68000.00, 17000.00, 'PUBLISHED', 'https://images.unsplash.com/photo-1581793745862-99fde7fa73d2?w=800', 118, 'Standing atop Tanglang La at 5,328 meters watching colorful prayer flags flutter against snow peaks.', 'AMS altitude headache at Sarchu (4,290m). Carry Diamox, portable oxygen cans, and hydrate.', 'Do not rush the ascent; take mandatory night halts at Keylong or Jispa for acclimatization.', 'Carry two spare tyres, Jerry cans for extra fuel, and downloaded offline Google Maps.', 'June to September'),
(7, 2, 'Golden Triangle Heritage & Palaces Circuit', 'New Delhi', 'Jaipur', 5, 2, 'Historical', 'Car', 'A culturally rich historical route connecting the Mughal splendors of Delhi and Agra with the royal Rajput forts of Jaipur.', 22000.00, 11000.00, 'PUBLISHED', 'https://images.unsplash.com/photo-1524492412937-b28074a5d7da?w=800', 76, 'Catching first morning sunlight gleaming on the white marble dome of the Taj Mahal without crowds.', 'Heavy tourist rush at monument ticket gates during midday hours and aggressive street hawkers.', 'Unofficial guides outside monuments; always hire certified ASI guides or audio guides.', 'Purchase ASI monument entry tickets online on the official ASI portal to skip long queues.', 'October to March'),
(8, 3, 'Coorg Coffee Hills & Waterfalls Trail', 'Bangalore', 'Madikeri', 3, 2, 'Nature', 'Car', 'A rejuvenating escape into the Scotland of India, driving through mist-covered Western Ghats, aromatic coffee estates, and waterfalls.', 14000.00, 7000.00, 'PUBLISHED', 'https://images.unsplash.com/photo-1596176530529-78163a4f7af2?w=800', 61, 'Sipping freshly brewed plantation Arabica coffee in the morning mist at our estate homestay.', 'Leeches during rainy season forest walks. Carry salt or eucalyptus oil.', 'Entering private coffee estates without permission or disturbing native wildlife.', 'Visit Dubare Elephant Camp early morning for the river bathing session and white-water rafting.', 'October to April');

-- Preloaded Route Stops
INSERT IGNORE INTO trip_routes (trip_id, stop_order, location_name, description) VALUES
(1, 1, 'Narkanda', 'Famous for Hatu Peak view and apple orchards.'),
(1, 2, 'Sangla Valley', 'Scenic Baspa river banks, wooden temple architecture.'),
(1, 3, 'Nako', 'High-altitude sacred Nako lake surrounded by willow trees.'),
(1, 4, 'Tabo', '1,000-year-old UNESCO Tabo Monastery and ancient caves.'),
(1, 5, 'Dhankar', 'Cliff-hanging monastery overlooking confluence of rivers.'),
(1, 6, 'Chandratal', 'High altitude crescent lake at 4,300m.'),
(2, 1, 'Shillong', 'Scotland of the East, Police Bazar street food.'),
(2, 2, 'Mawkdok Dympep Valley', 'Zip-lining over misty green canyons and suspension bridge.'),
(2, 3, 'Nongriat', 'Double Decker Living Root Bridge and Rainbow Falls pool.'),
(2, 4, 'Dawki', 'Crystal-clear Umngot river with transparent waters.'),
(2, 5, 'Mawlynnong', 'Cleanest Village in Asia with bamboo skywalk.'),
(3, 1, 'Cavelossim Beach', 'Pristine white sands, dolphin spotting boat rides.'),
(3, 2, 'Agonda Beach', 'Peaceful turtle nesting sanctuary with cliffside shacks.'),
(3, 3, 'Cola Beach & Blue Lagoon', 'Secret emerald freshwater lagoon meeting the sea.'),
(3, 4, 'Palolem Beach', 'Crescent-shaped bay, sea kayaking to Monkey Island.'),
(4, 1, 'Cheeyappara & Valara Falls', 'Spectacular multi-tiered roadside cascades.'),
(4, 2, 'Lockhart Gap Viewpoint', 'Misty clouds rolling over valley tea gardens.'),
(4, 3, 'Eravikulam National Park', 'Home to the endangered Nilgiri Tahr.'),
(4, 4, 'Munnar Town & Tea Museum', 'Centuries-old tea processing history and tea tasting.'),
(5, 1, 'Pokhran', 'Historic red sandstone fort and oasis town.'),
(5, 2, 'Kuldhara Ghost Village', '13th-century deserted ghost village of Paliwal Brahmins.'),
(5, 3, 'Sam Sand Dunes', 'Sunset camel safari and traditional Kalbelia folk dance.'),
(5, 4, 'Jaisalmer Fort', 'Living golden sandstone fortress with Jain temples.'),
(6, 1, 'Atal Tunnel & Keylong', 'Engineering marvel cutting through Pir Panjal.'),
(6, 2, 'Jispa', 'Camping beside the gushing Bhaga river under starlit sky.'),
(6, 3, 'Baralacha La & Suraj Tal', 'Crossing 4,890m pass with emerald Suraj Tal lake.'),
(6, 4, 'Sarchu Camps', 'Famous border tented camp settlement.'),
(6, 5, 'Gata Loops & Tanglang La', '21 hairpin bends climbing to 5,328m pass.'),
(6, 6, 'Leh Citadel & Shanti Stupa', 'Stunning panoramic sunset over Leh city.'),
(7, 1, 'Agra & Taj Mahal', 'Sunrise at the Taj Mahal and Agra Fort.'),
(7, 2, 'Fatehpur Sikri', 'Emperor Akbar UNESCO ghost capital and Buland Darwaza.'),
(7, 3, 'Abhaneri Chand Baori', '1,200-year-old geometric stepwell with 3,500 steps.'),
(7, 4, 'Amber Fort & Hawa Mahal', 'Grand hilltop fort followed by Jaipur Pink City.'),
(8, 1, 'Mysore Palace', 'Grand royal architecture and illuminated evening palace.'),
(8, 2, 'Namdroling Golden Temple', 'Largest Tibetan monastery in South India.'),
(8, 3, 'Abbey Falls & Coffee Estate', 'Roaring waterfall hidden inside aromatic coffee estates.'),
(8, 4, 'Madikeri Raja Seat', 'Sunset point of Kodagu kings overlooking green valleys.');

-- 11. TRIP INSIGHTS TABLE (Structured Local Foods & Weather Reports from Comments)
CREATE TABLE IF NOT EXISTS trip_insights (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL,
    comment_id BIGINT NOT NULL,
    insight_type VARCHAR(32) NOT NULL,
    topic_name VARCHAR(128) NOT NULL,
    explanation TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_insights_trip FOREIGN KEY (trip_id) REFERENCES trips (id) ON DELETE CASCADE,
    CONSTRAINT fk_insights_comment FOREIGN KEY (comment_id) REFERENCES comments (id) ON DELETE CASCADE,
    CONSTRAINT uq_insight_comment_topic UNIQUE (comment_id, insight_type, topic_name),
    INDEX idx_insights_trip (trip_id),
    INDEX idx_insights_type (insight_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Preloaded Sample Comments (Real-world style traveler experiences with local food & weather notes)
INSERT IGNORE INTO comments (id, trip_id, user_id, content, created_at) VALUES
(1, 1, 2, 'We had authentic steaming Thukpa and hot butter tea at a small café near Kaza monastery. The ginger honey tea and fresh tingmo buns were a lifesaver in the evening chill!', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2, 1, 3, 'Experienced light snowfall near Kunzum Pass even in late September. Roads were icy in the morning, temperature dropped to -1°C. Must try the local seabuckthorn tea in Tabo!', DATE_SUB(NOW(), INTERVAL 5 DAY)),
(3, 1, 1, 'Try the hearty barley tsampa porridge at a homestay in Kibber. The weather was sunny during midday around 14°C, but biting cold winds picked up after 4 PM.', DATE_SUB(NOW(), INTERVAL 8 DAY)),
(4, 2, 2, 'You must try authentic Khasi Jadoh (rice cooked in aromatic meat broth) and Dohneiiong (pork with black sesame paste) at Police Bazar, Shillong! Incredible earthy flavor.', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(5, 2, 3, 'We had continuous heavy downpour and thick mist around Nohkalikai Falls. Temperatures hovered around 16°C. The local bamboo shoot curry and warm Pukhlein rice fritters were amazing.', DATE_SUB(NOW(), INTERVAL 6 DAY)),
(6, 2, 1, 'Clear skies during our morning hike to the Double Decker root bridge, but afternoon brought dense fog. Stopped for wild honey and steaming ginger tea along the village steps.', DATE_SUB(NOW(), INTERVAL 10 DAY)),
(7, 3, 3, 'Don\'t miss the multi-layered traditional Bebinca cake and authentic Goan Fish Thali with kingfish rava fry at the beach shacks in Palolem!', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(8, 3, 2, 'Weather was warm and sunny around 31°C with refreshing sea breezes in the evening. Had fiery Prawn Balchao with warm poi bread right by the sunset point.', DATE_SUB(NOW(), INTERVAL 4 DAY)),
(9, 3, 1, 'Calm sea and clear weather for kayaking into Cola lagoon. We tried fresh crab Xacuti at a local village home in Canacona — rich roasted coconut spices!', DATE_SUB(NOW(), INTERVAL 7 DAY)),
(10, 4, 3, 'Munnar morning mist was surreal at 12°C. Nothing beats piping hot Appam with vegetable stew and fresh Cardamom tea straight from the plantation factory!', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(11, 4, 2, 'Had traditional Kerala Parotta with spicy roast and Banana Fritters (Pazham Pori) near the Munnar market. Heavy evening showers made the tea hills vibrant green.', DATE_SUB(NOW(), INTERVAL 4 DAY)),
(12, 5, 1, 'Ate the most authentic Dal Baati Churma with pure desi ghee inside Jaisalmer fort. The Ker Sangri desert bean curry is so unique!', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(13, 5, 3, 'Scorching afternoon sun at 34°C followed by a chilly desert night at 11°C at Sam dunes. Loved sipping thick creamy Makhaniya Lassi near the fort gate.', DATE_SUB(NOW(), INTERVAL 5 DAY)),
(14, 6, 2, 'In Old Manali, you absolutely must try Siddu served hot with melting ghee and spicy walnut chutney! Perfect comfort food before the mountain drive.', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(15, 6, 3, 'Encountered sudden hailstorm and cold winds at Baralacha La pass, temperature hit -3°C. In Leh main market, we ate comforting Skyu stew and steamed mutton momos.', DATE_SUB(NOW(), INTERVAL 4 DAY)),
(16, 6, 1, 'Warmed up with salted Butter Tea (Gur Gur Chai) and fresh Khambir bread at a roadside dhaba in Keylong. Clear sunny skies at Tanglang La pass.', DATE_SUB(NOW(), INTERVAL 8 DAY)),
(17, 8, 2, 'Coorg\'s iconic Pandi Curry (pork in dark kachampuli vinegar) with soft Akki Roti is mind-blowing! Followed it with freshly roasted estate filter coffee.', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(18, 8, 3, 'Pleasant cool weather with light drizzle (19°C) around Abbey Falls. Tried Kadamputtu (steamed rice balls) with wild bamboo shoot curry for breakfast.', DATE_SUB(NOW(), INTERVAL 6 DAY));


