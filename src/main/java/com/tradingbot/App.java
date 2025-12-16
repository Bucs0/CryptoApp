package com.tradingbot;

import java.text.SimpleDateFormat;
import java.util.Date;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class App extends Application {

    private CryptoService service;
    private XYChart.Series<String, Number> series;
    private Label lblBigPrice;
    private Label lblAIStatus;
    
    // History Table Data
    private TableView<TradeRecord> historyTable;
    private ObservableList<TradeRecord> historyData;

    // Chat Components
    private TextArea chatArea;
    private TextField chatInput;

    // API Keys
    private String currentApiKey = "";
    private String currentSecretKey = "";

    @Override
    public void start(Stage stage) {
        service = new CryptoService();
        historyData = FXCollections.observableArrayList();

        // --- Top Settings Bar ---
        PasswordField txtApiKey = new PasswordField();
        txtApiKey.setPromptText("Paste Binance API Key");
        
        PasswordField txtSecretKey = new PasswordField();
        txtSecretKey.setPromptText("Paste Secret Key");
        
        Button btnSaveKeys = new Button("SAVE KEYS");
        btnSaveKeys.setStyle("-fx-background-color: #28a745; -fx-text-fill: white;");
        btnSaveKeys.setOnAction(e -> {
            this.currentApiKey = txtApiKey.getText();
            this.currentSecretKey = txtSecretKey.getText();
            service.setKeys(currentApiKey, currentSecretKey);
            showAlert("Success", "Keys Saved Securely!");
        });

        HBox settingsBox = new HBox(10, new Label("API Key:"), txtApiKey, new Label("Secret:"), txtSecretKey, btnSaveKeys);
        settingsBox.setAlignment(Pos.CENTER_LEFT);
        settingsBox.setPadding(new Insets(10));
        settingsBox.setStyle("-fx-background-color: #2c3e50;");

        // --- Main Header ---
        Label lblSymbol = new Label("Symbol:");
        lblSymbol.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        TextField txtSymbol = new TextField("BTC");
        txtSymbol.setPrefWidth(60);
        
        Button btnLoad = new Button("GET LIVE PRICE");
        btnLoad.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold;");

        HBox headerBox = new HBox(15, lblSymbol, txtSymbol, btnLoad);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(15));
        headerBox.setStyle("-fx-background-color: #1e1e2e;");

        VBox topSection = new VBox(settingsBox, headerBox);

        // --- Tab 1: Market Dashboard ---
        lblBigPrice = new Label("$0.00");
        lblBigPrice.setFont(new Font("Arial", 48));
        lblBigPrice.setStyle("-fx-text-fill: #00ff00;");

        lblAIStatus = new Label("READY TO TRADE");
        lblAIStatus.setFont(new Font("Arial", 18));
        lblAIStatus.setStyle("-fx-text-fill: #aaaaaa;");

        VBox priceBox = new VBox(5, lblBigPrice, lblAIStatus);
        priceBox.setAlignment(Pos.CENTER);
        priceBox.setPadding(new Insets(20));
        priceBox.setStyle("-fx-background-color: #1e1e2e;");

        final NumberAxis xAxis = new NumberAxis();
        final NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Price");
        yAxis.setForceZeroInRange(false);

        AreaChart<String, Number> areaChart = new AreaChart(new javafx.scene.chart.CategoryAxis(), yAxis);
        areaChart.setTitle("Live Market Trend");
        areaChart.setAnimated(false); 
        areaChart.setStyle("-fx-background-color: #2a2a40;");
        
        series = new XYChart.Series<>();
        series.setName("Live Data");
        areaChart.getData().add(series);

        VBox tab1Layout = new VBox(priceBox, areaChart);
        tab1Layout.setStyle("-fx-background-color: #1e1e2e;");

        // --- Tab 2: History Log ---
        historyTable = new TableView<>();
        historyTable.setItems(historyData);

        TableColumn<TradeRecord, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("time"));
        
        TableColumn<TradeRecord, String> symbolCol = new TableColumn<>("Symbol");
        symbolCol.setCellValueFactory(new PropertyValueFactory<>("symbol"));

        TableColumn<TradeRecord, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<TradeRecord, String> actionCol = new TableColumn<>("AI Decision");
        actionCol.setCellValueFactory(new PropertyValueFactory<>("action"));

        historyTable.getColumns().addAll(timeCol, symbolCol, priceCol, actionCol);
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        VBox tab2Layout = new VBox(historyTable);
        tab2Layout.setPadding(new Insets(20));
        tab2Layout.setStyle("-fx-background-color: #1e1e2e;");

        // --- Tab 3: AI Assistant Chat ---
        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);
        chatArea.appendText("AI Agent: Hello! I am ready to analyze the market for you.\n");

        chatInput = new TextField();
        chatInput.setPromptText("Ask me about the market...");
        
        Button btnSend = new Button("SEND");
        btnSend.setStyle("-fx-background-color: gold; -fx-text-fill: black;");
        
        btnSend.setOnAction(e -> handleChat());
        chatInput.setOnAction(e -> handleChat());

        HBox chatInputBox = new HBox(10, chatInput, btnSend);
        HBox.setHgrow(chatInput, Priority.ALWAYS);
        chatInputBox.setPadding(new Insets(10));

        VBox tab3Layout = new VBox(10, chatArea, chatInputBox);
        tab3Layout.setPadding(new Insets(20));
        tab3Layout.setStyle("-fx-background-color: #1e1e2e;");

        // --- Layout Assembly ---
        TabPane mainTabPane = new TabPane();
        mainTabPane.getTabs().add(new Tab("Market Data", tab1Layout));
        mainTabPane.getTabs().add(new Tab("History Log", tab2Layout));
        mainTabPane.getTabs().add(new Tab("AI Assistant", tab3Layout));
        
        for (Tab t : mainTabPane.getTabs()) t.setClosable(false);

        BorderPane root = new BorderPane();
        root.setTop(topSection);
        root.setCenter(mainTabPane);

        // --- Action Logic ---
        btnLoad.setOnAction(e -> {
            String symbol = txtSymbol.getText();
            lblAIStatus.setText("Fetching data...");
            
            new Thread(() -> {
                double price = service.getPrice(symbol);
                Platform.runLater(() -> updateDashboard(symbol, price));
            }).start();
        });

        Scene scene = new Scene(root, 1000, 750);
        root.setStyle("-fx-base: #1e1e2e; -fx-control-inner-background: #1e1e2e; -fx-background: #1e1e2e;");
        stage.setTitle("Java Crypto AI Bot - Full Dashboard");
        stage.setScene(scene);
        stage.show();
    }

    private void updateDashboard(String symbol, double price) {
        if (price == 0) {
            lblBigPrice.setText("ERROR");
            return;
        }
        lblBigPrice.setText("$" + String.format("%,.2f", price));
        
        // Simple Logic for AI Decision (To be connected to DeepSeek)
        String decision = (price > 40000) ? "HOLD (High)" : "BUY (Dip)";
        
        if (decision.contains("BUY")) {
            lblAIStatus.setText("AI SAYS: " + decision);
            lblAIStatus.setStyle("-fx-text-fill: #00ff00;");
        } else {
            lblAIStatus.setText("AI SAYS: " + decision);
            lblAIStatus.setStyle("-fx-text-fill: gold;");
        }

        // Update Chart
        String timeStamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
        series.getData().add(new XYChart.Data<>(timeStamp, price));

        // Update History Table
        historyData.add(0, new TradeRecord(timeStamp, symbol, price, decision));
    }

    private void handleChat() {
        String msg = chatInput.getText();
        if (msg.isEmpty()) return;

        chatArea.appendText("You: " + msg + "\n");
        chatInput.clear();

        // Simulated AI Response
        if (msg.toLowerCase().contains("btc")) {
            chatArea.appendText("AI Agent: Bitcoin is currently volatile. Checking indicators...\n");
        } else if (msg.toLowerCase().contains("buy")) {
            chatArea.appendText("AI Agent: Based on RSI, wait for a dip before buying.\n");
        } else {
            chatArea.appendText("AI Agent: I am analyzing that. Please load the market data first.\n");
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch();
    }

    // --- Table Data Model ---
    public static class TradeRecord {
        private final String time;
        private final String symbol;
        private final Double price;
        private final String action;

        public TradeRecord(String time, String symbol, Double price, String action) {
            this.time = time;
            this.symbol = symbol;
            this.price = price;
            this.action = action;
        }

        public String getTime() { return time; }
        public String getSymbol() { return symbol; }
        public Double getPrice() { return price; }
        public String getAction() { return action; }
    }
}