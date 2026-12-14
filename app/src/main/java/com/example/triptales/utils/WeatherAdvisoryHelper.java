package com.example.triptales.utils;

import com.example.triptales.models.TripResponse;

import java.util.HashSet;
import java.util.Set;

public class WeatherAdvisoryHelper {

    public static class WeatherInfo {
        private final String seasonBadge;
        private final String tempRange;
        private final String climateType;
        private final String idealMonths;
        private final String advisoryNote;
        private final Set<Integer> idealMonthIndices; // 1 = Jan, 12 = Dec

        public WeatherInfo(String seasonBadge, String tempRange, String climateType,
                           String idealMonths, String advisoryNote, Set<Integer> idealMonthIndices) {
            this.seasonBadge = seasonBadge;
            this.tempRange = tempRange;
            this.climateType = climateType;
            this.idealMonths = idealMonths;
            this.advisoryNote = advisoryNote;
            this.idealMonthIndices = idealMonthIndices != null ? idealMonthIndices : new HashSet<>();
        }

        public String getSeasonBadge() {
            return seasonBadge;
        }

        public String getTempRange() {
            return tempRange;
        }

        public String getClimateType() {
            return climateType;
        }

        public String getIdealMonths() {
            return idealMonths;
        }

        public String getAdvisoryNote() {
            return advisoryNote;
        }

        public Set<Integer> getIdealMonthIndices() {
            return idealMonthIndices;
        }
    }

    public static WeatherInfo getWeatherInfo(TripResponse trip) {
        if (trip == null) {
            return new WeatherInfo("🌤️ Moderate Season", "18°C - 28°C", "Temperate",
                    "October - March", "Check local forecasts before travel.", parseMonthIndices("October to March"));
        }

        String dest = trip.getDestination() != null ? trip.getDestination().toLowerCase() : "";
        String start = trip.getStartingLocation() != null ? trip.getStartingLocation().toLowerCase() : "";
        String cat = trip.getCategory() != null ? trip.getCategory().toLowerCase() : "";
        String customTime = trip.getBestTimeToVisit();

        // 1. High Altitude Himalayan / Spiti / Ladakh
        if (dest.contains("kaza") || dest.contains("leh") || dest.contains("ladakh") || dest.contains("spiti")
                || start.contains("manali") || start.contains("kaza") || start.contains("leh")) {
            return new WeatherInfo(
                    "☀️ Summer Expedition (Passes Open)",
                    "-2°C to 16°C",
                    "High Altitude Alpine",
                    "May to October",
                    "High mountain passes (Kunzum, Baralacha La, Tanglang La) are closed by heavy snow from Nov to mid-May. Carry Diamox for 3,500m+ acclimatization.",
                    parseMonthIndices("May to October")
            );
        }

        // 2. Meghalaya / Cherrapunji / Rainforests
        if (dest.contains("cherrapunji") || dest.contains("shillong") || dest.contains("meghalaya") || dest.contains("nongriat")) {
            return new WeatherInfo(
                    "🍂 Post-Monsoon / Autumn",
                    "14°C to 24°C",
                    "Subtropical Pluvial",
                    "October to April",
                    "World's rainiest region. Monsoons (Jul-Aug) bring raging waterfalls but slippery roots; Oct-Apr provides crystal-clear blue natural pools at Nongriat.",
                    parseMonthIndices("October to April")
            );
        }

        // 3. Goa / Coastal Beaches
        if (dest.contains("palolem") || dest.contains("goa") || cat.contains("beach")) {
            return new WeatherInfo(
                    "🏖️ Tropical Coastal Season",
                    "22°C to 32°C",
                    "Tropical Maritime",
                    "November to February",
                    "Calm sea conditions and refreshing evening breezes. Monsoon swells (Jun-Sep) bring strong rip currents and beach shacks remain closed.",
                    parseMonthIndices("November to February")
            );
        }

        // 4. Munnar / Kerala Hills
        if (dest.contains("munnar") || dest.contains("wayanad") || dest.contains("idukki")) {
            return new WeatherInfo(
                    "🌿 Misty Green Season",
                    "12°C to 24°C",
                    "Misty Hill Station",
                    "September to March",
                    "Pleasant crisp mornings across rolling tea plantations. Monsoon downpours (Jun-Jul) can cause dense fog and hairpin visibility drops.",
                    parseMonthIndices("September to March")
            );
        }

        // 5. Jaisalmer / Rajasthan Deserts
        if (dest.contains("jaisalmer") || dest.contains("jodhpur") || dest.contains("bikaner") || dest.contains("thar")) {
            return new WeatherInfo(
                    "❄️ Winter Desert Season",
                    "8°C to 28°C",
                    "Thar Desert Arid",
                    "October to March",
                    "Pleasant daytime camel safaris with chilly desert nights (pack fleece). Avoid extreme summer scorching heat exceeding 44°C (May-Jun).",
                    parseMonthIndices("October to March")
            );
        }

        // 6. Golden Triangle / Delhi / Jaipur / Agra
        if (dest.contains("jaipur") || dest.contains("agra") || dest.contains("delhi")) {
            return new WeatherInfo(
                    "🏛️ Heritage Winter Season",
                    "10°C to 26°C",
                    "Semi-Arid Subtropical",
                    "October to March",
                    "Pleasant climate for full-day fort explorations and Taj Mahal sunrise visits. Note early morning winter fog on expressway in Dec-Jan.",
                    parseMonthIndices("October to March")
            );
        }

        // 7. Coorg / Western Ghats
        if (dest.contains("madikeri") || dest.contains("coorg") || dest.contains("chikmagalur")) {
            return new WeatherInfo(
                    "☕ Post-Monsoon Coffee Bloom",
                    "15°C to 26°C",
                    "Lush Western Ghats",
                    "September to March",
                    "Fragrant coffee estate air and gushing waterfalls. Post-monsoon trails have active leeches; carry salt or eucalyptus spray.",
                    parseMonthIndices("September to March")
            );
        }

        // Fallback by Category
        if (cat.contains("trekking") || cat.contains("adventure")) {
            String time = (customTime != null && !customTime.isEmpty()) ? customTime : "September to May";
            return new WeatherInfo(
                    "🏔️ Adventure Season",
                    "10°C to 22°C",
                    "Mountain Terrain",
                    time,
                    "Check local trail clearances and pack waterproof shells and warm thermals.",
                    parseMonthIndices(time)
            );
        }

        String time = (customTime != null && !customTime.isEmpty()) ? customTime : "October to March";
        return new WeatherInfo(
                "🌤️ Ideal Travel Season",
                "16°C to 28°C",
                "Pleasant Subtropical",
                time,
                "Favorable weather conditions for road travel and sightseeing activities.",
                parseMonthIndices(time)
        );
    }

    private static Set<Integer> parseMonthIndices(String range) {
        Set<Integer> set = new HashSet<>();
        if (range == null) {
            // Default Oct - Mar
            for (int i : new int[]{10, 11, 12, 1, 2, 3}) set.add(i);
            return set;
        }

        String lower = range.toLowerCase();
        if (lower.contains("may") && lower.contains("oct")) {
            for (int i = 5; i <= 10; i++) set.add(i);
        } else if (lower.contains("oct") && lower.contains("apr")) {
            for (int i : new int[]{10, 11, 12, 1, 2, 3, 4}) set.add(i);
        } else if (lower.contains("nov") && lower.contains("feb")) {
            for (int i : new int[]{11, 12, 1, 2}) set.add(i);
        } else if (lower.contains("sep") && lower.contains("mar")) {
            for (int i : new int[]{9, 10, 11, 12, 1, 2, 3}) set.add(i);
        } else if (lower.contains("oct") && lower.contains("mar")) {
            for (int i : new int[]{10, 11, 12, 1, 2, 3}) set.add(i);
        } else if (lower.contains("jun") && lower.contains("sep")) {
            for (int i = 6; i <= 9; i++) set.add(i);
        } else {
            for (int i : new int[]{10, 11, 12, 1, 2, 3}) set.add(i);
        }
        return set;
    }
}
