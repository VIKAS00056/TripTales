package com.triptales.backend.services;

import com.triptales.backend.dto.FoodRecommendationDto;
import com.triptales.backend.dto.SupportingCommentDto;
import com.triptales.backend.dto.TravelerWeatherReportDto;
import com.triptales.backend.dto.TripInsightsResponse;
import com.triptales.backend.entities.Comment;
import com.triptales.backend.entities.Trip;
import com.triptales.backend.entities.TripInsight;
import com.triptales.backend.repositories.CommentRepository;
import com.triptales.backend.repositories.TripInsightRepository;
import com.triptales.backend.repositories.TripRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class InsightExtractionService {

    private static final Logger logger = LoggerFactory.getLogger(InsightExtractionService.class);

    private final TripInsightRepository insightRepository;
    private final CommentRepository commentRepository;
    private final TripRepository tripRepository;

    // Known Regional Food Knowledge Base: canonical name -> { aliases regex, default description }
    private static class FoodSpec {
        final String canonicalName;
        final Pattern pattern;
        final String description;

        FoodSpec(String canonicalName, String regex, String description) {
            this.canonicalName = canonicalName;
            this.pattern = Pattern.compile("\\b(" + regex + ")\\b", Pattern.CASE_INSENSITIVE);
            this.description = description;
        }
    }

    private static final List<FoodSpec> KNOWN_FOODS = new ArrayList<>();

    static {
        // Himachal / Spiti / Ladakh
        KNOWN_FOODS.add(new FoodSpec("Siddu", "siddu|siddhu|sidu", "Traditional steamed wheat flour buns with savory walnut/lentil stuffing and hot ghee"));
        KNOWN_FOODS.add(new FoodSpec("Thukpa", "thukpa|tukpa", "Comforting Tibetan noodle soup with vegetables and mountain herbs"));
        KNOWN_FOODS.add(new FoodSpec("Butter Tea", "butter tea|gur gur chai|po cha", "Traditional salted Himalayan yak butter tea"));
        KNOWN_FOODS.add(new FoodSpec("Momos", "momos|momo|steamed momos", "Steamed Himalayan dumplings served with fiery chili dip"));
        KNOWN_FOODS.add(new FoodSpec("Tingmo", "tingmo|tingmo buns", "Soft and fluffy Tibetan steamed yeast bread"));
        KNOWN_FOODS.add(new FoodSpec("Tsampa", "tsampa|tsampa porridge", "Roasted highland barley flour porridge"));
        KNOWN_FOODS.add(new FoodSpec("Seabuckthorn Tea", "seabuckthorn|sea buckthorn|seabuckthorn tea", "Tangy, vitamin-packed herbal berry tea native to cold desert valleys"));
        KNOWN_FOODS.add(new FoodSpec("Skyu", "skyu|skieu", "Traditional hearty Ladakhi stew with handmade wheat thumb pasta"));
        KNOWN_FOODS.add(new FoodSpec("Khambir", "khambir|khambir bread", "Crusty whole-wheat Ladakhi fermented flatbread"));

        // Meghalaya / Northeast
        KNOWN_FOODS.add(new FoodSpec("Jadoh", "jadoh", "Khasi specialty of rice braised in aromatic meat broth and native spices"));
        KNOWN_FOODS.add(new FoodSpec("Dohneiiong", "dohneiiong|doh neiiang", "Rich pork curry cooked with toasted black sesame paste"));
        KNOWN_FOODS.add(new FoodSpec("Bamboo Shoot Curry", "bamboo shoot|bamboo shoot curry", "Tender bamboo shoots simmered in aromatic local spices"));
        KNOWN_FOODS.add(new FoodSpec("Pukhlein", "pukhlein", "Golden fried Khasi rice flour and jaggery fritters"));

        // Goa / Coastal
        KNOWN_FOODS.add(new FoodSpec("Bebinca", "bebinca|bibik", "Traditional multi-layered Goan coconut milk dessert pudding"));
        KNOWN_FOODS.add(new FoodSpec("Goan Fish Thali", "fish thali|kingfish rava fry|rava fry", "Coastal platter featuring fried catch, coconut sol kadi, and rice"));
        KNOWN_FOODS.add(new FoodSpec("Prawn Balchao", "prawn balchao|balchao", "Fiery, tangy pickled prawn specialty with vinegar and spices"));
        KNOWN_FOODS.add(new FoodSpec("Poi Bread", "poi bread|poi|poee", "Traditional crusty Goan whole wheat pocket bread"));
        KNOWN_FOODS.add(new FoodSpec("Xacuti", "xacuti|shakuti", "Aromatic coastal curry prepared with roasted grated coconut and white poppy seeds"));

        // Kerala / Munnar
        KNOWN_FOODS.add(new FoodSpec("Appam & Stew", "appam|vegetable stew", "Soft-centered fermented rice pancake served with fragrant coconut milk stew"));
        KNOWN_FOODS.add(new FoodSpec("Kerala Parotta", "kerala parotta|parotta|malabar parotta", "Flaky, layered golden flatbread paired with rich curry"));
        KNOWN_FOODS.add(new FoodSpec("Cardamom Tea", "cardamom tea|spiced tea", "Freshly brewed Western Ghats tea infused with freshly crushed cardamom"));
        KNOWN_FOODS.add(new FoodSpec("Pazham Pori", "pazham pori|banana fritters", "Golden crispy ripe plantain fritters served piping hot"));

        // Rajasthan / Jaisalmer / Jaipur
        KNOWN_FOODS.add(new FoodSpec("Dal Baati Churma", "dal baati|dal baati churma|baati", "Baked wheat balls drenched in desi ghee, served with panchmel dal and sweet churma"));
        KNOWN_FOODS.add(new FoodSpec("Ker Sangri", "ker sangri|kair sangri", "Iconic desert wild berries and dried beans tossed in mustard oil and spices"));
        KNOWN_FOODS.add(new FoodSpec("Makhaniya Lassi", "makhaniya lassi|lassi", "Thick saffron and cardamom yogurt drink topped with a generous dollop of cream"));

        // Coorg / Western Ghats
        KNOWN_FOODS.add(new FoodSpec("Coorg Pandi Curry", "pandi curry", "Signature Kodava curry flavored with dark wild kachampuli vinegar"));
        KNOWN_FOODS.add(new FoodSpec("Akki Roti", "akki roti|akki rotti", "Fragrant rice flour flatbread with finely chopped onions and herbs"));
        KNOWN_FOODS.add(new FoodSpec("Kadamputtu", "kadamputtu|steamed rice balls", "Delicate steamed rice balls traditionally paired with wild curries"));
        KNOWN_FOODS.add(new FoodSpec("Coorg Filter Coffee", "filter coffee|estate coffee|arabica coffee", "Freshly roasted plantation coffee brewed with hot frothed milk"));
    }

    public InsightExtractionService(TripInsightRepository insightRepository,
                                    CommentRepository commentRepository,
                                    TripRepository tripRepository) {
        this.insightRepository = insightRepository;
        this.commentRepository = commentRepository;
        this.tripRepository = tripRepository;
    }

    @Transactional
    public void processComment(Comment comment) {
        if (comment == null || comment.getContent() == null || comment.getTrip() == null) {
            return;
        }

        String text = comment.getContent().trim();
        Trip trip = comment.getTrip();

        // 1. Extract Local Food Insights
        for (FoodSpec spec : KNOWN_FOODS) {
            Matcher m = spec.pattern.matcher(text);
            if (m.find()) {
                if (!insightRepository.existsByCommentIdAndInsightTypeAndTopicName(comment.getId(), "LOCAL_FOOD", spec.canonicalName)) {
                    String contextExcerpt = extractSentenceContaining(text, m.group(1));
                    String explanation = (contextExcerpt != null && !contextExcerpt.isEmpty())
                            ? contextExcerpt
                            : spec.description;

                    TripInsight insight = new TripInsight(trip, comment, "LOCAL_FOOD", spec.canonicalName, explanation);
                    insightRepository.save(insight);
                    logger.debug("Saved food insight: {} for trip {}", spec.canonicalName, trip.getId());
                }
            }
        }

        // 2. Extract Weather Conditions Insights
        extractWeatherInsights(comment, trip, text);
    }

    private void extractWeatherInsights(Comment comment, Trip trip, String text) {
        // Pattern looking for weather descriptors and temperatures
        Pattern weatherPattern = Pattern.compile(
                "(snowfall|snowing|snow|icy roads|freezing|sub-zero|chilly|cold winds|heavy downpour|heavy shower|rain|monsoon|thick mist|dense fog|mist|sunny|clear skies|scorching|heat|hailstorm|drizzle)",
                Pattern.CASE_INSENSITIVE
        );

        Matcher m = weatherPattern.matcher(text);
        if (m.find()) {
            String keyword = m.group(1).toLowerCase();
            String sentence = extractSentenceContaining(text, m.group(1));

            // Extract temperature mention if present (e.g. -2°C, 14°C, 31 degrees)
            Pattern tempPattern = Pattern.compile("(-?\\d{1,2}\\s*°?\\s*C|-?\\d{1,2}\\s*degrees?)", Pattern.CASE_INSENSITIVE);
            Matcher tempMatcher = tempPattern.matcher(sentence != null ? sentence : text);
            String tempSnippet = tempMatcher.find() ? " (" + tempMatcher.group(1).replaceAll("\\s+", "") + ")" : "";

            String summary;
            if (keyword.contains("snow") || keyword.contains("ice") || keyword.contains("freez") || keyword.contains("sub-zero")) {
                summary = "Snowfall & Freezing Conditions" + tempSnippet;
            } else if (keyword.contains("rain") || keyword.contains("downpour") || keyword.contains("shower") || keyword.contains("drizzle")) {
                summary = "Rain & Wet Conditions" + tempSnippet;
            } else if (keyword.contains("fog") || keyword.contains("mist")) {
                summary = "Dense Fog & Mountain Mist" + tempSnippet;
            } else if (keyword.contains("chilly") || keyword.contains("cold")) {
                summary = "Chilly & Breezy" + tempSnippet;
            } else if (keyword.contains("hail")) {
                summary = "Hailstorm & Cold Winds" + tempSnippet;
            } else if (keyword.contains("scorching") || keyword.contains("heat")) {
                summary = "Scorching Sun & Heat" + tempSnippet;
            } else {
                summary = "Clear Skies & Sunny" + tempSnippet;
            }

            if (!insightRepository.existsByCommentIdAndInsightTypeAndTopicName(comment.getId(), "WEATHER_REPORT", summary)) {
                String excerpt = (sentence != null && !sentence.isEmpty()) ? sentence : text;
                TripInsight insight = new TripInsight(trip, comment, "WEATHER_REPORT", summary, excerpt);
                insightRepository.save(insight);
                logger.debug("Saved weather insight: {} for trip {}", summary, trip.getId());
            }
        }
    }

    private String extractSentenceContaining(String text, String match) {
        String[] sentences = text.split("(?<=[.!?])\\s+");
        for (String s : sentences) {
            if (s.toLowerCase().contains(match.toLowerCase())) {
                return s.trim();
            }
        }
        return text.trim();
    }

    @Transactional
    public void processAllCommentsForTrip(Long tripId) {
        List<Comment> comments = commentRepository.findByTripIdOrderByCreatedAtDesc(tripId);
        for (Comment c : comments) {
            processComment(c);
        }
    }

    @Transactional(readOnly = true)
    public TripInsightsResponse getInsightsForTrip(Long tripId) {
        List<TripInsight> insights = insightRepository.findByTripId(tripId);

        // Group LOCAL_FOOD by topicName
        Map<String, List<TripInsight>> foodMap = insights.stream()
                .filter(i -> "LOCAL_FOOD".equalsIgnoreCase(i.getInsightType()))
                .collect(Collectors.groupingBy(TripInsight::getTopicName));

        List<FoodRecommendationDto> foodDtos = new ArrayList<>();
        for (Map.Entry<String, List<TripInsight>> entry : foodMap.entrySet()) {
            String foodName = entry.getKey();
            List<TripInsight> list = entry.getValue();

            // Set of unique comments to avoid duplicate supporting comments
            Map<Long, SupportingCommentDto> uniqueComments = new LinkedHashMap<>();
            String bestExplanation = null;

            for (TripInsight ti : list) {
                Comment c = ti.getComment();
                if (c != null) {
                    uniqueComments.put(c.getId(), mapToSupportingComment(c));
                    if (bestExplanation == null || ti.getExplanation().length() > bestExplanation.length()) {
                        bestExplanation = ti.getExplanation();
                    }
                }
            }

            if (bestExplanation == null) {
                bestExplanation = "Popular local delicacy recommended by travelers in comments.";
            }

            FoodRecommendationDto dto = new FoodRecommendationDto(
                    foodName,
                    bestExplanation,
                    uniqueComments.size(),
                    new ArrayList<>(uniqueComments.values())
            );
            foodDtos.add(dto);
        }

        // Sort food by mentionCount descending
        foodDtos.sort((a, b) -> Integer.compare(b.getMentionCount(), a.getMentionCount()));

        // Process WEATHER_REPORT
        List<TripInsight> weatherInsights = insights.stream()
                .filter(i -> "WEATHER_REPORT".equalsIgnoreCase(i.getInsightType()))
                .sorted((a, b) -> b.getComment().getCreatedAt().compareTo(a.getComment().getCreatedAt()))
                .toList();

        List<TravelerWeatherReportDto> weatherDtos = new ArrayList<>();
        Set<Long> processedCommentIds = new HashSet<>();

        for (TripInsight ti : weatherInsights) {
            Comment c = ti.getComment();
            if (c != null && !processedCommentIds.contains(c.getId())) {
                processedCommentIds.add(c.getId());
                Trip trip = ti.getTrip();
                String location = trip != null ? trip.getDestination() : "Destination";

                TravelerWeatherReportDto report = new TravelerWeatherReportDto(
                        ti.getTopicName(),
                        ti.getExplanation(),
                        location,
                        mapToSupportingComment(c)
                );
                weatherDtos.add(report);
            }
        }

        return new TripInsightsResponse(tripId, foodDtos, weatherDtos);
    }

    private SupportingCommentDto mapToSupportingComment(Comment c) {
        String relative = formatRelativeDate(c.getCreatedAt());
        return new SupportingCommentDto(
                c.getId(),
                c.getUser() != null ? c.getUser().getId() : null,
                c.getUser() != null ? c.getUser().getFullName() : "Traveler",
                c.getUser() != null ? c.getUser().getProfileImageUrl() : null,
                c.getContent(),
                c.getCreatedAt(),
                relative
        );
    }

    public static String formatRelativeDate(LocalDateTime dateTime) {
        if (dateTime == null) return "Recently";
        LocalDateTime now = LocalDateTime.now();
        Duration duration = Duration.between(dateTime, now);

        long seconds = duration.getSeconds();
        if (seconds < 60) {
            return "Just now";
        } else if (seconds < 3600) {
            long mins = seconds / 60;
            return mins + (mins == 1 ? " min ago" : " mins ago");
        } else if (seconds < 86400) {
            long hours = seconds / 3600;
            return hours + (hours == 1 ? " hour ago" : " hours ago");
        } else if (seconds < 604800) {
            long days = seconds / 86400;
            return days + (days == 1 ? " day ago" : " days ago");
        } else if (seconds < 2592000) {
            long weeks = seconds / 604800;
            return weeks + (weeks == 1 ? " week ago" : " weeks ago");
        } else {
            return dateTime.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
        }
    }
}
