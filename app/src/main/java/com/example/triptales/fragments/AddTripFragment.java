package com.example.triptales.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.triptales.R;
import com.example.triptales.api.ApiClient;
import com.example.triptales.databinding.FragmentAddTripBinding;
import com.example.triptales.models.CreateTripRequest;
import com.example.triptales.models.RouteStop;
import com.example.triptales.models.TripResponse;
import com.example.triptales.utils.Constants;
import com.example.triptales.utils.MapUtils;
import com.example.triptales.utils.SharedPrefManager;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddTripFragment extends Fragment {

    private FragmentAddTripBinding binding;
    private final List<RouteStop> stopsList = new ArrayList<>();

    public AddTripFragment() {
        // Required empty public constructor
    }

    public static AddTripFragment newInstance() {
        return new AddTripFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAddTripBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupDropdowns();
        setupCoverImagePreview();
        setupStopsBuilder();
        setupExpenseCalculators();
        setupActionButtons();
    }

    private void setupDropdowns() {
        if (getContext() != null) {
            // Category Dropdown (excluding "All")
            List<String> categories = new ArrayList<>(Arrays.asList(Constants.CATEGORIES));
            categories.remove("All");
            ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                    getContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    categories
            );
            binding.actCategory.setAdapter(categoryAdapter);
            if (!categories.isEmpty()) {
                binding.actCategory.setText(categories.get(0), false);
                updateCategoryCoverImage(categories.get(0));
            }

            binding.actCategory.setOnItemClickListener((parent, v, position, id) -> {
                String selected = (String) parent.getItemAtPosition(position);
                updateCategoryCoverImage(selected);
            });

            // Transport Mode Dropdown
            ArrayAdapter<String> transportAdapter = new ArrayAdapter<>(
                    getContext(),
                    android.R.layout.simple_dropdown_item_1line,
                    Constants.TRANSPORT_MODES
            );
            binding.actTransportMode.setAdapter(transportAdapter);
            if (Constants.TRANSPORT_MODES.length > 0) {
                binding.actTransportMode.setText(Constants.TRANSPORT_MODES[0], false);
            }
        }
    }

    private void setupCoverImagePreview() {
        binding.etCoverUrl.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String url = s.toString().trim();
                if (!url.isEmpty() && getContext() != null) {
                    Glide.with(AddTripFragment.this)
                            .load(url)
                            .placeholder(R.drawable.bg_badge)
                            .error(R.drawable.bg_badge)
                            .into(binding.ivCoverPreview);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void updateCategoryCoverImage(String category) {
        if (binding == null || getContext() == null) return;
        String currentCustomUrl = binding.etCoverUrl.getText() != null ? binding.etCoverUrl.getText().toString().trim() : "";
        if (!currentCustomUrl.isEmpty()) return; // Keep custom image if entered

        String defaultImage = getDefaultCoverForCategory(category);
        Glide.with(this)
                .load(defaultImage)
                .centerCrop()
                .placeholder(R.drawable.bg_badge)
                .into(binding.ivCoverPreview);
    }

    private String getDefaultCoverForCategory(String category) {
        if (category == null) return "https://images.unsplash.com/photo-1488646953014-85cb44e25828?w=800";
        switch (category.toLowerCase()) {
            case "adventure":
                return "https://images.unsplash.com/photo-1626621341517-bbf3d9990a23?w=800";
            case "nature":
                return "https://images.unsplash.com/photo-1596176530529-78163a4f7af2?w=800";
            case "beach":
                return "https://images.unsplash.com/photo-1512343879784-a960bf40e7f2?w=800";
            case "historical":
                return "https://images.unsplash.com/photo-1577083552431-6e5fd01aa342?w=800";
            case "trekking":
                return "https://images.unsplash.com/photo-1551632811-561732d1e306?w=800";
            case "road trips":
                return "https://images.unsplash.com/photo-1581793745862-99fde7fa73d2?w=800";
            default:
                return "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800";
        }
    }

    private void setupStopsBuilder() {
        binding.btnAddStop.setOnClickListener(v -> addStopFromInput());
        renderStops();
    }

    private void addStopFromInput() {
        if (binding == null) return;
        String stopName = binding.etNewStopName.getText() != null ? binding.etNewStopName.getText().toString().trim() : "";
        if (stopName.isEmpty()) {
            Toast.makeText(getContext(), "Please enter a place or stop name", Toast.LENGTH_SHORT).show();
            binding.etNewStopName.requestFocus();
            return;
        }

        int day = 1;
        String dayStr = binding.etNewStopDay.getText() != null ? binding.etNewStopDay.getText().toString().trim() : "";
        if (!dayStr.isEmpty()) {
            try {
                day = Math.max(1, Integer.parseInt(dayStr));
            } catch (NumberFormatException ignored) {}
        }

        String mapLink = binding.etNewStopMapLink.getText() != null ? binding.etNewStopMapLink.getText().toString().trim() : "";

        RouteStop stop = new RouteStop(stopsList.size() + 1, stopName, "", "", day, mapLink);
        stopsList.add(stop);
        binding.etNewStopName.setText("");
        binding.etNewStopMapLink.setText("");
        binding.etNewStopDay.setText(String.valueOf(day));
        renderStops();
    }

    private void renderStops() {
        if (binding == null || getContext() == null) return;
        binding.llStopsContainer.removeAllViews();

        int count = stopsList.size();
        binding.tvStopsCountBadge.setText(count == 1 ? "1 stop added" : count + " stops added");

        if (stopsList.isEmpty()) {
            binding.tvNoStopsMsg.setVisibility(View.VISIBLE);
        } else {
            binding.tvNoStopsMsg.setVisibility(View.GONE);
            LayoutInflater inflater = LayoutInflater.from(getContext());

            for (int i = 0; i < stopsList.size(); i++) {
                final int index = i;
                final RouteStop stop = stopsList.get(i);

                View stopView = inflater.inflate(R.layout.item_added_stop, binding.llStopsContainer, false);
                TextView tvBadge = stopView.findViewById(R.id.tv_stop_badge);
                TextView tvDayBadge = stopView.findViewById(R.id.tv_added_stop_day);
                TextView tvName = stopView.findViewById(R.id.tv_stop_name);
                TextView tvOpenMapsLabel = stopView.findViewById(R.id.tv_open_maps_label);
                TextView tvMapLink = stopView.findViewById(R.id.tv_stop_map_link);
                View btnOpenMaps = stopView.findViewById(R.id.btn_open_stop_maps);
                ImageButton btnDelete = stopView.findViewById(R.id.btn_delete_stop);

                tvBadge.setText(String.valueOf(index + 1));
                if (tvDayBadge != null) {
                    tvDayBadge.setText("Day " + stop.getDayNumber());
                }
                tvName.setText(stop.getLocationName());

                boolean hasMapLink = stop.getMapLink() != null && !stop.getMapLink().trim().isEmpty();
                if (hasMapLink) {
                    if (tvOpenMapsLabel != null) {
                        tvOpenMapsLabel.setText("Open Map Link");
                    }
                    if (tvMapLink != null) {
                        tvMapLink.setVisibility(View.VISIBLE);
                        tvMapLink.setText("🔗 " + stop.getMapLink());
                    }
                } else {
                    if (tvOpenMapsLabel != null) {
                        tvOpenMapsLabel.setText("View on Google Maps");
                    }
                    if (tvMapLink != null) {
                        tvMapLink.setVisibility(View.GONE);
                    }
                }

                // Click to view exact stop directly on Google Maps or open provided custom link
                btnOpenMaps.setOnClickListener(v -> MapUtils.openMapLinkOrLocation(getContext(), stop.getMapLink(), stop.getLocationName()));

                // Delete stop and re-order
                btnDelete.setOnClickListener(v -> {
                    stopsList.remove(index);
                    for (int j = 0; j < stopsList.size(); j++) {
                        stopsList.get(j).setStopOrder(j + 1);
                    }
                    renderStops();
                });

                binding.llStopsContainer.addView(stopView);
            }
        }
    }

    private void setupExpenseCalculators() {
        TextWatcher calculationWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateExpenses();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        binding.etExpTransport.addTextChangedListener(calculationWatcher);
        binding.etExpAccommodation.addTextChangedListener(calculationWatcher);
        binding.etExpFood.addTextChangedListener(calculationWatcher);
        binding.etExpTickets.addTextChangedListener(calculationWatcher);
        binding.etExpActivities.addTextChangedListener(calculationWatcher);
        binding.etExpOther.addTextChangedListener(calculationWatcher);
        binding.etNumTravellers.addTextChangedListener(calculationWatcher);
    }

    private void calculateExpenses() {
        if (binding == null) return;

        double transport = parseDouble(binding.etExpTransport.getText());
        double stay = parseDouble(binding.etExpAccommodation.getText());
        double food = parseDouble(binding.etExpFood.getText());
        double tickets = parseDouble(binding.etExpTickets.getText());
        double activities = parseDouble(binding.etExpActivities.getText());
        double other = parseDouble(binding.etExpOther.getText());

        double total = transport + stay + food + tickets + activities + other;

        int travellers = 1;
        if (binding.etNumTravellers.getText() != null) {
            String travellersStr = binding.etNumTravellers.getText().toString().trim();
            if (!travellersStr.isEmpty()) {
                try {
                    travellers = Math.max(1, Integer.parseInt(travellersStr));
                } catch (NumberFormatException ignored) {}
            }
        }

        double costPerPerson = total / travellers;

        binding.tvTotalExpenseSummary.setText(
                String.format(Locale.getDefault(), "Total Estimated Expense: ₹%,.2f", total)
        );
        binding.tvCostPerPersonSummary.setText(
                String.format(Locale.getDefault(), "Cost Per Person: ₹%,.2f (%d traveller%s)",
                        costPerPerson, travellers, travellers > 1 ? "s" : "")
        );
    }

    private double parseDouble(Editable text) {
        if (text == null) return 0.0;
        String val = text.toString().trim();
        if (val.isEmpty()) return 0.0;
        try {
            return Double.parseDouble(val);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private void setupActionButtons() {
        // Quick Autofill sample journey
        binding.btnAutofillExample.setOnClickListener(v -> autofillSampleTrip());

        // Clear form
        binding.btnClearForm.setOnClickListener(v -> resetForm());

        // Preview Route in Google Maps (Zero API key needed)
        binding.btnPreviewRouteMaps.setOnClickListener(v -> {
            String origin = getFieldText(binding.etStartingLoc.getText());
            String dest = getFieldText(binding.etDestination.getText());

            if (TextUtils.isEmpty(dest)) {
                Toast.makeText(getContext(), "Please specify a destination to preview on Maps", Toast.LENGTH_SHORT).show();
                binding.etDestination.requestFocus();
                return;
            }

            MapUtils.openRouteInMaps(getContext(), origin, dest, getStopNames());
        });

        binding.btnSaveDraft.setOnClickListener(v -> submitTrip("DRAFT"));

        binding.btnPublishTrip.setOnClickListener(v -> {
            if (validateForm()) {
                submitTrip("PUBLISHED");
            }
        });
    }

    private List<String> getStopNames() {
        List<String> names = new ArrayList<>();
        for (RouteStop rs : stopsList) {
            names.add(rs.getLocationName());
        }
        return names;
    }

    private void autofillSampleTrip() {
        if (binding == null) return;

        binding.etTitle.setText("Scenic Himalayan Circuit to Manali & Rohtang");
        binding.etStartingLoc.setText("Chandigarh");
        binding.etDestination.setText("Manali");
        binding.etNumDays.setText("5");
        binding.etNumTravellers.setText("2");
        binding.actCategory.setText("Adventure", false);
        updateCategoryCoverImage("Adventure");

        binding.etDescription.setText("An unforgettable mountain road trip crossing Bilaspur, Kullu Valley, and up to the snow-covered Rohtang Pass.");

        // Clear and add sample route stops with day scheduling and map links
        stopsList.clear();
        stopsList.add(new RouteStop(1, "Bilaspur & Govind Sagar Lake", "135 km from Chandigarh", "Enchanting sunrise lake views and breakfast stop.", 1, "https://maps.google.com/?q=Govind+Sagar+Lake+Bilaspur"));
        stopsList.add(new RouteStop(2, "Pandoh Dam & Beas River View", "95 km from Bilaspur", "Majestic water releases and green canyon overlook.", 2, "https://maps.google.com/?q=Pandoh+Dam+Mandi"));
        stopsList.add(new RouteStop(3, "Kullu Shawl Valley & Rafting Point", "68 km from Pandoh Dam", "Grade III river rafting on Beas and woollen shawl markets.", 2, "https://maps.google.com/?q=Kullu+Valley+Himachal"));
        stopsList.add(new RouteStop(4, "Solang Valley & Rohtang Snow Pass", "52 km from Kullu", "Skiing slopes, high Himalayan pass at 3,978 meters.", 3, "https://maps.google.com/?q=Rohtang+Pass+Himachal"));
        renderStops();
        binding.etNewStopDay.setText("3");

        binding.etRouteDesc.setText("National Highway 3 via Atal Tunnel. Excellent tarmac road with panoramic Himalayan valley vistas.");

        binding.actTransportMode.setText("Car", false);
        binding.etHotelName.setText("Snow Valley Resorts");
        binding.etStayType.setText("Resort");
        binding.etNumNights.setText("4");
        binding.etStayReview.setText("Warm cedar-panelled rooms, heated blankets, panoramic valley views, and buffet breakfast.");

        binding.etFamousFood.setText("Himachali Siddu, Trout Fish, Hot Kadhi Chawal");
        binding.etRestaurantRecs.setText("Cafe 1947, Johnson's Cafe, Chopsticks");

        binding.etExpTransport.setText("6500");
        binding.etExpAccommodation.setText("8000");
        binding.etExpFood.setText("3500");
        binding.etExpTickets.setText("1200");
        binding.etExpActivities.setText("2500");
        binding.etExpOther.setText("1500");
        calculateExpenses();

        binding.etBestMoments.setText("Catching the sunrise over Rohtang Pass and paragliding 2,000 feet above Solang Valley.");
        binding.etProblemsFaced.setText("Heavy traffic near tunnel during peak hours; start before 7:00 AM.");
        binding.etTravelTips.setText("Book your Rohtang Pass permit online 2 days in advance. Carry warm windproof jackets and power banks.");
        binding.etBestTime.setText("May to June & September to November");

        Toast.makeText(getContext(), "✨ Sample road trip autofilled! You can edit or publish directly.", Toast.LENGTH_SHORT).show();
    }

    private void submitTrip(String status) {
        if (getContext() == null) return;

        if (!SharedPrefManager.getInstance(getContext()).isLoggedIn()) {
            Toast.makeText(getContext(), "Please log in to publish your trip", Toast.LENGTH_LONG).show();
            return;
        }

        setLoading(true);

        CreateTripRequest req = new CreateTripRequest();
        req.setTitle(getFieldText(binding.etTitle.getText()));
        req.setStartingLocation(getFieldText(binding.etStartingLoc.getText()));
        req.setDestination(getFieldText(binding.etDestination.getText()));

        String daysStr = getFieldText(binding.etNumDays.getText());
        req.setDuration(!daysStr.isEmpty() ? Integer.parseInt(daysStr) : 1);

        String travStr = getFieldText(binding.etNumTravellers.getText());
        req.setTravellerCount(!travStr.isEmpty() ? Integer.parseInt(travStr) : 1);

        String category = binding.actCategory.getText().toString().trim();
        req.setCategory(category.isEmpty() ? "Adventure" : category);

        String transport = binding.actTransportMode.getText().toString().trim();
        req.setTransportType(transport.isEmpty() ? "Car" : transport);

        req.setDescription(getFieldText(binding.etDescription.getText()));

        // Set stops from our dynamic list
        req.setIntermediateStops(getStopNames());
        req.setRouteDetails(new ArrayList<>(stopsList));
        req.setRouteDescription(getFieldText(binding.etRouteDesc.getText()));

        // Set cover image
        String customCover = getFieldText(binding.etCoverUrl.getText());
        req.setCoverImageUrl(!customCover.isEmpty() ? customCover : getDefaultCoverForCategory(req.getCategory()));

        req.setHotelName(getFieldText(binding.etHotelName.getText()));
        req.setStayType(getFieldText(binding.etStayType.getText()));
        String nightsStr = getFieldText(binding.etNumNights.getText());
        if (!nightsStr.isEmpty()) {
            req.setNumberOfNights(Integer.parseInt(nightsStr));
        }
        req.setStayReview(getFieldText(binding.etStayReview.getText()));

        req.setFamousLocalFood(getFieldText(binding.etFamousFood.getText()));
        req.setRecommendedRestaurants(getFieldText(binding.etRestaurantRecs.getText()));

        req.setTransportExpense(parseDouble(binding.etExpTransport.getText()));
        req.setAccommodationExpense(parseDouble(binding.etExpAccommodation.getText()));
        req.setFoodExpense(parseDouble(binding.etExpFood.getText()));
        req.setTicketsExpense(parseDouble(binding.etExpTickets.getText()));
        req.setActivitiesExpense(parseDouble(binding.etExpActivities.getText()));
        req.setOtherExpense(parseDouble(binding.etExpOther.getText()));

        req.setBestMoments(getFieldText(binding.etBestMoments.getText()));
        req.setProblemsFaced(getFieldText(binding.etProblemsFaced.getText()));
        req.setTravelTips(getFieldText(binding.etTravelTips.getText()));
        req.setBestTimeToVisit(getFieldText(binding.etBestTime.getText()));
        req.setStatus(status);

        ApiClient.getApiService(getContext()).createTrip(req).enqueue(new Callback<TripResponse>() {
            @Override
            public void onResponse(@NonNull Call<TripResponse> call, @NonNull Response<TripResponse> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    String msg = "PUBLISHED".equals(status) ? "🎉 Trip published successfully!" : "Trip saved as draft";
                    Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
                    resetForm();

                    // Navigate to Explore to see the new trip
                    if (getActivity() != null) {
                        requireActivity().getSupportFragmentManager()
                                .beginTransaction()
                                .replace(R.id.fragment_container, ExploreFragment.newInstance())
                                .commit();
                    }
                } else {
                    String err = "Failed to save trip";
                    try {
                        if (response.errorBody() != null) {
                            JSONObject json = new JSONObject(response.errorBody().string());
                            if (json.has("message")) err = json.getString("message");
                        }
                    } catch (Exception ignored) {}
                    Toast.makeText(getContext(), err, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<TripResponse> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateForm() {
        String title = getFieldText(binding.etTitle.getText());
        if (title.isEmpty()) {
            binding.tilTitle.setError("Please enter a trip title");
            binding.etTitle.requestFocus();
            return false;
        } else {
            binding.tilTitle.setError(null);
        }

        String startingLoc = getFieldText(binding.etStartingLoc.getText());
        if (startingLoc.isEmpty()) {
            binding.tilStartingLoc.setError("Starting location is required");
            binding.etStartingLoc.requestFocus();
            return false;
        } else {
            binding.tilStartingLoc.setError(null);
        }

        String destination = getFieldText(binding.etDestination.getText());
        if (destination.isEmpty()) {
            binding.tilDestination.setError("Destination is required");
            binding.etDestination.requestFocus();
            return false;
        } else {
            binding.tilDestination.setError(null);
        }

        return true;
    }

    private void resetForm() {
        if (binding == null) return;
        binding.etTitle.setText("");
        binding.etStartingLoc.setText("");
        binding.etDestination.setText("");
        binding.etNumDays.setText("");
        binding.etNumTravellers.setText("");
        binding.etDescription.setText("");
        binding.etCoverUrl.setText("");
        stopsList.clear();
        binding.etNewStopName.setText("");
        binding.etNewStopMapLink.setText("");
        binding.etNewStopDay.setText("1");
        renderStops();
        binding.etRouteDesc.setText("");
        binding.etHotelName.setText("");
        binding.etStayType.setText("");
        binding.etNumNights.setText("");
        binding.etStayReview.setText("");
        binding.etFamousFood.setText("");
        binding.etRestaurantRecs.setText("");
        binding.etExpTransport.setText("");
        binding.etExpAccommodation.setText("");
        binding.etExpFood.setText("");
        binding.etExpTickets.setText("");
        binding.etExpActivities.setText("");
        binding.etExpOther.setText("");
        binding.etBestMoments.setText("");
        binding.etProblemsFaced.setText("");
        binding.etTravelTips.setText("");
        binding.etBestTime.setText("");
        calculateExpenses();
    }

    private void setLoading(boolean isLoading) {
        if (binding == null) return;
        binding.btnPublishTrip.setEnabled(!isLoading);
        binding.btnSaveDraft.setEnabled(!isLoading);
        binding.btnPublishTrip.setText(isLoading ? "Submitting..." : getString(R.string.btn_publish_trip));
    }

    private String getFieldText(Editable editable) {
        return editable != null ? editable.toString().trim() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
