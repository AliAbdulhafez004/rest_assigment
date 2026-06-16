package com.alikhaled.qaframework.models;

import java.util.List;

/**
 * PlaceCreationPayload
 * ----------------------
 * Strongly-typed representation of the JSON body the Place mock API
 * expects on a "create place" request. RestAssured serialises an instance
 * of this class into JSON automatically (via Jackson) when it's passed to
 * .body(...), so the field names below must exactly match what the API
 * expects - including the underscore in phone_number, since that's the
 * literal JSON key the API requires.
 *
 * This class is intentionally immutable (every field is set once, via the
 * constructor, with no setters) - a request payload representing "what we
 * sent" shouldn't be mutable after construction.
 */
public class PlaceCreationPayload {

    private final Location location;
    private final int accuracy;
    private final String name;
    private final String phone_number;
    private final String address;
    private final List<String> types;
    private final String website;
    private final String language;

    public PlaceCreationPayload(Location location, int accuracy, String name, String phone_number,
                                 String address, List<String> types, String website, String language) {
        this.location = location;
        this.accuracy = accuracy;
        this.name = name;
        this.phone_number = phone_number;
        this.address = address;
        this.types = types;
        this.website = website;
        this.language = language;
    }

    public Location getLocation() {
        return location;
    }

    public int getAccuracy() {
        return accuracy;
    }

    public String getName() {
        return name;
    }

    public String getPhone_number() {
        return phone_number;
    }

    public String getAddress() {
        return address;
    }

    public List<String> getTypes() {
        return types;
    }

    public String getWebsite() {
        return website;
    }

    public String getLanguage() {
        return language;
    }

    /**
     * Nested Location type, matching the {"lat": ..., "lng": ...} object
     * the API expects for the "location" field. Kept as a static nested
     * class (rather than its own top-level file) because it has no
     * meaning outside the context of a PlaceCreationPayload.
     */
    public static class Location {
        private final double lat;
        private final double lng;

        public Location(double lat, double lng) {
            this.lat = lat;
            this.lng = lng;
        }

        public double getLat() {
            return lat;
        }

        public double getLng() {
            return lng;
        }
    }
}
