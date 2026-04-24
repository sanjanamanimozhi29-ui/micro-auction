package com.auction.model;

import java.time.LocalDateTime;

public class Item {
    private int id;
    private String title;
    private String description;
    private String category;
    private String emoji;
    private double basePrice;
    private double currentHighestBid;
    private int sellerId;
    private String sellerName;
    private int highestBidderId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;     // "PENDING", "ACTIVE", "CLOSED"

    public Item(int id, String title, String description, String category,
                String emoji, double basePrice, int sellerId, String sellerName,
                LocalDateTime startTime, LocalDateTime endTime) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.emoji = emoji;
        this.basePrice = basePrice;
        this.currentHighestBid = basePrice;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.highestBidderId = -1;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = "ACTIVE";
    }

    public int getId()                       { return id; }
    public String getTitle()                 { return title; }
    public String getDescription()           { return description; }
    public String getCategory()              { return category; }
    public String getEmoji()                 { return emoji; }
    public double getBasePrice()             { return basePrice; }
    public double getCurrentHighestBid()     { return currentHighestBid; }
    public int getSellerId()                 { return sellerId; }
    public String getSellerName()            { return sellerName; }
    public int getHighestBidderId()          { return highestBidderId; }
    public LocalDateTime getStartTime()      { return startTime; }
    public LocalDateTime getEndTime()        { return endTime; }
    public String getStatus()                { return status; }

    public void setCurrentHighestBid(double bid)    { this.currentHighestBid = bid; }
    public void setHighestBidderId(int id)          { this.highestBidderId = id; }
    public void setStatus(String status)            { this.status = status; }
    public void setEndTime(LocalDateTime endTime)   { this.endTime = endTime; }

    public boolean isActive() {
        return "ACTIVE".equals(status) && LocalDateTime.now().isBefore(endTime);
    }

    public long getSecondsRemaining() {
        if (!isActive()) return 0;
        return java.time.Duration.between(LocalDateTime.now(), endTime).getSeconds();
    }
}
