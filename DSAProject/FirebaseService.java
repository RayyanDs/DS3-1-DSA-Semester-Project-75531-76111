package com.example.DSAProject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lightweight Firebase Realtime Database REST Sync & Restore Service
 * using Java's built-in HttpClient (zero external JAR dependencies).
 *
 * @author MUHAMMAD RAYYAN
 */
public class FirebaseService {

    private static String databaseUrl = "https://rescueroute-e5bed-default-rtdb.firebaseio.com";

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .build();

    public static void setDatabaseUrl(String url) {
        if (url != null) {
            databaseUrl = url.trim().replaceAll("/+$", "");
        }
    }

    public static String getDatabaseUrl() {
        return databaseUrl;
    }

    public static boolean isConfigured() {
        return databaseUrl != null && databaseUrl.startsWith("https://") && databaseUrl.contains("firebaseio.com");
    }

    /**
     * Pushes a JSON snapshot of Donations, Organizations, Requests, and Allocations
     * to Firebase Realtime Database via HTTP PUT.
     */
    public static String syncAllData(List<Donation> donations,
                                     List<Organization> organizations,
                                     List<FoodRequest> requests,
                                     List<Allocation> allocations) {
        if (!isConfigured()) {
            return "Firebase URL not configured yet.";
        }

        try {
            String jsonPayload = buildJsonSnapshot(donations, organizations, requests, allocations);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(databaseUrl + "/rescueroute_snapshot.json"))
                    .timeout(Duration.ofSeconds(8))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return "SUCCESS";
            } else {
                System.err.println("Firebase PUT error (" + response.statusCode() + "): " + response.body());
                return "Firebase returned HTTP " + response.statusCode() + ": " + response.body();
            }
        } catch (Exception ex) {
            System.err.println("Firebase sync failed: " + ex.getMessage());
            return "Firebase sync failed: " + ex.getMessage();
        }
    }

    /**
     * Fetches the saved JSON snapshot from Firebase on application startup.
     * Returns true if valid saved data was loaded; false if database is empty/null.
     */
    public static boolean loadAllData(List<Donation> donations,
                                      List<Organization> organizations,
                                      List<FoodRequest> requests,
                                      List<Allocation> allocations) {
        if (!isConfigured()) return false;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(databaseUrl + "/rescueroute_snapshot.json"))
                    .timeout(Duration.ofSeconds(8))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                System.err.println("Firebase GET error (" + response.statusCode() + "): " + response.body());
                return false;
            }

            String body = response.body();
            if (body == null || body.trim().isEmpty() || "null".equalsIgnoreCase(body.trim())) {
                return false;
            }

            List<Organization> loadedOrgs = parseOrganizations(extractArrayBlock(body, "organizations"));
            List<Donation> loadedDonations = parseDonations(extractArrayBlock(body, "donations"));
            List<FoodRequest> loadedRequests = parseRequests(extractArrayBlock(body, "requests"));
            List<Allocation> loadedAllocations = parseAllocations(extractArrayBlock(body, "allocations"), loadedDonations);

            if (loadedOrgs.isEmpty() && loadedDonations.isEmpty() && loadedRequests.isEmpty() && loadedAllocations.isEmpty()) {
                return false;
            }

            organizations.clear();
            organizations.addAll(loadedOrgs);

            donations.clear();
            donations.addAll(loadedDonations);

            requests.clear();
            requests.addAll(loadedRequests);

            allocations.clear();
            allocations.addAll(loadedAllocations);

            return true;
        } catch (Exception ex) {
            System.err.println("Firebase load failed: " + ex.getMessage());
            return false;
        }
    }

    private static String findFoodNameByDonationId(List<Donation> donations, String donationId) {
        for (Donation d : donations) {
            if (d.getDonationID().equalsIgnoreCase(donationId)) {
                return d.getFoodName();
            }
        }
        return "";
    }

    // =========================================================================
    // JSON SERIALIZER
    // =========================================================================
    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String unesc(String s) {
        if (s == null) return "";
        return s.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private static String buildJsonSnapshot(List<Donation> donations,
                                            List<Organization> organizations,
                                            List<FoodRequest> requests,
                                            List<Allocation> allocations) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");

        // Donations
        sb.append("  \"donations\": [");
        for (int i = 0; i < donations.size(); i++) {
            Donation d = donations.get(i);
            sb.append(String.format(
                    "{\"id\":\"%s\",\"foodName\":\"%s\",\"category\":\"%s\",\"initialQuantity\":%.2f,\"quantity\":%.2f,\"unit\":\"%s\",\"expiryDate\":\"%s\",\"donor\":\"%s\",\"rider\":\"%s\",\"status\":\"%s\"}",
                    esc(d.getDonationID()), esc(d.getFoodName()), esc(d.getCategory()),
                    d.getInitialQuantity(), d.getQuantity(), esc(d.getUnit()), esc(d.getExpiryDate()),
                    esc(d.getDonorName()), esc(d.getAssignedEmployee()), esc(d.getStatus())
            ));
            if (i < donations.size() - 1) sb.append(",");
        }
        sb.append("],\n");

        // Organizations
        sb.append("  \"organizations\": [");
        for (int i = 0; i < organizations.size(); i++) {
            Organization o = organizations.get(i);
            sb.append(String.format(
                    "{\"id\":\"%s\",\"name\":\"%s\",\"regNo\":\"%s\",\"address\":\"%s\",\"contact\":\"%s\",\"verified\":%b}",
                    esc(o.getOrganizationID()), esc(o.getOrganizationName()), esc(o.getRegistrationNumber()),
                    esc(o.getAddress()), esc(o.getContactNumber()), o.isVerified()
            ));
            if (i < organizations.size() - 1) sb.append(",");
        }
        sb.append("],\n");

        // Requests
        sb.append("  \"requests\": [");
        for (int i = 0; i < requests.size(); i++) {
            FoodRequest r = requests.get(i);
            sb.append(String.format(
                    "{\"id\":\"%s\",\"orgId\":\"%s\",\"orgName\":\"%s\",\"category\":\"%s\",\"requestedQty\":%.2f,\"allocatedQty\":%.2f,\"status\":\"%s\",\"date\":\"%s\"}",
                    esc(r.getRequestID()), esc(r.getOrganizationID()), esc(r.getOrganizationName()),
                    esc(r.getFoodCategory()), r.getRequestedQuantity(), r.getAllocatedQuantity(),
                    esc(r.getStatus()), esc(r.getRequestDate())
            ));
            if (i < requests.size() - 1) sb.append(",");
        }
        sb.append("],\n");

        // Allocations (resolves foodName safely from donations list)
        sb.append("  \"allocations\": [");
        for (int i = 0; i < allocations.size(); i++) {
            Allocation a = allocations.get(i);
            String foodName = findFoodNameByDonationId(donations, a.getDonationID());
            sb.append(String.format(
                    "{\"id\":\"%s\",\"donationId\":\"%s\",\"requestId\":\"%s\",\"orgId\":\"%s\",\"orgName\":\"%s\",\"foodName\":\"%s\",\"quantity\":%.2f,\"status\":\"%s\",\"date\":\"%s\"}",
                    esc(a.getAllocationID()), esc(a.getDonationID()), esc(a.getRequestID()),
                    esc(a.getOrganizationID()), esc(a.getOrganizationName()), esc(foodName),
                    a.getQuantity(), esc(a.getStatus()), esc(a.getAllocationDate())
            ));
            if (i < allocations.size() - 1) sb.append(",");
        }
        sb.append("]\n}");
        return sb.toString();
    }

    // =========================================================================
    // ZERO-DEPENDENCY JSON PARSING HELPERS
    // =========================================================================
    private static String extractArrayBlock(String json, String key) {
        int keyIdx = json.indexOf("\"" + key + "\"");
        if (keyIdx < 0) return "";
        int start = json.indexOf('[', keyIdx);
        if (start < 0) return "";
        int depth = 0;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '[') depth++;
            else if (c == ']') {
                depth--;
                if (depth == 0) return json.substring(start + 1, i);
            }
        }
        return "";
    }

    private static List<String> splitJsonObjects(String arrayContent) {
        List<String> objs = new ArrayList<>();
        if (arrayContent == null || arrayContent.isBlank()) return objs;
        int depth = 0;
        int start = -1;
        boolean inQuotes = false;
        for (int i = 0; i < arrayContent.length(); i++) {
            char c = arrayContent.charAt(i);
            if (c == '"' && (i == 0 || arrayContent.charAt(i - 1) != '\\')) {
                inQuotes = !inQuotes;
            }
            if (!inQuotes) {
                if (c == '{') {
                    if (depth == 0) start = i;
                    depth++;
                } else if (c == '}') {
                    depth--;
                    if (depth == 0 && start >= 0) {
                        objs.add(arrayContent.substring(start, i + 1));
                        start = -1;
                    }
                }
            }
        }
        return objs;
    }

    private static String getStringField(String obj, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"");
        Matcher m = p.matcher(obj);
        return m.find() ? unesc(m.group(1)) : "";
    }

    private static double getDoubleField(String obj, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?[0-9]+(?:\\.[0-9]+)?)");
        Matcher m = p.matcher(obj);
        return m.find() ? Double.parseDouble(m.group(1)) : 0.0;
    }

    private static boolean getBooleanField(String obj, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(true|false)");
        Matcher m = p.matcher(obj);
        return m.find() && Boolean.parseBoolean(m.group(1));
    }

    private static List<Organization> parseOrganizations(String block) {
        List<Organization> list = new ArrayList<>();
        for (String obj : splitJsonObjects(block)) {
            list.add(new Organization(
                    getStringField(obj, "id"),
                    getStringField(obj, "name"),
                    getStringField(obj, "regNo"),
                    getStringField(obj, "address"),
                    getStringField(obj, "contact"),
                    getBooleanField(obj, "verified")
            ));
        }
        return list;
    }

    private static List<Donation> parseDonations(String block) {
        List<Donation> list = new ArrayList<>();
        for (String obj : splitJsonObjects(block)) {
            double initQty = getDoubleField(obj, "initialQuantity");
            double remQty = getDoubleField(obj, "quantity");
            if (initQty <= 0) initQty = remQty;

            Donation d = new Donation(
                    getStringField(obj, "id"),
                    getStringField(obj, "foodName"),
                    getStringField(obj, "category"),
                    initQty,
                    getStringField(obj, "unit"),
                    getStringField(obj, "expiryDate"),
                    getStringField(obj, "donor"),
                    getStringField(obj, "status")
            );
            d.setQuantity(remQty);
            d.setAssignedEmployee(getStringField(obj, "rider"));
            list.add(d);
        }
        return list;
    }

    private static List<FoodRequest> parseRequests(String block) {
        List<FoodRequest> list = new ArrayList<>();
        for (String obj : splitJsonObjects(block)) {
            FoodRequest r = new FoodRequest(
                    getStringField(obj, "id"),
                    getStringField(obj, "orgId"),
                    getStringField(obj, "orgName"),
                    getStringField(obj, "category"),
                    getDoubleField(obj, "requestedQty"),
                    getStringField(obj, "date"),
                    1
            );
            r.setAllocatedQuantity(getDoubleField(obj, "allocatedQty"));
            r.setStatus(getStringField(obj, "status"));
            list.add(r);
        }
        return list;
    }

    private static List<Allocation> parseAllocations(String block, List<Donation> donations) {
        List<Allocation> list = new ArrayList<>();
        for (String obj : splitJsonObjects(block)) {
            String donationId = getStringField(obj, "donationId");
            String foodName = getStringField(obj, "foodName");
            if (foodName.isEmpty()) {
                foodName = findFoodNameByDonationId(donations, donationId);
            }
            list.add(new Allocation(
                    getStringField(obj, "id"),
                    donationId,
                    getStringField(obj, "requestId"),
                    getStringField(obj, "orgId"),
                    getStringField(obj, "orgName"),
                    foodName,
                    getDoubleField(obj, "quantity"),
                    getStringField(obj, "status"),
                    getStringField(obj, "date")
            ));
        }
        return list;
    }
}