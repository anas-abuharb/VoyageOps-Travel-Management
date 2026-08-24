package voyageops.travel.fleet.management.system;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.*;

public class VoyageOpsApp extends Application {

    // core ui components
    private TextField tUser;
    private PasswordField tPass;
    private BorderPane root;
    private VBox centerView;
    private TextArea areaInvoice;
    private Stage window;

    // shared styling constants
    private static final String SIDEBAR_STYLE = "-fx-background-color: #1E293B;";
    private static final String MAIN_BG_LIGHT = "-fx-background-color: #F8FAFC;";
    private static final String MAIN_BG_DARK = "-fx-background-color: #0F172A;";
    private static final String CARD_STYLE = "-fx-background-color: #FFFFFF; -fx-background-radius: 12px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 10, 0, 0, 4);";

    @Override
    public void start(Stage primaryStage) {
        this.window = primaryStage;
        areaInvoice = new TextArea();
        areaInvoice.setPromptText("Invoice details will appear here...");
        areaInvoice.setPrefRowCount(14);
        areaInvoice.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 13px;");

        primaryStage.setScene(createLoginScene());
        primaryStage.setTitle("Travel & Rental Management System - Login");
        primaryStage.setWidth(950);
        primaryStage.setHeight(750);
        primaryStage.show();
    }

    // login scene layout
    private Scene createLoginScene() {
        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(40));
        card.setMaxWidth(380);
        card.setStyle(CARD_STYLE);

        Label title = new Label("System Login");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #1E293B;");

        tUser = new TextField();
        tUser.setPromptText("Enter username");
        tUser.setPrefHeight(38);

        tPass = new PasswordField();
        tPass.setPromptText("Enter password");
        tPass.setPrefHeight(38);

        Button bLogin = new Button("Sign In");
        bLogin.setPrefHeight(38);
        bLogin.setMaxWidth(Double.MAX_VALUE);
        bLogin.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6px; -fx-cursor: hand;");

        Label note = new Label("Enter your credentials to continue");
        note.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");

        bLogin.setOnAction(e -> {
            // authenticate through db connection
            if (DBConnection.validateLogin(tUser.getText(), tPass.getText())) {
                window.setScene(createDashboardScene());
                window.setTitle("Travel & Rental System - Dashboard");
                window.centerOnScreen();
            } else {
                showAlert(Alert.AlertType.ERROR, "Authentication Failed", "Invalid username or password.");
            }
        });

        card.getChildren().addAll(title, note, tUser, tPass, bLogin);

        StackPane container = new StackPane(card);
        container.setStyle("-fx-background-color: #E2E8F0;");
        return new Scene(container, 950, 750);
    }

    // main dashboard layout
    private Scene createDashboardScene() {
        root = new BorderPane();
        root.setStyle(MAIN_BG_LIGHT);

        // menu bar setup
        MenuItem mSave = new MenuItem("Save Invoice");
        MenuItem mOpen = new MenuItem("Open History");
        MenuItem mExit = new MenuItem("Exit System");
        Menu mFile = new Menu("File");
        mFile.getItems().addAll(mSave, mOpen, new SeparatorMenuItem(), mExit);

        MenuItem thDark = new MenuItem("Dark Mode");
        MenuItem thLight = new MenuItem("Light Mode");
        Menu mThemes = new Menu("Preferences");
        mThemes.getItems().addAll(thDark, thLight);

        MenuBar menuBar = new MenuBar(mFile, mThemes);
        root.setTop(menuBar);

        // navigation buttons
        Button bHome = createNavButton("Home");
        Button bHotel = createNavButton("Hotel Booking");
        Button bCar = createNavButton("Car Rental");
        Button bBill = createNavButton("Invoices");
        Button bEmp = createNavButton("Staff Portal");

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(25, 15, 25, 15));
        sidebar.setPrefWidth(200);
        sidebar.setStyle(SIDEBAR_STYLE);

        Label navHeader = new Label("NAVIGATION");
        navHeader.setStyle("-fx-text-fill: #94A3B8; -fx-font-weight: bold; -fx-font-size: 11px;");
        sidebar.getChildren().addAll(navHeader, bHome, bHotel, bCar, bBill, bEmp);
        root.setLeft(sidebar);

        // default home center view
        centerView = createHomeCard();
        root.setCenter(wrapInViewContainer(centerView));

        // file operations
        mSave.setOnAction(e -> saveInvoiceToFile());
        mOpen.setOnAction(e -> openInvoiceFromFile());
        mExit.setOnAction(e -> System.exit(0));

        // theme triggers
        thDark.setOnAction(e -> root.setStyle(MAIN_BG_DARK));
        thLight.setOnAction(e -> root.setStyle(MAIN_BG_LIGHT));

        // navigation events
        bHome.setOnAction(e -> root.setCenter(wrapInViewContainer(createHomeCard())));
        bHotel.setOnAction(e -> root.setCenter(wrapInViewContainer(createHotelBookingCard())));
        bCar.setOnAction(e -> root.setCenter(wrapInViewContainer(createCarRentalCard())));
        bEmp.setOnAction(e -> root.setCenter(wrapInViewContainer(createEmployeeCard())));
        bBill.setOnAction(e -> {
            VBox billView = createInvoiceCard();
            root.setCenter(wrapInViewContainer(billView));
            DBConnection.saveBooking(areaInvoice.getText());
            showAlert(Alert.AlertType.INFORMATION, "Database", "Invoice synchronized with database.");
        });

        return new Scene(root, 1050, 800);
    }

    // helper to wrap view sections in a padded card
    private StackPane wrapInViewContainer(Pane content) {
        StackPane wrapper = new StackPane(content);
        wrapper.setPadding(new Insets(30));
        return wrapper;
    }

    // home welcome view
    private VBox createHomeCard() {
        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(40));
        card.setMaxWidth(650);
        card.setStyle(CARD_STYLE);

        Label welcomeTitle = new Label("Welcome to Travel & Rental System");
        welcomeTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        welcomeTitle.setStyle("-fx-text-fill: #1E293B;");

        Label subtitle = new Label("Manage tour packages, hotel reservations, car rentals, and billing efficiently.");
        subtitle.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");
        subtitle.setWrapText(true);

        card.getChildren().addAll(welcomeTitle, subtitle);
        return card;
    }

    // hotel and package layout
    private VBox createHotelBookingCard() {
        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));
        card.setMaxWidth(700);
        card.setStyle(CARD_STYLE);

        Label header = new Label("Package & Destination Selector");
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        header.setStyle("-fx-text-fill: #1E293B;");

        ListView<String> sourceList = new ListView<>();
        sourceList.setPrefSize(180, 220);
        sourceList.getItems().addAll("Single Room", "Double Room", "Luxury Suite", "VIP Transport");

        ListView<String> targetList = new ListView<>();
        targetList.setPrefSize(180, 220);

        Button btnAdd = new Button("Add >>");
        Button btnRemove = new Button("<< Remove");
        btnAdd.setPrefWidth(110);
        btnRemove.setPrefWidth(110);

        ComboBox<String> cbLocations = new ComboBox<>();
        cbLocations.setPromptText("Select Location");
        cbLocations.getItems().addAll("Amman", "Petra", "Aqaba", "Dead Sea", "Wadi Rum");
        cbLocations.setPrefWidth(140);

        Button btnAddLocation = new Button("+ Location");
        btnAddLocation.setPrefWidth(140);

        btnAdd.setOnAction(e -> {
            String selected = sourceList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                targetList.getItems().add(selected);
            }
        });

        btnRemove.setOnAction(e -> {
            String selected = targetList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                targetList.getItems().remove(selected);
            }
        });

        btnAddLocation.setOnAction(e -> {
            if (cbLocations.getValue() != null && !cbLocations.getValue().isEmpty()) {
                sourceList.getItems().add(cbLocations.getValue());
            }
        });

        VBox middleControls = new VBox(10, btnAdd, btnRemove, cbLocations, btnAddLocation);
        middleControls.setAlignment(Pos.CENTER);

        HBox listsContainer = new HBox(15, sourceList, middleControls, targetList);
        listsContainer.setAlignment(Pos.CENTER);

        card.getChildren().addAll(header, listsContainer);
        return card;
    }

    // car rental booking layout
    private VBox createCarRentalCard() {
        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));
        card.setMaxWidth(500);
        card.setStyle(CARD_STYLE);

        Label header = new Label("Vehicle Reservation");
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        header.setStyle("-fx-text-fill: #1E293B;");

        RadioButton r1 = new RadioButton("Economy (20 JOD/day)");
        RadioButton r2 = new RadioButton("SUV (40 JOD/day)");
        RadioButton r3 = new RadioButton("Luxury (80 JOD/day)");
        ToggleGroup group = new ToggleGroup();
        r1.setToggleGroup(group);
        r2.setToggleGroup(group);
        r3.setToggleGroup(group);
        r1.setSelected(true);

        VBox radioBox = new VBox(8, r1, r2, r3);

        TextField tDays = new TextField();
        tDays.setPromptText("Number of rental days");

        Label lResult = new Label("Estimated Cost: 0.00 JOD");
        lResult.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        lResult.setStyle("-fx-text-fill: #2563EB;");

        Button bCalc = new Button("Calculate Rate");
        bCalc.setStyle("-fx-background-color: #2563EB; -fx-text-fill: white; -fx-font-weight: bold;");

        bCalc.setOnAction(e -> {
            try {
                int days = Integer.parseInt(tDays.getText().trim());
                if (days <= 0) throw new NumberFormatException();
                double dailyRate = r1.isSelected() ? 20 : (r2.isSelected() ? 40 : 80);
                double total = dailyRate * days;
                lResult.setText("Estimated Cost: " + total + " JOD");
                areaInvoice.appendText("Car Rental: " + total + " JOD (" + days + " days)\n");
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "Input Error", "Please enter a valid positive number for days.");
            }
        });

        GridPane grid = new GridPane();
        grid.setVgap(12);
        grid.setHgap(12);
        grid.setAlignment(Pos.CENTER);
        grid.add(new Label("Category:"), 0, 0);
        grid.add(radioBox, 1, 0);
        grid.add(new Label("Rental Days:"), 0, 1);
        grid.add(tDays, 1, 1);
        grid.add(bCalc, 0, 2);
        grid.add(lResult, 1, 2);

        card.getChildren().addAll(header, grid);
        return card;
    }

    // employee verification layout
    private VBox createEmployeeCard() {
        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));
        card.setMaxWidth(450);
        card.setStyle(CARD_STYLE);

        Label header = new Label("Staff Verification Portal");
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        header.setStyle("-fx-text-fill: #1E293B;");

        TextField tEmpName = new TextField();
        tEmpName.setPromptText("Employee Name");

        PasswordField pEmpPin = new PasswordField();
        pEmpPin.setPromptText("8-digit security pin");

        Label lStatus = new Label("Status: Pending Check");
        Button bVerify = new Button("Verify Security PIN");

        bVerify.setOnAction(e -> {
            String pin = pEmpPin.getText().trim();
            if (pin.length() == 8 && pin.matches("\\d+")) {
                lStatus.setText("Status: Verified Staff");
                lStatus.setStyle("-fx-text-fill: #16A34A; -fx-font-weight: bold;");
            } else {
                lStatus.setText("Status: Invalid PIN (Must be 8 digits)");
                lStatus.setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
            }
        });

        GridPane grid = new GridPane();
        grid.setVgap(12);
        grid.setHgap(12);
        grid.setAlignment(Pos.CENTER);
        grid.add(new Label("Name:"), 0, 0);
        grid.add(tEmpName, 1, 0);
        grid.add(new Label("PIN:"), 0, 1);
        grid.add(pEmpPin, 1, 1);
        grid.add(bVerify, 0, 2);
        grid.add(lStatus, 1, 2);

        card.getChildren().addAll(header, grid);
        return card;
    }

    // invoice view layout
    private VBox createInvoiceCard() {
        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(25));
        card.setMaxWidth(700);
        card.setStyle(CARD_STYLE);

        Label header = new Label("Billing & Invoice Details");
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        header.setStyle("-fx-text-fill: #1E293B;");

        card.getChildren().addAll(header, areaInvoice);
        return card;
    }

    // sidebar button factory helper
    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(40);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #E2E8F0; -fx-alignment: BASELINE_LEFT; -fx-font-size: 13px; -fx-cursor: hand;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #334155; -fx-text-fill: #FFFFFF; -fx-alignment: BASELINE_LEFT; -fx-font-size: 13px; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #E2E8F0; -fx-alignment: BASELINE_LEFT; -fx-font-size: 13px; -fx-cursor: hand;"));
        return btn;
    }

    // file export helper
    public void saveInvoiceToFile() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Save Invoice Record");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Documents (*.txt)", "*.txt"));
        File file = fc.showSaveDialog(window);

        if (file != null) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                bw.write(areaInvoice.getText());
                showAlert(Alert.AlertType.INFORMATION, "Success", "File saved successfully.");
            } catch (IOException ex) {
                showAlert(Alert.AlertType.ERROR, "File Error", "Could not save file to disk.");
            }
        }
    }

    // file import helper
    public void openInvoiceFromFile() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Open Invoice Record");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Documents (*.txt)", "*.txt"));
        File file = fc.showOpenDialog(window);

        if (file != null) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                areaInvoice.clear();
                String line;
                while ((line = br.readLine()) != null) {
                    areaInvoice.appendText(line + "\n");
                }
                root.setCenter(wrapInViewContainer(createInvoiceCard()));
            } catch (IOException ex) {
                showAlert(Alert.AlertType.ERROR, "File Error", "Could not read file from disk.");
            }
        }
    }

    // general alert helper
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
