package com.triptales.backend.services;

import com.triptales.backend.dto.LiveForecastResponse;
import com.triptales.backend.dto.TripInsightsResponse;
import com.triptales.backend.dto.TripResponse;
import com.triptales.backend.entities.*;
import com.triptales.backend.repositories.*;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class TripService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final LikeRepository likeRepository;
    private final SavedTripRepository savedTripRepository;
    private final CommentRepository commentRepository;
    private final TripRouteRepository tripRouteRepository;
    private final PasswordEncoder passwordEncoder;
    private final InsightExtractionService insightExtractionService;
    private final WeatherApiService weatherApiService;

    public TripService(TripRepository tripRepository,
                       UserRepository userRepository,
                       LikeRepository likeRepository,
                       SavedTripRepository savedTripRepository,
                       CommentRepository commentRepository,
                       TripRouteRepository tripRouteRepository,
                       PasswordEncoder passwordEncoder,
                       InsightExtractionService insightExtractionService,
                       WeatherApiService weatherApiService) {
        this.tripRepository = tripRepository;
        this.userRepository = userRepository;
        this.likeRepository = likeRepository;
        this.savedTripRepository = savedTripRepository;
        this.commentRepository = commentRepository;
        this.tripRouteRepository = tripRouteRepository;
        this.passwordEncoder = passwordEncoder;
        this.insightExtractionService = insightExtractionService;
        this.weatherApiService = weatherApiService;
    }

    public List<TripResponse> getAllTrips(Long currentUserId) {
        return tripRepository.findByStatusOrderByCreatedAtDesc(Trip.Status.PUBLISHED)
                .stream()
                .map(t -> mapToResponse(t, currentUserId))
                .collect(Collectors.toList());
    }

    public List<TripResponse> getPopularTrips(Long currentUserId) {
        return tripRepository.findByStatusOrderByLikesCountDesc(Trip.Status.PUBLISHED)
                .stream()
                .limit(10)
                .map(t -> mapToResponse(t, currentUserId))
                .collect(Collectors.toList());
    }

    public List<TripResponse> getBudgetTrips(BigDecimal maxBudget, Long currentUserId) {
        BigDecimal budget = (maxBudget != null) ? maxBudget : BigDecimal.valueOf(10000);
        return tripRepository.findByStatusAndCostPerPersonLessThanEqualOrderByCostPerPersonAsc(Trip.Status.PUBLISHED, budget)
                .stream()
                .limit(10)
                .map(t -> mapToResponse(t, currentUserId))
                .collect(Collectors.toList());
    }

    public List<TripResponse> searchTrips(String query, Long currentUserId) {
        if (query == null || query.trim().isEmpty()) {
            return getAllTrips(currentUserId);
        }
        return tripRepository.searchTrips(query.trim())
                .stream()
                .map(t -> mapToResponse(t, currentUserId))
                .collect(Collectors.toList());
    }

    public List<TripResponse> filterTrips(String category,
                                         String transportType,
                                         BigDecimal maxBudget,
                                         Integer minDuration,
                                         Integer maxDuration,
                                         Long currentUserId) {
        String cat = (category != null && !category.equalsIgnoreCase("All")) ? category : null;
        String trans = (transportType != null && !transportType.equalsIgnoreCase("All")) ? transportType : null;

        return tripRepository.filterTrips(cat, trans, maxBudget, minDuration, maxDuration)
                .stream()
                .map(t -> mapToResponse(t, currentUserId))
                .collect(Collectors.toList());
    }

    public TripResponse getTripById(Long id, Long currentUserId) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found with id: " + id));
        return mapToResponse(trip, currentUserId);
    }

    @Transactional
    public com.triptales.backend.dto.LikeResponse likeTrip(Long userId, Long tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found with id: " + tripId));

        if (!likeRepository.existsByUserIdAndTripId(userId, tripId)) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
            Like like = new Like(trip, user);
            likeRepository.save(like);

            trip.setLikesCount(trip.getLikesCount() + 1);
            tripRepository.save(trip);
        }

        return new com.triptales.backend.dto.LikeResponse(true, trip.getLikesCount());
    }

    @Transactional
    public com.triptales.backend.dto.LikeResponse unlikeTrip(Long userId, Long tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found with id: " + tripId));

        if (likeRepository.existsByUserIdAndTripId(userId, tripId)) {
            likeRepository.deleteByUserIdAndTripId(userId, tripId);
            trip.setLikesCount(Math.max(0, trip.getLikesCount() - 1));
            tripRepository.save(trip);
        }

        return new com.triptales.backend.dto.LikeResponse(false, trip.getLikesCount());
    }

    public List<com.triptales.backend.dto.CommentResponse> getComments(Long tripId) {
        return commentRepository.findByTripIdOrderByCreatedAtDesc(tripId)
                .stream()
                .map(c -> new com.triptales.backend.dto.CommentResponse(
                        c.getId(),
                        tripId,
                        c.getUser().getId(),
                        c.getUser().getFullName(),
                        c.getUser().getProfileImageUrl(),
                        c.getContent(),
                        c.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public com.triptales.backend.dto.CommentResponse addComment(Long userId, Long tripId, String content) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found with id: " + tripId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Comment comment = new Comment(trip, user, content.trim());
        Comment saved = commentRepository.save(comment);

        // Extract structured insights (local food and weather observations) from comment
        try {
            insightExtractionService.processComment(saved);
        } catch (Exception e) {
            // Non-blocking for comment creation
        }

        return new com.triptales.backend.dto.CommentResponse(
                saved.getId(),
                tripId,
                user.getId(),
                user.getFullName(),
                user.getProfileImageUrl(),
                saved.getContent(),
                saved.getCreatedAt()
        );
    }

    public TripInsightsResponse getTripInsights(Long tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found with id: " + tripId));
        return insightExtractionService.getInsightsForTrip(tripId);
    }

    public LiveForecastResponse getLiveForecast(Long tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found with id: " + tripId));
        return weatherApiService.getLiveForecastForTrip(trip);
    }

    @Transactional
    public com.triptales.backend.dto.ApiResponse saveTrip(Long userId, Long tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found with id: " + tripId));

        if (!savedTripRepository.existsByUserIdAndTripId(userId, tripId)) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
            SavedTrip saved = new SavedTrip(user, trip);
            savedTripRepository.save(saved);
        }
        return new com.triptales.backend.dto.ApiResponse(true, "Trip bookmarked successfully");
    }

    @Transactional
    public com.triptales.backend.dto.ApiResponse unsaveTrip(Long userId, Long tripId) {
        savedTripRepository.deleteByUserIdAndTripId(userId, tripId);
        return new com.triptales.backend.dto.ApiResponse(true, "Bookmark removed");
    }

    public List<TripResponse> getSavedTrips(Long userId) {
        return savedTripRepository.findByUserIdOrderBySavedAtDesc(userId)
                .stream()
                .map(st -> mapToResponse(st.getTrip(), userId))
                .collect(Collectors.toList());
    }

    @Transactional
    public TripResponse createTrip(Long userId, com.triptales.backend.dto.CreateTripRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        // 1. Calculate Expenses Automatically
        BigDecimal transport = request.getTransportExpense();
        BigDecimal stay = request.getAccommodationExpense();
        BigDecimal food = request.getFoodExpense();
        BigDecimal tickets = request.getTicketsExpense();
        BigDecimal activities = request.getActivitiesExpense();
        BigDecimal shopping = request.getShoppingExpense();
        BigDecimal other = request.getOtherExpense();

        BigDecimal total = transport.add(stay).add(food).add(tickets).add(activities).add(shopping).add(other);

        int travellers = Math.max(1, request.getTravellerCount() != null ? request.getTravellerCount() : 1);
        BigDecimal costPerPerson = total.divide(BigDecimal.valueOf(travellers), 2, java.math.RoundingMode.HALF_UP);

        // 2. Set default cover photo if none supplied
        String cover = request.getCoverImageUrl();
        if (cover == null || cover.trim().isEmpty()) {
            cover = getDefaultCoverForCategory(request.getCategory());
        }

        // 3. Create Trip Entity
        Trip trip = new Trip();
        trip.setUser(user);
        trip.setTitle(request.getTitle().trim());
        trip.setStartingLocation(request.getStartingLocation().trim());
        trip.setDestination(request.getDestination().trim());
        trip.setStartDate(request.getStartDate() != null ? request.getStartDate() : LocalDate.now());
        trip.setEndDate(request.getEndDate());
        trip.setDuration(request.getDuration() != null ? request.getDuration() : 1);
        trip.setTravellerCount(travellers);
        trip.setCategory(request.getCategory().trim());
        trip.setTransportType(request.getTransportType().trim());
        trip.setDescription(request.getDescription());
        trip.setTotalCost(total);
        trip.setCostPerPerson(costPerPerson);
        trip.setStatus("DRAFT".equalsIgnoreCase(request.getStatus()) ? Trip.Status.DRAFT : Trip.Status.PUBLISHED);
        trip.setBestMoments(request.getBestMoments());
        trip.setProblemsFaced(request.getProblemsFaced());
        trip.setThingsToAvoid(request.getThingsToAvoid());
        trip.setTravelTips(request.getTravelTips());
        trip.setBestTimeToVisit(request.getBestTimeToVisit());
        trip.setCoverImageUrl(cover);
        trip.setLikesCount(0);

        // 4. Save Expense Entity attached to trip
        Expense exp = new Expense();
        exp.setTrip(trip);
        exp.setTransportCost(transport);
        exp.setAccommodationCost(stay);
        exp.setFoodCost(food);
        exp.setTicketsCost(tickets);
        exp.setActivitiesCost(activities);
        exp.setShoppingCost(shopping);
        exp.setOtherCost(other);
        exp.setTotalCost(total);
        exp.setCostPerPerson(costPerPerson);
        trip.setExpense(exp);

        Trip savedTrip = tripRepository.save(trip);

        // 5. Save Route Stops
        List<String> stops = request.getIntermediateStops();
        if (stops != null) {
            for (int i = 0; i < stops.size(); i++) {
                String stopName = stops.get(i).trim();
                if (!stopName.isEmpty()) {
                    TripRoute route = new TripRoute();
                    route.setTrip(savedTrip);
                    route.setStopOrder(i + 1);
                    route.setLocationName(stopName);
                    tripRouteRepository.save(route);
                }
            }
        }

        return mapToResponse(savedTrip, userId);
    }

    private String getDefaultCoverForCategory(String category) {
        if (category == null) return "https://images.unsplash.com/photo-1488646953014-85cb44e25828?w=800";
        switch (category.toLowerCase()) {
            case "beach":
                return "https://images.unsplash.com/photo-1512343879784-a960bf40e7f2?w=800";
            case "trekking":
                return "https://images.unsplash.com/photo-1551632811-561732d1e306?w=800";
            case "nature":
                return "https://images.unsplash.com/photo-1596176530529-78163a4f7af2?w=800";
            case "historical":
                return "https://images.unsplash.com/photo-1577083552431-6e5fd01aa342?w=800";
            case "road trips":
                return "https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=800";
            case "wildlife":
                return "https://images.unsplash.com/photo-1561731216-c3a4d99437d5?w=800";
            case "religious":
                return "https://images.unsplash.com/photo-1561361513-2d000a50f0dc?w=800";
            default:
                return "https://images.unsplash.com/photo-1626621341517-bbf3d9990a23?w=800";
        }
    }

    private TripResponse mapToResponse(Trip trip, Long currentUserId) {
        TripResponse res = new TripResponse();
        res.setId(trip.getId());
        res.setUserId(trip.getUser().getId());
        res.setAuthorName(trip.getUser().getFullName());
        res.setAuthorAvatar(trip.getUser().getProfileImageUrl());
        res.setTitle(trip.getTitle());
        res.setStartingLocation(trip.getStartingLocation());
        res.setDestination(trip.getDestination());
        res.setStartDate(trip.getStartDate());
        res.setEndDate(trip.getEndDate());
        res.setDuration(trip.getDuration());
        res.setTravellerCount(trip.getTravellerCount());
        res.setCategory(trip.getCategory());
        res.setTransportType(trip.getTransportType());
        res.setDescription(trip.getDescription());
        res.setTotalCost(trip.getTotalCost());
        res.setCostPerPerson(trip.getCostPerPerson());
        res.setStatus(trip.getStatus().name());
        res.setBestMoments(trip.getBestMoments());
        res.setProblemsFaced(trip.getProblemsFaced());
        res.setThingsToAvoid(trip.getThingsToAvoid());
        res.setTravelTips(trip.getTravelTips());
        res.setBestTimeToVisit(trip.getBestTimeToVisit());
        res.setCoverImageUrl(trip.getCoverImageUrl());
        res.setLikesCount(trip.getLikesCount());
        res.setCreatedAt(trip.getCreatedAt());

        if (currentUserId != null) {
            res.setIsLiked(likeRepository.existsByUserIdAndTripId(currentUserId, trip.getId()));
            res.setIsSaved(savedTripRepository.existsByUserIdAndTripId(currentUserId, trip.getId()));
        }

        List<TripRoute> routes = tripRouteRepository.findByTripIdOrderByStopOrderAsc(trip.getId());
        if (routes != null && !routes.isEmpty()) {
            res.setIntermediateStops(routes.stream().map(TripRoute::getLocationName).collect(Collectors.toList()));
        }

        if (trip.getExpense() != null) {
            res.setTransportCost(trip.getExpense().getTransportCost());
            res.setAccommodationCost(trip.getExpense().getAccommodationCost());
            res.setFoodCost(trip.getExpense().getFoodCost());
            BigDecimal actAndTickets = BigDecimal.ZERO;
            if (trip.getExpense().getActivitiesCost() != null) {
                actAndTickets = actAndTickets.add(trip.getExpense().getActivitiesCost());
            }
            if (trip.getExpense().getTicketsCost() != null) {
                actAndTickets = actAndTickets.add(trip.getExpense().getTicketsCost());
            }
            if (trip.getExpense().getOtherCost() != null) {
                actAndTickets = actAndTickets.add(trip.getExpense().getOtherCost());
            }
            res.setActivitiesCost(actAndTickets);
        }

        return res;
    }

    @PostConstruct
    @Transactional
    public void seedInitialTrips() {
        // Ensure All Demo Users
        User rohan = ensureDemoUser("explorer@triptales.com", "Rohan Malhotra", "password123",
                "Avid road-tripper, mountain lover, and landscape photographer.",
                "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400");

        User aarav = ensureDemoUser("aarav@triptales.com", "Aarav Sharma", "password123",
                "Solo backpacker, budget traveller, and mountain trekker.",
                "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400");

        User priya = ensureDemoUser("priya@triptales.com", "Priya Patel", "password123",
                "Wildlife enthusiast, road-tripper, and coastal explorer.",
                "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400");

        if (tripRepository.count() > 0) {
            return;
        }

        // 1. Spiti Valley (Adventure) - Rohan
        createTrip(rohan,
                "Spiti Valley High Altitude Expedition",
                "Shimla", "Kaza", 8, 4, "Adventure", "Car",
                "An unforgettable 8-day overland circuit passing through Kinnaur, Nako, Tabo, Dhankar, Kaza, and Kunzum Pass.",
                new BigDecimal("52000.00"), new BigDecimal("13000.00"),
                "Crossing the freezing Kunzum Pass and stargazing at Hikkim.",
                "Acute Mountain Sickness on day 3 at Tabo. Acclimatization is essential.",
                "Do not drive after dusk on treacherous cliff routes.",
                "Keep post-paid BSNL/Jio SIM and ample cash; ATMs are frequently dry.",
                "May to October",
                "https://images.unsplash.com/photo-1626621341517-bbf3d9990a23?w=800",
                64, List.of("Narkanda", "Sangla", "Nako", "Tabo", "Kaza", "Chandratal"));

        // 2. Meghalaya Living Root Bridges (Trekking) - Aarav
        createTrip(aarav,
                "Living Root Bridges & Crystal Clear Umngot",
                "Guwahati", "Cherrapunji", 5, 2, "Trekking", "Car",
                "Exploring the wettest place on Earth, descending 3,500 stairs to the Double Decker Root Bridge in Nongriat, and boating on Umngot River.",
                new BigDecimal("21000.00"), new BigDecimal("10500.00"),
                "Dipping into the natural blue pools of Rainbow Falls.",
                "Knee pain while ascending back from Nongriat. Trekking poles saved us.",
                "Avoid plastic dumping; villages are pristine and eco-conscious.",
                "Pack quick-dry clothing, water shoes, and raincoat.",
                "October to April",
                "https://images.unsplash.com/photo-1551632811-561732d1e306?w=800",
                48, List.of("Shillong", "Mawkdok Dympep", "Nongriat", "Dawki", "Mawlynnong"));

        // 3. South Goa Secret Beaches (Beach) - Priya
        createTrip(priya,
                "Serene Shores & Hidden Coves of South Goa",
                "Madgaon", "Palolem", 4, 2, "Beach", "Bike",
                "A laid-back tropical retreat hopping between butterfly beach, Cola beach lagoon, and peaceful sunset cliffs.",
                new BigDecimal("15000.00"), new BigDecimal("7500.00"),
                "Kayaking into the hidden lagoon at Cola Beach surrounded by palm hills.",
                "Renting an uninspected scooter with low tire pressure.",
                "Avoid crowded commercial shacks in Baga and Calangute if seeking peace.",
                "Rent a reliable 125cc scooter for navigating narrow scenic coastal roads.",
                "November to February",
                "https://images.unsplash.com/photo-1512343879784-a960bf40e7f2?w=800",
                92, List.of("Cavelossim", "Agonda", "Cola Beach", "Palolem"));

        // 4. Munnar Tea Hills (Nature) - Rohan
        createTrip(rohan,
                "Emerald Valleys & Misty Peaks of Munnar",
                "Kochi", "Munnar", 3, 3, "Nature", "Car",
                "Winding through lush rolling tea plantations, spice gardens, and cascading waterfalls in the Western Ghats.",
                new BigDecimal("18000.00"), new BigDecimal("6000.00"),
                "Watching early morning sunrise mist roll over Lockhart Gap.",
                "Hairpin bend motion sickness; carry ginger candies.",
                "Don't plucking leaves in private estate plantations.",
                "Taste authentic hot Kerala chai and local banana fritters at roadside stalls.",
                "September to March",
                "https://images.unsplash.com/photo-1596176530529-78163a4f7af2?w=800",
                37, List.of("Aluva", "Cheeyappara Falls", "Valara Falls", "Munnar Town"));

        // 5. Golden City of Jaisalmer (Historical) - Aarav
        createTrip(aarav,
                "Desert Forts & Starlit Dunes of Jaisalmer",
                "Jodhpur", "Jaisalmer", 4, 2, "Historical", "Train",
                "Stepping into a living sandstone citadel, exploring havelis, and riding camels into the Thar Desert dunes.",
                new BigDecimal("16000.00"), new BigDecimal("8000.00"),
                "Folk music performance around the bonfire under the starry desert sky.",
                "Aggressive vendors at Gadisar Lake.",
                "Do not book desert camps through unverified street touts.",
                "Book desert safari with reputable local camp providers in Sam or Khuri.",
                "October to March",
                "https://images.unsplash.com/photo-1577083552431-6e5fd01aa342?w=800",
                53, List.of("Pokhran", "Kuldhara", "Sam Sand Dunes", "Jaisalmer Fort"));

        // 6. Manali to Leh Ladakh (Road Trips) - Rohan
        createTrip(rohan,
                "Manali to Leh Ladakh Trans-Himalayan Highway",
                "Manali", "Leh", 9, 4, "Road trips", "Car",
                "The ultimate bucket-list road trip across 5 high-altitude Himalayan passes, crossing crystal lakes, cold deserts, and ancient Buddhist gompas.",
                new BigDecimal("68000.00"), new BigDecimal("17000.00"),
                "Standing atop Tanglang La at 5,328 meters watching prayer flags flutter against snow peaks.",
                "AMS headache at Sarchu (4,290m). Carry Diamox, camphor tabs, and hydrate constantly.",
                "Do not rush the ascent; take mandatory night halts at Keylong or Jispa for acclimatization.",
                "Carry two spare tyres, Jerry cans for extra fuel, and downloaded offline Google Maps.",
                "June to September",
                "https://images.unsplash.com/photo-1581793745862-99fde7fa73d2?w=800",
                118, List.of("Atal Tunnel", "Keylong", "Jispa", "Baralacha La", "Sarchu", "Tanglang La"));

        // 7. Golden Triangle Heritage & Palaces Circuit (Historical) - Aarav
        createTrip(aarav,
                "Golden Triangle Heritage & Palaces Circuit",
                "New Delhi", "Jaipur", 5, 2, "Historical", "Car",
                "A culturally rich historical route connecting the Mughal splendors of Delhi and Agra with the royal Rajput forts of Jaipur.",
                new BigDecimal("22000.00"), new BigDecimal("11000.00"),
                "Catching first morning sunlight gleaming on the white marble dome of the Taj Mahal.",
                "Traffic bottlenecks on the old Agra-Jaipur highway. Take the new expressway sections.",
                "Avoid uncertified guides outside monuments; hire official ASI approved guides.",
                "Visit Taj Mahal at sunrise for fewer crowds and pleasant morning temperatures.",
                "October to March",
                "https://images.unsplash.com/photo-1524492412937-b28074a5d7da?w=800",
                76, List.of("Agra", "Fatehpur Sikri", "Abhaneri", "Amber Fort"));

        // 8. Coorg Coffee Hills & Waterfalls Trail (Nature) - Priya
        createTrip(priya,
                "Coorg Coffee Hills & Waterfalls Trail",
                "Bangalore", "Madikeri", 3, 2, "Nature", "Car",
                "A rejuvenating escape into the Scotland of India, driving through mist-covered Western Ghats, aromatic coffee estates, and cascading waterfalls.",
                new BigDecimal("14000.00"), new BigDecimal("7000.00"),
                "Sipping freshly brewed plantation coffee in the morning mist at our estate homestay.",
                "Leeches during monsoon trekking to Abbey Falls. Carry salt or eucalyptus spray.",
                "Avoid driving after heavy downpours due to sudden fog on ghat bends.",
                "Buy authentic spices (cardamom, black pepper) directly from estate growers in Kushalnagar.",
                "September to March",
                "https://images.unsplash.com/photo-1596176530529-78163a4f7af2?w=800",
                61, List.of("Mysore Palace", "Bylakuppe", "Abbey Falls", "Raja's Seat"));
    }

    private User ensureDemoUser(String email, String fullName, String rawPassword, String bio, String avatarUrl) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User u = new User();
            u.setFullName(fullName);
            u.setEmail(email);
            u.setPassword(passwordEncoder.encode(rawPassword));
            u.setBio(bio);
            u.setProfileImageUrl(avatarUrl);
            return userRepository.save(u);
        });
    }

    private void createTrip(User user, String title, String startLoc, String dest, int duration, int travellers,
                            String category, String transport, String desc, BigDecimal totalCost,
                            BigDecimal perPerson, String bestMoments, String problems, String toAvoid,
                            String tips, String bestTime, String coverUrl, int likes, List<String> stops) {
        Trip trip = new Trip();
        trip.setUser(user);
        trip.setTitle(title);
        trip.setStartingLocation(startLoc);
        trip.setDestination(dest);
        trip.setStartDate(LocalDate.now().minusDays(15));
        trip.setEndDate(LocalDate.now().minusDays(15 - duration));
        trip.setDuration(duration);
        trip.setTravellerCount(travellers);
        trip.setCategory(category);
        trip.setTransportType(transport);
        trip.setDescription(desc);
        trip.setTotalCost(totalCost);
        trip.setCostPerPerson(perPerson);
        trip.setStatus(Trip.Status.PUBLISHED);
        trip.setBestMoments(bestMoments);
        trip.setProblemsFaced(problems);
        trip.setThingsToAvoid(toAvoid);
        trip.setTravelTips(tips);
        trip.setBestTimeToVisit(bestTime);
        trip.setCoverImageUrl(coverUrl);
        trip.setLikesCount(likes);

        Trip saved = tripRepository.save(trip);

        // Add Route Stops
        for (int i = 0; i < stops.size(); i++) {
            TripRoute route = new TripRoute();
            route.setTrip(saved);
            route.setStopOrder(i + 1);
            route.setLocationName(stops.get(i));
            tripRouteRepository.save(route);
        }
    }
}
