package com.auction.service;

import com.auction.model.Bid;
import com.auction.model.Item;
import com.auction.model.User;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class AuctionService {

    private final List<User> users = new ArrayList<>();
    private final List<Item> items = new ArrayList<>();
    private final List<Bid>  bids  = new ArrayList<>();
    private int nextUserId = 100;
    private int nextItemId = 200;
    private int nextBidId  = 300;

    public AuctionService() {
        seedData();
    }

    // ──────────────────────────────── Seed ────────────────────────────────

    private void seedData() {
        // Seed users
        users.add(new User(1, "Admin",          "admin@college.edu",  "admin123",   "ADMIN",   "Administration"));
        users.add(new User(2, "Arjun Kumar",    "arjun@college.edu",  "pass123",    "STUDENT", "Computer Science"));
        users.add(new User(3, "Priya Sharma",   "priya@college.edu",  "pass123",    "STUDENT", "Electronics"));
        users.add(new User(4, "Ravi Menon",     "ravi@college.edu",   "pass123",    "STUDENT", "Mechanical"));
        users.add(new User(5, "Sneha Reddy",    "sneha@college.edu",  "pass123",    "STUDENT", "Civil"));

        LocalDateTime now = LocalDateTime.now();

        // Seed items (5 active)
        items.add(new Item(1, "Engineering Graphics Kit",
                "Complete drafting kit — compass, scale, protractor, set squares. Used 1 semester only.",
                "Stationery", "📐", 150, 2, "Arjun Kumar",
                now.minusHours(3), now.plusMinutes(90)));

        items.add(new Item(2, "Scientific Calculator (Casio fx-991)",
                "Casio fx-991EX ClassWiz. All functions working perfectly. No scratches.",
                "Electronics", "🔢", 800, 3, "Priya Sharma",
                now.minusHours(1), now.plusMinutes(45)));

        items.add(new Item(3, "C Programming Textbook (Balagurusamy)",
                "5th Edition — Balagurusamy. Highlighted and annotated with notes. Great for exams.",
                "Books", "📚", 120, 4, "Ravi Menon",
                now.minusHours(2), now.plusHours(3)));

        items.add(new Item(4, "Lab Coat (Medium)",
                "White lab coat, medium size. Used only for 2 chemistry labs. Washed & clean.",
                "Lab Supplies", "🥼", 200, 5, "Sneha Reddy",
                now.minusMinutes(30), now.plusHours(1)));

        items.add(new Item(5, "Arduino Uno Starter Kit",
                "Full Arduino Uno starter kit with LEDs, breadboard, sensors, jumper wires. Perfect condition.",
                "Electronics", "🤖", 500, 2, "Arjun Kumar",
                now.minusHours(4), now.plusMinutes(25)));

        items.add(new Item(6, "Data Structures Book (Cormen)",
                "Introduction to Algorithms — Cormen. 3rd Edition. Some highlights, excellent condition.",
                "Books", "📖", 350, 3, "Priya Sharma",
                now.minusHours(6), now.minusHours(1)));   // Already ended

        // Mark item 6 as CLOSED
        items.get(5).setStatus("CLOSED");

        // Seed some bids
        addBid(1, 2, 1, 200);
        addBid(1, 4, 3, 250);
        addBid(1, 4, 2, 280);
        addBid(2, 3, 2, 900);
        addBid(2, 5, 3, 950);
        addBid(3, 5, 3, 150);
        addBid(4, 2, 5, 250);
        addBid(5, 4, 3, 600);
        addBid(6, 5, 2, 400);   // closed item bids
        addBid(6, 3, 4, 450);
    }

    private void addBid(int itemId, int bidderId, int otherBidderId, double amount) {
        Item item = findItemById(itemId);
        User bidder = findUserById(bidderId);
        if (item == null || bidder == null) return;

        Bid bid = new Bid(nextBidId++, itemId, item.getTitle(), bidderId, bidder.getName(), amount);
        bids.add(bid);
        if (amount > item.getCurrentHighestBid()) {
            item.setCurrentHighestBid(amount);
            item.setHighestBidderId(bidderId);
        }
    }

    // ──────────────────────────────── Auth ────────────────────────────────

    public User login(String email, String password) {
        return users.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email) && u.getPassword().equals(password))
                .findFirst().orElse(null);
    }

    public String register(String name, String email, String password, String department) {
        if (name.isBlank() || email.isBlank() || password.isBlank() || department.isBlank())
            return "All fields are required.";
        if (!email.toLowerCase().endsWith("@college.edu"))
            return "Must use a college email (@college.edu).";
        if (users.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email)))
            return "Email already registered.";
        if (password.length() < 6)
            return "Password must be at least 6 characters.";
        users.add(new User(nextUserId++, name, email, password, "STUDENT", department));
        return null; // null = success
    }

    // ──────────────────────────────── Items ───────────────────────────────

    public List<Item> getActiveItems() {
        checkAndCloseExpired();
        return items.stream().filter(i -> "ACTIVE".equals(i.getStatus())).collect(Collectors.toList());
    }

    public List<Item> getAllItems() {
        checkAndCloseExpired();
        return Collections.unmodifiableList(items);
    }

    public List<Item> getItemsBySeller(int sellerId) {
        checkAndCloseExpired();
        return items.stream().filter(i -> i.getSellerId() == sellerId).collect(Collectors.toList());
    }

    public String addItem(String title, String description, String category,
                          String emoji, double basePrice, int sellerId,
                          String sellerName, int minutesDuration) {
        if (title.isBlank() || description.isBlank() || category.isBlank())
            return "Please fill in all required fields.";
        if (basePrice <= 0)
            return "Base price must be greater than 0.";
        if (minutesDuration < 5)
            return "Auction duration must be at least 5 minutes.";

        LocalDateTime now = LocalDateTime.now();
        Item item = new Item(nextItemId++, title, description, category, emoji,
                basePrice, sellerId, sellerName, now, now.plusMinutes(minutesDuration));
        items.add(item);
        return null;
    }

    public boolean deleteItem(int itemId, int requesterId, boolean isAdmin) {
        Item item = findItemById(itemId);
        if (item == null) return false;
        if (!isAdmin && item.getSellerId() != requesterId) return false;
        items.remove(item);
        bids.removeIf(b -> b.getItemId() == itemId);
        return true;
    }

    // ──────────────────────────────── Bids ────────────────────────────────

    public String placeBid(int itemId, int bidderId, double amount) {
        checkAndCloseExpired();
        Item item = findItemById(itemId);
        if (item == null) return "Item not found.";
        if (!item.isActive()) return "This auction has already ended.";
        if (item.getSellerId() == bidderId) return "You cannot bid on your own item.";
        if (amount <= item.getCurrentHighestBid())
            return String.format("Bid must be higher than current highest: ₹%.2f", item.getCurrentHighestBid());

        User bidder = findUserById(bidderId);
        if (bidder == null) return "User not found.";

        // Anti-sniping: extend by 2 min if bid in last 30 seconds
        if (item.getSecondsRemaining() <= 30) {
            item.setEndTime(item.getEndTime().plusMinutes(2));
        }

        Bid bid = new Bid(nextBidId++, itemId, item.getTitle(), bidderId, bidder.getName(), amount);
        bids.add(bid);
        item.setCurrentHighestBid(amount);
        item.setHighestBidderId(bidderId);
        return null; // success
    }

    public List<Bid> getBidsForItem(int itemId) {
        return bids.stream()
                .filter(b -> b.getItemId() == itemId)
                .sorted(Comparator.comparingDouble(Bid::getAmount).reversed())
                .collect(Collectors.toList());
    }

    public List<Bid> getBidsByUser(int userId) {
        return bids.stream()
                .filter(b -> b.getBidderId() == userId)
                .sorted(Comparator.comparing(Bid::getBidTime).reversed())
                .collect(Collectors.toList());
    }

    public List<Item> getWonItems(int userId) {
        return items.stream()
                .filter(i -> "CLOSED".equals(i.getStatus()) && i.getHighestBidderId() == userId)
                .collect(Collectors.toList());
    }

    // ──────────────────────────────── Admin ───────────────────────────────

    public List<User> getAllUsers()  { return Collections.unmodifiableList(users); }
    public List<Bid>  getAllBids()   { return Collections.unmodifiableList(bids); }

    public boolean removeUser(int userId) {
        User user = findUserById(userId);
        if (user == null || "ADMIN".equals(user.getRole())) return false;
        users.remove(user);
        return true;
    }

    // ──────────────────────────────── Helpers ─────────────────────────────

    private void checkAndCloseExpired() {
        LocalDateTime now = LocalDateTime.now();
        items.stream()
                .filter(i -> "ACTIVE".equals(i.getStatus()) && now.isAfter(i.getEndTime()))
                .forEach(i -> i.setStatus("CLOSED"));
    }

    public Item findItemById(int id) {
        return items.stream().filter(i -> i.getId() == id).findFirst().orElse(null);
    }

    public User findUserById(int id) {
        return users.stream().filter(u -> u.getId() == id).findFirst().orElse(null);
    }

    public Map<String, Long> getCategoryStats() {
        return items.stream().collect(Collectors.groupingBy(Item::getCategory, Collectors.counting()));
    }

    public double getTotalBidVolume() {
        return bids.stream().mapToDouble(Bid::getAmount).sum();
    }
}
