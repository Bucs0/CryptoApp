package com.tradingbot;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

// 1. "extends Application" turns this normal class into a JavaFX App
public class App extends Application {

    @Override
    public void start(Stage stage) {
        // 2. Create a simple text label
        Label label = new Label("Success! Your TradingBot Window is Open.");

        // 3. Create a layout (StackPane automatically centers the text)
        StackPane root = new StackPane();
        root.getChildren().add(label);

        // 4. Create the "Scene" (width 640px, height 480px)
        Scene scene = new Scene(root, 640, 480);

        // 5. Configure the Window (Stage)
        stage.setTitle("Crypto Trading Bot");
        stage.setScene(scene);
        stage.show();
    }

    // 6. The main method launches the JavaFX application
    public static void main(String[] args) {
        launch();
    }
}