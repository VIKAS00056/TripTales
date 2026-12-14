package com.triptales.backend.config;

import com.triptales.backend.entities.Comment;
import com.triptales.backend.entities.Trip;
import com.triptales.backend.entities.User;
import com.triptales.backend.repositories.CommentRepository;
import com.triptales.backend.repositories.TripRepository;
import com.triptales.backend.repositories.UserRepository;
import com.triptales.backend.services.InsightExtractionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);

    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final InsightExtractionService insightExtractionService;

    public DataSeeder(TripRepository tripRepository,
                      UserRepository userRepository,
                      CommentRepository commentRepository,
                      InsightExtractionService insightExtractionService) {
        this.tripRepository = tripRepository;
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
        this.insightExtractionService = insightExtractionService;
    }

    @Override
    public void run(String... args) {
        seedSampleCommentsAndInsights();
    }

    public void seedSampleCommentsAndInsights() {
        Optional<User> rohanOpt = userRepository.findById(1L);
        Optional<User> aaravOpt = userRepository.findById(2L);
        Optional<User> priyaOpt = userRepository.findById(3L);

        if (rohanOpt.isEmpty() || aaravOpt.isEmpty() || priyaOpt.isEmpty()) {
            logger.info("Demo users (1, 2, 3) not found yet. Skipping comment seeding until users exist.");
            return;
        }

        User rohan = rohanOpt.get();
        User aarav = aaravOpt.get();
        User priya = priyaOpt.get();

        LocalDateTime now = LocalDateTime.now();

        // 1. Spiti Valley (Trip 1)
        seedCommentIfAbsent(1L, aarav,
                "We had authentic steaming Thukpa and hot butter tea at a small café near Kaza monastery. The ginger honey tea and fresh tingmo buns were a lifesaver in the evening chill!",
                now.minusDays(2));
        seedCommentIfAbsent(1L, priya,
                "Experienced light snowfall near Kunzum Pass even in late September. Roads were icy in the morning, temperature dropped to -1°C. Must try the local seabuckthorn tea in Tabo!",
                now.minusDays(5));
        seedCommentIfAbsent(1L, rohan,
                "Try the hearty barley tsampa porridge at a homestay in Kibber. The weather was sunny during midday around 14°C, but biting cold winds picked up after 4 PM.",
                now.minusDays(8));

        // 2. Meghalaya (Trip 2)
        seedCommentIfAbsent(2L, aarav,
                "You must try authentic Khasi Jadoh (rice cooked in aromatic meat broth) and Dohneiiong (pork with black sesame paste) at Police Bazar, Shillong! Incredible earthy flavor.",
                now.minusDays(3));
        seedCommentIfAbsent(2L, priya,
                "We had continuous heavy downpour and thick mist around Nohkalikai Falls. Temperatures hovered around 16°C. The local bamboo shoot curry and warm Pukhlein rice fritters were amazing.",
                now.minusDays(6));
        seedCommentIfAbsent(2L, rohan,
                "Clear skies during our morning hike to the Double Decker root bridge, but afternoon brought dense fog. Stopped for wild honey and steaming ginger tea along the village steps.",
                now.minusDays(10));

        // 3. South Goa (Trip 3)
        seedCommentIfAbsent(3L, priya,
                "Don't miss the multi-layered traditional Bebinca cake and authentic Goan Fish Thali with kingfish rava fry at the beach shacks in Palolem!",
                now.minusDays(2));
        seedCommentIfAbsent(3L, aarav,
                "Weather was warm and sunny around 31°C with refreshing sea breezes in the evening. Had fiery Prawn Balchao with warm poi bread right by the sunset point.",
                now.minusDays(4));
        seedCommentIfAbsent(3L, rohan,
                "Calm sea and clear weather for kayaking into Cola lagoon. We tried fresh crab Xacuti at a local village home in Canacona — rich roasted coconut spices!",
                now.minusDays(7));

        // 4. Munnar (Trip 4)
        seedCommentIfAbsent(4L, priya,
                "Munnar morning mist was surreal at 12°C. Nothing beats piping hot Appam with vegetable stew and fresh Cardamom tea straight from the plantation factory!",
                now.minusDays(1));
        seedCommentIfAbsent(4L, aarav,
                "Had traditional Kerala Parotta with spicy roast and Banana Fritters (Pazham Pori) near the Munnar market. Heavy evening showers made the tea hills vibrant green.",
                now.minusDays(4));

        // 5. Jaisalmer (Trip 5)
        seedCommentIfAbsent(5L, rohan,
                "Ate the most authentic Dal Baati Churma with pure desi ghee inside Jaisalmer fort. The Ker Sangri desert bean curry is so unique!",
                now.minusDays(2));
        seedCommentIfAbsent(5L, priya,
                "Scorching afternoon sun at 34°C followed by a chilly desert night at 11°C at Sam dunes. Loved sipping thick creamy Makhaniya Lassi near the fort gate.",
                now.minusDays(5));

        // 6. Manali to Leh (Trip 6)
        seedCommentIfAbsent(6L, aarav,
                "In Old Manali, you absolutely must try Siddu served hot with melting ghee and spicy walnut chutney! Perfect comfort food before the mountain drive.",
                now.minusDays(2));
        seedCommentIfAbsent(6L, priya,
                "Encountered sudden hailstorm and cold winds at Baralacha La pass, temperature hit -3°C. In Leh main market, we ate comforting Skyu stew and steamed mutton momos.",
                now.minusDays(4));
        seedCommentIfAbsent(6L, rohan,
                "Warmed up with salted Butter Tea (Gur Gur Chai) and fresh Khambir bread at a roadside dhaba in Keylong. Clear sunny skies at Tanglang La pass.",
                now.minusDays(8));

        // 8. Coorg (Trip 8)
        seedCommentIfAbsent(8L, aarav,
                "Coorg's iconic Pandi Curry (pork in dark kachampuli vinegar) with soft Akki Roti is mind-blowing! Followed it with freshly roasted estate filter coffee.",
                now.minusDays(3));
        seedCommentIfAbsent(8L, priya,
                "Pleasant cool weather with light drizzle (19°C) around Abbey Falls. Tried Kadamputtu (steamed rice balls) with wild bamboo shoot curry for breakfast.",
                now.minusDays(6));

        // Process insights for all trips 1 to 8
        for (long id = 1; id <= 8; id++) {
            try {
                insightExtractionService.processAllCommentsForTrip(id);
            } catch (Exception e) {
                logger.warn("Could not process insights for trip id {}: {}", id, e.getMessage());
            }
        }
        logger.info("Demo comments and traveler insights seeded successfully.");
    }

    private void seedCommentIfAbsent(Long tripId, User user, String content, LocalDateTime createdAt) {
        Optional<Trip> tripOpt = tripRepository.findById(tripId);
        if (tripOpt.isEmpty()) return;

        // Check if identical comment from this user on this trip already exists
        boolean exists = commentRepository.findByTripIdOrderByCreatedAtDesc(tripId).stream()
                .anyMatch(c -> c.getUser().getId().equals(user.getId()) && c.getContent().equalsIgnoreCase(content.trim()));

        if (!exists) {
            Comment comment = new Comment(tripOpt.get(), user, content.trim());
            comment.setCreatedAt(createdAt);
            Comment saved = commentRepository.save(comment);
            insightExtractionService.processComment(saved);
        }
    }
}
