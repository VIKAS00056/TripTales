package com.example.triptales.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.triptales.models.PackingItem;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class PackingListHelper {

    private static final String PREF_NAME = "triptales_packing_prefs";
    private static final String KEY_CHECKED_PREFIX = "packing_checked_";
    private static final String KEY_CUSTOM_PREFIX = "packing_custom_";

    public static List<String> getDefaultItemsForCategory(String category) {
        List<String> items = new ArrayList<>();
        if (category == null) category = "Adventure";

        switch (category.toLowerCase()) {
            case "beach":
                items.add("🧴 High SPF Sunscreen & Aloe Vera");
                items.add("🕶️ Polarized UV Sunglasses & Hat");
                items.add("🩱 Swimwear / Quick-dry Rashguard");
                items.add("📱 Waterproof Phone Pouch");
                items.add("🏖️ Microfiber Quick-Dry Towel");
                items.add("🩴 Water Shoes & Flip-flops");
                items.add("🎒 Sand-Proof Dry Bag");
                break;
            case "trekking":
            case "adventure":
                items.add("🥾 Sturdy Trekking Boots & Wool Socks");
                items.add("🧥 Thermal Base Layers & Fleece Jacket");
                items.add("🦯 Lightweight Trekking Poles");
                items.add("🔦 LED Headlamp & Spare Batteries");
                items.add("🩹 First Aid Kit (Diamox, ORS, Bandages)");
                items.add("💧 Water Purification Tablets / Lifestraw");
                items.add("🌧️ Waterproof Rain Poncho & Bag Cover");
                items.add("🔋 20,000mAh Heavy Duty Power Bank");
                break;
            case "road trips":
                items.add("🚗 Tyre Pressure Gauge & Portable Inflator");
                items.add("🔌 Fast Car Charger & Strong Phone Mount");
                items.add("🗺️ Downloaded Offline Google Maps");
                items.add("💵 Emergency Physical Cash & Toll Change");
                items.add("🔦 Emergency Flashlight & Multi-Tool");
                items.add("🩹 Motion Sickness Pills & First Aid Kit");
                items.add("💧 Reusable 2L Water Canteen");
                break;
            case "historical":
                items.add("👟 Cushioned Walking Shoes for Paved Trails");
                items.add("🧣 Modest Scarf / Shawl for Monuments");
                items.add("🎟️ Physical / Digital Entry Pass Printouts");
                items.add("📷 Camera with Extra Memory Card");
                items.add("☂️ Compact UV Umbrella & Sun Hat");
                items.add("💧 Insulated Stainless Steel Flask");
                break;
            case "nature":
            default:
                items.add("🦟 DEET Insect Repellent & Roll-on");
                items.add("🔭 Compact Binoculars for Wildlife");
                items.add("🥾 Comfortable Trail Walking Shoes");
                items.add("🧥 Breathable Earth-Toned Long Sleeves");
                items.add("🌧️ Packable Lightweight Rain Shell");
                items.add("🔋 Power Bank & Camera Kit");
                items.add("🩹 Antiseptic Cream & Bandages");
                break;
        }
        return items;
    }

    public static List<PackingItem> getPackingItems(Context context, long tripId, String category) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> checkedTitles = prefs.getStringSet(KEY_CHECKED_PREFIX + tripId, new HashSet<>());
        Set<String> customTitles = prefs.getStringSet(KEY_CUSTOM_PREFIX + tripId, new LinkedHashSet<>());

        List<PackingItem> result = new ArrayList<>();

        // 1. Add Default Items for this Category
        List<String> defaults = getDefaultItemsForCategory(category);
        for (String def : defaults) {
            boolean checked = checkedTitles != null && checkedTitles.contains(def);
            result.add(new PackingItem(def, checked, false));
        }

        // 2. Add User's Custom Items
        if (customTitles != null) {
            for (String cust : customTitles) {
                boolean checked = checkedTitles != null && checkedTitles.contains(cust);
                result.add(new PackingItem(cust, checked, true));
            }
        }

        return result;
    }

    public static void toggleItemChecked(Context context, long tripId, String title, boolean isChecked) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> checked = new HashSet<>(prefs.getStringSet(KEY_CHECKED_PREFIX + tripId, new HashSet<>()));
        if (isChecked) {
            checked.add(title);
        } else {
            checked.remove(title);
        }
        prefs.edit().putStringSet(KEY_CHECKED_PREFIX + tripId, checked).apply();
    }

    public static void addCustomItem(Context context, long tripId, String title) {
        if (title == null || title.trim().isEmpty()) return;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> custom = new LinkedHashSet<>(prefs.getStringSet(KEY_CUSTOM_PREFIX + tripId, new LinkedHashSet<>()));
        custom.add(title.trim());
        prefs.edit().putStringSet(KEY_CUSTOM_PREFIX + tripId, custom).apply();
    }

    public static void removeCustomItem(Context context, long tripId, String title) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> custom = new LinkedHashSet<>(prefs.getStringSet(KEY_CUSTOM_PREFIX + tripId, new LinkedHashSet<>()));
        custom.remove(title);
        prefs.edit().putStringSet(KEY_CUSTOM_PREFIX + tripId, custom).apply();

        // Also remove from checked if it was checked
        toggleItemChecked(context, tripId, title, false);
    }
}
