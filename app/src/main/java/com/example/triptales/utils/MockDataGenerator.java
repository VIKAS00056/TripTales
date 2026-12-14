package com.example.triptales.utils;

import com.example.triptales.models.CommentResponse;
import com.example.triptales.models.FoodRecommendation;
import com.example.triptales.models.ForecastDay;
import com.example.triptales.models.LiveForecastResponse;
import com.example.triptales.models.RouteStop;
import com.example.triptales.models.SupportingComment;
import com.example.triptales.models.TravelerWeatherReport;
import com.example.triptales.models.TripInsightsResponse;
import com.example.triptales.models.TripResponse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class MockDataGenerator {

    public static class DemoAccount {
        public final long id;
        public final String name;
        public final String email;
        public final String password;
        public final String bio;
        public final String avatar;

        public DemoAccount(long id, String name, String email, String password, String bio, String avatar) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.password = password;
            this.bio = bio;
            this.avatar = avatar;
        }
    }

    public static final DemoAccount DEMO_ROHAN = new DemoAccount(
            1L,
            "Rohan Malhotra",
            "explorer@triptales.com",
            "password123",
            "Avid road-tripper, mountain lover, and landscape photographer.",
            "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400"
    );

    public static final DemoAccount DEMO_AARAV = new DemoAccount(
            2L,
            "Aarav Sharma",
            "aarav@triptales.com",
            "password123",
            "Solo backpacker, budget traveller, and mountain trekker.",
            "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400"
    );

    public static final DemoAccount DEMO_PRIYA = new DemoAccount(
            3L,
            "Priya Patel",
            "priya@triptales.com",
            "password123",
            "Wildlife enthusiast, road-tripper, and coastal explorer.",
            "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400"
    );

    public static List<DemoAccount> getDemoAccounts() {
        return Arrays.asList(DEMO_ROHAN, DEMO_AARAV, DEMO_PRIYA);
    }

    public static List<TripResponse> getSampleTrips() {
        List<TripResponse> list = new ArrayList<>();

        // 1. Spiti Valley Expedition
        TripResponse t1 = new TripResponse();
        t1.setId(1L);
        t1.setUserId(1L);
        t1.setAuthorName("Rohan Malhotra");
        t1.setAuthorAvatar("https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400");
        t1.setTitle("Spiti Valley High Altitude Expedition");
        t1.setStartingLocation("Shimla");
        t1.setDestination("Kaza");
        t1.setDuration(8);
        t1.setTravellerCount(4);
        t1.setCategory("Adventure");
        t1.setTransportType("Car");
        t1.setDescription("An unforgettable 8-day overland circuit passing through Kinnaur, Nako, Tabo, Dhankar, Kaza, and Kunzum Pass.");
        t1.setTotalCost(52000.0);
        t1.setCostPerPerson(13000.0);
        t1.setTransportCost(18000.0);
        t1.setAccommodationCost(18000.0);
        t1.setFoodCost(11000.0);
        t1.setActivitiesCost(5000.0);
        t1.setStatus("PUBLISHED");
        t1.setBestMoments("Crossing the freezing Kunzum Pass and stargazing at Hikkim.");
        t1.setProblemsFaced("Acute Mountain Sickness on day 3 at Tabo. Acclimatization is essential.");
        t1.setThingsToAvoid("Do not drive after dusk on treacherous cliff routes.");
        t1.setTravelTips("Keep post-paid BSNL/Jio SIM and ample cash; ATMs are frequently dry.");
        t1.setBestTimeToVisit("May to October");
        t1.setCoverImageUrl("https://images.unsplash.com/photo-1626621341517-bbf3d9990a23?w=800");
        t1.setLikesCount(64);
        t1.setIsLiked(false);
        t1.setIsSaved(false);
        t1.setIntermediateStops(Arrays.asList("Narkanda", "Sangla", "Nako", "Tabo", "Dhankar", "Chandratal"));
        t1.setRouteDetails(Arrays.asList(
                new RouteStop(1, "Narkanda", "65 km from Shimla", "Famous for Hatu Peak view and apple orchards. Great stop for hot Maggi and apple cider.", 1),
                new RouteStop(2, "Sangla Valley", "155 km from Narkanda", "Scenic Baspa river banks, wooden temple architecture, and riverside wooden camping.", 2),
                new RouteStop(3, "Nako", "130 km from Sangla", "High-altitude sacred Nako lake surrounded by willow trees and stone stupas.", 3),
                new RouteStop(4, "Tabo", "65 km from Nako", "1,000-year-old UNESCO Tabo Monastery and ancient meditation mud caves.", 4),
                new RouteStop(5, "Dhankar", "32 km from Tabo", "Spectacular cliff-hanging monastery overlooking confluence of Spiti and Pin rivers.", 5),
                new RouteStop(6, "Chandratal", "98 km from Kaza", "Crescent-shaped high altitude lake with deep turquoise blue waters at 4,300m.", 6)
        ));
        list.add(t1);

        // 2. Meghalaya Root Bridges
        TripResponse t2 = new TripResponse();
        t2.setId(2L);
        t2.setUserId(2L);
        t2.setAuthorName("Aarav Sharma");
        t2.setAuthorAvatar("https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400");
        t2.setTitle("Living Root Bridges & Crystal Clear Umngot");
        t2.setStartingLocation("Guwahati");
        t2.setDestination("Cherrapunji");
        t2.setDuration(5);
        t2.setTravellerCount(2);
        t2.setCategory("Trekking");
        t2.setTransportType("Car");
        t2.setDescription("Exploring the wettest place on Earth, descending 3,500 stairs to the Double Decker Root Bridge in Nongriat, and boating on Umngot River.");
        t2.setTotalCost(21000.0);
        t2.setCostPerPerson(10500.0);
        t2.setTransportCost(7000.0);
        t2.setAccommodationCost(8000.0);
        t2.setFoodCost(4000.0);
        t2.setActivitiesCost(2000.0);
        t2.setStatus("PUBLISHED");
        t2.setBestMoments("Dipping into the natural blue pools of Rainbow Falls.");
        t2.setProblemsFaced("Knee pain while ascending back from Nongriat. Trekking poles saved us.");
        t2.setThingsToAvoid("Avoid plastic dumping; villages are pristine and eco-conscious.");
        t2.setTravelTips("Pack quick-dry clothing, water shoes, and raincoat.");
        t2.setBestTimeToVisit("October to April");
        t2.setCoverImageUrl("https://images.unsplash.com/photo-1551632811-561732d1e306?w=800");
        t2.setLikesCount(48);
        t2.setIsLiked(false);
        t2.setIsSaved(false);
        t2.setIntermediateStops(Arrays.asList("Shillong", "Mawkdok Dympep", "Nongriat", "Dawki", "Mawlynnong"));
        t2.setRouteDetails(Arrays.asList(
                new RouteStop(1, "Shillong", "100 km from Guwahati", "Scotland of the East, Police Bazar street food and Umiam Lake viewpoint.", 1),
                new RouteStop(2, "Mawkdok Dympep Valley", "30 km from Shillong", "Zip-lining over misty green canyons and suspension bridge viewpoint.", 2),
                new RouteStop(3, "Nongriat", "3,500 stairs descent", "Double Decker Living Root Bridge and turquoise natural pool at Rainbow Falls.", 3),
                new RouteStop(4, "Dawki", "80 km from Cherrapunji", "Crystal-clear Umngot river where boats appear floating in mid-air.", 4),
                new RouteStop(5, "Mawlynnong", "20 km from Dawki", "Cleanest Village in Asia with bamboo skywalk overlooking Bangladesh plains.", 5)
        ));
        list.add(t2);

        // 3. South Goa Secret Beaches
        TripResponse t3 = new TripResponse();
        t3.setId(3L);
        t3.setUserId(3L);
        t3.setAuthorName("Priya Patel");
        t3.setAuthorAvatar("https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400");
        t3.setTitle("Serene Shores & Hidden Coves of South Goa");
        t3.setStartingLocation("Madgaon");
        t3.setDestination("Palolem");
        t3.setDuration(4);
        t3.setTravellerCount(2);
        t3.setCategory("Beach");
        t3.setTransportType("Bike");
        t3.setDescription("A laid-back tropical retreat hopping between butterfly beach, Cola beach lagoon, and peaceful sunset cliffs.");
        t3.setTotalCost(15000.0);
        t3.setCostPerPerson(7500.0);
        t3.setTransportCost(4500.0);
        t3.setAccommodationCost(6000.0);
        t3.setFoodCost(3500.0);
        t3.setActivitiesCost(1000.0);
        t3.setStatus("PUBLISHED");
        t3.setBestMoments("Kayaking into the hidden lagoon at Cola Beach surrounded by palm hills.");
        t3.setProblemsFaced("Renting an uninspected scooter with low tire pressure.");
        t3.setThingsToAvoid("Avoid crowded commercial shacks in Baga and Calangute if seeking peace.");
        t3.setTravelTips("Rent a reliable 125cc scooter for navigating narrow scenic coastal roads.");
        t3.setBestTimeToVisit("November to February");
        t3.setCoverImageUrl("https://images.unsplash.com/photo-1512343879784-a960bf40e7f2?w=800");
        t3.setLikesCount(92);
        t3.setIsLiked(true);
        t3.setIsSaved(true);
        t3.setIntermediateStops(Arrays.asList("Cavelossim", "Agonda", "Cola Beach", "Palolem"));
        t3.setRouteDetails(Arrays.asList(
                new RouteStop(1, "Cavelossim Beach", "15 km from Madgaon", "Pristine white sands, dolphin spotting boat rides along Sal river.", 1),
                new RouteStop(2, "Agonda Beach", "22 km from Cavelossim", "Peaceful turtle nesting sanctuary with cliffside sunset shacks.", 2),
                new RouteStop(3, "Cola Beach & Blue Lagoon", "8 km from Agonda", "Secret emerald freshwater lagoon meeting the Arabian Sea waves.", 3),
                new RouteStop(4, "Palolem Beach", "10 km from Cola Beach", "Crescent-shaped bay, sea kayaking to Monkey Island and sunset cliffs.", 4)
        ));
        list.add(t3);

        // 4. Munnar Tea Hills
        TripResponse t4 = new TripResponse();
        t4.setId(4L);
        t4.setUserId(1L);
        t4.setAuthorName("Rohan Malhotra");
        t4.setAuthorAvatar("https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400");
        t4.setTitle("Emerald Valleys & Misty Peaks of Munnar");
        t4.setStartingLocation("Kochi");
        t4.setDestination("Munnar");
        t4.setDuration(3);
        t4.setTravellerCount(3);
        t4.setCategory("Nature");
        t4.setTransportType("Car");
        t4.setDescription("Winding through lush rolling tea plantations, spice gardens, and cascading waterfalls in the Western Ghats.");
        t4.setTotalCost(18000.0);
        t4.setCostPerPerson(6000.0);
        t4.setTransportCost(6000.0);
        t4.setAccommodationCost(6500.0);
        t4.setFoodCost(3500.0);
        t4.setActivitiesCost(2000.0);
        t4.setStatus("PUBLISHED");
        t4.setBestMoments("Watching early morning sunrise mist roll over Lockhart Gap.");
        t4.setProblemsFaced("Hairpin bend motion sickness; carry ginger candies.");
        t4.setThingsToAvoid("Don't plucking leaves in private estate plantations.");
        t4.setTravelTips("Taste authentic hot Kerala chai and local banana fritters at roadside stalls.");
        t4.setBestTimeToVisit("September to March");
        t4.setCoverImageUrl("https://images.unsplash.com/photo-1596176530529-78163a4f7af2?w=800");
        t4.setLikesCount(37);
        t4.setIsLiked(false);
        t4.setIsSaved(false);
        t4.setIntermediateStops(Arrays.asList("Cheeyappara Falls", "Lockhart Gap", "Eravikulam", "Munnar Town"));
        t4.setRouteDetails(Arrays.asList(
                new RouteStop(1, "Cheeyappara & Valara Falls", "85 km from Kochi", "Spectacular multi-tiered roadside cascades through rainforest.", 1),
                new RouteStop(2, "Lockhart Gap Viewpoint", "20 km from falls", "Misty clouds rolling over valley tea gardens and spice plantations.", 1),
                new RouteStop(3, "Eravikulam National Park", "15 km from Lockhart", "Home to the endangered Nilgiri Tahr and views of Anamudi Peak.", 2),
                new RouteStop(4, "Munnar Town & Tea Museum", "8 km from park", "Centuries-old tea processing history and tea tasting sessions.", 3)
        ));
        list.add(t4);

        // 5. Jaisalmer Desert Forts
        TripResponse t5 = new TripResponse();
        t5.setId(5L);
        t5.setUserId(2L);
        t5.setAuthorName("Aarav Sharma");
        t5.setAuthorAvatar("https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400");
        t5.setTitle("Desert Forts & Starlit Dunes of Jaisalmer");
        t5.setStartingLocation("Jodhpur");
        t5.setDestination("Jaisalmer");
        t5.setDuration(4);
        t5.setTravellerCount(2);
        t5.setCategory("Historical");
        t5.setTransportType("Train");
        t5.setDescription("Stepping into a living sandstone citadel, exploring havelis, and riding camels into the Thar Desert dunes.");
        t5.setTotalCost(16000.0);
        t5.setCostPerPerson(8000.0);
        t5.setTransportCost(4000.0);
        t5.setAccommodationCost(5500.0);
        t5.setFoodCost(3500.0);
        t5.setActivitiesCost(3000.0);
        t5.setStatus("PUBLISHED");
        t5.setBestMoments("Folk music performance around the bonfire under the starry desert sky.");
        t5.setProblemsFaced("Aggressive vendors at Gadisar Lake.");
        t5.setThingsToAvoid("Do not book desert camps through unverified street touts.");
        t5.setTravelTips("Book desert safari with reputable local camp providers in Sam or Khuri.");
        t5.setBestTimeToVisit("October to March");
        t5.setCoverImageUrl("https://images.unsplash.com/photo-1577083552431-6e5fd01aa342?w=800");
        t5.setLikesCount(53);
        t5.setIsLiked(false);
        t5.setIsSaved(false);
        t5.setIntermediateStops(Arrays.asList("Pokhran", "Kuldhara", "Sam Sand Dunes", "Jaisalmer Fort"));
        t5.setRouteDetails(Arrays.asList(
                new RouteStop(1, "Pokhran", "170 km from Jodhpur", "Historic red sandstone fort and oasis town in the heart of Thar.", 1),
                new RouteStop(2, "Kuldhara Ghost Village", "120 km from Pokhran", "13th-century deserted ghost village of Paliwal Brahmins.", 2),
                new RouteStop(3, "Sam Sand Dunes", "40 km from Kuldhara", "Sunset camel safari and traditional Kalbelia folk dance by bonfire.", 3),
                new RouteStop(4, "Jaisalmer Fort (Sonar Qila)", "45 km from dunes", "Living golden sandstone fortress with Jain temples and rooftop cafes.", 4)
        ));
        list.add(t5);

        // 6. Manali to Leh Ladakh - Trans-Himalayan Highway
        TripResponse t6 = new TripResponse();
        t6.setId(6L);
        t6.setUserId(1L);
        t6.setAuthorName("Rohan Malhotra");
        t6.setAuthorAvatar("https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400");
        t6.setTitle("Manali to Leh Ladakh Trans-Himalayan Highway");
        t6.setStartingLocation("Manali");
        t6.setDestination("Leh");
        t6.setDuration(9);
        t6.setTravellerCount(4);
        t6.setCategory("Road trips");
        t6.setTransportType("Car");
        t6.setDescription("The ultimate bucket-list road trip across 5 high-altitude Himalayan passes, crossing crystal lakes, cold deserts, and ancient Buddhist gompas.");
        t6.setTotalCost(68000.0);
        t6.setCostPerPerson(17000.0);
        t6.setTransportCost(26000.0);
        t6.setAccommodationCost(22000.0);
        t6.setFoodCost(13000.0);
        t6.setActivitiesCost(7000.0);
        t6.setStatus("PUBLISHED");
        t6.setBestMoments("Standing atop Tanglang La at 5,328 meters watching prayer flags flutter against snow peaks.");
        t6.setProblemsFaced("AMS headache at Sarchu (4,290m). Carry Diamox, camphor tabs, and hydrate constantly.");
        t6.setThingsToAvoid("Do not rush the ascent; take mandatory night halts at Keylong or Jispa for acclimatization.");
        t6.setTravelTips("Carry two spare tyres, Jerry cans for extra fuel, and downloaded offline Google Maps.");
        t6.setBestTimeToVisit("June to September");
        t6.setCoverImageUrl("https://images.unsplash.com/photo-1581793745862-99fde7fa73d2?w=800");
        t6.setLikesCount(118);
        t6.setIsLiked(false);
        t6.setIsSaved(true);
        t6.setIntermediateStops(Arrays.asList("Atal Tunnel", "Keylong", "Jispa", "Baralacha La", "Sarchu", "Tanglang La"));
        t6.setRouteDetails(Arrays.asList(
                new RouteStop(1, "Atal Tunnel & Keylong", "75 km from Manali", "Engineering marvel cutting through Pir Panjal, entering cold Lahaul valley.", 1),
                new RouteStop(2, "Jispa", "22 km from Keylong", "Camping beside the gushing Bhaga river under starlit Himalayan sky.", 2),
                new RouteStop(3, "Baralacha La & Suraj Tal", "55 km from Jispa", "Crossing 4,890m pass with emerald green Suraj Tal high-altitude lake.", 3),
                new RouteStop(4, "Sarchu Camps", "30 km from Baralacha La", "Famous border tented camp settlement on Himachal-Ladakh border.", 4),
                new RouteStop(5, "Gata Loops & Tanglang La", "110 km from Sarchu", "21 hairpin bends climbing to the second-highest motorable pass (5,328m).", 5),
                new RouteStop(6, "Leh Citadel & Shanti Stupa", "70 km from Tanglang La", "Stunning panoramic sunset over Leh city and Indus valley.", 6)
        ));
        list.add(t6);

        // 7. Golden Triangle Heritage Circuit
        TripResponse t7 = new TripResponse();
        t7.setId(7L);
        t7.setUserId(2L);
        t7.setAuthorName("Aarav Sharma");
        t7.setAuthorAvatar("https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400");
        t7.setTitle("Golden Triangle Heritage & Palaces Circuit");
        t7.setStartingLocation("New Delhi");
        t7.setDestination("Jaipur");
        t7.setDuration(5);
        t7.setTravellerCount(2);
        t7.setCategory("Historical");
        t7.setTransportType("Car");
        t7.setDescription("A culturally rich historical route connecting the Mughal splendors of Delhi and Agra with the royal Rajput forts of Jaipur.");
        t7.setTotalCost(22000.0);
        t7.setCostPerPerson(11000.0);
        t7.setTransportCost(7500.0);
        t7.setAccommodationCost(8000.0);
        t7.setFoodCost(4500.0);
        t7.setActivitiesCost(2000.0);
        t7.setStatus("PUBLISHED");
        t7.setBestMoments("Catching first morning sunlight gleaming on the white marble dome of the Taj Mahal.");
        t7.setProblemsFaced("Traffic bottlenecks on the old Agra-Jaipur highway. Take the new expressway sections.");
        t7.setThingsToAvoid("Avoid uncertified guides outside monuments; hire official ASI approved guides.");
        t7.setTravelTips("Visit Taj Mahal at sunrise for fewer crowds and pleasant morning temperatures.");
        t7.setBestTimeToVisit("October to March");
        t7.setCoverImageUrl("https://images.unsplash.com/photo-1524492412937-b28074a5d7da?w=800");
        t7.setLikesCount(76);
        t7.setIsLiked(false);
        t7.setIsSaved(false);
        t7.setIntermediateStops(Arrays.asList("Agra", "Fatehpur Sikri", "Abhaneri", "Amber Fort"));
        t7.setRouteDetails(Arrays.asList(
                new RouteStop(1, "Agra & Taj Mahal", "210 km from Delhi", "Sunrise at the Taj Mahal, Agra Fort, and marble inlay craft studios.", 1),
                new RouteStop(2, "Fatehpur Sikri", "36 km from Agra", "Emperor Akbar's UNESCO red sandstone ghost capital and Buland Darwaza.", 2),
                new RouteStop(3, "Abhaneri Chand Baori", "95 km from Fatehpur Sikri", "1,200-year-old geometric stepwell with 3,500 symmetrical narrow steps.", 3),
                new RouteStop(4, "Amber Fort & Hawa Mahal", "90 km from Abhaneri", "Grand hilltop fort overlooking Maota Lake, followed by Jaipur Pink City.", 4)
        ));
        list.add(t7);

        // 8. Coorg Coffee Hills & Waterfalls Trail
        TripResponse t8 = new TripResponse();
        t8.setId(8L);
        t8.setUserId(3L);
        t8.setAuthorName("Priya Patel");
        t8.setAuthorAvatar("https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400");
        t8.setTitle("Coorg Coffee Hills & Waterfalls Trail");
        t8.setStartingLocation("Bangalore");
        t8.setDestination("Madikeri");
        t8.setDuration(3);
        t8.setTravellerCount(2);
        t8.setCategory("Nature");
        t8.setTransportType("Car");
        t8.setDescription("A rejuvenating escape into the Scotland of India, driving through mist-covered Western Ghats, aromatic coffee estates, and cascading waterfalls.");
        t8.setTotalCost(14000.0);
        t8.setCostPerPerson(7000.0);
        t8.setTransportCost(4500.0);
        t8.setAccommodationCost(5000.0);
        t8.setFoodCost(3000.0);
        t8.setActivitiesCost(1500.0);
        t8.setStatus("PUBLISHED");
        t8.setBestMoments("Sipping freshly brewed plantation coffee in the morning mist at our estate homestay.");
        t8.setProblemsFaced("Leeches during monsoon trekking to Abbey Falls. Carry salt or eucalyptus spray.");
        t8.setThingsToAvoid("Avoid driving after heavy downpours due to sudden fog on ghat bends.");
        t8.setTravelTips("Buy authentic spices (cardamom, black pepper) directly from estate growers in Kushalnagar.");
        t8.setBestTimeToVisit("September to March");
        t8.setCoverImageUrl("https://images.unsplash.com/photo-1596176530529-78163a4f7af2?w=800");
        t8.setLikesCount(61);
        t8.setIsLiked(false);
        t8.setIsSaved(false);
        t8.setIntermediateStops(Arrays.asList("Mysore Palace", "Bylakuppe", "Abbey Falls", "Raja's Seat"));
        t8.setRouteDetails(Arrays.asList(
                new RouteStop(1, "Mysore Palace", "145 km from Bangalore", "Grand royal architecture, illuminated evening palace, and historic Chamundi Hills.", 1),
                new RouteStop(2, "Namdroling Golden Temple (Bylakuppe)", "80 km from Mysore", "Largest Tibetan monastery in South India with 40ft golden Buddha statues.", 2),
                new RouteStop(3, "Abbey Falls & Coffee Estate", "42 km from Bylakuppe", "Roaring waterfall hidden inside aromatic Arabica coffee & spice estates.", 2),
                new RouteStop(4, "Madikeri Raja's Seat", "8 km from Abbey Falls", "Sunset point of Kodagu kings with panoramic rolling green valleys.", 3)
        ));
        list.add(t8);

        return list;
    }

    public static List<TripResponse> getPopularTrips() {
        List<TripResponse> trips = getSampleTrips();
        trips.sort((a, b) -> Integer.compare(b.getLikesCount(), a.getLikesCount()));
        return trips;
    }

    public static List<TripResponse> getBudgetTrips(double maxBudget) {
        List<TripResponse> results = new ArrayList<>();
        for (TripResponse t : getSampleTrips()) {
            if (t.getCostPerPerson() != null && t.getCostPerPerson() <= maxBudget) {
                results.add(t);
            }
        }
        return results;
    }

    public static List<TripResponse> filterTrips(String category, String transport, Double maxBudget) {
        List<TripResponse> results = new ArrayList<>();
        for (TripResponse t : getSampleTrips()) {
            boolean match = true;
            if (category != null && !category.equalsIgnoreCase("All") && !category.equalsIgnoreCase(t.getCategory())) {
                match = false;
            }
            if (transport != null && !transport.equalsIgnoreCase("All") && !transport.equalsIgnoreCase(t.getTransportType())) {
                match = false;
            }
            if (maxBudget != null && t.getCostPerPerson() != null && t.getCostPerPerson() > maxBudget) {
                match = false;
            }
            if (match) {
                results.add(t);
            }
        }
        return results;
    }

    public static List<TripResponse> searchTrips(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getSampleTrips();
        }
        String q = query.toLowerCase().trim();
        List<TripResponse> results = new ArrayList<>();
        for (TripResponse t : getSampleTrips()) {
            if ((t.getTitle() != null && t.getTitle().toLowerCase().contains(q)) ||
                (t.getDestination() != null && t.getDestination().toLowerCase().contains(q)) ||
                (t.getStartingLocation() != null && t.getStartingLocation().toLowerCase().contains(q)) ||
                (t.getCategory() != null && t.getCategory().toLowerCase().contains(q))) {
                results.add(t);
            }
        }
        return results;
    }

    public static List<CommentResponse> getSampleComments(Long tripId) {
        List<CommentResponse> comments = new ArrayList<>();
        long tid = tripId != null ? tripId : 1L;

        if (tid == 1L) {
            // Spiti Valley
            comments.add(new CommentResponse(101L, tid, 2L, "Aarav Sharma",
                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
                    "We had authentic steaming Thukpa and hot butter tea at a small café near Kaza monastery. The ginger honey tea and fresh tingmo buns were a lifesaver in the evening chill!",
                    "2 days ago"));
            comments.add(new CommentResponse(102L, tid, 3L, "Priya Patel",
                    "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400",
                    "Experienced light snowfall near Kunzum Pass even in late September. Roads were icy in the morning, temperature dropped to -1°C. Must try the local seabuckthorn tea in Tabo!",
                    "5 days ago"));
            comments.add(new CommentResponse(103L, tid, 1L, "Rohan Malhotra",
                    "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400",
                    "Try the hearty barley tsampa porridge at a homestay in Kibber. The weather was sunny during midday around 14°C, but biting cold winds picked up after 4 PM.",
                    "8 days ago"));
        } else if (tid == 2L) {
            // Meghalaya
            comments.add(new CommentResponse(201L, tid, 2L, "Aarav Sharma",
                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
                    "You must try authentic Khasi Jadoh (rice cooked in aromatic meat broth) and Dohneiiong (pork with black sesame paste) at Police Bazar, Shillong! Incredible earthy flavor.",
                    "3 days ago"));
            comments.add(new CommentResponse(202L, tid, 3L, "Priya Patel",
                    "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400",
                    "We had continuous heavy downpour and thick mist around Nohkalikai Falls. Temperatures hovered around 16°C. The local bamboo shoot curry and warm Pukhlein rice fritters were amazing.",
                    "6 days ago"));
            comments.add(new CommentResponse(203L, tid, 1L, "Rohan Malhotra",
                    "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400",
                    "Clear skies during our morning hike to the Double Decker root bridge, but afternoon brought dense fog. Stopped for wild honey and steaming ginger tea along the village steps.",
                    "10 days ago"));
        } else if (tid == 3L) {
            // South Goa
            comments.add(new CommentResponse(301L, tid, 3L, "Priya Patel",
                    "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400",
                    "Don't miss the multi-layered traditional Bebinca cake and authentic Goan Fish Thali with kingfish rava fry at the beach shacks in Palolem!",
                    "2 days ago"));
            comments.add(new CommentResponse(302L, tid, 2L, "Aarav Sharma",
                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
                    "Weather was warm and sunny around 31°C with refreshing sea breezes in the evening. Had fiery Prawn Balchao with warm poi bread right by the sunset point.",
                    "4 days ago"));
            comments.add(new CommentResponse(303L, tid, 1L, "Rohan Malhotra",
                    "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400",
                    "Calm sea and clear weather for kayaking into Cola lagoon. We tried fresh crab Xacuti at a local village home in Canacona — rich roasted coconut spices!",
                    "7 days ago"));
        } else if (tid == 4L) {
            // Munnar
            comments.add(new CommentResponse(401L, tid, 3L, "Priya Patel",
                    "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400",
                    "Munnar morning mist was surreal at 12°C. Nothing beats piping hot Appam with vegetable stew and fresh Cardamom tea straight from the plantation factory!",
                    "1 day ago"));
            comments.add(new CommentResponse(402L, tid, 2L, "Aarav Sharma",
                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
                    "Had traditional Kerala Parotta with spicy roast and Banana Fritters (Pazham Pori) near the Munnar market. Heavy evening showers made the tea hills vibrant green.",
                    "4 days ago"));
        } else if (tid == 5L) {
            // Jaisalmer
            comments.add(new CommentResponse(501L, tid, 1L, "Rohan Malhotra",
                    "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400",
                    "Ate the most authentic Dal Baati Churma with pure desi ghee inside Jaisalmer fort. The Ker Sangri desert bean curry is so unique!",
                    "2 days ago"));
            comments.add(new CommentResponse(502L, tid, 3L, "Priya Patel",
                    "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400",
                    "Scorching afternoon sun at 34°C followed by a chilly desert night at 11°C at Sam dunes. Loved sipping thick creamy Makhaniya Lassi near the fort gate.",
                    "5 days ago"));
        } else if (tid == 6L) {
            // Manali to Leh
            comments.add(new CommentResponse(601L, tid, 2L, "Aarav Sharma",
                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
                    "In Old Manali, you absolutely must try Siddu served hot with melting ghee and spicy walnut chutney! Perfect comfort food before the mountain drive.",
                    "2 days ago"));
            comments.add(new CommentResponse(602L, tid, 3L, "Priya Patel",
                    "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400",
                    "Encountered sudden hailstorm and cold winds at Baralacha La pass, temperature hit -3°C. In Leh main market, we ate comforting Skyu stew and steamed mutton momos.",
                    "4 days ago"));
            comments.add(new CommentResponse(603L, tid, 1L, "Rohan Malhotra",
                    "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400",
                    "Warmed up with salted Butter Tea (Gur Gur Chai) and fresh Khambir bread at a roadside dhaba in Keylong. Clear sunny skies at Tanglang La pass.",
                    "8 days ago"));
        } else if (tid == 8L) {
            // Coorg
            comments.add(new CommentResponse(801L, tid, 2L, "Aarav Sharma",
                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
                    "Coorg's iconic Pandi Curry (pork in dark kachampuli vinegar) with soft Akki Roti is mind-blowing! Followed it with freshly roasted estate filter coffee.",
                    "3 days ago"));
            comments.add(new CommentResponse(802L, tid, 3L, "Priya Patel",
                    "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400",
                    "Pleasant cool weather with light drizzle (19°C) around Abbey Falls. Tried Kadamputtu (steamed rice balls) with wild bamboo shoot curry for breakfast.",
                    "6 days ago"));
        } else {
            // Generic sample
            comments.add(new CommentResponse(901L, tid, 2L, "Aarav Sharma",
                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
                    "The local breakfast delicacies were fantastic and weather was cool and sunny throughout the trip.",
                    "3 days ago"));
        }

        return comments;
    }

    public static TripInsightsResponse getSampleTripInsights(Long tripId) {
        long tid = tripId != null ? tripId : 1L;
        List<FoodRecommendation> foods = new ArrayList<>();
        List<TravelerWeatherReport> reports = new ArrayList<>();

        if (tid == 1L) {
            // Spiti Valley
            SupportingComment c1 = new SupportingComment(101L, 2L, "Aarav Sharma",
                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
                    "We had authentic steaming Thukpa and hot butter tea at a small café near Kaza monastery. The ginger honey tea and fresh tingmo buns were a lifesaver in the evening chill!",
                    "2026-11-21T18:00:00", "2 days ago");
            SupportingComment c2 = new SupportingComment(102L, 3L, "Priya Patel",
                    "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400",
                    "Experienced light snowfall near Kunzum Pass even in late September. Roads were icy in the morning, temperature dropped to -1°C. Must try the local seabuckthorn tea in Tabo!",
                    "2026-11-18T14:30:00", "5 days ago");
            SupportingComment c3 = new SupportingComment(103L, 1L, "Rohan Malhotra",
                    "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400",
                    "Try the hearty barley tsampa porridge at a homestay in Kibber. The weather was sunny during midday around 14°C, but biting cold winds picked up after 4 PM.",
                    "2026-11-15T10:15:00", "8 days ago");

            foods.add(new FoodRecommendation("Thukpa", "Hearty Tibetan noodle soup in hot spiced broth", 1, Collections.singletonList(c1)));
            foods.add(new FoodRecommendation("Butter Tea", "Traditional Himalayan salted tea churned with yak butter", 1, Collections.singletonList(c1)));
            foods.add(new FoodRecommendation("Tingmo", "Steamed Tibetan flower-shaped yeast bread", 1, Collections.singletonList(c1)));
            foods.add(new FoodRecommendation("Tsampa", "Roasted barley flour porridge, staple Himalayan energizer", 1, Collections.singletonList(c3)));
            foods.add(new FoodRecommendation("Seabuckthorn Tea", "Tart vitamin-rich herbal tea brewed from wild Spiti berries", 1, Collections.singletonList(c2)));

            reports.add(new TravelerWeatherReport("Snowfall (-1°C)", "Experienced light snowfall near Kunzum Pass. Roads were icy in the morning, temperature dropped to -1°C.", "Kunzum Pass", c2));
            reports.add(new TravelerWeatherReport("Sunny (14°C, Cold Winds)", "Sunny during midday around 14°C, but biting cold winds picked up after 4 PM.", "Kibber", c3));
            reports.add(new TravelerWeatherReport("Evening Chill", "Hot tea was a lifesaver in the evening chill near Kaza monastery.", "Kaza", c1));

        } else if (tid == 2L) {
            // Meghalaya
            SupportingComment c1 = new SupportingComment(201L, 2L, "Aarav Sharma",
                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
                    "You must try authentic Khasi Jadoh (rice cooked in aromatic meat broth) and Dohneiiong (pork with black sesame paste) at Police Bazar, Shillong! Incredible earthy flavor.",
                    "2026-11-20T12:00:00", "3 days ago");
            SupportingComment c2 = new SupportingComment(202L, 3L, "Priya Patel",
                    "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400",
                    "We had continuous heavy downpour and thick mist around Nohkalikai Falls. Temperatures hovered around 16°C. The local bamboo shoot curry and warm Pukhlein rice fritters were amazing.",
                    "2026-11-17T16:00:00", "6 days ago");
            SupportingComment c3 = new SupportingComment(203L, 1L, "Rohan Malhotra",
                    "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400",
                    "Clear skies during our morning hike to the Double Decker root bridge, but afternoon brought dense fog. Stopped for wild honey and steaming ginger tea along the village steps.",
                    "2026-11-13T09:00:00", "10 days ago");

            foods.add(new FoodRecommendation("Jadoh", "Fragrant Khasi rice dish cooked with traditional wild herb broth", 1, Collections.singletonList(c1)));
            foods.add(new FoodRecommendation("Dohneiiong", "Tender pork curry richly seasoned with black sesame paste", 1, Collections.singletonList(c1)));
            foods.add(new FoodRecommendation("Pukhlein", "Sweet crispy Khasi rice flour and jaggery fritters", 1, Collections.singletonList(c2)));
            foods.add(new FoodRecommendation("Bamboo Shoot Curry", "Tender fermented mountain bamboo shoots", 1, Collections.singletonList(c2)));

            reports.add(new TravelerWeatherReport("Heavy Downpour & Mist (16°C)", "Continuous heavy downpour and thick mist around Nohkalikai Falls (16°C).", "Cherrapunji", c2));
            reports.add(new TravelerWeatherReport("Dense Afternoon Fog", "Clear skies morning hike, but afternoon brought dense fog around root bridges.", "Nongriat", c3));

        } else if (tid == 3L) {
            // South Goa
            SupportingComment c1 = new SupportingComment(301L, 3L, "Priya Patel",
                    "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400",
                    "Don't miss the multi-layered traditional Bebinca cake and authentic Goan Fish Thali with kingfish rava fry at the beach shacks in Palolem!",
                    "2026-11-21T13:00:00", "2 days ago");
            SupportingComment c2 = new SupportingComment(302L, 2L, "Aarav Sharma",
                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
                    "Weather was warm and sunny around 31°C with refreshing sea breezes in the evening. Had fiery Prawn Balchao with warm poi bread right by the sunset point.",
                    "2026-11-19T17:30:00", "4 days ago");
            SupportingComment c3 = new SupportingComment(303L, 1L, "Rohan Malhotra",
                    "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400",
                    "Calm sea and clear weather for kayaking into Cola lagoon. We tried fresh crab Xacuti at a local village home in Canacona — rich roasted coconut spices!",
                    "2026-11-16T11:00:00", "7 days ago");

            foods.add(new FoodRecommendation("Bebinca", "Decadent 7-layered Goan coconut milk pudding dessert", 1, Collections.singletonList(c1)));
            foods.add(new FoodRecommendation("Fish Thali", "Coastal kingfish rava fry with kadi, solkadi, and rice", 1, Collections.singletonList(c1)));
            foods.add(new FoodRecommendation("Prawn Balchao", "Spicy and tangy pickled prawn specialty served with poi", 1, Collections.singletonList(c2)));
            foods.add(new FoodRecommendation("Crab Xacuti", "Aromatic Goan curry made with roasted spices and grated coconut", 1, Collections.singletonList(c3)));

            reports.add(new TravelerWeatherReport("Warm & Sunny (31°C)", "Warm and sunny around 31°C with refreshing evening sea breezes at Palolem.", "Palolem Beach", c2));
            reports.add(new TravelerWeatherReport("Calm Sea & Clear Skies", "Calm sea and clear weather for kayaking into Cola lagoon.", "Cola Beach", c3));

        } else if (tid == 6L) {
            // Manali to Leh
            SupportingComment c1 = new SupportingComment(601L, 2L, "Aarav Sharma",
                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
                    "In Old Manali, you absolutely must try Siddu served hot with melting ghee and spicy walnut chutney! Perfect comfort food before the mountain drive.",
                    "2026-11-21T11:00:00", "2 days ago");
            SupportingComment c2 = new SupportingComment(602L, 3L, "Priya Patel",
                    "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400",
                    "Encountered sudden hailstorm and cold winds at Baralacha La pass, temperature hit -3°C. In Leh main market, we ate comforting Skyu stew and steamed mutton momos.",
                    "2026-11-19T15:00:00", "4 days ago");
            SupportingComment c3 = new SupportingComment(603L, 1L, "Rohan Malhotra",
                    "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400",
                    "Warmed up with salted Butter Tea (Gur Gur Chai) and fresh Khambir bread at a roadside dhaba in Keylong. Clear sunny skies at Tanglang La pass.",
                    "2026-11-15T08:30:00", "8 days ago");

            foods.add(new FoodRecommendation("Siddu", "Traditional steamed wheat pocket stuffed with spiced poppy seeds and nuts", 1, Collections.singletonList(c1)));
            foods.add(new FoodRecommendation("Skyu", "Hearty traditional Ladakhi thumb-pressed pasta stew with root vegetables", 1, Collections.singletonList(c2)));
            foods.add(new FoodRecommendation("Khambir", "Thick crusty Ladakhi whole-wheat sourdough bread", 1, Collections.singletonList(c3)));
            foods.add(new FoodRecommendation("Momos", "Steamed Himalayan dumplings with spicy red chilli sauce", 1, Collections.singletonList(c2)));

            reports.add(new TravelerWeatherReport("Hailstorm & Sub-zero (-3°C)", "Sudden hailstorm and freezing cold winds at Baralacha La pass (-3°C).", "Baralacha La", c2));
            reports.add(new TravelerWeatherReport("Clear Sunny High Altitude", "Clear sunny skies at Tanglang La pass.", "Tanglang La", c3));

        } else if (tid == 8L) {
            // Coorg
            SupportingComment c1 = new SupportingComment(801L, 2L, "Aarav Sharma",
                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
                    "Coorg's iconic Pandi Curry (pork in dark kachampuli vinegar) with soft Akki Roti is mind-blowing! Followed it with freshly roasted estate filter coffee.",
                    "2026-11-20T19:00:00", "3 days ago");
            SupportingComment c2 = new SupportingComment(802L, 3L, "Priya Patel",
                    "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400",
                    "Pleasant cool weather with light drizzle (19°C) around Abbey Falls. Tried Kadamputtu (steamed rice balls) with wild bamboo shoot curry for breakfast.",
                    "2026-11-17T09:30:00", "6 days ago");

            foods.add(new FoodRecommendation("Pandi Curry", "Iconic Kodava curry cooked in dark wild garcinia vinegar", 1, Collections.singletonList(c1)));
            foods.add(new FoodRecommendation("Akki Roti", "Pan-roasted rice flour flatbread with cumin and coriander", 1, Collections.singletonList(c1)));
            foods.add(new FoodRecommendation("Kadamputtu", "Delicate steamed rice dumplings traditionally eaten with spicy curry", 1, Collections.singletonList(c2)));
            foods.add(new FoodRecommendation("Estate Filter Coffee", "Freshly roasted single-estate Arabica brew", 1, Collections.singletonList(c1)));

            reports.add(new TravelerWeatherReport("Cool with Light Drizzle (19°C)", "Pleasant cool weather with light drizzle (19°C) around Abbey Falls.", "Madikeri", c2));

        } else {
            // Default sample
            SupportingComment c1 = new SupportingComment(901L, 2L, "Aarav Sharma",
                    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
                    "The local breakfast delicacies were fantastic and weather was cool and sunny throughout the trip.",
                    "2026-11-20T10:00:00", "3 days ago");
            foods.add(new FoodRecommendation("Local Breakfast Special", "Freshly prepared morning specialty", 1, Collections.singletonList(c1)));
            reports.add(new TravelerWeatherReport("Cool & Sunny", "Pleasant weather with clear sunny skies.", "Destination", c1));
        }

        return new TripInsightsResponse(tid, foods, reports);
    }

    public static LiveForecastResponse getSampleLiveForecast(Long tripId, String destination) {
        String dest = (destination != null && !destination.trim().isEmpty()) ? destination : "Kaza";
        LiveForecastResponse resp = new LiveForecastResponse();
        resp.setAvailable(true);
        resp.setMessage("Live forecast via WeatherAPI.com");
        resp.setLocationName(dest);

        // Populate location-appropriate conditions
        String destLower = dest.toLowerCase();
        if (destLower.contains("kaza") || destLower.contains("spiti") || destLower.contains("leh") || destLower.contains("ladakh")) {
            resp.setTempC(4.0);
            resp.setTempF(39.2);
            resp.setConditionText("Partly cloudy & cold");
            resp.setConditionIcon("https://cdn.weatherapi.com/weather/64x64/day/116.png");
            resp.setHighTempC(8.0);
            resp.setLowTempC(-2.0);
            resp.setHumidity(42);
            resp.setWindKph(18.5);
            resp.setFeelsLikeC(1.0);

            List<ForecastDay> days = new ArrayList<>();
            days.add(new ForecastDay("Today", "Today", 4.0, -2.0, 8.0, "Partly cloudy", "https://cdn.weatherapi.com/weather/64x64/day/116.png", 10));
            days.add(new ForecastDay("Tomorrow", "Tue", 3.0, -3.0, 7.0, "Sunny intervals", "https://cdn.weatherapi.com/weather/64x64/day/113.png", 5));
            days.add(new ForecastDay("Day After", "Wed", 1.0, -5.0, 5.0, "Light snow flurries", "https://cdn.weatherapi.com/weather/64x64/day/326.png", 65));
            resp.setForecastDays(days);
        } else if (destLower.contains("goa") || destLower.contains("palolem")) {
            resp.setTempC(30.0);
            resp.setTempF(86.0);
            resp.setConditionText("Sunny with ocean breeze");
            resp.setConditionIcon("https://cdn.weatherapi.com/weather/64x64/day/113.png");
            resp.setHighTempC(33.0);
            resp.setLowTempC(24.0);
            resp.setHumidity(70);
            resp.setWindKph(14.0);
            resp.setFeelsLikeC(33.0);

            List<ForecastDay> days = new ArrayList<>();
            days.add(new ForecastDay("Today", "Today", 30.0, 24.0, 33.0, "Sunny", "https://cdn.weatherapi.com/weather/64x64/day/113.png", 5));
            days.add(new ForecastDay("Tomorrow", "Tue", 29.5, 23.5, 32.0, "Mostly sunny", "https://cdn.weatherapi.com/weather/64x64/day/113.png", 10));
            days.add(new ForecastDay("Day After", "Wed", 29.0, 24.0, 32.5, "Partly cloudy", "https://cdn.weatherapi.com/weather/64x64/day/116.png", 15));
            resp.setForecastDays(days);
        } else {
            // General pleasant weather
            resp.setTempC(21.0);
            resp.setTempF(69.8);
            resp.setConditionText("Pleasant & Clear");
            resp.setConditionIcon("https://cdn.weatherapi.com/weather/64x64/day/113.png");
            resp.setHighTempC(24.0);
            resp.setLowTempC(14.0);
            resp.setHumidity(58);
            resp.setWindKph(12.0);
            resp.setFeelsLikeC(21.0);

            List<ForecastDay> days = new ArrayList<>();
            days.add(new ForecastDay("Today", "Today", 21.0, 14.0, 24.0, "Clear", "https://cdn.weatherapi.com/weather/64x64/day/113.png", 10));
            days.add(new ForecastDay("Tomorrow", "Tue", 22.0, 15.0, 25.0, "Partly cloudy", "https://cdn.weatherapi.com/weather/64x64/day/116.png", 20));
            days.add(new ForecastDay("Day After", "Wed", 20.0, 13.0, 23.0, "Light rain chance", "https://cdn.weatherapi.com/weather/64x64/day/176.png", 40));
            resp.setForecastDays(days);
        }

        return resp;
    }
}

