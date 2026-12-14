package com.example.triptales.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import com.example.triptales.models.PackingItem;
import com.example.triptales.models.RouteStop;
import com.example.triptales.models.TripResponse;

import java.util.List;
import java.util.Locale;

public class ItineraryExportHelper {

    public static String generateFormattedText(TripResponse trip, Context context) {
        if (trip == null) return "";

        StringBuilder sb = new StringBuilder();
        sb.append("====================================\n");
        sb.append("✈️ TRIPTALES OFFLINE TRAVEL ITINERARY\n");
        sb.append("====================================\n\n");

        sb.append("📌 ").append(trip.getTitle()).append("\n");
        sb.append("🗺️ Route: ").append(trip.getStartingLocation()).append(" ➔ ").append(trip.getDestination()).append("\n");
        sb.append("⏱️ Duration: ").append(trip.getDuration()).append(" Days\n");
        sb.append("👥 Travellers: ").append(trip.getTravellerCount()).append("\n");
        sb.append("🏷️ Category: ").append(trip.getCategory()).append(" | 🚗 Mode: ").append(trip.getTransportType()).append("\n");
        sb.append(String.format(Locale.getDefault(), "💰 Total Cost: ₹%,.0f (₹%,.0f / person)\n",
                trip.getTotalCost(), trip.getCostPerPerson()));

        if (trip.getDescription() != null && !trip.getDescription().trim().isEmpty()) {
            sb.append("\n📝 OVERVIEW:\n").append(trip.getDescription().trim()).append("\n");
        }

        // Day-by-Day Stops
        List<RouteStop> stops = trip.getRouteDetails();
        if (stops != null && !stops.isEmpty()) {
            sb.append("\n------------------------------------\n");
            sb.append("🗓️ DAY-BY-DAY ROUTE & STOPS:\n");
            sb.append("------------------------------------\n");

            int lastDay = -1;
            for (RouteStop s : stops) {
                if (s.getDayNumber() != null && s.getDayNumber() != lastDay) {
                    lastDay = s.getDayNumber();
                    sb.append("\n[ Day ").append(lastDay).append(" ]\n");
                }
                sb.append("  • Stop ").append(s.getStopOrder()).append(": ").append(s.getLocationName());
                if (s.getDistanceOrTime() != null && !s.getDistanceOrTime().trim().isEmpty()) {
                    sb.append(" (").append(s.getDistanceOrTime().trim()).append(")");
                }
                sb.append("\n");
                if (s.getDescription() != null && !s.getDescription().trim().isEmpty()) {
                    sb.append("    \"").append(s.getDescription().trim()).append("\"\n");
                }
            }
        }

        // Budget Breakdown
        sb.append("\n------------------------------------\n");
        sb.append("💰 BUDGET & EXPENSE BREAKDOWN:\n");
        sb.append("------------------------------------\n");
        sb.append(String.format(Locale.getDefault(), "🚗 Transport & Fuel: ₹%,.0f\n", trip.getTransportCost()));
        sb.append(String.format(Locale.getDefault(), "🏨 Stay & Hotels:    ₹%,.0f\n", trip.getAccommodationCost()));
        sb.append(String.format(Locale.getDefault(), "🍲 Food & Dining:    ₹%,.0f\n", trip.getFoodCost()));
        sb.append(String.format(Locale.getDefault(), "🎟️ Activities & Misc:₹%,.0f\n", trip.getActivitiesCost()));
        sb.append(String.format(Locale.getDefault(), "💵 TOTAL ESTIMATED:  ₹%,.0f\n", trip.getTotalCost()));

        // Packing Checklist
        if (context != null && trip.getId() != null) {
            List<PackingItem> packing = PackingListHelper.getPackingItems(context, trip.getId(), trip.getCategory());
            if (packing != null && !packing.isEmpty()) {
                sb.append("\n------------------------------------\n");
                sb.append("🎒 PACKING CHECKLIST:\n");
                sb.append("------------------------------------\n");
                for (PackingItem item : packing) {
                    sb.append(item.isChecked() ? "[✓] " : "[ ] ").append(item.getTitle()).append("\n");
                }
            }
        }

        // Travel Tips & Advice
        sb.append("\n------------------------------------\n");
        sb.append("💡 PRACTICAL TIPS & ADVICE:\n");
        sb.append("------------------------------------\n");
        if (trip.getBestMoments() != null && !trip.getBestMoments().isEmpty()) {
            sb.append("✨ Best Moments: ").append(trip.getBestMoments()).append("\n");
        }
        if (trip.getProblemsFaced() != null && !trip.getProblemsFaced().isEmpty()) {
            sb.append("⚠️ Challenges: ").append(trip.getProblemsFaced()).append("\n");
        }
        if (trip.getThingsToAvoid() != null && !trip.getThingsToAvoid().isEmpty()) {
            sb.append("🚫 Things to Avoid: ").append(trip.getThingsToAvoid()).append("\n");
        }
        if (trip.getTravelTips() != null && !trip.getTravelTips().isEmpty()) {
            sb.append("💡 Key Tips: ").append(trip.getTravelTips()).append("\n");
        }
        if (trip.getBestTimeToVisit() != null && !trip.getBestTimeToVisit().isEmpty()) {
            sb.append("🗓️ Best Time: ").append(trip.getBestTimeToVisit()).append("\n");
        }

        sb.append("\n------------------------------------\n");
        sb.append("Generated with TripTales - Travel Inspired, Explore Free.\n");

        return sb.toString();
    }

    public static String generateHtmlDocument(TripResponse trip, Context context) {
        if (trip == null) return "<html><body><h1>Trip Details</h1></body></html>";

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><meta charset='utf-8'>");
        sb.append("<style>");
        sb.append("body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif; margin: 24px; color: #263C32; line-height: 1.5; }");
        sb.append("h1 { color: #205C46; font-size: 24px; margin-bottom: 4px; }");
        sb.append(".subtitle { color: #5B7568; font-size: 14px; margin-bottom: 16px; }");
        sb.append(".badge-container { margin-bottom: 20px; }");
        sb.append(".badge { display: inline-block; background-color: #E8F0EC; color: #205C46; padding: 4px 10px; border-radius: 12px; font-size: 12px; font-weight: bold; margin-right: 6px; }");
        sb.append(".badge-accent { background-color: #FDF3E7; color: #D98534; }");
        sb.append(".card { background: #FFFFFF; border: 1px solid #E2E8E4; border-radius: 12px; padding: 16px; margin-bottom: 18px; }");
        sb.append(".card-title { font-size: 16px; font-weight: bold; color: #205C46; margin-top: 0; margin-bottom: 12px; border-bottom: 2px solid #E8F0EC; padding-bottom: 6px; }");
        sb.append("table { width: 100%; border-collapse: collapse; margin-top: 8px; }");
        sb.append("th, td { text-align: left; padding: 8px 10px; border-bottom: 1px solid #E2E8E4; font-size: 13px; }");
        sb.append("th { background-color: #F7F8F3; color: #5B7568; }");
        sb.append(".total-row { font-weight: bold; background-color: #E8F0EC; color: #153E2F; }");
        sb.append(".day-header { background-color: #205C46; color: #FFFFFF; font-weight: bold; padding: 6px 10px; border-radius: 6px; margin-top: 12px; margin-bottom: 6px; font-size: 13px; }");
        sb.append(".stop-item { padding: 6px 0; border-bottom: 1px dashed #E2E8E4; }");
        sb.append(".stop-name { font-weight: bold; font-size: 14px; color: #263C32; }");
        sb.append(".stop-dist { color: #5B7568; font-size: 12px; }");
        sb.append(".stop-desc { color: #5B7568; font-size: 12px; margin-top: 2px; }");
        sb.append(".checklist-item { font-size: 13px; padding: 4px 0; }");
        sb.append(".tips-box { background-color: #FDF3E7; border-left: 4px solid #F2A65A; padding: 10px 14px; margin-bottom: 10px; border-radius: 4px; font-size: 13px; }");
        sb.append(".footer { text-align: center; color: #98A9A0; font-size: 11px; margin-top: 30px; border-top: 1px solid #E2E8E4; padding-top: 10px; }");
        sb.append("</style></head><body>");

        // Header
        sb.append("<h1>").append(trip.getTitle()).append("</h1>");
        sb.append("<div class='subtitle'>Route: <strong>").append(trip.getStartingLocation()).append(" ➔ ").append(trip.getDestination()).append("</strong></div>");

        // Badges
        sb.append("<div class='badge-container'>");
        sb.append("<span class='badge'>").append(trip.getCategory()).append("</span>");
        sb.append("<span class='badge'>").append(trip.getDuration()).append(" Days</span>");
        sb.append("<span class='badge'>").append(trip.getTravellerCount()).append(" Traveller(s)</span>");
        sb.append("<span class='badge badge-accent'>").append(String.format(Locale.getDefault(), "₹%,.0f / person", trip.getCostPerPerson())).append("</span>");
        sb.append("</div>");

        // Overview
        if (trip.getDescription() != null && !trip.getDescription().trim().isEmpty()) {
            sb.append("<div class='card'>");
            sb.append("<div class='card-title'>Trip Overview</div>");
            sb.append("<p style='font-size: 13px; margin: 0;'>").append(trip.getDescription().trim()).append("</p>");
            sb.append("</div>");
        }

        // Itinerary
        List<RouteStop> stops = trip.getRouteDetails();
        if (stops != null && !stops.isEmpty()) {
            sb.append("<div class='card'>");
            sb.append("<div class='card-title'>🗓️ Day-by-Day Itinerary</div>");
            int lastDay = -1;
            for (RouteStop s : stops) {
                if (s.getDayNumber() != null && s.getDayNumber() != lastDay) {
                    lastDay = s.getDayNumber();
                    sb.append("<div class='day-header'>Day ").append(lastDay).append(" Schedule</div>");
                }
                sb.append("<div class='stop-item'>");
                sb.append("<span class='stop-name'>Stop ").append(s.getStopOrder()).append(": ").append(s.getLocationName()).append("</span>");
                if (s.getDistanceOrTime() != null && !s.getDistanceOrTime().trim().isEmpty()) {
                    sb.append(" <span class='stop-dist'>(").append(s.getDistanceOrTime().trim()).append(")</span>");
                }
                if (s.getDescription() != null && !s.getDescription().trim().isEmpty()) {
                    sb.append("<div class='stop-desc'>").append(s.getDescription().trim()).append("</div>");
                }
                sb.append("</div>");
            }
            sb.append("</div>");
        }

        // Budget Breakdown Table
        sb.append("<div class='card'>");
        sb.append("<div class='card-title'>💰 Budget &amp; Expense Breakdown</div>");
        sb.append("<table>");
        sb.append("<tr><th>Expense Category</th><th style='text-align:right;'>Amount (INR)</th></tr>");
        sb.append("<tr><td>🚗 Transport &amp; Fuel</td><td style='text-align:right;'>").append(String.format(Locale.getDefault(), "₹%,.0f", trip.getTransportCost())).append("</td></tr>");
        sb.append("<tr><td>🏨 Stay &amp; Accommodation</td><td style='text-align:right;'>").append(String.format(Locale.getDefault(), "₹%,.0f", trip.getAccommodationCost())).append("</td></tr>");
        sb.append("<tr><td>🍲 Food &amp; Dining</td><td style='text-align:right;'>").append(String.format(Locale.getDefault(), "₹%,.0f", trip.getFoodCost())).append("</td></tr>");
        sb.append("<tr><td>🎟️ Activities, Permits &amp; Misc</td><td style='text-align:right;'>").append(String.format(Locale.getDefault(), "₹%,.0f", trip.getActivitiesCost())).append("</td></tr>");
        sb.append("<tr class='total-row'><td>Total Estimated Trip Cost</td><td style='text-align:right;'>").append(String.format(Locale.getDefault(), "₹%,.0f", trip.getTotalCost())).append("</td></tr>");
        sb.append("</table>");
        sb.append("</div>");

        // Packing Checklist
        if (context != null && trip.getId() != null) {
            List<PackingItem> packing = PackingListHelper.getPackingItems(context, trip.getId(), trip.getCategory());
            if (packing != null && !packing.isEmpty()) {
                sb.append("<div class='card'>");
                sb.append("<div class='card-title'>🎒 Packing Checklist &amp; Essentials</div>");
                for (PackingItem item : packing) {
                    sb.append("<div class='checklist-item'>").append(item.isChecked() ? "☑️ " : "⬜ ").append(item.getTitle()).append("</div>");
                }
                sb.append("</div>");
            }
        }

        // Travel Tips
        sb.append("<div class='card'>");
        sb.append("<div class='card-title'>💡 Travel Tips &amp; Experience</div>");
        if (trip.getBestMoments() != null && !trip.getBestMoments().isEmpty()) {
            sb.append("<div class='tips-box'><strong>✨ Best Moments:</strong> ").append(trip.getBestMoments()).append("</div>");
        }
        if (trip.getProblemsFaced() != null && !trip.getProblemsFaced().isEmpty()) {
            sb.append("<div class='tips-box'><strong>⚠️ Challenges:</strong> ").append(trip.getProblemsFaced()).append("</div>");
        }
        if (trip.getThingsToAvoid() != null && !trip.getThingsToAvoid().isEmpty()) {
            sb.append("<div class='tips-box'><strong>🚫 Things to Avoid:</strong> ").append(trip.getThingsToAvoid()).append("</div>");
        }
        if (trip.getTravelTips() != null && !trip.getTravelTips().isEmpty()) {
            sb.append("<div class='tips-box'><strong>💡 Pro Tips:</strong> ").append(trip.getTravelTips()).append("</div>");
        }
        if (trip.getBestTimeToVisit() != null && !trip.getBestTimeToVisit().isEmpty()) {
            sb.append("<div class='tips-box'><strong>🗓️ Best Time to Visit:</strong> ").append(trip.getBestTimeToVisit()).append("</div>");
        }
        sb.append("</div>");

        // Footer
        sb.append("<div class='footer'>Generated with TripTales • Safe Travels &amp; Incredible Discoveries</div>");
        sb.append("</body></html>");

        return sb.toString();
    }

    public static void printOrSavePdf(Activity activity, TripResponse trip) {
        if (activity == null || trip == null) return;

        activity.runOnUiThread(() -> {
            WebView webView = new WebView(activity);
            webView.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageFinished(WebView view, String url) {
                    PrintManager printManager = (PrintManager) activity.getSystemService(Context.PRINT_SERVICE);
                    if (printManager != null) {
                        String cleanTitle = trip.getTitle().replaceAll("[^a-zA-Z0-9]", "_");
                        String jobName = "TripTales_" + cleanTitle;
                        PrintDocumentAdapter printAdapter = webView.createPrintDocumentAdapter(jobName);
                        printManager.print(jobName, printAdapter, new PrintAttributes.Builder().build());
                    } else {
                        Toast.makeText(activity, "Printing service not available on this device", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            webView.loadDataWithBaseURL(null, generateHtmlDocument(trip, activity), "text/html", "UTF-8", null);
        });
    }

    public static void shareAsText(Context context, TripResponse trip) {
        if (context == null || trip == null) return;
        String text = generateFormattedText(trip, context);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, trip.getTitle() + " - TripTales Travel Plan");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        context.startActivity(Intent.createChooser(intent, "Export Itinerary via"));
    }
}
