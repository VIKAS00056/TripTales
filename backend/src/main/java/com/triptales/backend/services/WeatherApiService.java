package com.triptales.backend.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.triptales.backend.dto.ForecastDayDto;
import com.triptales.backend.dto.LiveForecastResponse;
import com.triptales.backend.entities.Trip;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class WeatherApiService {

    private static final Logger logger = LoggerFactory.getLogger(WeatherApiService.class);

    private final String apiKey;
    private final String baseUrl;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public WeatherApiService(
            @Value("${weather.api.key:${WEATHER_API_KEY:}}") String apiKey,
            @Value("${weather.api.url:${WEATHER_API_URL:https://api.weatherapi.com/v1}}") String baseUrl) {
        this.apiKey = apiKey != null ? apiKey.trim() : "";
        this.baseUrl = baseUrl != null ? baseUrl.trim() : "https://api.weatherapi.com/v1";

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(4000);
        factory.setReadTimeout(4000);
        this.restTemplate = new RestTemplate(factory);
        this.objectMapper = new ObjectMapper();

        if (this.apiKey.isEmpty()) {
            logger.info("Live weather forecast: WEATHER_API_KEY is not configured. Live forecast will report as unavailable.");
        } else {
            logger.info("Live weather forecast: WeatherAPI.com client configured successfully.");
        }
    }

    public LiveForecastResponse getLiveForecastForTrip(Trip trip) {
        if (trip == null) {
            return LiveForecastResponse.unavailable("Trip not found");
        }

        String location = trip.getDestination();
        if (location == null || location.trim().isEmpty()) {
            location = trip.getStartingLocation();
        }

        if (location == null || location.trim().isEmpty()) {
            return LiveForecastResponse.unavailable("No destination location specified for this trip");
        }

        // Clean query: strip extra words or symbols like '&', '→', '/'
        String query = cleanLocationQuery(location);
        return getLiveForecast(query);
    }

    public LiveForecastResponse getLiveForecast(String locationQuery) {
        if (apiKey.isEmpty()) {
            return LiveForecastResponse.unavailable(
                    "Live forecast requires WeatherAPI.com key. Configure the WEATHER_API_KEY environment variable on the server."
            );
        }

        if (locationQuery == null || locationQuery.trim().isEmpty()) {
            return LiveForecastResponse.unavailable("Location query cannot be empty");
        }

        try {
            String encoded = URLEncoder.encode(locationQuery.trim(), StandardCharsets.UTF_8);
            String url = baseUrl + "/forecast.json?key=" + apiKey + "&q=" + encoded + "&days=3&aqi=no&alerts=no";

            String responseBody = restTemplate.getForObject(url, String.class);
            if (responseBody == null || responseBody.trim().isEmpty()) {
                return LiveForecastResponse.unavailable("Empty response from weather service");
            }

            JsonNode root = objectMapper.readTree(responseBody);
            return parseForecast(root);

        } catch (Exception e) {
            logger.warn("Could not retrieve live forecast for location [{}]: {}", locationQuery, e.getMessage());
            return LiveForecastResponse.unavailable("Live weather data currently unavailable for " + locationQuery);
        }
    }

    private LiveForecastResponse parseForecast(JsonNode root) {
        LiveForecastResponse response = new LiveForecastResponse();
        response.setAvailable(true);
        response.setMessage("Live forecast fetched from WeatherAPI.com");

        // Location info
        JsonNode locNode = root.path("location");
        String name = locNode.path("name").asText("");
        String region = locNode.path("region").asText("");
        String country = locNode.path("country").asText("");
        String locDisplay = name;
        if (!region.isEmpty() && !region.equalsIgnoreCase(name)) {
            locDisplay += ", " + region;
        } else if (!country.isEmpty()) {
            locDisplay += ", " + country;
        }
        response.setLocationName(locDisplay);

        // Current weather info
        JsonNode current = root.path("current");
        response.setTempC(current.path("temp_c").asDouble());
        response.setTempF(current.path("temp_f").asDouble());
        response.setHumidity(current.path("humidity").asInt());
        response.setWindKph(current.path("wind_kph").asDouble());
        response.setFeelsLikeC(current.path("feelslike_c").asDouble());

        JsonNode cond = current.path("condition");
        response.setConditionText(cond.path("text").asText("Clear"));
        String icon = cond.path("icon").asText("");
        if (icon.startsWith("//")) {
            icon = "https:" + icon;
        }
        response.setConditionIcon(icon);

        // Forecast days
        JsonNode forecastDaysNode = root.path("forecast").path("forecastday");
        List<ForecastDayDto> days = new ArrayList<>();

        if (forecastDaysNode.isArray()) {
            for (int i = 0; i < forecastDaysNode.size(); i++) {
                JsonNode fDay = forecastDaysNode.get(i);
                String dateStr = fDay.path("date").asText("");
                JsonNode dayData = fDay.path("day");

                double maxC = dayData.path("maxtemp_c").asDouble();
                double minC = dayData.path("mintemp_c").asDouble();
                double avgC = dayData.path("avgtemp_c").asDouble();
                int rainChance = dayData.path("daily_chance_of_rain").asInt(0);

                if (i == 0) {
                    response.setHighTempC(maxC);
                    response.setLowTempC(minC);
                }

                JsonNode dayCond = dayData.path("condition");
                String dayCondText = dayCond.path("text").asText("");
                String dayIcon = dayCond.path("icon").asText("");
                if (dayIcon.startsWith("//")) {
                    dayIcon = "https:" + dayIcon;
                }

                String dayOfWeek = formatDayOfWeek(dateStr, i);

                days.add(new ForecastDayDto(dateStr, dayOfWeek, avgC, minC, maxC, dayCondText, dayIcon, rainChance));
            }
        }

        response.setForecastDays(days);
        return response;
    }

    private String formatDayOfWeek(String dateStr, int index) {
        if (index == 0) return "Today";
        if (index == 1) return "Tomorrow";
        try {
            LocalDate date = LocalDate.parse(dateStr);
            return date.format(DateTimeFormatter.ofPattern("EEE"));
        } catch (Exception e) {
            return "Day " + (index + 1);
        }
    }

    private String cleanLocationQuery(String location) {
        String clean = location.split("[,&/→-]")[0].trim();
        // Specific Indian travel destinations that might need country or state hint
        if (clean.equalsIgnoreCase("Kaza") || clean.equalsIgnoreCase("Spiti")) {
            return "Kaza, Himachal Pradesh, India";
        }
        if (clean.equalsIgnoreCase("Palolem") || clean.equalsIgnoreCase("Madgaon")) {
            return "Goa, India";
        }
        if (clean.equalsIgnoreCase("Cherrapunji") || clean.equalsIgnoreCase("Nongriat")) {
            return "Cherrapunji, Meghalaya, India";
        }
        if (clean.equalsIgnoreCase("Munnar")) {
            return "Munnar, Kerala, India";
        }
        if (clean.equalsIgnoreCase("Leh") || clean.equalsIgnoreCase("Ladakh")) {
            return "Leh, Ladakh, India";
        }
        if (clean.equalsIgnoreCase("Jaisalmer")) {
            return "Jaisalmer, Rajasthan, India";
        }
        if (clean.equalsIgnoreCase("Madikeri") || clean.equalsIgnoreCase("Coorg")) {
            return "Madikeri, Karnataka, India";
        }
        if (clean.equalsIgnoreCase("Jaipur")) {
            return "Jaipur, Rajasthan, India";
        }
        return clean;
    }
}
