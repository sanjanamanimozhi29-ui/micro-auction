package com.auction.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Bid {
    private int id;
    private int itemId;
    private String itemTitle;
    private int bidderId;
    private String bidderName;
    private double amount;
    private LocalDateTime bidTime;

    public Bid(int id, int itemId, String itemTitle, int bidderId, String bidderName, double amount) {
        this.id = id;
        this.itemId = itemId;
        this.itemTitle = itemTitle;
        this.bidderId = bidderId;
        this.bidderName = bidderName;
        this.amount = amount;
        this.bidTime = LocalDateTime.now();
    }

    public int getId()            { return id; }
    public int getItemId()        { return itemId; }
    public String getItemTitle()  { return itemTitle; }
    public int getBidderId()      { return bidderId; }
    public String getBidderName() { return bidderName; }
    public double getAmount()     { return amount; }
    public LocalDateTime getBidTime() { return bidTime; }

    public String getFormattedTime() {
        return bidTime.format(DateTimeFormatter.ofPattern("dd MMM, hh:mm a"));
    }
}
