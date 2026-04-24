package com.auction.ui;

import com.auction.MainApp;
import com.auction.model.Bid;
import com.auction.model.Item;
import com.auction.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.Parent;

import java.util.List;
import java.util.Map;

public class AdminScreen {

    private final User admin;

    public AdminScreen(User admin) {
        this.admin = admin;
    }

    public Region build() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("edge-to-edge");

        VBox root = new VBox(28);
        root.setPadding(new Insets(28));
        root.getStyleClass().add("tab-content");

        root.getChildren().addAll(
                buildStatsRow(),
                buildSectionHeader("👥 User Management"),
                buildUsersPanel(),
                buildSectionHeader("📦 Item Management"),
                buildItemsPanel(),
                buildSectionHeader("📊 Bid Activity"),
                buildBidsPanel()
        );

        scroll.setContent(root);
        return scroll;
    }

    // ─────────────── Stats Cards ───────────────
    private HBox buildStatsRow() {
        HBox row = new HBox(16);

        List<User> users   = MainApp.service.getAllUsers();
        List<Item> items   = MainApp.service.getAllItems();
        List<Bid>  bids    = MainApp.service.getAllBids();
        int activeAuctions = MainApp.service.getActiveItems().size();
        double totalVol    = MainApp.service.getTotalBidVolume();

        row.getChildren().addAll(
                buildStatCard("👥", "Total Users",      String.valueOf(users.size()), "#7c3aed"),
                buildStatCard("📦", "Total Items",      String.valueOf(items.size()), "#0284c7"),
                buildStatCard("🔴", "Active Auctions",  String.valueOf(activeAuctions), "#dc2626"),
                buildStatCard("💰", "Total Bid Volume", "₹" + String.format("%.0f", totalVol), "#059669"),
                buildStatCard("📋", "Total Bids",       String.valueOf(bids.size()), "#d97706")
        );
        for (var child : row.getChildren()) {
            HBox.setHgrow(child, Priority.ALWAYS);
        }
        return row;
    }

    private VBox buildStatCard(String icon, String label, String value, String color) {
        VBox card = new VBox(6);
        card.getStyleClass().add("stat-card");
        card.setPadding(new Insets(20, 16, 20, 16));
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-border-color: " + color + "; -fx-border-width: 0 0 3 0; -fx-border-radius: 0 0 8 8;");

        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 26px;");
        Label valueLbl = new Label(value);
        valueLbl.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        Label labelLbl = new Label(label);
        labelLbl.getStyleClass().add("card-seller");

        card.getChildren().addAll(iconLbl, valueLbl, labelLbl);
        return card;
    }

    // ─────────────── Users Panel ───────────────
    private VBox buildUsersPanel() {
        VBox box = new VBox(10);
        List<User> users = MainApp.service.getAllUsers();

        TableView<User> table = new TableView<>();
        table.getStyleClass().add("data-table");
        table.setMaxHeight(260);

        TableColumn<User, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                String.valueOf(d.getValue().getId())));
        idCol.setPrefWidth(50);

        TableColumn<User, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getName()));
        nameCol.setPrefWidth(180);

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getEmail()));
        emailCol.setPrefWidth(220);

        TableColumn<User, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getDepartment()));
        deptCol.setPrefWidth(160);

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getRole()));
        roleCol.setPrefWidth(90);

        TableColumn<User, Void> actionCol = new TableColumn<>("Action");
        actionCol.setPrefWidth(100);
        actionCol.setCellFactory(col -> new TableCell<>() {
            final Button removeBtn = new Button("Remove");
            {
                removeBtn.getStyleClass().add("danger-btn");
                removeBtn.setOnAction(e -> {
                    User u = getTableView().getItems().get(getIndex());
                    if ("ADMIN".equals(u.getRole())) {
                        showAlert("Cannot remove admin user.");
                        return;
                    }
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "Remove user: " + u.getName() + "?", ButtonType.YES, ButtonType.NO);
                    confirm.setHeaderText(null);
                    confirm.showAndWait().ifPresent(btn -> {
                        if (btn == ButtonType.YES) {
                            boolean ok = MainApp.service.removeUser(u.getId());
                            if (ok) getTableView().getItems().remove(u);
                        }
                    });
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : removeBtn);
            }
        });

        table.getColumns().addAll(idCol, nameCol, emailCol, deptCol, roleCol, actionCol);
        table.getItems().addAll(users);

        box.getChildren().add(table);
        return box;
    }

    // ─────────────── Items Panel ───────────────
    private VBox buildItemsPanel() {
        VBox box = new VBox(10);
        List<Item> items = MainApp.service.getAllItems();

        TableView<Item> table = new TableView<>();
        table.getStyleClass().add("data-table");
        table.setMaxHeight(260);

        TableColumn<Item, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getTitle()));
        titleCol.setPrefWidth(220);

        TableColumn<Item, String> sellerCol = new TableColumn<>("Seller");
        sellerCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getSellerName()));
        sellerCol.setPrefWidth(150);

        TableColumn<Item, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getCategory()));
        catCol.setPrefWidth(120);

        TableColumn<Item, String> bidCol = new TableColumn<>("Current Bid");
        bidCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                "₹" + String.format("%.2f", d.getValue().getCurrentHighestBid())));
        bidCol.setPrefWidth(110);

        TableColumn<Item, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getStatus()));
        statusCol.setPrefWidth(90);

        TableColumn<Item, Void> actionCol = new TableColumn<>("Action");
        actionCol.setPrefWidth(100);
        actionCol.setCellFactory(col -> new TableCell<>() {
            final Button removeBtn = new Button("🗑️  Remove");
            {
                removeBtn.getStyleClass().add("danger-btn");
                removeBtn.setOnAction(e -> {
                    Item it = getTableView().getItems().get(getIndex());
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "Remove item: " + it.getTitle() + "?", ButtonType.YES, ButtonType.NO);
                    confirm.setHeaderText(null);
                    confirm.showAndWait().ifPresent(btn -> {
                        if (btn == ButtonType.YES) {
                            boolean ok = MainApp.service.deleteItem(it.getId(), admin.getId(), true);
                            if (ok) getTableView().getItems().remove(it);
                        }
                    });
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : removeBtn);
            }
        });

        table.getColumns().addAll(titleCol, sellerCol, catCol, bidCol, statusCol, actionCol);
        table.getItems().addAll(items);

        // Category stats
        HBox catStats = new HBox(12);
        Map<String, Long> stats = MainApp.service.getCategoryStats();
        for (Map.Entry<String, Long> e : stats.entrySet()) {
            Label lbl = new Label(e.getKey() + ": " + e.getValue());
            lbl.getStyleClass().add("cat-badge");
            catStats.getChildren().add(lbl);
        }

        box.getChildren().addAll(table, catStats);
        return box;
    }

    // ─────────────── Bids Panel ───────────────
    private VBox buildBidsPanel() {
        VBox box = new VBox(10);
        List<Bid> bids = MainApp.service.getAllBids();

        TableView<Bid> table = new TableView<>();
        table.getStyleClass().add("data-table");
        table.setMaxHeight(260);

        TableColumn<Bid, String> bidderCol = new TableColumn<>("Bidder");
        bidderCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getBidderName()));
        bidderCol.setPrefWidth(180);

        TableColumn<Bid, String> itemCol = new TableColumn<>("Item");
        itemCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getItemTitle()));
        itemCol.setPrefWidth(250);

        TableColumn<Bid, String> amtCol = new TableColumn<>("Amount");
        amtCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                "₹" + String.format("%.2f", d.getValue().getAmount())));
        amtCol.setPrefWidth(120);

        TableColumn<Bid, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getFormattedTime()));
        timeCol.setPrefWidth(180);

        table.getColumns().addAll(bidderCol, itemCol, amtCol, timeCol);
        table.getItems().addAll(bids);

        box.getChildren().add(table);
        return box;
    }

    // ─────────────── Helpers ───────────────
    private Label buildSectionHeader(String text) {
        Label lbl = new Label(text);
        lbl.getStyleClass().add("section-title");
        lbl.setPadding(new Insets(10, 0, 0, 0));
        return lbl;
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}