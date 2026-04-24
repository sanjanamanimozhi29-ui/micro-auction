package com.auction.ui;

import com.auction.MainApp;
import com.auction.model.Bid;
import com.auction.model.Item;
import com.auction.model.User;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.List;

public class AuctionDetailScreen {

    private final Item item;
    private final User currentUser;
    private Label    currentBidLabel;
    private Label    countdownLabel;
    private Label    bidCountLabel;
    private VBox     bidHistoryBox;
    private Timeline countdownTimer;

    public AuctionDetailScreen(Item item, User currentUser) {
        this.item = item;
        this.currentUser = currentUser;
    }

    public Pane build() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root-bg");

        root.setTop(buildTopBar());
        root.setCenter(buildCenter());

        startCountdown();
        return root;
    }

    // ─────────────── Top Bar ───────────────
    private HBox buildTopBar() {
        HBox bar = new HBox(12);
        bar.getStyleClass().add("top-bar");
        bar.setPadding(new Insets(14, 24, 14, 24));
        bar.setAlignment(Pos.CENTER_LEFT);

        Button backBtn = new Button("←  Back to Dashboard");
        backBtn.getStyleClass().add("secondary-btn");
        backBtn.setOnAction(e -> {
            if (countdownTimer != null) countdownTimer.stop();
            DashboardScreen dash = new DashboardScreen(currentUser);
            MainApp.primaryStage.getScene().setRoot(dash.build());
        });

        Label logo = new Label("🎓  Campus Auction");
        logo.getStyleClass().add("topbar-logo");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userInfo = new Label("👤 " + currentUser.getName());
        userInfo.getStyleClass().add("topbar-user");

        bar.getChildren().addAll(backBtn, logo, spacer, userInfo);
        return bar;
    }

    // ─────────────── Main Center ───────────────
    private HBox buildCenter() {
        HBox layout = new HBox(24);
        layout.setPadding(new Insets(24));
        layout.getStyleClass().add("tab-content");

        VBox leftPanel  = buildItemPanel();
        VBox rightPanel = buildBidPanel();

        HBox.setHgrow(leftPanel, Priority.ALWAYS);
        rightPanel.setMinWidth(340);
        rightPanel.setMaxWidth(380);

        layout.getChildren().addAll(leftPanel, rightPanel);
        return layout;
    }

    // ─────────────── Left: Item Info ───────────────
    private VBox buildItemPanel() {
        VBox panel = new VBox(20);
        panel.getStyleClass().add("form-card");
        panel.setPadding(new Insets(28));

        // Big emoji + title
        Label emojiLbl = new Label(item.getEmoji());
        emojiLbl.setStyle("-fx-font-size: 60px;");

        Label titleLbl = new Label(item.getTitle());
        titleLbl.getStyleClass().add("detail-title");
        titleLbl.setWrapText(true);

        Label catBadge = new Label("📁  " + item.getCategory());
        catBadge.getStyleClass().add("cat-badge");

        Label sellerLbl = new Label("Listed by: " + item.getSellerName());
        sellerLbl.getStyleClass().add("card-seller");

        Separator sep1 = new Separator();

        Label descHeader = new Label("Description");
        descHeader.getStyleClass().add("field-label");
        Label descLbl = new Label(item.getDescription());
        descLbl.getStyleClass().add("card-desc");
        descLbl.setWrapText(true);
        descLbl.setStyle("-fx-font-size: 14px;");

        Separator sep2 = new Separator();

        // Price stats
        GridPane stats = new GridPane();
        stats.setHgap(24);
        stats.setVgap(10);

        addStat(stats, 0, "Base Price", "₹" + String.format("%.2f", item.getBasePrice()), "base-price");
        currentBidLabel = new Label("₹" + String.format("%.2f", item.getCurrentHighestBid()));
        currentBidLabel.getStyleClass().add("current-bid");
        Label cbHeader = new Label("Current Bid");
        cbHeader.getStyleClass().add("stat-header");
        stats.add(cbHeader, 2, 0);
        stats.add(currentBidLabel, 2, 1);

        // Highest bidder
        String hbName = "—";
        if (item.getHighestBidderId() > 0) {
            var hb = MainApp.service.findUserById(item.getHighestBidderId());
            if (hb != null) hbName = hb.getName();
        }
        addStat(stats, 4, "Highest Bidder", hbName, "card-seller");

        Separator sep3 = new Separator();

        // Countdown
        VBox countdownBox = new VBox(6);
        countdownBox.setAlignment(Pos.CENTER);
        countdownBox.getStyleClass().add("countdown-box");
        countdownBox.setPadding(new Insets(20));

        Label ctHeader = new Label(item.isActive() ? "⏱️  Time Remaining" : "🔒  Auction Ended");
        ctHeader.getStyleClass().add("field-label");
        ctHeader.setStyle("-fx-font-size: 14px;");

        countdownLabel = new Label();
        countdownLabel.getStyleClass().add("big-countdown");
        refreshCountdown();

        bidCountLabel = new Label();
        bidCountLabel.getStyleClass().add("card-seller");
        refreshBidCount();

        countdownBox.getChildren().addAll(ctHeader, countdownLabel, bidCountLabel);

        // Anti-snipe notice
        Label snipeNotice = new Label("⚡ Anti-sniping: A bid in the last 30 seconds extends the auction by 2 minutes.");
        snipeNotice.getStyleClass().add("hint-label");
        snipeNotice.setWrapText(true);

        panel.getChildren().addAll(emojiLbl, titleLbl, catBadge, sellerLbl, sep1,
                descHeader, descLbl, sep2, stats, sep3, countdownBox, snipeNotice);
        return panel;
    }

    private void addStat(GridPane grid, int col, String header, String value, String valueStyle) {
        Label h = new Label(header); h.getStyleClass().add("stat-header");
        Label v = new Label(value);  v.getStyleClass().add(valueStyle);
        grid.add(h, col, 0);
        grid.add(v, col, 1);
    }

    // ─────────────── Right: Bid Panel ───────────────
    private VBox buildBidPanel() {
        VBox panel = new VBox(20);

        // Bid placement card
        VBox bidCard = new VBox(14);
        bidCard.getStyleClass().add("form-card");
        bidCard.setPadding(new Insets(24));

        Label bidHeader = new Label("💰  Place Your Bid");
        bidHeader.getStyleClass().add("section-title");

        Label minLabel = new Label("Minimum bid: ₹" +
                String.format("%.2f", item.getCurrentHighestBid() + 1));
        minLabel.getStyleClass().add("card-seller");

        TextField bidField = new TextField();
        bidField.setPromptText("Enter bid amount (₹)");
        bidField.getStyleClass().add("input-field");

        // Quick-bid buttons
        HBox quickBids = new HBox(8);
        quickBids.setAlignment(Pos.CENTER);
        double base = item.getCurrentHighestBid();
        double[] increments = {base + 10, base + 50, base + 100, base + 250};
        String[] labels = {"+₹10", "+₹50", "+₹100", "+₹250"};
        for (int i = 0; i < increments.length; i++) {
            final double amt = increments[i];
            Button qb = new Button(labels[i]);
            qb.getStyleClass().add("quick-bid-btn");
            qb.setOnAction(e -> bidField.setText(String.valueOf(amt)));
            quickBids.getChildren().add(qb);
        }

        Label errorLbl = new Label(); errorLbl.getStyleClass().add("error-label"); errorLbl.setVisible(false);
        Label successLbl = new Label(); successLbl.getStyleClass().add("success-label"); successLbl.setVisible(false);

        Button bidBtn = new Button("🚀  Place Bid");
        bidBtn.getStyleClass().add("bid-btn-large");
        bidBtn.setMaxWidth(Double.MAX_VALUE);

        boolean canBid = item.isActive() && item.getSellerId() != currentUser.getId();
        bidBtn.setDisable(!canBid);
        if (!canBid && !item.isActive()) {
            bidBtn.setText("🔒  Auction Ended");
        } else if (item.getSellerId() == currentUser.getId()) {
            bidBtn.setText("ℹ️  This is your listing");
        }

        bidBtn.setOnAction(e -> {
            double amount;
            try { amount = Double.parseDouble(bidField.getText().trim()); }
            catch (NumberFormatException ex) {
                errorLbl.setText("❌  Enter a valid amount."); errorLbl.setVisible(true); return;
            }
            String err = MainApp.service.placeBid(item.getId(), currentUser.getId(), amount);
            if (err != null) {
                errorLbl.setText("❌  " + err); errorLbl.setVisible(true); successLbl.setVisible(false);
            } else {
                successLbl.setText("✅  Bid placed: ₹" + String.format("%.2f", amount));
                successLbl.setVisible(true); errorLbl.setVisible(false); bidField.clear();
                refreshBidHistory(); refreshCurrentBid(); refreshBidCount();
            }
        });

        bidCard.getChildren().addAll(bidHeader, minLabel, bidField, quickBids, errorLbl, successLbl, bidBtn);

        // Bid history card
        VBox historyCard = new VBox(12);
        historyCard.getStyleClass().add("form-card");
        historyCard.setPadding(new Insets(20));

        Label histHeader = new Label("📊  Bid History");
        histHeader.getStyleClass().add("section-title");

        bidHistoryBox = new VBox(8);
        refreshBidHistory();

        historyCard.getChildren().addAll(histHeader, bidHistoryBox);

        ScrollPane histScroll = new ScrollPane(historyCard);
        histScroll.setFitToWidth(true);
        histScroll.setMaxHeight(320);
        histScroll.getStyleClass().add("edge-to-edge");

        panel.getChildren().addAll(bidCard, histScroll);
        return panel;
    }

    private void refreshBidHistory() {
        if (bidHistoryBox == null) return;
        bidHistoryBox.getChildren().clear();
        List<Bid> bids = MainApp.service.getBidsForItem(item.getId());
        if (bids.isEmpty()) {
            Label lbl = new Label("No bids yet. Be the first!");
            lbl.getStyleClass().add("empty-label");
            bidHistoryBox.getChildren().add(lbl);
            return;
        }
        boolean first = true;
        for (Bid bid : bids) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(8, 12, 8, 12));
            row.getStyleClass().add(first ? "bid-row-top" : "bid-row");

            Label pos = new Label(first ? "🥇" : "  ");
            pos.setStyle("-fx-font-size: 14px;");
            Label name = new Label(bid.getBidderName());
            name.getStyleClass().add(first ? "bid-winner-name" : "card-seller");
            name.setPrefWidth(130);

            Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

            Label amt = new Label("₹" + String.format("%.2f", bid.getAmount()));
            amt.getStyleClass().add(first ? "current-bid" : "base-price");

            Label time = new Label(bid.getFormattedTime());
            time.getStyleClass().add("card-seller");
            time.setStyle("-fx-font-size:11px;");

            row.getChildren().addAll(pos, name, sp, amt, time);
            bidHistoryBox.getChildren().add(row);
            first = false;
        }
    }

    private void refreshCurrentBid() {
        if (currentBidLabel != null) {
            currentBidLabel.setText("₹" + String.format("%.2f", item.getCurrentHighestBid()));
        }
    }

    private void refreshBidCount() {
        if (bidCountLabel != null) {
            int count = MainApp.service.getBidsForItem(item.getId()).size();
            bidCountLabel.setText(count + " bid" + (count != 1 ? "s" : "") + " placed");
        }
    }

    private void refreshCountdown() {
        if (countdownLabel == null) return;
        long secs = item.getSecondsRemaining();
        if (secs <= 0) {
            countdownLabel.setText("ENDED");
            countdownLabel.getStyleClass().add("countdown-ended");
        } else {
            long h = secs / 3600, m = (secs % 3600) / 60, s = secs % 60;
            countdownLabel.setText(String.format("%02d : %02d : %02d", h, m, s));
            if (secs <= 60) countdownLabel.getStyleClass().add("countdown-critical");
        }
    }

    private void startCountdown() {
        countdownTimer = new Timeline(new KeyFrame(Duration.seconds(1), e -> refreshCountdown()));
        countdownTimer.setCycleCount(Timeline.INDEFINITE);
        countdownTimer.play();
    }
}
