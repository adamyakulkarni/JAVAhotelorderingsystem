package com.tablemate.model;

/**
 * Represents a restaurant venue with geolocation coordinates and operating hours.
 * Demonstrates constructor overloading and object-reference state (Unit 1).
 */
public class Restaurant extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Integer ownerId;
    private String name;
    private String address;
    private double lat;
    private double lng;
    private String imageUrl;
    private String openingTime;
    private String closingTime;

    public Restaurant(int id, Integer ownerId, String name, String address, double lat, double lng,
                      String imageUrl, String openingTime, String closingTime) {
        super(id);
        this.ownerId = ownerId;
        this.name = name;
        this.address = address;
        this.lat = lat;
        this.lng = lng;
        this.imageUrl = imageUrl != null ? imageUrl : "";
        this.openingTime = (openingTime != null && !openingTime.isEmpty()) ? openingTime : "09:00";
        this.closingTime = (closingTime != null && !closingTime.isEmpty()) ? closingTime : "22:00";
    }

    // Overloaded constructor with default hours and no owner
    public Restaurant(int id, String name, String address, double lat, double lng, String imageUrl) {
        this(id, null, name, address, lat, lng, imageUrl, "07:00", "22:00");
    }

    @Override
    public String serializeRecord() {
        return id + "|" + name + "|" + address + "|" + lat + "|" + lng + "|" + openingTime + "-" + closingTime;
    }

    public Integer getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Integer ownerId) {
        this.ownerId = ownerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public double getLng() {
        return lng;
    }

    public void setLng(double lng) {
        this.lng = lng;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl != null ? imageUrl : "";
    }

    public String getOpeningTime() {
        return openingTime;
    }

    public void setOpeningTime(String openingTime) {
        this.openingTime = openingTime;
    }

    public String getClosingTime() {
        return closingTime;
    }

    public void setClosingTime(String closingTime) {
        this.closingTime = closingTime;
    }
}
