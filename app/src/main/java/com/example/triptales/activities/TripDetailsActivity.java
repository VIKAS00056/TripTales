package com.example.triptales.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.triptales.R;
import com.example.triptales.adapters.CommentAdapter;
import com.example.triptales.adapters.ForecastDayAdapter;
import com.example.triptales.adapters.LocalFoodAdapter;
import com.example.triptales.adapters.PackingChecklistAdapter;
import com.example.triptales.adapters.RouteTimelineAdapter;
import com.example.triptales.adapters.SupportingCommentAdapter;
import com.example.triptales.adapters.TravelerWeatherReportAdapter;
import com.example.triptales.api.ApiClient;
import com.example.triptales.databinding.ActivityTripDetailsBinding;
import com.example.triptales.models.ApiResponse;
import com.example.triptales.models.CommentRequest;
import com.example.triptales.models.CommentResponse;
import com.example.triptales.models.FoodRecommendation;
import com.example.triptales.models.ForecastDay;
import com.example.triptales.models.LikeResponse;
import com.example.triptales.models.LiveForecastResponse;
import com.example.triptales.models.PackingItem;
import com.example.triptales.models.RouteStop;
import com.example.triptales.models.SupportingComment;
import com.example.triptales.models.TravelerWeatherReport;
import com.example.triptales.models.TripInsightsResponse;
import com.example.triptales.models.TripResponse;
import com.example.triptales.utils.Constants;
import com.example.triptales.utils.ItineraryExportHelper;
import com.example.triptales.utils.MapUtils;
import com.example.triptales.utils.MockDataGenerator;
import com.example.triptales.utils.PackingListHelper;
import com.example.triptales.utils.SharedPrefManager;
import com.example.triptales.utils.WeatherAdvisoryHelper;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TripDetailsActivity extends AppCompatActivity {

    private ActivityTripDetailsBinding binding;
    private TripResponse trip;
    private long tripId = -1;

    private LocalFoodAdapter localFoodAdapter;
    private TravelerWeatherReportAdapter travelerWeatherReportAdapter;
    private ForecastDayAdapter forecastDayAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityTripDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        extractIntentData();
        setupToolbar();
        setupListeners();

        if (trip != null) {
            bindTripData(trip);
            if (tripId != -1) {
                fetchTripDetails(tripId);
            }
        } else if (tripId != -1) {
            fetchTripDetails(tripId);
        }
    }

    private void extractIntentData() {
        Intent intent = getIntent();
        if (intent != null) {
            if (intent.hasExtra("trip")) {
                trip = (TripResponse) intent.getSerializableExtra("trip");
                if (trip != null) {
                    tripId = trip.getId() != null ? trip.getId() : -1;
                }
            } else if (intent.hasExtra(Constants.EXTRA_TRIP_ID)) {
                tripId = intent.getLongExtra(Constants.EXTRA_TRIP_ID, -1);
            }
        }
        if (trip == null && tripId != -1) {
            for (TripResponse sample : MockDataGenerator.getSampleTrips()) {
                if (sample.getId() != null && sample.getId() == tripId) {
                    trip = sample;
                    break;
                }
            }
        }
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupListeners() {
        binding.btnShare.setOnClickListener(v -> shareTrip());
        binding.btnExportOffline.setOnClickListener(v -> showExportDialog());
        binding.btnExportItineraryDoc.setOnClickListener(v -> showExportDialog());

        // Maps Navigation: opens turn-by-turn route directly in Google Maps without needing API key!
        binding.btnOpenFullRouteMaps.setOnClickListener(v -> openMapsRoute());
        binding.btnQuickMap.setOnClickListener(v -> openMapsRoute());

        // Like Action with Backend Synchronization
        binding.layoutLikeAction.setOnClickListener(v -> toggleLike());

        // Comments Action (BottomSheet)
        binding.layoutCommentAction.setOnClickListener(v -> showCommentsBottomSheet());

        // Save / Bookmark Action with Backend Synchronization
        binding.layoutSaveAction.setOnClickListener(v -> toggleSave());
        binding.btnBookmarkTop.setOnClickListener(v -> toggleSave());
    }

    private void fetchTripDetails(long id) {
        ApiClient.getApiService(this).getTripById(id).enqueue(new Callback<TripResponse>() {
            @Override
            public void onResponse(@NonNull Call<TripResponse> call, @NonNull Response<TripResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    trip = response.body();
                    bindTripData(trip);
                } else {
                    fallbackToMockTrip(id);
                }
            }

            @Override
            public void onFailure(@NonNull Call<TripResponse> call, @NonNull Throwable t) {
                fallbackToMockTrip(id);
            }
        });
    }

    private void fallbackToMockTrip(long id) {
        if (trip == null) {
            for (TripResponse sample : MockDataGenerator.getSampleTrips()) {
                if (sample.getId() != null && sample.getId() == id) {
                    trip = sample;
                    bindTripData(trip);
                    return;
                }
            }
        }
    }

    private void bindTripData(TripResponse t) {
        if (binding == null || t == null) return;

        binding.tvTitle.setText(t.getTitle());
        binding.tvCategory.setText(t.getCategory());
        binding.tvDuration.setText(String.format(Locale.getDefault(), "%d Days", t.getDuration()));
        binding.tvCostBadge.setText(String.format(Locale.getDefault(), "₹%,.0f / person", t.getCostPerPerson()));
        binding.tvAuthorName.setText(t.getAuthorName());
        binding.tvTripDate.setText(String.format("Shared for %d traveller%s",
                t.getTravellerCount(), t.getTravellerCount() > 1 ? "s" : ""));

        // Overview
        if (t.getDescription() != null && !t.getDescription().isEmpty()) {
            binding.tvDescription.setText(t.getDescription());
        } else {
            binding.tvDescription.setText("No description provided for this journey.");
        }

        // Route & Stops Timeline
        binding.tvStartLocDisplay.setText(t.getStartingLocation());
        binding.tvDestinationDisplay.setText(t.getDestination());

        binding.btnStartMap.setOnClickListener(v -> MapUtils.openLocationInMaps(this, t.getStartingLocation()));
        binding.btnDestMap.setOnClickListener(v -> MapUtils.openLocationInMaps(this, t.getDestination()));

        List<RouteStop> stops = t.getRouteDetails();
        int totalStopsCount = (stops != null ? stops.size() : 0) + 2;
        binding.tvRouteStopsCount.setText(String.format(Locale.getDefault(), "%d Stops", totalStopsCount));

        if (stops != null && !stops.isEmpty()) {
            binding.rvRouteTimeline.setVisibility(View.VISIBLE);
            RouteTimelineAdapter timelineAdapter = new RouteTimelineAdapter(stop -> {
                MapUtils.openMapLinkOrLocation(TripDetailsActivity.this, stop.getMapLink(), stop.getLocationName());
            });
            binding.rvRouteTimeline.setLayoutManager(new LinearLayoutManager(this));
            binding.rvRouteTimeline.setAdapter(timelineAdapter);
            timelineAdapter.setStops(stops);
            setupDayChips(stops, timelineAdapter);
        } else {
            binding.rvRouteTimeline.setVisibility(View.GONE);
            if (binding.hsvDaySelector != null) {
                binding.hsvDaySelector.setVisibility(View.GONE);
            }
        }

        // Transport & Stay
        binding.tvTransportInfo.setText(String.format("Primary Transport: %s", t.getTransportType()));
        binding.tvAccommodationInfo.setText("Stay details: Local accommodations and homestays chosen by the traveller.");

        // Expenditure Breakdown
        bindExpenseBreakdown(t);

        // Travel Experience & Practical Tips
        bindTravelExperienceAndTips(t);

        // Climate, Weather & Best Season Advisory
        bindWeatherAdvisory(t);

        // Load Cover Image via Glide with full disk cache
        if (t.getCoverImageUrl() != null && !t.getCoverImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(t.getCoverImageUrl())
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .placeholder(R.color.shimmer_base)
                    .error(R.color.shimmer_base)
                    .into(binding.ivCover);
        }

        // Likes & Saved UI
        updateLikeUI(t.getIsLiked(), t.getLikesCount());
        boolean isSaved = com.example.triptales.utils.BookmarkManager.getInstance(this).isBookmarked(t.getId()) || Boolean.TRUE.equals(t.getIsSaved());
        t.setIsSaved(isSaved);
        updateSaveUI(isSaved);

        // Smart Packing Checklist & Essentials
        setupPackingChecklist(t);

        // Local Foods, Live Forecast & Traveler Reported Weather
        setupInsightsUI();
        if (t.getId() != null) {
            fetchTripInsights(t.getId());
            fetchLiveForecast(t.getId(), t.getDestination());
        }
    }

    private void setupDayChips(List<RouteStop> stops, RouteTimelineAdapter timelineAdapter) {
        if (binding.chipGroupDays == null || binding.hsvDaySelector == null) return;

        binding.chipGroupDays.removeAllViews();
        if (stops == null || stops.isEmpty()) {
            binding.hsvDaySelector.setVisibility(View.GONE);
            return;
        }

        Set<Integer> distinctDays = new TreeSet<>();
        for (RouteStop s : stops) {
            if (s != null && s.getDayNumber() != null) {
                distinctDays.add(s.getDayNumber());
            }
        }

        if (distinctDays.size() <= 1) {
            binding.hsvDaySelector.setVisibility(View.GONE);
            return;
        }

        binding.hsvDaySelector.setVisibility(View.VISIBLE);

        // "All Days" Chip
        Chip allChip = new Chip(this);
        allChip.setText("All Days (" + stops.size() + ")");
        allChip.setCheckable(true);
        allChip.setChecked(true);
        allChip.setOnClickListener(v -> timelineAdapter.setStops(stops));
        binding.chipGroupDays.addView(allChip);

        // Individual Day Chips
        for (Integer day : distinctDays) {
            Chip dayChip = new Chip(this);
            dayChip.setText("Day " + day);
            dayChip.setCheckable(true);
            final int selectedDay = day;
            dayChip.setOnClickListener(v -> {
                List<RouteStop> filtered = new ArrayList<>();
                for (RouteStop s : stops) {
                    if (s != null && s.getDayNumber() != null && s.getDayNumber() == selectedDay) {
                        filtered.add(s);
                    }
                }
                timelineAdapter.setStops(filtered);
            });
            binding.chipGroupDays.addView(dayChip);
        }
    }

    private PackingChecklistAdapter packingAdapter;

    private void setupPackingChecklist(TripResponse t) {
        if (binding == null || t == null) return;

        long id = t.getId() != null ? t.getId() : 0L;
        String category = t.getCategory();

        binding.tvPackingCategoryBadge.setText(String.format("%s Essentials", category));

        packingAdapter = new PackingChecklistAdapter(new PackingChecklistAdapter.OnChecklistChangeListener() {
            @Override
            public void onCheckChanged(PackingItem item, int packedCount, int totalCount) {
                PackingListHelper.toggleItemChecked(TripDetailsActivity.this, id, item.getTitle(), item.isChecked());
                updatePackingProgress(packedCount, totalCount);
            }

            @Override
            public void onItemDeleted(PackingItem item) {
                PackingListHelper.removeCustomItem(TripDetailsActivity.this, id, item.getTitle());
                reloadPackingList(id, category);
            }
        });

        binding.rvPackingChecklist.setLayoutManager(new LinearLayoutManager(this));
        binding.rvPackingChecklist.setAdapter(packingAdapter);

        reloadPackingList(id, category);

        // Add Custom Item click listener
        binding.btnAddCustomPackingItem.setOnClickListener(v -> {
            String custom = binding.etCustomPackingInput.getText() != null ?
                    binding.etCustomPackingInput.getText().toString().trim() : "";
            if (!custom.isEmpty()) {
                PackingListHelper.addCustomItem(TripDetailsActivity.this, id, custom);
                binding.etCustomPackingInput.setText("");
                reloadPackingList(id, category);
            }
        });
    }

    private void reloadPackingList(long tripId, String category) {
        if (packingAdapter == null) return;
        List<PackingItem> items = PackingListHelper.getPackingItems(this, tripId, category);
        packingAdapter.setItems(items);
        updatePackingProgress(packingAdapter.getPackedCount(), packingAdapter.getTotalCount());
    }

    private void updatePackingProgress(int packedCount, int totalCount) {
        int pct = totalCount > 0 ? (int) Math.round(((double) packedCount / totalCount) * 100) : 0;
        binding.tvPackingStatus.setText(String.format(Locale.getDefault(), "%d / %d items packed (%d%%)", packedCount, totalCount, pct));
        binding.tvPackingPercentBadge.setText(String.format(Locale.getDefault(), "%d%%", pct));
        binding.pbPackingProgress.setProgress(pct);
    }

    private void bindWeatherAdvisory(TripResponse t) {
        if (binding == null || t == null) return;

        WeatherAdvisoryHelper.WeatherInfo info = WeatherAdvisoryHelper.getWeatherInfo(t);

        binding.tvWeatherSeasonBadge.setText(info.getSeasonBadge());
        binding.tvWeatherTempRange.setText(info.getTempRange());
        binding.tvWeatherClimateType.setText(info.getClimateType());
        binding.tvWeatherIdealMonths.setText(info.getIdealMonths());
        binding.tvWeatherAdvisoryNote.setText(info.getAdvisoryNote());

        // Highlight calendar months
        Set<Integer> idealMonths = info.getIdealMonthIndices();
        TextView[] monthChips = {
                binding.chipM1, binding.chipM2, binding.chipM3, binding.chipM4,
                binding.chipM5, binding.chipM6, binding.chipM7, binding.chipM8,
                binding.chipM9, binding.chipM10, binding.chipM11, binding.chipM12
        };

        for (int i = 0; i < monthChips.length; i++) {
            TextView chip = monthChips[i];
            int monthNum = i + 1;
            if (idealMonths.contains(monthNum)) {
                chip.setBackgroundResource(R.drawable.bg_chip_selected);
                chip.setTextColor(ContextCompat.getColor(this, R.color.white));
            } else {
                chip.setBackgroundResource(R.drawable.bg_chip_unselected);
                chip.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            }
        }
    }

    private void bindTravelExperienceAndTips(TripResponse t) {
        if (binding == null || t == null) return;

        String bestMoments = t.getBestMoments();
        String problemsFaced = t.getProblemsFaced();
        String thingsToAvoid = t.getThingsToAvoid();
        String travelTips = t.getTravelTips();

        // 1. If any fields are empty/null on the trip object, try finding matching sample trip from MockDataGenerator
        if (isEmpty(bestMoments) || isEmpty(problemsFaced) || isEmpty(thingsToAvoid) || isEmpty(travelTips)) {
            TripResponse mock = findSampleTripFallback(t);
            if (mock != null) {
                if (isEmpty(bestMoments)) bestMoments = mock.getBestMoments();
                if (isEmpty(problemsFaced)) problemsFaced = mock.getProblemsFaced();
                if (isEmpty(thingsToAvoid)) thingsToAvoid = mock.getThingsToAvoid();
                if (isEmpty(travelTips)) travelTips = mock.getTravelTips();
            }
        }

        // 2. Contextual smart category fallback if still missing
        if (isEmpty(bestMoments)) {
            bestMoments = getCategoryDefaultMoments(t);
        }
        if (isEmpty(travelTips)) {
            travelTips = getCategoryDefaultTips(t);
        }
        if (isEmpty(problemsFaced)) {
            problemsFaced = getCategoryDefaultChallenges(t);
        }
        if (isEmpty(thingsToAvoid)) {
            thingsToAvoid = getCategoryDefaultAvoid(t);
        }

        boolean hasAny = false;

        // Best Moments
        if (!isEmpty(bestMoments)) {
            binding.tvBestMoments.setText(bestMoments);
            binding.llBestMomentsContainer.setVisibility(View.VISIBLE);
            hasAny = true;
        } else {
            binding.llBestMomentsContainer.setVisibility(View.GONE);
        }

        // Travel Tips
        if (!isEmpty(travelTips)) {
            binding.tvTravelTips.setText(travelTips);
            binding.llTravelTipsContainer.setVisibility(View.VISIBLE);
            hasAny = true;
        } else {
            binding.llTravelTipsContainer.setVisibility(View.GONE);
        }

        // Challenges / Problems Faced
        if (!isEmpty(problemsFaced)) {
            binding.tvProblemsFaced.setText(problemsFaced);
            binding.llProblemsFacedContainer.setVisibility(View.VISIBLE);
            hasAny = true;
        } else {
            binding.llProblemsFacedContainer.setVisibility(View.GONE);
        }

        // Things to Avoid
        if (!isEmpty(thingsToAvoid)) {
            binding.tvThingsToAvoid.setText(thingsToAvoid);
            binding.llThingsToAvoidContainer.setVisibility(View.VISIBLE);
            hasAny = true;
        } else {
            binding.llThingsToAvoidContainer.setVisibility(View.GONE);
        }

        // Empty State handling
        if (!hasAny) {
            binding.llTipsEmptyState.setVisibility(View.VISIBLE);
            binding.tvTipsVerifiedBadge.setVisibility(View.GONE);
        } else {
            binding.llTipsEmptyState.setVisibility(View.GONE);
            binding.tvTipsVerifiedBadge.setVisibility(View.VISIBLE);
        }
    }

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty() || "null".equalsIgnoreCase(s.trim());
    }

    private TripResponse findSampleTripFallback(TripResponse current) {
        if (current == null) return null;
        List<TripResponse> samples = MockDataGenerator.getSampleTrips();
        for (TripResponse s : samples) {
            if (current.getId() != null && current.getId().equals(s.getId())) {
                return s;
            }
        }
        for (TripResponse s : samples) {
            if (current.getTitle() != null && s.getTitle() != null &&
                    current.getTitle().trim().equalsIgnoreCase(s.getTitle().trim())) {
                return s;
            }
        }
        for (TripResponse s : samples) {
            if (current.getDestination() != null && s.getDestination() != null &&
                    current.getDestination().trim().equalsIgnoreCase(s.getDestination().trim())) {
                return s;
            }
        }
        return null;
    }

    private String getCategoryDefaultMoments(TripResponse t) {
        String cat = t.getCategory() != null ? t.getCategory().toLowerCase() : "";
        String dest = t.getDestination() != null ? t.getDestination() : "the destination";
        if (cat.contains("beach")) {
            return "Golden hour sunset walks along the coastline and swimming in calm morning waters at " + dest + ".";
        } else if (cat.contains("trek") || cat.contains("adventure")) {
            return "Reaching the panoramic mountain summit and taking in the uninterrupted ridge views of " + dest + ".";
        } else if (cat.contains("road")) {
            return "Cruising on scenic open tarmac highways with breathtaking landscape vistas leading into " + dest + ".";
        } else if (cat.contains("nature")) {
            return "Waking up to birdsong and misty valley overlooks surrounded by lush green flora in " + dest + ".";
        } else if (cat.contains("historic") || cat.contains("heritage")) {
            return "Marveling at the intricate historic stone architecture and timeless cultural monuments of " + dest + ".";
        }
        return "Exploring scenic spots, discovering local delicacies, and witnessing sunset at " + dest + ".";
    }

    private String getCategoryDefaultTips(TripResponse t) {
        String cat = t.getCategory() != null ? t.getCategory().toLowerCase() : "";
        if (cat.contains("beach")) {
            return "Rent a two-wheeler for easy beach hopping. Carry a waterproof pouch for phone, sunglasses, and reef-safe sunscreen.";
        } else if (cat.contains("trek") || cat.contains("adventure")) {
            return "Carry a 2L hydration bladder, trekking poles, high-energy dry fruits, and keep a backup power bank.";
        } else if (cat.contains("road")) {
            return "Start early morning before 6:30 AM to beat highway congestion. Download offline maps and keep a tyre inflator.";
        } else if (cat.contains("nature")) {
            return "Carry light rain gear, insect repellent, and eco-friendly reusable water bottles.";
        } else if (cat.contains("historic") || cat.contains("heritage")) {
            return "Book monument entry tickets online to bypass ticket window lines. Hire government-approved ASI guides.";
        }
        return "Book popular stays in advance. Download offline maps and carry adequate physical cash.";
    }

    private String getCategoryDefaultChallenges(TripResponse t) {
        String cat = t.getCategory() != null ? t.getCategory().toLowerCase() : "";
        if (cat.contains("beach")) {
            return "High afternoon humidity and sparse shade along isolated cliff beaches.";
        } else if (cat.contains("trek") || cat.contains("adventure")) {
            return "Steep trail ascents and unpredictable high-altitude weather changes.";
        } else if (cat.contains("road")) {
            return "Narrow mountain passes or intermittent highway toll queues during weekend peak hours.";
        } else if (cat.contains("nature")) {
            return "Spotty cellular network in deep valley regions and dense forest zones.";
        } else if (cat.contains("historic") || cat.contains("heritage")) {
            return "Heavy tourist footfall during midday hours and aggressive street vendors.";
        }
        return "Intermittent cellular connectivity along remote route stretches.";
    }

    private String getCategoryDefaultAvoid(TripResponse t) {
        String cat = t.getCategory() != null ? t.getCategory().toLowerCase() : "";
        if (cat.contains("beach")) {
            return "Never swim near red-flag zones or rocky undercurrents, and do not litter plastics on the shoreline.";
        } else if (cat.contains("trek") || cat.contains("adventure")) {
            return "Do not wander off marked trails alone after dark or attempt dangerous cliffside selfies.";
        } else if (cat.contains("road")) {
            return "Do not overtake on blind corners or drive fatigued during late night hours.";
        } else if (cat.contains("nature")) {
            return "Do not play loud music or litter plastic packaging inside protected wildlife forest sanctuaries.";
        } else if (cat.contains("historic") || cat.contains("heritage")) {
            return "Avoid unauthorized touts or purchasing overpriced fake souvenirs outside monument gates.";
        }
        return "Avoid travelling without confirmed accommodation during peak holiday seasons.";
    }

    private void bindExpenseBreakdown(TripResponse t) {
        if (binding == null || t == null) return;

        double total = t.getTotalCost() != null ? t.getTotalCost() : 0.0;
        double perPerson = t.getCostPerPerson() != null ? t.getCostPerPerson() : 0.0;
        int travellers = t.getTravellerCount() != null ? t.getTravellerCount() : 1;

        double transport = t.getTransportCost() != null ? t.getTransportCost() : 0.0;
        double stay = t.getAccommodationCost() != null ? t.getAccommodationCost() : 0.0;
        double food = t.getFoodCost() != null ? t.getFoodCost() : 0.0;
        double activities = t.getActivitiesCost() != null ? t.getActivitiesCost() : 0.0;

        double calculatedSum = transport + stay + food + activities;
        if (calculatedSum <= 0.0 && total > 0.0) {
            transport = total * 0.35;
            stay = total * 0.35;
            food = total * 0.20;
            activities = Math.max(0.0, total - transport - stay - food);
            calculatedSum = total;
        }

        binding.tvExpenseBudgetTag.setText(String.format(Locale.getDefault(), "₹%,.0f Total", total));
        binding.tvTotalCostCalc.setText(String.format(Locale.getDefault(), "₹%,.0f", total));
        binding.tvPerPersonCostCalc.setText(String.format(Locale.getDefault(), "₹%,.0f (%d pax)", perPerson, travellers));

        // Category Amounts
        binding.tvCostTransport.setText(String.format(Locale.getDefault(), "₹%,.0f", transport));
        binding.tvCostStay.setText(String.format(Locale.getDefault(), "₹%,.0f", stay));
        binding.tvCostFood.setText(String.format(Locale.getDefault(), "₹%,.0f", food));
        binding.tvCostActivities.setText(String.format(Locale.getDefault(), "₹%,.0f", activities));

        // Percentages & Segment Weights
        float pTransport = (calculatedSum > 0) ? (float) Math.round((transport / calculatedSum) * 100) : 35f;
        float pStay = (calculatedSum > 0) ? (float) Math.round((stay / calculatedSum) * 100) : 35f;
        float pFood = (calculatedSum > 0) ? (float) Math.round((food / calculatedSum) * 100) : 20f;
        float pActivities = Math.max(0f, 100f - pTransport - pStay - pFood);

        binding.tvPctTransport.setText(String.format(Locale.getDefault(), "(%.0f%%)", pTransport));
        binding.tvPctStay.setText(String.format(Locale.getDefault(), "(%.0f%%)", pStay));
        binding.tvPctFood.setText(String.format(Locale.getDefault(), "(%.0f%%)", pFood));
        binding.tvPctActivities.setText(String.format(Locale.getDefault(), "(%.0f%%)", pActivities));

        // Update layout weights of horizontal proportional segmented bar
        updateBarSegmentWeight(binding.viewBarTransport, pTransport);
        updateBarSegmentWeight(binding.viewBarStay, pStay);
        updateBarSegmentWeight(binding.viewBarFood, pFood);
        updateBarSegmentWeight(binding.viewBarActivities, pActivities);
    }

    private void updateBarSegmentWeight(View segmentView, float weight) {
        if (segmentView == null) return;
        android.widget.LinearLayout.LayoutParams params =
                (android.widget.LinearLayout.LayoutParams) segmentView.getLayoutParams();
        if (params != null) {
            params.weight = Math.max(1f, weight);
            segmentView.setLayoutParams(params);
        }
    }

    private void openMapsRoute() {
        if (trip == null) {
            Toast.makeText(this, "Trip information is loading...", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> stopNames = new ArrayList<>();
        if (trip.getIntermediateStops() != null && !trip.getIntermediateStops().isEmpty()) {
            stopNames.addAll(trip.getIntermediateStops());
        } else if (trip.getRouteDetails() != null) {
            for (RouteStop rs : trip.getRouteDetails()) {
                stopNames.add(rs.getLocationName());
            }
        }

        // Opens Google Maps turn-by-turn route with origin, destination, and intermediate stops!
        MapUtils.openRouteInMaps(
                this,
                trip.getStartingLocation(),
                trip.getDestination(),
                stopNames
        );
    }

    private void toggleLike() {
        if (trip == null || trip.getId() == null) return;

        if (!SharedPrefManager.getInstance(this).isLoggedIn()) {
            Toast.makeText(this, "Please log in to like trips", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean willLike = !trip.getIsLiked();
        trip.setIsLiked(willLike);
        int optimisticCount = willLike ? trip.getLikesCount() + 1 : Math.max(0, trip.getLikesCount() - 1);
        trip.setLikesCount(optimisticCount);
        updateLikeUI(willLike, optimisticCount);

        Call<LikeResponse> call = willLike ?
                ApiClient.getApiService(this).likeTrip(trip.getId()) :
                ApiClient.getApiService(this).unlikeTrip(trip.getId());

        call.enqueue(new Callback<LikeResponse>() {
            @Override
            public void onResponse(@NonNull Call<LikeResponse> call, @NonNull Response<LikeResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    trip.setLikesCount(response.body().getLikesCount());
                    trip.setIsLiked(response.body().isLiked());
                    updateLikeUI(trip.getIsLiked(), trip.getLikesCount());
                }
            }

            @Override
            public void onFailure(@NonNull Call<LikeResponse> call, @NonNull Throwable t) {
                // Keep optimistic state or notify
            }
        });
    }

    private void toggleSave() {
        if (trip == null || trip.getId() == null) return;

        boolean willSave = !com.example.triptales.utils.BookmarkManager.getInstance(this).isBookmarked(trip.getId());
        trip.setIsSaved(willSave);
        updateSaveUI(willSave);

        if (willSave) {
            com.example.triptales.utils.BookmarkManager.getInstance(this).saveBookmark(trip);
            Toast.makeText(this, "Saved to bucket list", Toast.LENGTH_SHORT).show();
        } else {
            com.example.triptales.utils.BookmarkManager.getInstance(this).removeBookmark(trip.getId());
            Toast.makeText(this, "Removed from bucket list", Toast.LENGTH_SHORT).show();
        }

        if (SharedPrefManager.getInstance(this).isLoggedIn()) {
            Call<ApiResponse> call = willSave ?
                    ApiClient.getApiService(this).saveTrip(trip.getId()) :
                    ApiClient.getApiService(this).unsaveTrip(trip.getId());

            call.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                }
            });
        }
    }

    private void showCommentsBottomSheet() {
        if (trip == null || trip.getId() == null) return;

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_comments, null);
        dialog.setContentView(dialogView);

        RecyclerView rvComments = dialogView.findViewById(R.id.rv_comments);
        TextView tvEmpty = dialogView.findViewById(R.id.tv_empty_comments);
        ProgressBar progress = dialogView.findViewById(R.id.progress_comments);
        EditText etInput = dialogView.findViewById(R.id.et_comment_input);
        MaterialButton btnSend = dialogView.findViewById(R.id.btn_send_comment);

        CommentAdapter commentAdapter = new CommentAdapter();
        rvComments.setLayoutManager(new LinearLayoutManager(this));
        rvComments.setAdapter(commentAdapter);

        // Fetch Comments from backend
        progress.setVisibility(View.VISIBLE);
        ApiClient.getApiService(this).getComments(trip.getId()).enqueue(new Callback<List<CommentResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<CommentResponse>> call, @NonNull Response<List<CommentResponse>> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    commentAdapter.setComments(response.body());
                    tvEmpty.setVisibility(View.GONE);
                    rvComments.setVisibility(View.VISIBLE);
                } else {
                    tvEmpty.setVisibility(View.VISIBLE);
                    rvComments.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<CommentResponse>> call, @NonNull Throwable t) {
                progress.setVisibility(View.GONE);
                List<CommentResponse> fallback = MockDataGenerator.getSampleComments(trip.getId());
                if (!fallback.isEmpty()) {
                    commentAdapter.setComments(fallback);
                    tvEmpty.setVisibility(View.GONE);
                    rvComments.setVisibility(View.VISIBLE);
                } else {
                    tvEmpty.setVisibility(View.VISIBLE);
                    rvComments.setVisibility(View.GONE);
                }
            }
        });

        // Send Comment
        btnSend.setOnClickListener(v -> {
            String text = etInput.getText() != null ? etInput.getText().toString().trim() : "";
            if (text.isEmpty()) return;

            if (!SharedPrefManager.getInstance(this).isLoggedIn()) {
                Toast.makeText(this, "Please log in to comment", Toast.LENGTH_SHORT).show();
                return;
            }

            btnSend.setEnabled(false);
            ApiClient.getApiService(this).addComment(trip.getId(), new CommentRequest(text)).enqueue(new Callback<CommentResponse>() {
                @Override
                public void onResponse(@NonNull Call<CommentResponse> call, @NonNull Response<CommentResponse> response) {
                    btnSend.setEnabled(true);
                    if (response.isSuccessful() && response.body() != null) {
                        commentAdapter.addComment(response.body());
                        etInput.setText("");
                        tvEmpty.setVisibility(View.GONE);
                        rvComments.setVisibility(View.VISIBLE);
                        rvComments.scrollToPosition(0);
                        if (trip != null && trip.getId() != null) {
                            fetchTripInsights(trip.getId());
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<CommentResponse> call, @NonNull Throwable t) {
                    btnSend.setEnabled(true);
                    // Add local demo comment for instant offline feedback
                    CommentResponse localComment = new CommentResponse();
                    localComment.setId(System.currentTimeMillis());
                    localComment.setUserId(SharedPrefManager.getInstance(TripDetailsActivity.this).getUserId());
                    localComment.setAuthorName(SharedPrefManager.getInstance(TripDetailsActivity.this).getUserName());
                    localComment.setContent(text);
                    localComment.setCreatedAt("Just now");
                    commentAdapter.addComment(localComment);
                    etInput.setText("");
                    tvEmpty.setVisibility(View.GONE);
                    rvComments.setVisibility(View.VISIBLE);
                    rvComments.scrollToPosition(0);
                    Toast.makeText(TripDetailsActivity.this, "Comment posted!", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void updateLikeUI(boolean isLiked, int count) {
        binding.tvLikeCountBottom.setText(String.valueOf(count));
        if (isLiked) {
            binding.ivLikeBottom.setImageResource(R.drawable.ic_heart_filled);
            binding.ivLikeBottom.setColorFilter(ContextCompat.getColor(this, R.color.error));
        } else {
            binding.ivLikeBottom.setImageResource(R.drawable.ic_heart);
            binding.ivLikeBottom.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
        }
    }

    private void updateSaveUI(boolean isSaved) {
        if (isSaved) {
            binding.ivSaveBottom.setImageResource(R.drawable.ic_bookmark_filled);
            binding.ivSaveBottom.setColorFilter(ContextCompat.getColor(this, R.color.accent));
            binding.btnBookmarkTop.setImageResource(R.drawable.ic_bookmark_filled);
            binding.btnBookmarkTop.setColorFilter(ContextCompat.getColor(this, R.color.accent));
            binding.tvSaveLabel.setText("Saved");
        } else {
            binding.ivSaveBottom.setImageResource(R.drawable.ic_nav_saved);
            binding.ivSaveBottom.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
            binding.btnBookmarkTop.setImageResource(R.drawable.ic_nav_saved);
            binding.btnBookmarkTop.setColorFilter(ContextCompat.getColor(this, R.color.white));
            binding.tvSaveLabel.setText("Save");
        }
    }

    private void showExportDialog() {
        if (trip == null) {
            Toast.makeText(this, "Trip information is loading...", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] options = {"📄 Save as PDF / Print Document", "📋 Share Complete Travel Plan"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Export Offline Itinerary")
                .setIcon(R.drawable.ic_download)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        ItineraryExportHelper.printOrSavePdf(this, trip);
                    } else if (which == 1) {
                        ItineraryExportHelper.shareAsText(this, trip);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void shareTrip() {
        if (trip == null) return;
        ItineraryExportHelper.shareAsText(this, trip);
    }

    private void setupInsightsUI() {
        if (localFoodAdapter == null) {
            localFoodAdapter = new LocalFoodAdapter(food -> {
                if (food != null) {
                    showSupportingCommentsDialog("Supporting Comments for “" + food.getFoodName() + "”", food.getSupportingComments());
                }
            });
            binding.rvLocalFoods.setLayoutManager(new LinearLayoutManager(this));
            binding.rvLocalFoods.setAdapter(localFoodAdapter);
        }

        if (travelerWeatherReportAdapter == null) {
            travelerWeatherReportAdapter = new TravelerWeatherReportAdapter(report -> {
                if (report != null && report.getSupportingComment() != null) {
                    showSupportingCommentsDialog("Weather Observation: " + report.getObservedLocation(),
                            Collections.singletonList(report.getSupportingComment()));
                }
            });
            binding.rvTravelerWeatherReports.setLayoutManager(new LinearLayoutManager(this));
            binding.rvTravelerWeatherReports.setAdapter(travelerWeatherReportAdapter);
        }

        if (forecastDayAdapter == null) {
            forecastDayAdapter = new ForecastDayAdapter();
            binding.rvForecastDays.setLayoutManager(new LinearLayoutManager(this));
            binding.rvForecastDays.setAdapter(forecastDayAdapter);
        }
    }

    private void fetchTripInsights(long tripId) {
        ApiClient.getApiService(this).getTripInsights(tripId).enqueue(new Callback<TripInsightsResponse>() {
            @Override
            public void onResponse(@NonNull Call<TripInsightsResponse> call, @NonNull Response<TripInsightsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    bindTripInsights(response.body());
                } else {
                    bindTripInsights(MockDataGenerator.getSampleTripInsights(tripId));
                }
            }

            @Override
            public void onFailure(@NonNull Call<TripInsightsResponse> call, @NonNull Throwable t) {
                bindTripInsights(MockDataGenerator.getSampleTripInsights(tripId));
            }
        });
    }

    private void bindTripInsights(TripInsightsResponse insights) {
        if (binding == null || insights == null) return;

        List<FoodRecommendation> foods = insights.getLocalFoods();
        if (foods != null && !foods.isEmpty()) {
            binding.rvLocalFoods.setVisibility(View.VISIBLE);
            binding.llLocalFoodsEmptyState.setVisibility(View.GONE);
            localFoodAdapter.setItems(foods);
            String badge = foods.size() + (foods.size() == 1 ? " Dish" : " Dishes");
            binding.tvLocalFoodsCountBadge.setText(badge);
        } else {
            binding.rvLocalFoods.setVisibility(View.GONE);
            binding.llLocalFoodsEmptyState.setVisibility(View.VISIBLE);
            binding.tvLocalFoodsCountBadge.setText("0 Dishes");
        }

        List<TravelerWeatherReport> reports = insights.getTravelerWeatherReports();
        if (reports != null && !reports.isEmpty()) {
            binding.rvTravelerWeatherReports.setVisibility(View.VISIBLE);
            binding.llTravelerReportsEmptyState.setVisibility(View.GONE);
            travelerWeatherReportAdapter.setItems(reports);
            String badge = reports.size() + (reports.size() == 1 ? " Report" : " Reports");
            binding.tvWeatherReportsCountBadge.setText(badge);
        } else {
            binding.rvTravelerWeatherReports.setVisibility(View.GONE);
            binding.llTravelerReportsEmptyState.setVisibility(View.VISIBLE);
            binding.tvWeatherReportsCountBadge.setText("0 Reports");
        }
    }

    private void fetchLiveForecast(long tripId, String destination) {
        String dest = destination != null ? destination : "Destination";
        binding.tvLiveForecastDestination.setText("Live conditions for " + dest);

        ApiClient.getApiService(this).getLiveForecast(tripId).enqueue(new Callback<LiveForecastResponse>() {
            @Override
            public void onResponse(@NonNull Call<LiveForecastResponse> call, @NonNull Response<LiveForecastResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isAvailable()) {
                    bindLiveForecast(response.body());
                } else {
                    LiveForecastResponse fallback = MockDataGenerator.getSampleLiveForecast(tripId, dest);
                    if (response.isSuccessful() && response.body() != null && response.body().getMessage() != null) {
                        fallback.setMessage(response.body().getMessage());
                    }
                    bindLiveForecast(fallback);
                }
            }

            @Override
            public void onFailure(@NonNull Call<LiveForecastResponse> call, @NonNull Throwable t) {
                bindLiveForecast(MockDataGenerator.getSampleLiveForecast(tripId, dest));
            }
        });
    }

    private void bindLiveForecast(LiveForecastResponse forecast) {
        if (binding == null || forecast == null) return;

        if (forecast.isAvailable() && forecast.getTempC() != null) {
            binding.llLiveForecastContent.setVisibility(View.VISIBLE);
            binding.llLiveForecastUnavailable.setVisibility(View.GONE);

            binding.tvLiveTemp.setText(String.format(Locale.getDefault(), "%.0f°C", forecast.getTempC()));
            binding.tvLiveCondition.setText(forecast.getConditionText() != null ? forecast.getConditionText() : "Clear");

            if (forecast.getHighTempC() != null && forecast.getLowTempC() != null) {
                binding.tvLiveHighLow.setVisibility(View.VISIBLE);
                binding.tvLiveHighLow.setText(String.format(Locale.getDefault(), "H: %.0f° / L: %.0f°C", forecast.getHighTempC(), forecast.getLowTempC()));
            } else {
                binding.tvLiveHighLow.setVisibility(View.GONE);
            }

            StringBuilder details = new StringBuilder();
            if (forecast.getHumidity() != null) {
                details.append("Humidity: ").append(forecast.getHumidity()).append("%");
            }
            if (forecast.getWindKph() != null) {
                if (details.length() > 0) details.append(" • ");
                details.append(String.format(Locale.getDefault(), "%.0f km/h", forecast.getWindKph()));
            }
            if (forecast.getFeelsLikeC() != null) {
                if (details.length() > 0) details.append(" • ");
                details.append(String.format(Locale.getDefault(), "Feels %.0f°C", forecast.getFeelsLikeC()));
            }
            binding.tvLiveHumidityWind.setText(details.toString());

            String iconUrl = forecast.getConditionIcon();
            if (iconUrl != null && !iconUrl.isEmpty()) {
                if (iconUrl.startsWith("//")) {
                    iconUrl = "https:" + iconUrl;
                }
                Glide.with(this)
                        .load(iconUrl)
                        .placeholder(R.drawable.ic_location)
                        .error(R.drawable.ic_location)
                        .into(binding.ivLiveWeatherIcon);
            } else {
                binding.ivLiveWeatherIcon.setImageResource(R.drawable.ic_location);
            }

            if (forecast.getForecastDays() != null && !forecast.getForecastDays().isEmpty()) {
                forecastDayAdapter.setItems(forecast.getForecastDays());
                binding.rvForecastDays.setVisibility(View.VISIBLE);
            } else {
                binding.rvForecastDays.setVisibility(View.GONE);
            }
        } else {
            binding.llLiveForecastContent.setVisibility(View.GONE);
            binding.llLiveForecastUnavailable.setVisibility(View.VISIBLE);
            if (forecast.getMessage() != null && !forecast.getMessage().isEmpty()) {
                binding.tvLiveForecastUnavailableMsg.setText(forecast.getMessage());
            } else {
                binding.tvLiveForecastUnavailableMsg.setText("Live forecast is temporarily unavailable. Check traveler-reported conditions below.");
            }
        }
    }

    private void showSupportingCommentsDialog(String title, List<SupportingComment> comments) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_supporting_comments, null);
        dialog.setContentView(view);

        TextView tvTitle = view.findViewById(R.id.tv_dialog_insight_title);
        RecyclerView rvComments = view.findViewById(R.id.rv_supporting_comments);
        TextView tvEmpty = view.findViewById(R.id.tv_empty_supporting_comments);
        MaterialButton btnClose = view.findViewById(R.id.btn_close_dialog);

        if (title != null) {
            tvTitle.setText(title);
        }

        SupportingCommentAdapter adapter = new SupportingCommentAdapter();
        rvComments.setLayoutManager(new LinearLayoutManager(this));
        rvComments.setAdapter(adapter);

        if (comments != null && !comments.isEmpty()) {
            adapter.setItems(comments);
            rvComments.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        } else {
            rvComments.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        }

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
