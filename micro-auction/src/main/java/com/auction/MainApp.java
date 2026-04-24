package com.auction;

import com.auction.service.AuctionService;
import com.auction.ui.LoginScreen;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    public static Stage        primaryStage;
    public static AuctionService service = new AuctionService();

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        stage.setTitle("🎓 Campus Auction — Student Marketplace");
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        stage.setWidth(1200);
        stage.setHeight(780);

        LoginScreen login = new LoginScreen();
        Scene scene = new Scene(login.build(), 1200, 780);
        scene.getStylesheets().add(
            getClass().getResource("/styles.css").toExternalForm()
        );
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
