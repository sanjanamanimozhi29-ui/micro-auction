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
import javafx.util.Duration;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardScreen {

    private final User currentUser;
    private VBox      auctionGrid;
    private Label     statusBar;
    private Timeline  refreshTimer;

    public DashboardScreen(User user) {
        this.currentUser = user;
    }

    public Pane build() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root-bg");

        root.setTop(buildTopBar());
        root.setCenter(buildContent());
        root.setBottom(buildStatusBar());

        startRefreshTimer();
        return root;
    }

    // ─────────────── Top Bar ───────────────
    private HBox buildTopBar() {
        HBox bar = new HBox();
        bar.getStyleClass().add("top-bar");
        bar.setPadding(new Insets(14, 24, 14, 24));
        bar.setAlignment(Pos.CENTER_LEFT);

        Label logo = new Label("🎓  Campus Auction");
        logo.getStyleClass().add("topbar-logo");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userInfo = new Label("👤 " + currentUser.getName() + "  |  " + currentUser.getDepartment());
        userInfo.getStyleClass().add("topbar-user");

        Label roleBadge = new Label(currentUser.getRole());
        roleBadge.getStyleClass().add("ADMIN".equals(currentUser.getRole()) ? "badge-admin" : "badge-student");

        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("logout-btn");
        logoutBtn.setOnAction(e -> {
            if (refreshTimer != null) refreshTimer.stop();
            MainApp.primaryStage.getScene().setRoot(new LoginScreen().build());
        });

        bar.getChildren().addAll(logo, spacer, userInfo, roleBadge, logoutBtn);
        HBox.setMargin(roleBadge, new Insets(0, 12, 0, 8));
        return bar;
    }

    // ─────────────── Main Content ───────────────
    private TabPane buildContent() {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getStyleClass().add("main-tabs");

        Tab auctionTab = new Tab("🏷️   Active Auctions");
        auctionTab.setContent(buildAuctionTab());

        Tab myBidsTab = new Tab("💰  My Bids");
        myBidsTab.setContent(buildMyBidsTab());

        Tab sellTab = new Tab("➕  Sell Item");
        sellTab.setContent(buildSellTab());

        Tab wonTab = new Tab("🏆  Won Items");
        wonTab.setContent(buildWonTab());

        tabs.getTabs().addAll(auctionTab, myBidsTab, sellTab, wonTab);

        if ("ADMIN".equals(currentUser.getRole())) {
            Tab adminTab = new Tab("⚙️   Admin");
            adminTab.setContent(new AdminScreen(currentUser).build());
            tabs.getTabs().add(adminTab);
        }

        // Reload data on tab switch
        tabs.getSelectionModel().selectedItemProperty().addListener((obs, old, nw) -> refreshAllTabs(tabs));

        return tabs;
    }

    // ─────────────── Active Auctions Tab ───────────────
    private ScrollPane buildAuctionTab() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.getStyleClass().add("tab-content");

        // Search + Filter Row
        HBox filterRow = new HBox(12);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        TextField searchField = new TextField();
        searchField.setPromptText("🔍  Search auctions...");
        searchField.getStyleClass().add("search-field");
        searchField.setPrefWidth(280);

        ComboBox<String> categoryFilter = new ComboBox<>();
        categoryFilter.getItems().addAll("All Categories", "Books", "Electronics",
                "Stationery", "Lab Supplies", "Clothing", "Other");
        categoryFilter.setValue("All Categories");
        categoryFilter.getStyleClass().add("filter-combo");

        Button refreshBtn = new Button("🔄  Refresh");
        refreshBtn.getStyleClass().add("secondary-btn");
        refreshBtn.setOnAction(e -> loadAuctionCards(searchField.getText(), categoryFilter.getValue()));

        Label countLabel = new Label();
        countLabel.getStyleClass().add("count-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        filterRow.getChildren().addAll(searchField, categoryFilter, refreshBtn, spacer, countLabel);

        searchField.textProperty().addListener((obs, o, n) ->
                loadAuctionCards(n, categoryFilter.getValue()));
        categoryFilter.valueProperty().addListener((obs, o, n) ->
                loadAuctionCards(searchField.getText(), n));

        auctionGrid = new VBox(16);

        container.getChildren().addAll(buildSectionHeader("🔥 Live Auctions", "Bid before time runs out!"),
                filterRow, auctionGrid);

        loadAuctionCards("", "All Categories");
        return new ScrollPane(container);
    }

    private void loadAuctionCards(String search, String category) {
        if (auctionGrid == null) return;
        auctionGrid.getChildren().clear();
        List<Item> items = MainApp.service.getActiveItems();

        List<Item> filtered = items.stream()
                .filter(i -> search.isEmpty() || i.getTitle().toLowerCase().contains(search.toLowerCase()))
                .filter(i -> "All Categories".equals(category) || i.getCategory().equals(category))
                .toList();

        if (filtered.isEmpty()) {
            Label empty = new Label("😔  No active auctions found.");
            empty.getStyleClass().add("empty-label");
            auctionGrid.getChildren().add(empty);
            return;
        }

        // Display cards in rows of 2
        for (int i = 0; i < filtered.size(); i += 2) {
            HBox row = new HBox(16);
            row.getChildren().add(buildAuctionCard(filtered.get(i)));
            if (i + 1 < filtered.size()) row.getChildren().add(buildAuctionCard(filtered.get(i + 1)));
            HBox.setHgrow(row.getChildren().get(0), Priority.ALWAYS);
            if (row.getChildren().size() > 1) HBox.setHgrow(row.getChildren().get(1), Priority.ALWAYS);
            auctionGrid.getChildren().add(row);
        }
    }

    private VBox buildAuctionCard(Item item) {
        VBox card = new VBox(10);
        card.getStyleClass().add("auction-card");
        card.setPadding(new Insets(20));
        card.setPrefWidth(480);

        // Header row: emoji + title + category badge
        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        Label emojiLbl = new Label(item.getEmoji());
        emojiLbl.setStyle("-fx-font-size: 32px;");
        VBox titleBox = new VBox(2);
        Label titleLbl = new Label(item.getTitle());
        titleLbl.getStyleClass().add("card-title");
        Label sellerLbl = new Label("by " + item.getSellerName());
        sellerLbl.getStyleClass().add("card-seller");
        titleBox.getChildren().addAll(titleLbl, sellerLbl);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label catBadge = new Label(item.getCategory());
        catBadge.getStyleClass().add("cat-badge");
        headerRow.getChildren().addAll(emojiLbl, titleBox, spacer, catBadge);

        // Description
        Label descLbl = new Label(item.getDescription());
        descLbl.getStyleClass().add("card-desc");
        descLbl.setWrapText(true);

        Separator sep = new Separator();

        // Price + timer row
        HBox priceRow = new HBox();
        priceRow.setAlignment(Pos.CENTER_LEFT);

        VBox priceBox = new VBox(2);
        Label basePriceLbl = new Label("Base: ₹" + String.format("%.0f", item.getBasePrice()));
        basePriceLbl.getStyleClass().add("base-price");
        Label curBidLbl = new Label("Current Bid: ₹" + String.format("%.2f", item.getCurrentHighestBid()));
        curBidLbl.getStyleClass().add("current-bid");
        priceBox.getChildren().addAll(basePriceLbl, curBidLbl);

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        VBox timerBox = new VBox(2);
        timerBox.setAlignment(Pos.CENTER_RIGHT);
        Label timerIcon = new Label("⏱️");
        timerIcon.setStyle("-fx-font-size:18px;");
        Label timerLbl = new Label();
        timerLbl.getStyleClass().add("countdown-label");
        updateCountdown(timerLbl, item);

        // Live countdown per card
        Timeline tl = new Timeline(new KeyFrame(Duration.seconds(1), ev -> updateCountdown(timerLbl, item)));
        tl.setCycleCount(Timeline.INDEFINITE);
        tl.play();

        timerBox.getChildren().addAll(timerIcon, timerLbl);
        priceRow.getChildren().addAll(priceBox, spacer2, timerBox);

        // Bid count
        int bidCount = MainApp.service.getBidsForItem(item.getId()).size();
        Label bidCountLbl = new Label("📊  " + bidCount + " bid" + (bidCount != 1 ? "s" : "") + " placed");
        bidCountLbl.getStyleClass().add("bid-count-label");

        // Action button
        Button bidBtn = new Button("Place Bid  →");
        bidBtn.getStyleClass().add("bid-btn");
        bidBtn.setMaxWidth(Double.MAX_VALUE);
        bidBtn.setOnAction(e -> {
            tl.stop();
            AuctionDetailScreen detail = new AuctionDetailScreen(item, currentUser);
            MainApp.primaryStage.getScene().setRoot(detail.build());
        });

        // If seller viewing own item
        if (item.getSellerId() == currentUser.getId()) {
            bidBtn.setText("👀  View My Listing");
            bidBtn.getStyleClass().remove("bid-btn");
            bidBtn.getStyleClass().add("secondary-btn");
        }

        card.getChildren().addAll(headerRow, descLbl, sep, priceRow, bidCountLbl, bidBtn);
        return card;
    }

    private void updateCountdown(Label lbl, Item item) {
        long secs = item.getSecondsRemaining();
        if (secs <= 0) {
            lbl.setText("ENDED");
            lbl.getStyleClass().removeAll("countdown-label", "countdown-critical");
            lbl.getStyleClass().add("countdown-ended");
            return;
        }
        long h = secs / 3600, m = (secs % 3600) / 60, s = secs % 60;
        lbl.setText(String.format("%02d:%02d:%02d", h, m, s));
        if (secs <= 60) {
            lbl.getStyleClass().add("countdown-critical");
        }
    }

    // ─────────────── My Bids Tab ───────────────
    private ScrollPane buildMyBidsTab() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.getStyleClass().add("tab-content");

        container.getChildren().add(buildSectionHeader("💰 My Bidding History", "All your bids across auctions"));

        List<Bid> myBids = MainApp.service.getBidsByUser(currentUser.getId());

        if (myBids.isEmpty()) {
            Label empty = new Label("You haven't placed any bids yet. Go explore the active auctions!");
            empty.getStyleClass().add("empty-label");
            container.getChildren().add(empty);
        } else {
            TableView<Bid> table = buildBidTable(myBids);
            VBox.setVgrow(table, Priority.ALWAYS);
            container.getChildren().add(table);
        }
        return new ScrollPane(container);
    }

    private TableView<Bid> buildBidTable(List<Bid> bids) {
        TableView<Bid> table = new TableView<>();
        table.getStyleClass().add("data-table");
        table.setMaxHeight(500);

        TableColumn<Bid, String> itemCol = new TableColumn<>("Item");
        itemCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getItemTitle()));
        itemCol.setPrefWidth(250);

        TableColumn<Bid, String> amtCol = new TableColumn<>("Bid Amount");
        amtCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                "₹" + String.format("%.2f", d.getValue().getAmount())));
        amtCol.setPrefWidth(140);

        TableColumn<Bid, String> timeCol = new TableColumn<>("Bid Time");
        timeCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getFormattedTime()));
        timeCol.setPrefWidth(180);

        table.getColumns().addAll(itemCol, amtCol, timeCol);
        table.getItems().addAll(bids);
        return table;
    }

    // ─────────────── Sell Item Tab ───────────────
    private ScrollPane buildSellTab() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.getStyleClass().add("tab-content");
        container.setAlignment(Pos.TOP_CENTER);

        container.getChildren().add(buildSectionHeader("➕ List an Item for Auction", "Set a base price and auction duration"));

        VBox form = new VBox(16);
        form.setMaxWidth(560);
        form.getStyleClass().add("form-card");
        form.setPadding(new Insets(28));

        TextField titleField = new TextField();
        titleField.setPromptText("Item Title (e.g. Casio fx-991 Calculator)");
        titleField.getStyleClass().add("input-field");

        TextArea descField = new TextArea();
        descField.setPromptText("Description — condition, edition, included accessories...");
        descField.getStyleClass().add("input-field");
        descField.setPrefRowCount(3);

        ComboBox<String> catBox = new ComboBox<>();
        catBox.getItems().addAll("Books", "Electronics", "Stationery",
                "Lab Supplies", "Clothing", "Sports", "Other");
        catBox.setPromptText("Category");
        catBox.getStyleClass().add("input-field");
        catBox.setMaxWidth(Double.MAX_VALUE);

        HBox emojiRow = new HBox(8);
        emojiRow.setAlignment(Pos.CENTER_LEFT);
        Label emojiPrompt = new Label("Pick an icon:");
        emojiPrompt.getStyleClass().add("switch-label");
        String[] emojis = {"📚", "🔢", "📐", "🤖", "🥼", "🎒", "💻", "🔭", "📷", "🎵"};
        ToggleGroup emojiGroup = new ToggleGroup();
        String[] selectedEmoji = {"📦"};
        for (String em : emojis) {
            ToggleButton tb = new ToggleButton(em);
            tb.setToggleGroup(emojiGroup);
            tb.getStyleClass().add("emoji-toggle");
            tb.setOnAction(e -> selectedEmoji[0] = tb.getText());
            if (em.equals("📚")) tb.setSelected(true);
            emojiRow.getChildren().add(tb);
        }
        selectedEmoji[0] = "📚";

        TextField priceField = new TextField();
        priceField.setPromptText("Base Price (₹)");
        priceField.getStyleClass().add("input-field");

        Slider durationSlider = new Slider(5, 120, 30);
        durationSlider.setShowTickLabels(true);
        durationSlider.setShowTickMarks(true);
        durationSlider.setMajorTickUnit(30);
        durationSlider.setBlockIncrement(5);
        durationSlider.getStyleClass().add("duration-slider");

        Label durationLbl = new Label("Duration: 30 minutes");
        durationLbl.getStyleClass().add("switch-label");
        durationSlider.valueProperty().addListener((obs, o, n) ->
                durationLbl.setText("Duration: " + n.intValue() + " minutes"));

        Label errorLbl = new Label(); errorLbl.getStyleClass().add("error-label"); errorLbl.setVisible(false);
        Label successLbl = new Label(); successLbl.getStyleClass().add("success-label"); successLbl.setVisible(false);

        Button submitBtn = new Button("🚀  Start Auction");
        submitBtn.getStyleClass().add("primary-btn");
        submitBtn.setMaxWidth(Double.MAX_VALUE);

        submitBtn.setOnAction(e -> {
            double price = 0;
            try { price = Double.parseDouble(priceField.getText().trim()); }
            catch (NumberFormatException ex) {
                errorLbl.setText("❌  Enter a valid price.");
                errorLbl.setVisible(true); successLbl.setVisible(false); return;
            }
            String err = MainApp.service.addItem(
                titleField.getText().trim(), descField.getText().trim(),
                catBox.getValue() != null ? catBox.getValue() : "",
                selectedEmoji[0], price,
                currentUser.getId(), currentUser.getName(),
                (int) durationSlider.getValue()
            );
            if (err != null) {
                errorLbl.setText("❌  " + err); errorLbl.setVisible(true); successLbl.setVisible(false);
            } else {
                successLbl.setText("✅  Auction started successfully!"); successLbl.setVisible(true);
                errorLbl.setVisible(false);
                titleField.clear(); descField.clear(); priceField.clear();
                catBox.setValue(null); durationSlider.setValue(30);
            }
        });

        // My Listings section
        Label myListingsHdr = new Label("📋  My Listings");
        myListingsHdr.getStyleClass().add("section-title");
        VBox myListings = buildMyListings();

        form.getChildren().addAll(
            new Label("Item Title:") {{ getStyleClass().add("field-label"); }},
            titleField,
            new Label("Description:") {{ getStyleClass().add("field-label"); }},
            descField,
            new Label("Category:") {{ getStyleClass().add("field-label"); }},
            catBox,
            new Label("Icon:") {{ getStyleClass().add("field-label"); }},
            emojiRow,
            new Label("Base Price:") {{ getStyleClass().add("field-label"); }},
            priceField,
            durationLbl, durationSlider,
            errorLbl, successLbl, submitBtn
        );

        container.getChildren().addAll(form, myListingsHdr, myListings);
        return new ScrollPane(container);
    }

    private VBox buildMyListings() {
        VBox box = new VBox(12);
        box.setMaxWidth(560);
        List<Item> myItems = MainApp.service.getItemsBySeller(currentUser.getId());
        if (myItems.isEmpty()) {
            Label lbl = new Label("You haven't listed any items yet.");
            lbl.getStyleClass().add("empty-label");
            box.getChildren().add(lbl);
            return box;
        }
        for (Item it : myItems) {
            HBox row = new HBox(12);
            row.getStyleClass().add("listing-row");
            row.setPadding(new Insets(12));
            row.setAlignment(Pos.CENTER_LEFT);

            Label emoji = new Label(it.getEmoji());
            emoji.setStyle("-fx-font-size: 22px;");
            VBox info = new VBox(2);
            Label title = new Label(it.getTitle());
            title.getStyleClass().add("card-title");
            Label status = new Label(it.getStatus() + " · ₹" + String.format("%.2f", it.getCurrentHighestBid()));
            status.getStyleClass().add("card-seller");
            info.getChildren().addAll(title, status);

            Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

            Button del = new Button("🗑️  Remove");
            del.getStyleClass().add("danger-btn");
            del.setOnAction(e -> {
                boolean ok = MainApp.service.deleteItem(it.getId(), currentUser.getId(), false);
                if (ok) box.getChildren().remove(row);
            });
            row.getChildren().addAll(emoji, info, sp, del);
            box.getChildren().add(row);
        }
        return box;
    }

    // ─────────────── Won Items Tab ───────────────
    private ScrollPane buildWonTab() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(24));
        container.getStyleClass().add("tab-content");
        container.getChildren().add(buildSectionHeader("🏆 Won Auctions", "Items you've successfully won"));

        List<Item> won = MainApp.service.getWonItems(currentUser.getId());
        if (won.isEmpty()) {
            Label empty = new Label("No won auctions yet. Keep bidding!");
            empty.getStyleClass().add("empty-label");
            container.getChildren().add(empty);
        } else {
            for (Item it : won) {
                HBox row = new HBox(16);
                row.getStyleClass().add("won-card");
                row.setPadding(new Insets(18));
                row.setAlignment(Pos.CENTER_LEFT);

                Label em = new Label(it.getEmoji()); em.setStyle("-fx-font-size:30px;");
                VBox info = new VBox(4);
                Label t = new Label("🏆  " + it.getTitle()); t.getStyleClass().add("card-title");
                Label p = new Label("Winning bid: ₹" + String.format("%.2f", it.getCurrentHighestBid()));
                p.getStyleClass().add("current-bid");
                Label s = new Label("Sold by: " + it.getSellerName()); s.getStyleClass().add("card-seller");
                info.getChildren().addAll(t, p, s);
                row.getChildren().addAll(em, info);
                container.getChildren().add(row);
            }
        }
        return new ScrollPane(container);
    }

    // ─────────────── Status Bar ───────────────
    private HBox buildStatusBar() {
        HBox bar = new HBox(16);
        bar.getStyleClass().add("status-bar");
        bar.setPadding(new Insets(8, 24, 8, 24));
        bar.setAlignment(Pos.CENTER_LEFT);

        statusBar = new Label();
        statusBar.getStyleClass().add("status-label");
        refreshStatusBar();

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Label timeLabel = new Label();
        timeLabel.getStyleClass().add("status-label");

        Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), e ->
                timeLabel.setText("🕐 " + java.time.LocalTime.now().format(
                        DateTimeFormatter.ofPattern("hh:mm:ss a")))));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();

        bar.getChildren().addAll(statusBar, sp, timeLabel);
        return bar;
    }

    private void refreshStatusBar() {
        if (statusBar == null) return;
        int active = MainApp.service.getActiveItems().size();
        int total  = MainApp.service.getAllItems().size();
        double vol = MainApp.service.getTotalBidVolume();
        statusBar.setText(String.format("✅  %d active auctions  |  📦 %d total items  |  💰 Total volume: ₹%.0f", active, total, vol));
    }

    // ─────────────── Helpers ───────────────
    private HBox buildSectionHeader(String title, String subtitle) {
        VBox box = new VBox(4);
        Label t = new Label(title); t.getStyleClass().add("section-title");
        Label s = new Label(subtitle); s.getStyleClass().add("section-subtitle");
        box.getChildren().addAll(t, s);
        HBox wrapper = new HBox(box);
        wrapper.setPadding(new Insets(0, 0, 8, 0));
        return wrapper;
    }

    private void refreshAllTabs(TabPane tabs) {
        // Re-render auction cards on tab switch
        loadAuctionCards("", "All Categories");
        refreshStatusBar();
    }

    private void startRefreshTimer() {
        refreshTimer = new Timeline(new KeyFrame(Duration.seconds(15), e -> {
            loadAuctionCards("", "All Categories");
            refreshStatusBar();
        }));
        refreshTimer.setCycleCount(Timeline.INDEFINITE);
        refreshTimer.play();
    }
}
