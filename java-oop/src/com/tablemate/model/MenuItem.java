package com.tablemate.model;

import com.tablemate.enums.MenuCategory;

/**
 * Represents a dish offered by a restaurant for pre-ordering.
 */
public class MenuItem extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private int restaurantId;
    private String name;
    private double price;
    private String category;
    private String description;
    private String imageUrl;

    public MenuItem(int id, int restaurantId, String name, double price, String category, String description, String imageUrl) {
        super(id);
        this.restaurantId = restaurantId;
        this.name = name;
        this.price = price;
        this.category = MenuCategory.normalize(category);
        this.description = description != null ? description : "";
        this.imageUrl = imageUrl != null ? imageUrl : "";
    }

    // Overloaded constructor with MenuCategory enum
    public MenuItem(int id, int restaurantId, String name, double price, MenuCategory category, String description, String imageUrl) {
        this(id, restaurantId, name, price, category != null ? category.getDisplayName() : "Main Course", description, imageUrl);
    }

    @Override
    public String serializeRecord() {
        return id + "|" + restaurantId + "|" + name + "|" + price + "|" + category;
    }

    public int getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(int restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = MenuCategory.normalize(category);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description : "";
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl != null ? imageUrl : "";
    }
}
