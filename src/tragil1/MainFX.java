package tragil1;

import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.ObservableList;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.Map;
import java.io.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * מחלקת הממשק הגרפי (JavaFX) של מערכת המשלוחים - עבודה 4.
 * מכילה את כל המסכים: מסך פתיחה, כניסת מנהל מערכת, כניסת משתמש (לקוח / שליח / מנהל מסעדה),
 * מסכי ניהול (לקוחות, מסעדות, הזמנות, שליחים, מנהלי מסעדות), מסך דוחות ומיונים,
 * ושמירה וטעינה של הנתונים לקבצי טקסט.
 * כל הלוגיקה העסקית עובדת מול האוספים של DeliveryDataBase.
 */
public class MainFX extends Application {

    private DeliveryDataBase db = new DeliveryDataBase();
    private Stage window; 
    private Scene mainScene; 

    @Override
    public void start(Stage primaryStage) {
        window = primaryStage;
        // אם יש קבצי נתונים שמורים - טוענים מהם, אחרת מאתחלים נתונים התחלתיים מהמחלקה BackGround
        if (new File("customers.txt").exists() && new File("restaurants.txt").exists()) {
            loadData(false);
        }
        if (db.getCustomers().isEmpty()) {
            BackGround.initialize(db);
        }

        // ==========================================
        // 1. מסך הפתיחה
        // ==========================================
        Label titleLabel = new Label("=== WELCOME ===");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Button btnSysAdmin = new Button("1. System Admin Login");
        Button btnUserLogin = new Button("2. User Login");
        Button btnExit = new Button("3. Exit");

        btnSysAdmin.setPrefWidth(200);
        btnUserLogin.setPrefWidth(200);
        btnExit.setPrefWidth(200);

        btnSysAdmin.setOnAction(e -> showSysAdminLogin()); 
        btnUserLogin.setOnAction(e -> showUserSelectionMenu()); 
        btnExit.setOnAction(e -> window.close());

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(titleLabel, btnSysAdmin, btnUserLogin, btnExit);

        mainScene = new Scene(layout, 400, 350);
        
        window.setTitle("Delivery System");
        window.setScene(mainScene);
        window.show();
    }

    // ==========================================
    // 2. מסך בחירת סוג משתמש
    // ==========================================
    private void showUserSelectionMenu() {
        Label lbl = new Label("Select User Type");
        lbl.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Button btnCustomer = new Button("1. Customer Login");
        Button btnCourier = new Button("2. Courier Login");
        Button btnRestAdmin = new Button("3. Restaurant Admin Login");
        Button btnBack = new Button("Back to Main Menu");

        btnCustomer.setPrefWidth(250);
        btnCourier.setPrefWidth(250);
        btnRestAdmin.setPrefWidth(250);
        btnBack.setPrefWidth(250);

        btnCustomer.setOnAction(e -> {
            boolean keepSearching = true;
            while (keepSearching) {
                TextInputDialog dialog = new TextInputDialog();
                dialog.setTitle("Customer Login"); dialog.setHeaderText(null); dialog.setContentText("Enter Customer ID:");
                Optional<String> res = dialog.showAndWait();
                if (res.isPresent()) {
                    String id = res.get().trim();
                    try {
                        // findCustomerOrThrow מוגדרת עם throws וזורקת CustomerNotFoundException
                        Customer c = db.findCustomerOrThrow(id);
                        showCustomerDashboard(c); 
                        keepSearching = false; 
                    } catch (CustomerNotFoundException ex) {
                        showAlert(Alert.AlertType.ERROR, "Login Failed", ex.getMessage());
                    }
                } else keepSearching = false;
            }
        });

        btnCourier.setOnAction(e -> {
            boolean keepSearching = true;
            while (keepSearching) {
                TextInputDialog dialog = new TextInputDialog();
                dialog.setTitle("Courier Login"); dialog.setHeaderText(null); dialog.setContentText("Enter Courier ID:");
                Optional<String> res = dialog.showAndWait();
                if (res.isPresent()) {
                    String id = res.get().trim();
                    Courier c = db.getCouriers().stream().filter(courier -> courier.getIdCourier().equals(id)).findFirst().orElse(null);
                    if (c != null) { showCourierDashboard(c); keepSearching = false; }
                    else showAlert(Alert.AlertType.ERROR, "Login Failed", "Courier not found! Try again.");
                } else keepSearching = false;
            }
        });

        btnRestAdmin.setOnAction(e -> showRestAdminLogin());
        btnBack.setOnAction(e -> window.setScene(mainScene));

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(lbl, btnCustomer, btnCourier, btnRestAdmin, btnBack);

        Scene userSelectionScene = new Scene(layout, 400, 350);
        window.setScene(userSelectionScene);
    }

    private void showRestAdminLogin() {
        Label titleLabel = new Label("Restaurant Admin Login");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField userField = new TextField(); userField.setPromptText("Enter Username");
        PasswordField passField = new PasswordField(); passField.setPromptText("Enter Password");

        Button loginBtn = new Button("Login");
        Button backBtn = new Button("Back");

        backBtn.setOnAction(e -> showUserSelectionMenu());

        loginBtn.setOnAction(e -> {
            String user = userField.getText();
            String pass = passField.getText();
            RestAdmin admin = db.getRestAdmins().stream()
                    .filter(a -> a.getUsername().equals(user) && a.getPassword().equals(pass))
                    .findFirst().orElse(null);

            if (admin != null) { showRestAdminDashboard(admin); } 
            else { showAlert(Alert.AlertType.ERROR, "Login Failed", "Incorrect credentials!"); passField.clear(); }
        });

        GridPane grid = new GridPane(); grid.setPadding(new Insets(20)); grid.setVgap(10); grid.setHgap(10);
        grid.setAlignment(Pos.CENTER);
        grid.add(new Label("Username:"), 0, 0); grid.add(userField, 1, 0);
        grid.add(new Label("Password:"), 0, 1); grid.add(passField, 1, 1);

        HBox btnLayout = new HBox(10); btnLayout.setAlignment(Pos.CENTER); btnLayout.getChildren().addAll(loginBtn, backBtn);
        VBox layout = new VBox(20); layout.setAlignment(Pos.CENTER); layout.getChildren().addAll(titleLabel, grid, btnLayout);

        window.setScene(new Scene(layout, 400, 300));
    }

    // ==========================================
    // 3. מסך התחברות למנהל מערכת ראשי
    // ==========================================
    private void showSysAdminLogin() {
        Label titleLabel = new Label("System Admin Login");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField userField = new TextField(); userField.setPromptText("Enter Username");
        PasswordField passField = new PasswordField(); passField.setPromptText("Enter Password");

        Button loginBtn = new Button("Login"); Button backBtn = new Button("Back");

        backBtn.setOnAction(e -> window.setScene(mainScene));

        loginBtn.setOnAction(e -> {
            String user = userField.getText(); String pass = passField.getText();
            Admin sysAdmin = db.getSystemAdministrator();

            if (sysAdmin != null && sysAdmin.getUsername().equals(user) && sysAdmin.getPassword().equals(pass)) {
                showSysAdminMenu(); 
            } else {
                showAlert(Alert.AlertType.ERROR, "Login Failed", "Incorrect credentials! Please try again.");
                passField.clear(); 
            }
        });

        GridPane grid = new GridPane(); grid.setPadding(new Insets(20)); grid.setVgap(10); grid.setHgap(10);
        grid.setAlignment(Pos.CENTER);
        grid.add(new Label("Username:"), 0, 0); grid.add(userField, 1, 0);
        grid.add(new Label("Password:"), 0, 1); grid.add(passField, 1, 1);

        HBox btnLayout = new HBox(10); btnLayout.setAlignment(Pos.CENTER); btnLayout.getChildren().addAll(loginBtn, backBtn);
        VBox layout = new VBox(20); layout.setAlignment(Pos.CENTER); layout.getChildren().addAll(titleLabel, grid, btnLayout);

        window.setScene(new Scene(layout, 400, 300));
    }

    private void showSysAdminMenu() {
        Label titleLabel = new Label("=== SYSTEM ADMIN MENU ===");
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Button btnCustomers = new Button("Manage Customers"); Button btnRestaurants = new Button("Manage Restaurants");
        Button btnOrders = new Button("Manage Orders"); Button btnCouriers = new Button("Manage Couriers");
        Button btnRestAdmins = new Button("Manage Restaurant Admins"); Button btnReports = new Button("Reports & Sorting");
        Button btnSaveData = new Button("Save Data"); Button btnLoadData = new Button("Load Data");
        Button btnLogout = new Button("Logout");

        Button[] adminButtons = {btnCustomers, btnRestaurants, btnOrders, btnCouriers, btnRestAdmins, btnReports, btnSaveData, btnLoadData, btnLogout};
        for (Button btn : adminButtons) btn.setPrefWidth(220);

        btnLogout.setOnAction(e -> window.setScene(mainScene));
        btnCustomers.setOnAction(e -> showManageCustomersScreen());
        btnRestaurants.setOnAction(e -> showManageRestaurantsScreen());
        btnOrders.setOnAction(e -> showManageOrdersScreen());
        btnCouriers.setOnAction(e -> showManageCouriersScreen());
        btnRestAdmins.setOnAction(e -> showManageRestAdminsScreen());
        btnReports.setOnAction(e -> showReportsScreen());
        btnSaveData.setOnAction(e -> saveData());
        btnLoadData.setOnAction(e -> loadData(true));

        VBox layout = new VBox(12); layout.setAlignment(Pos.CENTER);
        layout.getChildren().add(titleLabel); layout.getChildren().addAll(adminButtons);
        window.setScene(new Scene(layout, 500, 500));
    }

    // ==========================================
    // מתודות עזר לוולידציה (כולל ולידציית התאריכים)
    // ==========================================
    
    private boolean validateDate(int day, int month, int year) {
        if (day < 1 || day > 31) return false;
        if (month < 1 || month > 12) return false;
        if (year < 2000 || year > 2030) return false;
        return true;
    }

    private boolean validateCustomerInput(String fName, String lName, String street, String city, String zip, String phone, String email) {
        if (fName.isEmpty() || lName.isEmpty() || street.isEmpty() || city.isEmpty() || zip.isEmpty() || phone.isEmpty() || email.isEmpty()) { showAlert(Alert.AlertType.ERROR, "Validation Error", "All fields must be filled."); return false; }
        if (!fName.matches("^[a-zA-Zא-ת]+$") || !lName.matches("^[a-zA-Zא-ת\\s]+$") || !city.matches("^[a-zA-Zא-ת\\s]+$")) { showAlert(Alert.AlertType.ERROR, "Validation Error", "Names and City must contain letters only."); return false; }
        if (!zip.matches("^\\d{5,7}$") || !phone.matches("^\\d{3}-?\\d{7}$")) { showAlert(Alert.AlertType.ERROR, "Validation Error", "Check Zip (5-7 digits) and Phone (10 digits)."); return false; }
        int atIndex = email.indexOf('@'); int dotIndexAfterAt = email.indexOf('.', atIndex);
        if (atIndex <= 0 || atIndex != email.lastIndexOf('@') || dotIndexAfterAt == -1 || dotIndexAfterAt == atIndex + 1 || email.endsWith(".")) { showAlert(Alert.AlertType.ERROR, "Validation Error", "Invalid email format."); return false; }
        return true; 
    }

    private boolean validateCourierInput(String fName, String lName, String phone) {
        if (fName.isEmpty() || lName.isEmpty() || phone.isEmpty()) { showAlert(Alert.AlertType.ERROR, "Error", "All fields must be filled."); return false; }
        if (!fName.matches("^[a-zA-Zא-ת]+$") || !lName.matches("^[a-zA-Zא-ת\\s]+$")) { showAlert(Alert.AlertType.ERROR, "Error", "Letters only for names."); return false; }
        if (!phone.matches("^\\d{3}-?\\d{7}$")) { showAlert(Alert.AlertType.ERROR, "Error", "Phone must contain 10 digits."); return false; }
        return true;
    }

    // ==========================================
    // מסכים אישיים - דשבורד לקוח
    // ==========================================
    private void showCustomerDashboard(Customer c) {
        BorderPane layout = new BorderPane(); layout.setPadding(new Insets(15));
        Label titleLabel = new Label("Welcome, " + c.getFirstName() + " " + c.getLastName());
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
        layout.setTop(titleLabel); BorderPane.setAlignment(titleLabel, Pos.CENTER);
        
        TextArea displayArea = new TextArea(); displayArea.setEditable(false); displayArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 14px;");
        displayArea.setText("--- Personal Details ---\n" + c.toString()); layout.setCenter(displayArea);

        VBox buttonsBox = new VBox(10); buttonsBox.setPadding(new Insets(0, 0, 0, 15));

        Button btnViewInfo = new Button("View My Info"); Button btnUpdateInfo = new Button("Update Contact Info");
        Button btnViewOrders = new Button("My Order History"); Button btnMakeOrder = new Button("Make New Order");
        Button btnAddFunds = new Button("Load Funds (Deposit)"); Button btnWithdraw = new Button("Withdraw Funds");
        Button btnShowBalance = new Button("Show Current Balance"); Button btnMyRests = new Button("Restaurants I Ordered From");
        Button btnPremiumRests = new Button("My Premium Restaurants"); Button btnSearchRest = new Button("Search Restaurant by ID");
        Button btnLogout = new Button("Logout");

        Button[] btns = {btnViewInfo, btnUpdateInfo, btnViewOrders, btnMakeOrder, btnAddFunds, btnWithdraw, btnShowBalance, btnMyRests, btnPremiumRests, btnSearchRest, btnLogout};
        for (Button b : btns) b.setPrefWidth(220);

        btnLogout.setOnAction(e -> showUserSelectionMenu());
        btnViewInfo.setOnAction(e -> displayArea.setText("--- Personal Details ---\n" + c.toString()));
        btnUpdateInfo.setOnAction(e -> { showUpdateCustomerForm(c); displayArea.setText("--- Personal Details ---\n" + c.toString()); });
        
        btnViewOrders.setOnAction(e -> {
            displayArea.clear();
            ArrayList<Order> orders = db.getCustomerOrdersMap().get(c.getCustomerID());
            if (orders == null || orders.isEmpty()) displayArea.setText("You have no order history.");
            else orders.forEach(o -> displayArea.appendText(o.toString() + "\n\n"));
        });

        btnMakeOrder.setOnAction(e -> {
            List<Restaurant> openRests = db.getRestaurants().stream().filter(Restaurant::isOpened).collect(Collectors.toList());
            if(openRests.isEmpty()) { showAlert(Alert.AlertType.WARNING, "Sorry", "There are no open restaurants at the moment."); return; }
            
            Stage formStage = new Stage();
            formStage.setTitle("Make New Order");
            GridPane grid = new GridPane(); grid.setPadding(new Insets(20)); grid.setVgap(10); grid.setHgap(10);
            
            ComboBox<String> restBox = new ComboBox<>();
            openRests.forEach(r -> restBox.getItems().add(r.getRestaurantID() + " - " + r.getName()));
            restBox.getSelectionModel().selectFirst();
            
            TextField dayField = new TextField(); dayField.setPromptText("Day (1-31)");
            TextField monthField = new TextField(); monthField.setPromptText("Month (1-12)");
            TextField yearField = new TextField(); yearField.setPromptText("Year (2000-2030)");
            TextField priceField = new TextField(); priceField.setPromptText("Base Price"); // השדה החדש
            
            grid.addRow(0, new Label("Select Restaurant:"), restBox);
            grid.addRow(1, new Label("Order Day:"), dayField);
            grid.addRow(2, new Label("Order Month:"), monthField);
            grid.addRow(3, new Label("Order Year:"), yearField);
            grid.addRow(4, new Label("Base Price:"), priceField); // נוסף לתצוגה
            
            Button btnSave = new Button("Place Order");
            grid.add(btnSave, 1, 5);
            
            btnSave.setOnAction(ev -> {
                try {
                    int d = Integer.parseInt(dayField.getText().trim());
                    int m = Integer.parseInt(monthField.getText().trim());
                    int y = Integer.parseInt(yearField.getText().trim());
                    double basePrice = Double.parseDouble(priceField.getText().trim()); 
                    
                    if(!validateDate(d, m, y)) {
                        showAlert(Alert.AlertType.ERROR, "Validation Error", "Invalid date! Day (1-31), Month (1-12), Year (2000-2030).");
                        return;
                    }
                    if (basePrice <= 0) {
                        showAlert(Alert.AlertType.ERROR, "Validation Error", "Base price must be greater than zero.");
                        return;
                    }
                    
                    String selectedRestStr = restBox.getValue();
                    String rId = selectedRestStr.split(" - ")[0];
                    Restaurant r = db.getRestaurants().stream().filter(rest -> rest.getRestaurantID().equals(rId)).findFirst().orElse(null);
                    
                    // זריקת שגיאה אם המסעדה לא נמצאה
                    if (r == null) {
                        throw new RestaurantNotFoundException("The selected restaurant could not be found in the database!");
                    }

                    // בדיקת מינימום הזמנה למסעדת יוקרה
                    if (r instanceof PremiumRestaurant) {
                        PremiumRestaurant pr = (PremiumRestaurant) r;
                        if (basePrice < pr.getMinOrderCost()) {
                            showAlert(Alert.AlertType.ERROR, "Premium Error", "This is a premium restaurant. Minimum order is ₪ " + pr.getMinOrderCost());
                            return;
                        }
                    }
                    
                    Order newOrder = new Order(c, r, null, d, m, y, basePrice);
                    
                    // זריקת שגיאה אם ללקוח אין מספיק כסף!
                    if (c.getCreditBalance() < newOrder.getFinalPrice()) {
                        throw new InsufficientBalanceException("Not enough money! Order costs: ₪ " + newOrder.getFinalPrice());
                    }
                    
                    if (db.addOrder(newOrder)) {
                        c.setCreditBalance(c.getCreditBalance() - newOrder.getFinalPrice()); 
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Order placed successfully! New balance: ₪ " + String.format("%.2f", c.getCreditBalance()));
                        displayArea.setText("--- Personal Details ---\n" + c.toString());
                        formStage.close();
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Error", "Could not place order.");
                    }
                    
                } catch (RestaurantNotFoundException | InsufficientBalanceException ex) {
                    // תפיסת השגיאות המותאמות אישית והצגת קופצת
                    showAlert(Alert.AlertType.ERROR, "Order Processing Error", ex.getMessage());
                } catch (NumberFormatException ex) { 
                    showAlert(Alert.AlertType.ERROR, "Input Error", "Please enter valid numeric values for date and price."); 
                }
            });
            formStage.setScene(new Scene(grid, 350, 300));
            formStage.showAndWait();
        });
        btnAddFunds.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter amount to load:");
            dialog.showAndWait().ifPresent(amt -> {
                try {
                    double amount = Double.parseDouble(amt);
                    if (amount > 0) { c.setCreditBalance(c.getCreditBalance() + amount); showAlert(Alert.AlertType.INFORMATION, "Success", "Added " + amount + " to balance.\nNew Balance: " + c.getCreditBalance()); displayArea.setText("--- Personal Details ---\n" + c.toString()); }
                    else showAlert(Alert.AlertType.ERROR, "Error", "Amount must be positive.");
                } catch (Exception ex) { showAlert(Alert.AlertType.ERROR, "Error", "Invalid amount."); }
            });
        });

        btnWithdraw.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter amount to withdraw:");
            dialog.showAndWait().ifPresent(amt -> {
                try {
                    double amount = Double.parseDouble(amt);
                    if (amount <= 0) {
                        showAlert(Alert.AlertType.ERROR, "Error", "Amount must be positive.");
                        return;
                    }
                    // שימוש ב- Exception המותאם אישית למצב של חוסר יתרה!
                    if (amount > c.getCreditBalance()) {
                        throw new InsufficientBalanceException("You cannot withdraw more than your current balance! (Maximum: ₪ " + c.getCreditBalance() + ")");
                    }
                    
                    c.setCreditBalance(c.getCreditBalance() - amount);
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Withdrew " + amount + " from balance.\nNew Balance: ₪ " + c.getCreditBalance());
                    displayArea.setText("--- Personal Details ---\n" + c.toString());
                    
                } catch (InsufficientBalanceException ex) {
                    showAlert(Alert.AlertType.ERROR, "Withdrawal Error", ex.getMessage());
                } catch (NumberFormatException ex) { 
                    showAlert(Alert.AlertType.ERROR, "Error", "Invalid amount."); 
                }
            });
        });

        btnShowBalance.setOnAction(e -> showAlert(Alert.AlertType.INFORMATION, "Current Balance", "Your balance is: ₪ " + String.format("%.2f", c.getCreditBalance())));
        
        btnMyRests.setOnAction(e -> {
            displayArea.clear(); ArrayList<Restaurant> rests = db.getCustomerRestaurantsMap().get(c.getCustomerID());
            if (rests == null || rests.isEmpty()) displayArea.setText("You haven't ordered from any restaurants yet.");
            else rests.forEach(r -> displayArea.appendText(r.toString() + "\n\n"));
        });

        btnPremiumRests.setOnAction(e -> {
            displayArea.clear();
            // שימוש בפונקציה ג' של DeliveryDataBase (מסעדות יוקרה שהלקוח הזמין מהן)
            ArrayList<Restaurant> premRests = db.getPremiumRestaurantsForCustomer(c);
            if (premRests.isEmpty()) displayArea.setText("You haven't ordered from any premium restaurants.");
            else { displayArea.setText("--- My Premium Restaurants ---\n"); premRests.forEach(r -> displayArea.appendText(r.toString() + "\n\n")); }
        });
        
        btnSearchRest.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Restaurant ID:");
                Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim();
                    Restaurant r = db.getRestaurants().stream().filter(rest -> rest.getRestaurantID().equals(id)).findFirst().orElse(null);
                    if (r != null) { displayArea.setText("--- Restaurant Info ---\n" + r.toString()); keepSearching = false; }
                    else showAlert(Alert.AlertType.ERROR, "Error", "Restaurant not found. Try again.");
                } else keepSearching = false;
            }
        });

        buttonsBox.getChildren().addAll(btns); layout.setRight(buttonsBox); window.setScene(new Scene(layout, 850, 500));
    }

    // ==========================================
    // מסכים אישיים - דשבורד שליח
    // ==========================================
    private void showCourierDashboard(Courier c) {
        BorderPane layout = new BorderPane(); layout.setPadding(new Insets(15));
        Label titleLabel = new Label("Courier Dashboard: " + c.getFirstName() + " " + c.getLastName());
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #e67e22;");
        layout.setTop(titleLabel); BorderPane.setAlignment(titleLabel, Pos.CENTER);
        
        TextArea displayArea = new TextArea(); displayArea.setEditable(false); displayArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 14px;"); layout.setCenter(displayArea);
        VBox buttonsBox = new VBox(10); buttonsBox.setPadding(new Insets(0, 0, 0, 15));

        Button btnAllOrders = new Button("View All Assigned Orders"); Button btnActiveOrder = new Button("View Current Active Order");
        Button btnSetOnWay = new Button("Update Status to 'On The Way'"); Button btnSetDelivered = new Button("Update Status to 'Delivered'");
        Button btnHistory = new Button("Delivery History (Completed)"); Button btnTotalCount = new Button("Total Deliveries Count"); Button btnLogout = new Button("Logout");
        Button[] btns = {btnAllOrders, btnActiveOrder, btnSetOnWay, btnSetDelivered, btnHistory, btnTotalCount, btnLogout};
        for (Button b : btns) b.setPrefWidth(220);

        btnLogout.setOnAction(e -> showUserSelectionMenu());
        btnAllOrders.setOnAction(e -> { displayArea.clear(); if (c.getOrders().isEmpty()) displayArea.setText("No orders assigned to you."); else c.getOrders().forEach(o -> displayArea.appendText(o.toString() + "\n\n")); });
        btnActiveOrder.setOnAction(e -> {
            // שימוש בפונקציה ב' של DeliveryDataBase: הזמנות בסטטוס "נשלח" או "בדרך" של השליח
            displayArea.clear(); List<Order> active = db.getSentOrdersForCourier(c.getIdCourier());
            if (active.isEmpty()) displayArea.setText("No active orders right now."); else active.forEach(o -> displayArea.appendText(o.toString() + "\n\n"));
        });
        
        btnSetOnWay.setOnAction(e -> {
            List<String> validIds = c.getOrders().stream().filter(o -> !o.getStatus().equalsIgnoreCase("Delivered")).map(Order::getOrderID).collect(Collectors.toList());
            if(validIds.isEmpty()) { showAlert(Alert.AlertType.ERROR, "Error", "You have no active orders to update!"); return; }
            ChoiceDialog<String> dialog = new ChoiceDialog<>(validIds.get(0), validIds);
            dialog.setTitle("Update Status"); dialog.setHeaderText("Mark as 'On The Way'"); dialog.setContentText("Select Order ID:");
            dialog.showAndWait().ifPresent(id -> {
                Order o = c.getOrders().stream().filter(ord -> ord.getOrderID().equals(id)).findFirst().orElse(null);
                if (o != null) { o.setStatus(OrderStatus.ON_THE_WAY.toString()); c.setIs_avil(false); showAlert(Alert.AlertType.INFORMATION, "Success", "Order " + id + " is ON THE WAY."); }
            });
        });
        
        btnSetDelivered.setOnAction(e -> {
            List<String> validIds = c.getOrders().stream().filter(o -> !o.getStatus().equalsIgnoreCase("Delivered")).map(Order::getOrderID).collect(Collectors.toList());
            if(validIds.isEmpty()) { showAlert(Alert.AlertType.ERROR, "Error", "You have no active orders to update!"); return; }
            ChoiceDialog<String> dialog = new ChoiceDialog<>(validIds.get(0), validIds);
            dialog.setTitle("Update Status"); dialog.setHeaderText("Mark as 'Delivered'"); dialog.setContentText("Select Order ID:");
            dialog.showAndWait().ifPresent(id -> {
                Order o = c.getOrders().stream().filter(ord -> ord.getOrderID().equals(id)).findFirst().orElse(null);
                if (o != null) showUpdateOrderStatusForm(o); 
            });
        });
        
        btnHistory.setOnAction(e -> { displayArea.clear(); List<Order> hist = c.getOrders().stream().filter(o -> o.getStatus().equalsIgnoreCase("Delivered")).collect(Collectors.toList()); if (hist.isEmpty()) displayArea.setText("No completed deliveries yet."); else hist.forEach(o -> displayArea.appendText(o.toString() + "\n\n")); });
        btnTotalCount.setOnAction(e -> { long count = c.getOrders().stream().filter(o -> o.getStatus().equalsIgnoreCase("Delivered")).count(); showAlert(Alert.AlertType.INFORMATION, "Total Deliveries", "You have successfully completed " + count + " deliveries!"); });

        buttonsBox.getChildren().addAll(btns); layout.setRight(buttonsBox); window.setScene(new Scene(layout, 850, 500));
    }

    // ==========================================
    // מסכים אישיים - דשבורד מנהל מסעדה
    // ==========================================
 // ==========================================
    // מסכים אישיים - דשבורד מנהל מסעדה (מעוצב עם טבלאות!)
    // ==========================================
    private void showRestAdminDashboard(RestAdmin a) {
        BorderPane layout = new BorderPane(); layout.setPadding(new Insets(15));
        Label titleLabel = new Label("Restaurant Admin Dashboard: " + a.getAdminName());
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #8e44ad;");
        layout.setTop(titleLabel); BorderPane.setAlignment(titleLabel, Pos.CENTER);
        
        // --- יצירת טבלת מסעדות יוקרתית ---
        TableView<Restaurant> restTable = new TableView<>();
        TableColumn<Restaurant, String> idCol = new TableColumn<>("ID"); idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRestaurantID()));
        TableColumn<Restaurant, String> nameCol = new TableColumn<>("Name"); nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        TableColumn<Restaurant, String> typeCol = new TableColumn<>("Type"); typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCuisineType()));
        TableColumn<Restaurant, Double> ratingCol = new TableColumn<>("Rating"); ratingCol.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getRate()).asObject());
        TableColumn<Restaurant, String> statusCol = new TableColumn<>("Status"); statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isOpened() ? "Open" : "Closed"));
        restTable.getColumns().addAll(idCol, nameCol, typeCol, ratingCol, statusCol);

        // --- יצירת טבלת הזמנות יוקרתית ---
        TableView<Order> orderTable = new TableView<>();
        TableColumn<Order, String> oIdCol = new TableColumn<>("Order ID"); oIdCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrderID()));
        TableColumn<Order, String> oCustCol = new TableColumn<>("Customer ID"); oCustCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomerID()));
        TableColumn<Order, String> oStatusCol = new TableColumn<>("Status"); oStatusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        TableColumn<Order, Double> oPriceCol = new TableColumn<>("Final Price"); oPriceCol.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getFinalPrice()).asObject());
        TableColumn<Order, String> dateCol = new TableColumn<>("Order Date");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrderDay() + "/" + c.getValue().getOrderMonth() + "/" + c.getValue().getOrderYear()));
        orderTable.getColumns().addAll(oIdCol, oCustCol, oStatusCol, oPriceCol,dateCol);

        // אזור טקסט לדוחות והודעות - יורד לחלק התחתון של המסך!
        TextArea displayArea = new TextArea(); displayArea.setEditable(false); displayArea.setPrefHeight(120); displayArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 14px;");
        layout.setBottom(displayArea);
        
        // ברירת מחדל בעת פתיחת המסך: הצגת טבלת המסעדות
        restTable.setItems(FXCollections.observableArrayList(a.getManagedRestaurants()));
        layout.setCenter(restTable);

        VBox buttonsBox = new VBox(10); buttonsBox.setPadding(new Insets(0, 0, 0, 15));

        Button btnMyRests = new Button("View Managed Restaurants"); Button btnAddCust = new Button("Add New Customer");
        Button btnAddCourier = new Button("Add New Courier");
        Button btnAddOrder = new Button("Add Order for My Restaurant"); Button btnAssignCourier = new Button("Assign Courier to Order");
        Button btnViewOrders = new Button("View Orders of My Restaurant"); Button btnPremiumRests = new Button("View My Premium Rests");
        Button btnOpenByCulinary = new Button("Show Open Rests by Culinary Type");
        Button btnUpdateRating = new Button("Update Rating of My Rest"); Button btnToggleRest = new Button("Open/Close My Restaurant");
        Button btnReports = new Button("View Basic Reports"); Button btnLogout = new Button("Logout");
        
        Button[] btns = {btnMyRests, btnAddCust, btnAddCourier, btnAddOrder, btnAssignCourier, btnViewOrders, btnPremiumRests, btnOpenByCulinary, btnUpdateRating, btnToggleRest, btnReports, btnLogout};
        for (Button b : btns) b.setPrefWidth(250);

        btnLogout.setOnAction(e -> showUserSelectionMenu());
        
        btnMyRests.setOnAction(e -> { 
            restTable.setItems(FXCollections.observableArrayList(a.getManagedRestaurants())); 
            layout.setCenter(restTable); // מחזיר למרכז את טבלת המסעדות
            displayArea.setText(a.getManagedRestaurants().isEmpty() ? "You don't manage any restaurants." : "Showing all managed restaurants."); 
        });
        
        btnAddCust.setOnAction(e -> showAddCustomerForm());
        btnAddCourier.setOnAction(e -> showAddCourierForm());
        
        btnAddOrder.setOnAction(e -> {
            List<String> myRestIds = a.getManagedRestaurants().stream().map(Restaurant::getRestaurantID).collect(Collectors.toList());
            if(myRestIds.isEmpty()) { showAlert(Alert.AlertType.ERROR, "Error", "You don't manage any restaurants."); return; }
            
            Stage formStage = new Stage(); formStage.setTitle("Add Order");
            GridPane grid = new GridPane(); grid.setPadding(new Insets(20)); grid.setVgap(10); grid.setHgap(10);
            
            ComboBox<String> restBox = new ComboBox<>(); myRestIds.forEach(restBox.getItems()::add); restBox.getSelectionModel().selectFirst();
            TextField custIdField = new TextField(); custIdField.setPromptText("Customer ID");
            TextField dayField = new TextField(); dayField.setPromptText("Day (1-31)");
            TextField monthField = new TextField(); monthField.setPromptText("Month (1-12)");
            TextField yearField = new TextField(); yearField.setPromptText("Year (2000-2030)");
            TextField priceField = new TextField(); priceField.setPromptText("Base Price");
            
            grid.addRow(0, new Label("Select Restaurant:"), restBox); grid.addRow(1, new Label("Customer ID:"), custIdField);
            grid.addRow(2, new Label("Order Day:"), dayField); grid.addRow(3, new Label("Order Month:"), monthField);
            grid.addRow(4, new Label("Order Year:"), yearField); grid.addRow(5, new Label("Base Price:"), priceField);
            
            Button btnSave = new Button("Create Order"); grid.add(btnSave, 1, 6);
            
            btnSave.setOnAction(ev -> {
                try {
                    String cId = custIdField.getText().trim();
                    Customer c = db.getCustomers().stream().filter(cust -> cust.getCustomerID().equals(cId)).findFirst().orElse(null);
                    if (c == null) { showAlert(Alert.AlertType.ERROR, "Error", "Customer not found!"); return; }
                    
                    int d = Integer.parseInt(dayField.getText().trim()); int m = Integer.parseInt(monthField.getText().trim());
                    int y = Integer.parseInt(yearField.getText().trim()); double basePrice = Double.parseDouble(priceField.getText().trim());
                    
                    if(!validateDate(d, m, y)) { showAlert(Alert.AlertType.ERROR, "Validation Error", "Invalid date! Day (1-31), Month (1-12), Year (2000-2030)."); return; }
                    if (basePrice <= 0) { showAlert(Alert.AlertType.ERROR, "Validation Error", "Base price must be greater than zero."); return; }
                    
                    String rId = restBox.getValue();
                    Restaurant r = a.getManagedRestaurants().stream().filter(rest -> rest.getRestaurantID().equals(rId)).findFirst().orElse(null);
                    
                    if (r != null) {
                        if (r instanceof PremiumRestaurant) {
                            PremiumRestaurant pr = (PremiumRestaurant) r;
                            if (basePrice < pr.getMinOrderCost()) { showAlert(Alert.AlertType.ERROR, "Premium Error", "Premium restaurant minimum order is ₪ " + pr.getMinOrderCost()); return; }
                        }
                        Order newOrder = new Order(c, r, null, d, m, y, basePrice);

                     // -- הוספת בדיקת יתרה והורדת כסף (מותאם למנהל מסעדה) --
                     if (c.getCreditBalance() < newOrder.getFinalPrice()) {
                         showAlert(Alert.AlertType.ERROR, "Insufficient Funds", "Customer does not have enough money! Order costs: ₪ " + newOrder.getFinalPrice());
                         return;
                     }

                     if(db.addOrder(newOrder)) { 
                         // הורדת התשלום מיתרת הלקוח
                         c.setCreditBalance(c.getCreditBalance() - newOrder.getFinalPrice()); 
                         showAlert(Alert.AlertType.INFORMATION, "Success", "Order added to your restaurant! Customer charged."); 
                         formStage.close(); 
                     } else {
                         showAlert(Alert.AlertType.ERROR, "Error", "Could not place order.");
                     }
                    }
                }
                
                      catch (NumberFormatException ex) { showAlert(Alert.AlertType.ERROR, "Input Error", "Please ensure all date and price fields contain numbers only."); }
            });
            formStage.setScene(new Scene(grid, 350, 350)); formStage.showAndWait();
        });
        
        btnAssignCourier.setOnAction(e -> {
            List<Order> unassignedOrders = db.getOrders().stream().filter(o -> o.getCourier() == null && o.getStatus().equalsIgnoreCase("Sent")).filter(o -> a.getManagedRestaurants().stream().anyMatch(r -> r.getRestaurantID().equals(o.getRestaurantID()))).collect(Collectors.toList());
            if (unassignedOrders.isEmpty()) { showAlert(Alert.AlertType.WARNING, "Notice", "There are no unassigned orders for your restaurants at the moment."); return; }

            List<String> orderIds = unassignedOrders.stream().map(Order::getOrderID).collect(Collectors.toList());
            ChoiceDialog<String> orderDialog = new ChoiceDialog<>(orderIds.get(0), orderIds); orderDialog.setTitle("Assign Courier"); orderDialog.setHeaderText("Select an Order to Assign:");
            
            orderDialog.showAndWait().ifPresent(orderId -> {
                Order selectedOrder = db.getOrders().stream().filter(o -> o.getOrderID().equals(orderId)).findFirst().orElse(null);
                List<Courier> availableCouriers = db.getCouriers().stream().filter(Courier::isIs_avil).collect(Collectors.toList());

                if (availableCouriers.isEmpty()) { showAlert(Alert.AlertType.ERROR, "Assignment Error", "No available couriers at the moment!"); return; }

                List<String> courierChoices = availableCouriers.stream().map(c -> c.getIdCourier() + " - " + c.getFirstName() + " " + c.getLastName()).collect(Collectors.toList());
                ChoiceDialog<String> courierDialog = new ChoiceDialog<>(courierChoices.get(0), courierChoices); courierDialog.setTitle("Assign Courier"); courierDialog.setHeaderText("Select an Available Courier:");
                
                courierDialog.showAndWait().ifPresent(courierStr -> {
                    String cId = courierStr.split(" - ")[0]; Courier selectedCourier = db.getCouriers().stream().filter(c -> c.getIdCourier().equals(cId)).findFirst().orElse(null);
                    // שימוש בלוגיקה המרכזית של ה-DB: מעדכן שליח בהזמנה, רשימת השליח, זמינות וסטטוס "Sent"
                    if (selectedOrder != null && selectedCourier != null && db.assignCourierToOrder(selectedCourier.getIdCourier(), selectedOrder.getOrderID())) {
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Courier " + selectedCourier.getFirstName() + " assigned to Order " + orderId);
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Assignment Error", "Could not assign courier (courier busy or order already assigned).");
                    }
                });
            });
        });
        
        btnPremiumRests.setOnAction(e -> {
            List<Restaurant> premRests = a.getManagedRestaurants().stream().filter(r -> r instanceof PremiumRestaurant).collect(Collectors.toList());
            restTable.setItems(FXCollections.observableArrayList(premRests));
            layout.setCenter(restTable); // מחזיר למרכז את טבלת המסעדות
            displayArea.setText(premRests.isEmpty() ? "You don't manage any premium restaurants." : "Showing your Premium Restaurants.");
        });
        
        btnViewOrders.setOnAction(e -> {
            List<String> myRestIds = a.getManagedRestaurants().stream().map(Restaurant::getRestaurantID).collect(Collectors.toList());
            if(myRestIds.isEmpty()) { showAlert(Alert.AlertType.ERROR, "Error", "You don't manage any restaurants."); return; }
            ChoiceDialog<String> dialog = new ChoiceDialog<>(myRestIds.get(0), myRestIds);
            dialog.setTitle("View Orders"); dialog.setHeaderText(null); dialog.setContentText("Select your Restaurant ID:");
            dialog.showAndWait().ifPresent(id -> {
                List<Order> ords = db.getOrders().stream().filter(o -> o.getRestaurantID().equals(id)).collect(Collectors.toList()); 
                orderTable.setItems(FXCollections.observableArrayList(ords));
                layout.setCenter(orderTable); // מחליף את המרכז לטבלת ההזמנות!
                displayArea.setText(ords.isEmpty() ? "No orders for this restaurant." : "Showing orders for restaurant: " + id);
            });
        });
        
        btnOpenByCulinary.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Culinary Type (e.g. Italian):");
            dialog.showAndWait().ifPresent(type -> {
                // שימוש בפונקציה ו' של DeliveryDataBase: כל המסעדות הפתוחות לפי סוג מטבח
                List<Restaurant> matched = db.getOpenRestaurantsByCuisine(type.trim());
                restTable.setItems(FXCollections.observableArrayList(matched));
                layout.setCenter(restTable);
                displayArea.setText(matched.isEmpty() ? "No open restaurants found matching this culinary type." : "Showing open " + type + " restaurants.");
            });
        });
        
        btnUpdateRating.setOnAction(e -> {
            List<String> myRestIds = a.getManagedRestaurants().stream().map(Restaurant::getRestaurantID).collect(Collectors.toList());
            if(myRestIds.isEmpty()) { showAlert(Alert.AlertType.ERROR, "Error", "You don't manage any restaurants."); return; }
            ChoiceDialog<String> dialogID = new ChoiceDialog<>(myRestIds.get(0), myRestIds);
            dialogID.setTitle("Update Rating"); dialogID.setHeaderText(null); dialogID.setContentText("Select Restaurant:");
            dialogID.showAndWait().ifPresent(id -> {
                boolean keepSearching = true;
                while(keepSearching) {
                    TextInputDialog dialogRating = new TextInputDialog(); dialogRating.setContentText("Enter new rating (1.0 - 5.0):");
                    Optional<String> res = dialogRating.showAndWait();
                    if(res.isPresent()) {
                        try { 
                            double newRating = Double.parseDouble(res.get().trim()); 
                            if (newRating >= 1.0 && newRating <= 5.0) { 
                                Restaurant r = a.getManagedRestaurants().stream().filter(rest -> rest.getRestaurantID().equals(id)).findFirst().orElse(null); 
                                if(r!=null) { r.setRate(newRating); showAlert(Alert.AlertType.INFORMATION, "Success", "Rating updated!"); restTable.refresh(); keepSearching = false; } 
                            } else showAlert(Alert.AlertType.ERROR, "Error", "Rating must be 1.0-5.0. Try again."); 
                        } catch (Exception ex) { showAlert(Alert.AlertType.ERROR, "Error", "Invalid rating format."); }
                    } else keepSearching = false;
                }
            });
        });
        
        btnToggleRest.setOnAction(e -> {
            List<String> myRestIds = a.getManagedRestaurants().stream().map(Restaurant::getRestaurantID).collect(Collectors.toList());
            if(myRestIds.isEmpty()) { showAlert(Alert.AlertType.ERROR, "Error", "You don't manage any restaurants."); return; }
            ChoiceDialog<String> dialogID = new ChoiceDialog<>(myRestIds.get(0), myRestIds);
            dialogID.setTitle("Open/Close"); dialogID.setHeaderText(null); dialogID.setContentText("Select Restaurant:");
            dialogID.showAndWait().ifPresent(id -> {
                Restaurant r = a.getManagedRestaurants().stream().filter(rest -> rest.getRestaurantID().equals(id)).findFirst().orElse(null); 
                if(r!=null) { r.setOpened(!r.isOpened()); showAlert(Alert.AlertType.INFORMATION, "Success", "Restaurant is now " + (r.isOpened() ? "OPEN" : "CLOSED")); restTable.refresh(); } 
            });
        });
        
        btnReports.setOnAction(e -> { 
            layout.setCenter(null); // מנקה את הטבלה כדי לתת פוקוס מלא לטקסט של הדוחות למטה
            displayArea.clear(); 
            StringBuilder sb = new StringBuilder("--- Basic Reports ---\n");
            sb.append("Total Managed Restaurants: ").append(a.getCount()).append("\n\n");
            
            List<Order> myOrders = db.getOrders().stream().filter(o -> a.getManagedRestaurants().stream().anyMatch(r -> r.getRestaurantID().equals(o.getRestaurantID()))).collect(Collectors.toList());
            if (myOrders.isEmpty()) { sb.append("No orders found for your restaurants yet.\n"); } 
            else {
                double totalProfit = myOrders.stream().mapToDouble(Order::getFinalPrice).sum();
                sb.append("Total Revenue: ₪ ").append(String.format("%.2f", totalProfit)).append("\n\n");
                
                java.util.Map<String, Double> restProfits = myOrders.stream().collect(Collectors.groupingBy(Order::getRestaurantID, Collectors.summingDouble(Order::getFinalPrice)));
                String topRestId = restProfits.entrySet().stream().max(java.util.Map.Entry.comparingByValue()).map(java.util.Map.Entry::getKey).orElse("N/A");
                Restaurant topRest = a.getManagedRestaurants().stream().filter(r -> r.getRestaurantID().equals(topRestId)).findFirst().orElse(null);
                String topRestName = (topRest != null) ? topRest.getName() : topRestId;
                sb.append("Most Profitable Restaurant: ").append(topRestName).append(" (₪ ").append(String.format("%.2f", restProfits.getOrDefault(topRestId, 0.0))).append(")\n\n");
                
                java.util.Map<String, Double> custSpending = myOrders.stream().collect(Collectors.groupingBy(Order::getCustomerID, Collectors.summingDouble(Order::getFinalPrice)));
                String topCustId = custSpending.entrySet().stream().max(java.util.Map.Entry.comparingByValue()).map(java.util.Map.Entry::getKey).orElse("N/A");
                Customer topCust = db.getCustomers().stream().filter(c -> c.getCustomerID().equals(topCustId)).findFirst().orElse(null);
                String topCustName = (topCust != null) ? topCust.getFirstName() + " " + topCust.getLastName() : topCustId;
                sb.append("Top Spender Customer: ").append(topCustName).append(" (₪ ").append(String.format("%.2f", custSpending.getOrDefault(topCustId, 0.0))).append(")\n");
            }
            displayArea.setText(sb.toString()); 
        });

        buttonsBox.getChildren().addAll(btns); layout.setRight(buttonsBox); window.setScene(new Scene(layout, 900, 720));
    }
    // ==========================================
    // שמירה וטעינה
    // ==========================================
    // כותבת שורות לקובץ טקסט. זורקת IOException למי שקרא לה (throws) וסוגרת את הקובץ תמיד ב-finally
    private void writeLines(String fileName, List<String> lines) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(new File(fileName)));
        try {
            for (String line : lines) { bw.write(line); bw.newLine(); }
        } finally {
            bw.close();
        }
    }

    private void saveData() {
        try {
            BufferedWriter bwCust = new BufferedWriter(new FileWriter(new File("customers.txt")));
            for (Customer c : db.getCustomers()) {
                bwCust.write(c.getCustomerID() + "," + c.getFirstName() + "," + c.getLastName() + "," + c.getStreet() + "," + c.getCity() + "," + c.getZipCode() + "," + c.getPhoneNumber() + "," + c.getEmail() + "," + c.getCreditBalance()); bwCust.newLine();
            } bwCust.close();

            BufferedWriter bwRest = new BufferedWriter(new FileWriter(new File("restaurants.txt")));
            for (Restaurant r : db.getRestaurants()) {
                String type = "Regular"; String extra1 = "0"; String extra2 = "0"; 
                if (r instanceof FastFoodRestaurant) { type = "FastFood"; FastFoodRestaurant ffr = (FastFoodRestaurant) r; extra1 = String.valueOf(ffr.getAvgPrepTime()); extra2 = String.valueOf(ffr.getFastDeliverySurcharge()); } 
                else if (r instanceof PremiumRestaurant) { type = "Premium"; PremiumRestaurant pr = (PremiumRestaurant) r; extra1 = String.valueOf(pr.getMinOrderCost()); extra2 = String.valueOf(pr.getAdditionalServiceFeePercent()); }
                bwRest.write(r.getRestaurantID() + "," + type + "," + r.getName() + "," + r.getCuisineType() + "," + r.getRate() + "," + r.isOpened() + "," + r.getDeliveryFee() + "," + extra1 + "," + extra2); bwRest.newLine();
            } bwRest.close();

            // מבנה שורה: orderID,customerID,restaurantID,courierID,status,finalPrice,orderDate,deliveryDate,basePrice
            List<String> orderLines = new ArrayList<>();
            for (Order o : db.getOrders()) {
                String courierId = (o.getCourier() != null) ? o.getCourier().getIdCourier() : "None";
                String orderDate = o.getOrderDay() + "/" + o.getOrderMonth() + "/" + o.getOrderYear();
                String delivDate = o.getDeliveryDay() + "/" + o.getDeliveryMonth() + "/" + o.getDeliveryYear();
                orderLines.add(o.getOrderID() + "," + o.getCustomerID() + "," + o.getRestaurantID() + "," + courierId + "," + o.getStatus() + "," + o.getFinalPrice() + "," + orderDate + "," + delivDate + "," + o.getBasePrice());
            }
            writeLines("orders.txt", orderLines);

            BufferedWriter bwRid = new BufferedWriter(new FileWriter(new File("riders.txt")));
            for (Courier c : db.getCouriers()) {
                bwRid.write(c.getIdCourier() + "," + c.getFirstName() + "," + c.getLastName() + "," + c.getPhoneNumber() + "," + c.getVehicle() + "," + c.isIs_avil()); bwRid.newLine();
            } bwRid.close();

            BufferedWriter bwAdmin = new BufferedWriter(new FileWriter(new File("restAdmins.txt")));
            for (RestAdmin a : db.getRestAdmins()) {
                String assignedRests = "None";
                if (a.getManagedRestaurants() != null && !a.getManagedRestaurants().isEmpty()) assignedRests = a.getManagedRestaurants().stream().map(Restaurant::getRestaurantID).collect(Collectors.joining("-"));
                bwAdmin.write(a.getAdminID() + "," + a.getAdminName() + "," + a.getUsername() + "," + a.getPassword() + "," + assignedRests); bwAdmin.newLine();
            } bwAdmin.close();

            showAlert(Alert.AlertType.INFORMATION, "Save Successful", "All complete records were successfully saved to text files.");
        } catch (IOException e) { showAlert(Alert.AlertType.ERROR, "Save Error", "An error occurred while saving files: " + e.getMessage()); }
    }


    private void loadData(boolean showMessage) {
            try {
                // יצירת רשימות זמניות כדי לא לדרוס מידע קיים במקרה של שגיאה בטעינה (תיקון 7)
                ArrayList<Customer> tempCustomers = new ArrayList<>();
                ArrayList<Restaurant> tempRestaurants = new ArrayList<>();
                ArrayList<Courier> tempCouriers = new ArrayList<>();
                ArrayList<RestAdmin> tempAdmins = new ArrayList<>();
                ArrayList<Order> tempOrders = new ArrayList<>();

                // 1. טעינת לקוחות
                File custFile = new File("customers.txt");
                if (custFile.exists()) {
                    BufferedReader br = new BufferedReader(new FileReader(custFile));
                    String line;
                    while ((line = br.readLine()) != null) {
                        String[] tokens = line.split(",");
                        if (tokens.length >= 9) {
                            Customer c = new Customer(tokens[1], tokens[2], tokens[3], tokens[4], tokens[5], tokens[6], tokens[7], Double.parseDouble(tokens[8]));
                            c.setCustomerID(tokens[0]); // שחזור ה-ID המקורי!
                            tempCustomers.add(c);
                        }
                    }
                    br.close();
                }

                // 2. טעינת מסעדות
                File restFile = new File("restaurants.txt");
                if (restFile.exists()) {
                    BufferedReader br = new BufferedReader(new FileReader(restFile));
                    String line;
                    while ((line = br.readLine()) != null) {
                        String[] tokens = line.split(",");
                        if (tokens.length >= 7) {
                            String type = tokens[1];
                            Restaurant r = null;
                            if (type.equals("FastFood")) {
                                r = new FastFoodRestaurant(tokens[2], tokens[3], Double.parseDouble(tokens[4]), Boolean.parseBoolean(tokens[5]), Double.parseDouble(tokens[6]), Integer.parseInt(tokens[7]), Double.parseDouble(tokens[8]));
                            } else if (type.equals("Premium")) {
                                r = new PremiumRestaurant(tokens[2], tokens[3], Double.parseDouble(tokens[4]), Boolean.parseBoolean(tokens[5]), Double.parseDouble(tokens[6]), Double.parseDouble(tokens[7]), Double.parseDouble(tokens[8]));
                            } else {
                                r = new Restaurant(tokens[2], tokens[3], Double.parseDouble(tokens[4]), Boolean.parseBoolean(tokens[5]), Double.parseDouble(tokens[6]));
                            }
                            if (r != null) {
                                r.setRestaurantID(tokens[0]); // שחזור ה-ID המקורי!
                                tempRestaurants.add(r);
                            }
                        }
                    }
                    br.close();
                }

                // 3. טעינת שליחים
                File ridersFile = new File("riders.txt");
                if (ridersFile.exists()) {
                    BufferedReader br = new BufferedReader(new FileReader(ridersFile));
                    String line;
                    while ((line = br.readLine()) != null) {
                        String[] tokens = line.split(",");
                        if (tokens.length >= 6) {
                            Courier c = new Courier(tokens[1], tokens[2], tokens[4], tokens[3]);
                            c.setIdCourier(tokens[0]); // שחזור ה-ID
                            c.setIs_avil(Boolean.parseBoolean(tokens[5]));
                            tempCouriers.add(c);
                        }
                    }
                    br.close();
                }

                // 4. טעינת מנהלי מסעדות (ללא שיוך עדיין)
                File adminFile = new File("restAdmins.txt");
                if (adminFile.exists()) {
                    BufferedReader br = new BufferedReader(new FileReader(adminFile));
                    String line;
                    while ((line = br.readLine()) != null) {
                        String[] tokens = line.split(",");
                        if (tokens.length >= 5) {
                            RestAdmin admin = new RestAdmin(tokens[1], tokens[2], tokens[3]);
                            admin.setAdminID(tokens[0]); // שחזור ה-ID
                            tempAdmins.add(admin);
                        }
                    }
                    br.close();
                }

                // 5. טעינת הזמנות ושיוך אובייקטים
                File ordFile = new File("orders.txt");
                if (ordFile.exists()) {
                    BufferedReader br = new BufferedReader(new FileReader(ordFile));
                    String line;
                    while ((line = br.readLine()) != null) {
                        String[] tokens = line.split(",");
                        if (tokens.length >= 8) {
                            String oId = tokens[0], cId = tokens[1], rId = tokens[2], courierId = tokens[3], status = tokens[4];
                            // המחיר הבסיסי נשמר בעמודה 9; בקבצים ישנים בלי העמודה נשתמש במחיר הסופי
                            double basePrice = (tokens.length >= 9) ? Double.parseDouble(tokens[8]) : Double.parseDouble(tokens[5]);
                            String[] oDate = tokens[6].split("/");
                            
                            Customer customer = tempCustomers.stream().filter(c -> c.getCustomerID().equals(cId)).findFirst().orElse(null);
                            Restaurant restaurant = tempRestaurants.stream().filter(r -> r.getRestaurantID().equals(rId)).findFirst().orElse(null);
                            Courier courier = tempCouriers.stream().filter(c -> c.getIdCourier().equals(courierId)).findFirst().orElse(null);
                            
                            if (customer != null && restaurant != null) {
                                Order o = new Order(customer, restaurant, courier, Integer.parseInt(oDate[0]), Integer.parseInt(oDate[1]), Integer.parseInt(oDate[2]), basePrice);
                                o.setOrderID(oId); // שחזור ה-ID
                                o.setStatus(status);
                                
                                String[] dDate = tokens[7].split("/");
                                if (dDate.length == 3 && !tokens[7].equals("0/0/0")) {
                                    o.markAsDelivered(Integer.parseInt(dDate[0]), Integer.parseInt(dDate[1]), Integer.parseInt(dDate[2]));
                                }
                                
                                // כל ההזמנות של השליח נשמרות אצלו (כולל שנמסרו) כדי לשמור על היסטוריית משלוחים
                                if (courier != null) {
                                    courier.getOrders().add(o);
                                }
                                tempOrders.add(o);
                            }
                        }
                    }
                    br.close();
                }

                // --- רק אם הכל עבר בהצלחה ללא קריסות, נעדכן את ה-DB המקורי (מונע מחיקת דאטה במקרה של שגיאה) ---
                db.getCustomers().clear(); db.getCustomers().addAll(tempCustomers);
                db.getRestaurants().clear(); db.getRestaurants().addAll(tempRestaurants);
                db.getCouriers().clear(); db.getCouriers().addAll(tempCouriers);
                db.getRestAdmins().clear(); db.getRestAdmins().addAll(tempAdmins);
                db.getOrders().clear(); db.getOrders().addAll(tempOrders);

                // 6. שחזור שיוכי מנהלי מסעדות למסעדות שבתוך ה-DB
                if (adminFile.exists()) {
                    BufferedReader br = new BufferedReader(new FileReader(adminFile));
                    String line;
                    while ((line = br.readLine()) != null) {
                        String[] tokens = line.split(",");
                        if (tokens.length >= 5 && !tokens[4].equals("None")) {
                            String adminId = tokens[0];
                            String[] restIds = tokens[4].split("-");
                            for (String rId : restIds) {
                                db.assignManagerToRestaurant(adminId, rId);
                            }
                        }
                    }
                    br.close();
                }

                // --- 7. שחזור שלושת המילונים (הזמנות לפי לקוח, מסעדות לפי לקוח, סך תשלומים) ---
                db.rebuildMaps();

                if (showMessage) showAlert(Alert.AlertType.INFORMATION, "Load Successful", "All data has been loaded and relationships restored successfully!");
                
            } catch (Exception e) { 
                showAlert(Alert.AlertType.ERROR, "Load Error", "An error occurred while loading files. Previous valid data was kept safe. Error: " + e.getMessage()); 
            }
        }

    private void showManageCustomersScreen() {
        BorderPane layout = new BorderPane(); layout.setPadding(new Insets(15));
        Label titleLabel = new Label("--- Manage Customers ---"); titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        layout.setTop(titleLabel); BorderPane.setAlignment(titleLabel, Pos.CENTER);

        TableView<Customer> table = new TableView<>();
        // PropertyValueFactory מחפש getter לפי שם התכונה (למשל "customerID" -> getCustomerID)
        TableColumn<Customer, String> idCol = new TableColumn<>("ID"); idCol.setCellValueFactory(new PropertyValueFactory<>("customerID"));
        TableColumn<Customer, String> fNameCol = new TableColumn<>("First Name"); fNameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        TableColumn<Customer, String> lNameCol = new TableColumn<>("Last Name"); lNameCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        TableColumn<Customer, String> phoneCol = new TableColumn<>("Phone"); phoneCol.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        TableColumn<Customer, Double> balanceCol = new TableColumn<>("Balance"); balanceCol.setCellValueFactory(new PropertyValueFactory<>("creditBalance"));

        table.getColumns().addAll(idCol, fNameCol, lNameCol, phoneCol, balanceCol); table.setItems(FXCollections.observableArrayList(db.getCustomers())); layout.setCenter(table);
        TextArea displayArea = new TextArea(); displayArea.setEditable(false); displayArea.setPrefHeight(120); layout.setBottom(displayArea);
        VBox buttonsBox = new VBox(10); buttonsBox.setPadding(new Insets(0, 0, 0, 15));
        
        Button btnShowAll = new Button("Show All Customers"); Button btnSearch = new Button("Search Customer by ID");
        Button btnAdd = new Button("Add New Customer"); Button btnUpdate = new Button("Update Customer Details");
        Button btnShowOrders = new Button("Show Customer's Orders"); Button btnShowRests = new Button("Show Customer's Restaurants");
        Button btnShowPremRests = new Button("Show Customer's Premium Rests"); Button btnBack = new Button("Back to Admin Menu");
        Button btnLoadFunds = new Button("Load Funds to Customer"); Button btnWithdrawFunds = new Button("Withdraw Funds from Customer");
        Button btnTopCustomer = new Button("Customer with Most Orders");
        Button[] btns = {btnShowAll, btnSearch, btnAdd, btnUpdate, btnLoadFunds, btnWithdrawFunds, btnShowOrders, btnShowRests, btnShowPremRests, btnTopCustomer, btnBack};

        btnLoadFunds.setOnAction(e -> { changeCustomerBalance(true); table.refresh(); });
        btnWithdrawFunds.setOnAction(e -> { changeCustomerBalance(false); table.refresh(); });
        // שימוש בפונקציה ד' של DeliveryDataBase
        btnTopCustomer.setOnAction(e -> {
            Customer top = db.getCustomerWithMostOrders();
            if (top == null) { displayArea.setText("No customers in the system."); return; }
            ArrayList<Order> list = db.getCustomerOrdersMap().get(top.getCustomerID());
            displayArea.setText("--- Customer with Most Orders ---\n" + top + "\nOrders: " + (list == null ? 0 : list.size()));
        });
        for (Button b : btns) b.setPrefWidth(220);

        btnBack.setOnAction(e -> showSysAdminMenu());
        btnShowAll.setOnAction(e -> { table.setItems(FXCollections.observableArrayList(db.getCustomers())); displayArea.clear(); });
        
        btnSearch.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Customer ID:"); Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); Customer c = db.getCustomers().stream().filter(cust -> cust.getCustomerID().equals(id)).findFirst().orElse(null);
                    if (c != null) { table.setItems(FXCollections.observableArrayList(c)); displayArea.setText("Customer found."); keepSearching = false; }
                    else { showAlert(Alert.AlertType.ERROR, "Not Found", "Customer not found. Try again."); }
                } else keepSearching = false;
            }
        });
        
        btnAdd.setOnAction(e -> { showAddCustomerForm(); table.setItems(FXCollections.observableArrayList(db.getCustomers())); });
        
        btnUpdate.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Customer ID to update:"); Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); Customer c = db.getCustomers().stream().filter(cust -> cust.getCustomerID().equals(id)).findFirst().orElse(null);
                    if (c != null) { showUpdateCustomerForm(c); table.refresh(); keepSearching = false; } else { showAlert(Alert.AlertType.ERROR, "Not Found", "Customer not found. Try again."); }
                } else keepSearching = false;
            }
        });
        
        btnShowOrders.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Customer ID:"); Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); displayArea.clear(); ArrayList<Order> orders = db.getCustomerOrdersMap().get(id);
                    if (orders == null || orders.isEmpty()) { showAlert(Alert.AlertType.ERROR, "Not Found", "No orders or invalid ID. Try again."); }
                    else { orders.forEach(o -> displayArea.appendText(o.toString() + "\n\n")); keepSearching = false; }
                } else keepSearching = false;
            }
        });
        
        btnShowRests.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Customer ID:"); Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); displayArea.clear(); ArrayList<Restaurant> rests = db.getCustomerRestaurantsMap().get(id);
                    if (rests == null || rests.isEmpty()) { showAlert(Alert.AlertType.ERROR, "Not Found", "No restaurants or invalid ID. Try again."); }
                    else { rests.forEach(r -> displayArea.appendText(r.toString() + "\n\n")); keepSearching = false; }
                } else keepSearching = false;
            }
        });
        
        btnShowPremRests.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Customer ID:"); Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); displayArea.clear(); Customer c = db.getCustomers().stream().filter(cust -> cust.getCustomerID().equals(id)).findFirst().orElse(null);
                    if (c != null) {
                        ArrayList<Restaurant> premRests = db.getPremiumRestaurantsForCustomer(c);
                        if (premRests.isEmpty()) displayArea.setText("No premium restaurants found for this customer."); else premRests.forEach(r -> displayArea.appendText(r.toString() + "\n\n"));
                        keepSearching = false;
                    } else { showAlert(Alert.AlertType.ERROR, "Not Found", "Customer not found. Try again."); }
                } else keepSearching = false;
            }
        });

        buttonsBox.getChildren().addAll(btns); layout.setRight(buttonsBox); window.setScene(new Scene(layout, 900, 720));
    }

    // טעינה (deposit=true) או משיכה (deposit=false) של כסף מיתרת לקוח, ממסך ניהול הלקוחות
    private void changeCustomerBalance(boolean deposit) {
        TextInputDialog idDialog = new TextInputDialog(); idDialog.setContentText("Enter Customer ID:");
        Optional<String> idRes = idDialog.showAndWait();
        if (!idRes.isPresent()) return;
        try {
            Customer c = db.findCustomerOrThrow(idRes.get().trim());
            TextInputDialog amtDialog = new TextInputDialog(); amtDialog.setContentText(deposit ? "Amount to load:" : "Amount to withdraw:");
            Optional<String> amtRes = amtDialog.showAndWait();
            if (!amtRes.isPresent()) return;
            double amount = Double.parseDouble(amtRes.get().trim());
            if (amount <= 0) { showAlert(Alert.AlertType.ERROR, "Error", "Amount must be positive."); return; }
            if (!deposit && amount > c.getCreditBalance()) {
                throw new InsufficientBalanceException("Cannot withdraw more than the balance (₪ " + c.getCreditBalance() + ")");
            }
            c.setCreditBalance(c.getCreditBalance() + (deposit ? amount : -amount));
            showAlert(Alert.AlertType.INFORMATION, "Success", "New balance of " + c.getFirstName() + ": ₪ " + String.format("%.2f", c.getCreditBalance()));
        } catch (CustomerNotFoundException | InsufficientBalanceException ex) {
            showAlert(Alert.AlertType.ERROR, "Error", ex.getMessage());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Input Error", "Please enter a valid number.");
        }
    }

    // הוספת הזמנה חדשה ממסך ניהול ההזמנות: קוד לקוח, מסעדה פתוחה, תאריך ומחיר בסיס
    private void showAdminAddOrderForm() {
        List<Restaurant> openRests = db.getRestaurants().stream().filter(Restaurant::isOpened).collect(Collectors.toList());
        if (openRests.isEmpty()) { showAlert(Alert.AlertType.WARNING, "Notice", "There are no open restaurants."); return; }
        Stage formStage = new Stage(); formStage.setTitle("Add New Order");
        GridPane grid = new GridPane(); grid.setPadding(new Insets(20)); grid.setVgap(10); grid.setHgap(10);
        TextField custField = new TextField(); custField.setPromptText("Customer ID");
        ComboBox<String> restBox = new ComboBox<>();
        openRests.forEach(r -> restBox.getItems().add(r.getRestaurantID() + " - " + r.getName()));
        restBox.getSelectionModel().selectFirst();
        TextField dayField = new TextField(); dayField.setPromptText("Day (1-31)");
        TextField monthField = new TextField(); monthField.setPromptText("Month (1-12)");
        TextField yearField = new TextField(); yearField.setPromptText("Year (2000-2030)");
        TextField priceField = new TextField(); priceField.setPromptText("Base Price");
        grid.addRow(0, new Label("Customer ID:"), custField); grid.addRow(1, new Label("Restaurant:"), restBox);
        grid.addRow(2, new Label("Order Day:"), dayField); grid.addRow(3, new Label("Order Month:"), monthField);
        grid.addRow(4, new Label("Order Year:"), yearField); grid.addRow(5, new Label("Base Price:"), priceField);
        Button btnSave = new Button("Create Order"); grid.add(btnSave, 1, 6);
        btnSave.setOnAction(ev -> {
            try {
                Customer c = db.findCustomerOrThrow(custField.getText().trim());
                Restaurant r = db.findRestaurantOrThrow(restBox.getValue().split(" - ")[0]);
                int d = Integer.parseInt(dayField.getText().trim()); int m = Integer.parseInt(monthField.getText().trim());
                int y = Integer.parseInt(yearField.getText().trim()); double basePrice = Double.parseDouble(priceField.getText().trim());
                if (!validateDate(d, m, y)) { showAlert(Alert.AlertType.ERROR, "Validation Error", "Invalid date! Day (1-31), Month (1-12), Year (2000-2030)."); return; }
                if (basePrice <= 0) { showAlert(Alert.AlertType.ERROR, "Validation Error", "Base price must be greater than zero."); return; }
                if (r instanceof PremiumRestaurant && basePrice < ((PremiumRestaurant) r).getMinOrderCost()) {
                    showAlert(Alert.AlertType.ERROR, "Premium Error", "Minimum order is ₪ " + ((PremiumRestaurant) r).getMinOrderCost()); return;
                }
                Order newOrder = new Order(c, r, null, d, m, y, basePrice);
                if (c.getCreditBalance() < newOrder.getFinalPrice()) {
                    throw new InsufficientBalanceException("Customer does not have enough money! Order costs: ₪ " + newOrder.getFinalPrice());
                }
                if (db.addOrder(newOrder)) {
                    c.setCreditBalance(c.getCreditBalance() - newOrder.getFinalPrice());
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Order " + newOrder.getOrderID() + " created. Final price: ₪ " + newOrder.getFinalPrice());
                    formStage.close();
                }
            } catch (CustomerNotFoundException | RestaurantNotFoundException | InsufficientBalanceException ex) {
                showAlert(Alert.AlertType.ERROR, "Order Error", ex.getMessage());
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Please enter valid numbers for date and price.");
            }
        });
        formStage.setScene(new Scene(grid, 380, 360));
        formStage.showAndWait();
    }

    private void showAddCustomerForm() {
        Stage formStage = new Stage(); formStage.setTitle("Add New Customer");
        GridPane grid = new GridPane(); grid.setPadding(new Insets(20)); grid.setVgap(10); grid.setHgap(10);
        
        TextField fNameField = new TextField(); fNameField.setPromptText("First Name"); 
        TextField lNameField = new TextField(); lNameField.setPromptText("Last Name");
        TextField streetField = new TextField(); streetField.setPromptText("Street"); 
        TextField cityField = new TextField(); cityField.setPromptText("City");
        TextField zipField = new TextField(); zipField.setPromptText("Zip Code"); 
        TextField phoneField = new TextField(); phoneField.setPromptText("Phone");
        TextField emailField = new TextField(); emailField.setPromptText("Email"); 
        TextField balanceField = new TextField(); balanceField.setPromptText("Balance");
        
        grid.addRow(0, new Label("First Name:"), fNameField); grid.addRow(1, new Label("Last Name:"), lNameField);
        grid.addRow(2, new Label("Street:"), streetField); grid.addRow(3, new Label("City:"), cityField);
        grid.addRow(4, new Label("Zip Code:"), zipField); grid.addRow(5, new Label("Phone:"), phoneField);
        grid.addRow(6, new Label("Email:"), emailField); grid.addRow(7, new Label("Balance:"), balanceField);
        
        Button btnSave = new Button("Save Customer"); grid.add(btnSave, 1, 8);
        btnSave.setOnAction(e -> {
            if (!validateCustomerInput(fNameField.getText().trim(), lNameField.getText().trim(), streetField.getText().trim(), cityField.getText().trim(), zipField.getText().trim(), phoneField.getText().trim(), emailField.getText().trim())) return;
            try {
                double balance = Double.parseDouble(balanceField.getText().trim());
                if (balance < 0) { showAlert(Alert.AlertType.ERROR, "Error", "Balance cannot be negative!"); return; }
                Customer c = new Customer(fNameField.getText().trim(), lNameField.getText().trim(), streetField.getText().trim(), cityField.getText().trim(), zipField.getText().trim(), phoneField.getText().trim(), emailField.getText().trim(), balance);
                if (db.addCustomer(c)) { showAlert(Alert.AlertType.INFORMATION, "Success", "Added!"); formStage.close(); }
                else showAlert(Alert.AlertType.ERROR, "Error", "Exists!");
            } catch (Exception ex) { showAlert(Alert.AlertType.ERROR, "Error", "Invalid balance!"); }
        });
        
        formStage.setScene(new Scene(grid, 350, 400));
        formStage.showAndWait(); 
    }

    private void showUpdateCustomerForm(Customer c) {
        Stage formStage = new Stage(); formStage.setTitle("Update Customer");
        GridPane grid = new GridPane(); grid.setPadding(new Insets(20)); grid.setVgap(10); grid.setHgap(10);
        
        TextField streetField = new TextField(c.getStreet()); TextField cityField = new TextField(c.getCity());
        TextField zipField = new TextField(c.getZipCode()); TextField phoneField = new TextField(c.getPhoneNumber()); 
        TextField emailField = new TextField(c.getEmail());
        
        grid.addRow(0, new Label("Street:"), streetField); grid.addRow(1, new Label("City:"), cityField);
        grid.addRow(2, new Label("Zip Code:"), zipField); grid.addRow(3, new Label("Phone:"), phoneField); 
        grid.addRow(4, new Label("Email:"), emailField);
        
        Button btnUpdate = new Button("Update Details"); grid.add(btnUpdate, 1, 5);
        btnUpdate.setOnAction(e -> {
            if (!validateCustomerInput(c.getFirstName(), c.getLastName(), streetField.getText().trim(), cityField.getText().trim(), zipField.getText().trim(), phoneField.getText().trim(), emailField.getText().trim())) return;
            c.setStreet(streetField.getText().trim()); c.setCity(cityField.getText().trim()); c.setZipCode(zipField.getText().trim()); c.setPhoneNumber(phoneField.getText().trim()); c.setEmail(emailField.getText().trim());
            showAlert(Alert.AlertType.INFORMATION, "Success", "Updated!"); formStage.close();
        });
        
        formStage.setScene(new Scene(grid, 350, 300));
        formStage.showAndWait();
    }

    private void showManageRestaurantsScreen() {
        BorderPane layout = new BorderPane(); layout.setPadding(new Insets(15));
        Label titleLabel = new Label("--- Manage Restaurants ---"); titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        layout.setTop(titleLabel); BorderPane.setAlignment(titleLabel, Pos.CENTER);
        
        TableView<Restaurant> table = new TableView<>();
        TableColumn<Restaurant, String> idCol = new TableColumn<>("ID"); idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRestaurantID()));
        TableColumn<Restaurant, String> nameCol = new TableColumn<>("Name"); nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        TableColumn<Restaurant, String> typeCol = new TableColumn<>("Culinary Type"); typeCol.setCellValueFactory(new PropertyValueFactory<>("cuisineType"));
        TableColumn<Restaurant, Double> ratingCol = new TableColumn<>("Rating"); ratingCol.setCellValueFactory(new PropertyValueFactory<>("rate"));
        TableColumn<Restaurant, Double> feeCol = new TableColumn<>("Base Fee"); feeCol.setCellValueFactory(new PropertyValueFactory<>("deliveryFee"));
        TableColumn<Restaurant, String> statusCol = new TableColumn<>("Status"); statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isOpened() ? "Open" : "Closed"));

        TableColumn<Restaurant, String> extraCol = new TableColumn<>("Extra Details");
        extraCol.setCellValueFactory(c -> {
            Restaurant r = c.getValue();
            if (r instanceof FastFoodRestaurant) { FastFoodRestaurant ffr = (FastFoodRestaurant) r; return new SimpleStringProperty("Time: " + ffr.getAvgPrepTime() + "m | Extra: " + ffr.getFastDeliverySurcharge()); } 
            else if (r instanceof PremiumRestaurant) { PremiumRestaurant pr = (PremiumRestaurant) r; return new SimpleStringProperty("Min: " + pr.getMinOrderCost() + " | Extra: " + pr.getAdditionalServiceFeePercent()); }
            return new SimpleStringProperty("Regular");
        });

        table.getColumns().addAll(idCol, nameCol, typeCol, ratingCol, feeCol, statusCol, extraCol);
        table.setItems(FXCollections.observableArrayList(db.getRestaurants())); layout.setCenter(table);
        TextArea displayArea = new TextArea(); displayArea.setEditable(false); displayArea.setPrefHeight(120); layout.setBottom(displayArea);

        VBox buttonsBox = new VBox(10); buttonsBox.setPadding(new Insets(0, 0, 0, 15));
        Button btnShowAll = new Button("Show All"); Button btnSearch = new Button("Search by ID"); Button btnAdd = new Button("Add Restaurant");
        Button btnUpdateRating = new Button("Update Rating"); Button btnOpen = new Button("Open Restaurant"); Button btnClose = new Button("Close Restaurant");
        Button btnByType = new Button("Show by Type"); Button btnOnlyOpen = new Button("Show Only Open"); Button btnBack = new Button("Back to Admin Menu");
        
        Button[] btns = {btnShowAll, btnSearch, btnAdd, btnUpdateRating, btnOpen, btnClose, btnByType, btnOnlyOpen, btnBack};
        for (Button b : btns) b.setPrefWidth(200);

        btnBack.setOnAction(e -> showSysAdminMenu());
        btnShowAll.setOnAction(e -> { table.setItems(FXCollections.observableArrayList(db.getRestaurants())); displayArea.clear(); });
        btnOnlyOpen.setOnAction(e -> { List<Restaurant> openRests = db.getRestaurants().stream().filter(Restaurant::isOpened).collect(Collectors.toList()); table.setItems(FXCollections.observableArrayList(openRests)); displayArea.setText("Showing only open restaurants."); });
        
        btnSearch.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter ID:"); Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); Restaurant r = db.getRestaurants().stream().filter(rest -> rest.getRestaurantID().equals(id)).findFirst().orElse(null);
                    if (r != null) { table.setItems(FXCollections.observableArrayList(r)); displayArea.setText("Restaurant found."); keepSearching = false; }
                    else { showAlert(Alert.AlertType.ERROR, "Not Found", "Restaurant not found. Try again."); }
                } else keepSearching = false;
            }
        });
        
        btnOpen.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Restaurant ID to open:"); Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); Restaurant r = db.getRestaurants().stream().filter(rest -> rest.getRestaurantID().equals(id)).findFirst().orElse(null);
                    if (r != null) { r.setOpened(true); displayArea.setText(r.getName() + " is now OPEN."); table.refresh(); keepSearching = false; }
                    else { showAlert(Alert.AlertType.ERROR, "Not Found", "Restaurant not found. Try again."); }
                } else keepSearching = false;
            }
        });
        
        btnClose.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Restaurant ID to close:"); Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); Restaurant r = db.getRestaurants().stream().filter(rest -> rest.getRestaurantID().equals(id)).findFirst().orElse(null);
                    if (r != null) { r.setOpened(false); displayArea.setText(r.getName() + " is now CLOSED."); table.refresh(); keepSearching = false; }
                    else { showAlert(Alert.AlertType.ERROR, "Not Found", "Restaurant not found. Try again."); }
                } else keepSearching = false;
            }
        });
        
        btnUpdateRating.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialogID = new TextInputDialog(); dialogID.setContentText("Enter Restaurant ID:"); Optional<String> res = dialogID.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); Restaurant r = db.getRestaurants().stream().filter(rest -> rest.getRestaurantID().equals(id)).findFirst().orElse(null);
                    if (r != null) {
                        TextInputDialog dialogRating = new TextInputDialog(); dialogRating.setContentText("Enter new rating (1.0 - 5.0):");
                        dialogRating.showAndWait().ifPresent(ratingStr -> {
                            try { double newRating = Double.parseDouble(ratingStr); if (newRating >= 1.0 && newRating <= 5.0) { r.setRate(newRating); displayArea.setText("Rating updated successfully!"); table.refresh(); } else displayArea.setText("Error: Rating must be between 1.0 and 5.0."); } catch (Exception ex) { displayArea.setText("Error: Invalid number format."); }
                        }); keepSearching = false;
                    } else { showAlert(Alert.AlertType.ERROR, "Not Found", "Restaurant not found. Try again."); }
                } else keepSearching = false;
            }
        });
        
        btnByType.setOnAction(e -> {
            ArrayList<String> choices = new ArrayList<>(); choices.add("Regular"); choices.add("Fast Food"); choices.add("Premium");
            ChoiceDialog<String> dialog = new ChoiceDialog<>("Regular", choices); dialog.setContentText("Type:");
            dialog.showAndWait().ifPresent(choice -> {
                List<Restaurant> filtered = new ArrayList<>();
                for (Restaurant r : db.getRestaurants()) { if ((choice.equals("Premium") && r instanceof PremiumRestaurant) || (choice.equals("Fast Food") && r instanceof FastFoodRestaurant) || (choice.equals("Regular") && !(r instanceof PremiumRestaurant) && !(r instanceof FastFoodRestaurant))) { filtered.add(r); } }
                table.setItems(FXCollections.observableArrayList(filtered));
                if (filtered.isEmpty()) displayArea.setText("No restaurants found for type: " + choice); else displayArea.setText("Showing " + choice + " restaurants.");
            });
        });
        
        btnAdd.setOnAction(e -> { showAddRestaurantForm(); table.setItems(FXCollections.observableArrayList(db.getRestaurants())); });

        buttonsBox.getChildren().addAll(btns); layout.setRight(buttonsBox); window.setScene(new Scene(layout, 900, 600));
    }

    private void showAddRestaurantForm() {
        Stage formStage = new Stage(); formStage.setTitle("Add New Restaurant");
        GridPane grid = new GridPane(); grid.setPadding(new Insets(20)); grid.setVgap(10); grid.setHgap(10);
        
        TextField nameField = new TextField(); nameField.setPromptText("Name"); 
        TextField culTypeField = new TextField(); culTypeField.setPromptText("Type");
        TextField ratingField = new TextField(); ratingField.setPromptText("Rating (1-5)"); 
        TextField feeField = new TextField(); feeField.setPromptText("Fee");
        
        ComboBox<RestaurantClass> classBox = new ComboBox<>(); classBox.getItems().addAll(RestaurantClass.values()); classBox.setValue(RestaurantClass.REGULAR); 
        Label lblExtra1 = new Label("Extra 1:"); TextField txtExtra1 = new TextField(); 
        Label lblExtra2 = new Label("Extra 2:"); TextField txtExtra2 = new TextField();
        
        lblExtra1.setVisible(false); txtExtra1.setVisible(false); lblExtra2.setVisible(false); txtExtra2.setVisible(false);
        
        classBox.setOnAction(e -> {
            RestaurantClass type = classBox.getValue();
            if (type == RestaurantClass.REGULAR) { lblExtra1.setVisible(false); txtExtra1.setVisible(false); lblExtra2.setVisible(false); txtExtra2.setVisible(false); } 
            else if (type == RestaurantClass.FAST_FOOD) { lblExtra1.setText("Time (mins):"); lblExtra2.setText("Extra Fee:"); lblExtra1.setVisible(true); txtExtra1.setVisible(true); lblExtra2.setVisible(true); txtExtra2.setVisible(true); } 
            else if (type == RestaurantClass.PREMIUM) { lblExtra1.setText("Min Price:"); lblExtra2.setText("Extra Fee:"); lblExtra1.setVisible(true); txtExtra1.setVisible(true); lblExtra2.setVisible(true); txtExtra2.setVisible(true); }
        });
        
        grid.addRow(0, new Label("Name:"), nameField); grid.addRow(1, new Label("Type:"), culTypeField); 
        grid.addRow(2, new Label("Rating:"), ratingField); grid.addRow(3, new Label("Fee:"), feeField); 
        grid.addRow(4, new Label("Class:"), classBox); grid.addRow(5, lblExtra1, txtExtra1); grid.addRow(6, lblExtra2, txtExtra2);
        
        Button btnSave = new Button("Save"); grid.add(btnSave, 1, 7);
        btnSave.setOnAction(e -> {
            try {
                String name = nameField.getText().trim();
                String typeStr = culTypeField.getText().trim();
                
                if (name.isEmpty() || typeStr.isEmpty()) { 
                    showAlert(Alert.AlertType.ERROR, "Validation Error", "Name and Type fields cannot be empty."); 
                    return; 
                }
                
                double rating = Double.parseDouble(ratingField.getText().trim()); 
                if (rating < 1.0 || rating > 5.0) {
                    showAlert(Alert.AlertType.ERROR, "Validation Error", "Rating must be between 1.0 and 5.0!");
                    return;
                }
                
                double fee = Double.parseDouble(feeField.getText().trim()); 
                if (fee < 0) {
                    showAlert(Alert.AlertType.ERROR, "Validation Error", "Delivery fee cannot be negative!");
                    return;
                }
                
                Restaurant newRest = null;
                RestaurantClass rClass = classBox.getValue();
                
                if (rClass == RestaurantClass.REGULAR) {
                    newRest = new Restaurant(name, typeStr, rating, true, fee); 
                } 
                else if (rClass == RestaurantClass.FAST_FOOD) {
                    int prepTime = Integer.parseInt(txtExtra1.getText().trim());
                    double extraFee = Double.parseDouble(txtExtra2.getText().trim());
                    
                    // בדיקה שזמן ההכנה והעמלה הנוספת גדולים מאפס!
                    if (prepTime <= 0 || extraFee <= 0) {
                        showAlert(Alert.AlertType.ERROR, "Validation Error", "Prep Time and Extra Fee must be greater than zero!");
                        return;
                    }
                    newRest = new FastFoodRestaurant(name, typeStr, rating, true, fee, prepTime, extraFee);
                } 
                else if (rClass == RestaurantClass.PREMIUM) {
                    double minOrder = Double.parseDouble(txtExtra1.getText().trim());
                    double extraFee = Double.parseDouble(txtExtra2.getText().trim());
                    
                    // בדיקה שמינימום ההזמנה והעמלה הנוספת גדולים מאפס!
                    if (minOrder <= 0 || extraFee <= 0) {
                        showAlert(Alert.AlertType.ERROR, "Validation Error", "Min Order and Extra Fee must be greater than zero!");
                        return;
                    }
                    newRest = new PremiumRestaurant(name, typeStr, rating, true, fee, minOrder, extraFee);
                }
                
                // הוספה למערכת. מסעדה מהירה נוספת דרך פונקציית ה-Wildcard (? super FastFoodRestaurant)
                boolean added;
                if (newRest instanceof FastFoodRestaurant && !db.isRestaurantNameTaken(newRest.getName())) {
                    SystemReports.addFastFoodRestaurant(db.getRestaurants(), (FastFoodRestaurant) newRest);
                    added = true;
                } else {
                    added = db.addRestaurant(newRest);
                }
                if (added) { 
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Restaurant added successfully!"); 
                    formStage.close(); 
                } else { 
                    showAlert(Alert.AlertType.ERROR, "Error", "Restaurant already exists in the system!"); 
                }
                
            } catch (NumberFormatException ex) { 
                showAlert(Alert.AlertType.ERROR, "Input Error", "Please ensure all numeric fields contain valid numbers."); 
            }
        });
        
        formStage.setScene(new Scene(grid, 400, 350));
        formStage.showAndWait(); 
    }

    private void showManageOrdersScreen() {
        BorderPane layout = new BorderPane(); layout.setPadding(new Insets(15));
        Label titleLabel = new Label("--- Manage Orders ---"); titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        layout.setTop(titleLabel); BorderPane.setAlignment(titleLabel, Pos.CENTER);
        
        TableView<Order> table = new TableView<>();
        TableColumn<Order, String> idCol = new TableColumn<>("Order ID"); idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrderID()));
        TableColumn<Order, String> custIdCol = new TableColumn<>("Customer ID"); custIdCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomerID()));
        TableColumn<Order, String> restIdCol = new TableColumn<>("Restaurant ID"); restIdCol.setCellValueFactory(new PropertyValueFactory<>("restaurantID"));
        TableColumn<Order, String> statusCol = new TableColumn<>("Status"); statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        TableColumn<Order, Double> priceCol = new TableColumn<>("Final Price"); priceCol.setCellValueFactory(new PropertyValueFactory<>("finalPrice"));
        TableColumn<Order, String> dateCol = new TableColumn<>("Order Date");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrderDay() + "/" + c.getValue().getOrderMonth() + "/" + c.getValue().getOrderYear()));

        table.getColumns().addAll(idCol, custIdCol, restIdCol, statusCol, priceCol,dateCol);
        ObservableList<Order> orderItems = FXCollections.observableArrayList(db.getOrders()); // ObservableList מתוך האוסף הקיים
        table.setItems(orderItems); layout.setCenter(table);
        TextArea displayArea = new TextArea(); displayArea.setEditable(false); displayArea.setPrefHeight(120); layout.setBottom(displayArea);

        VBox buttonsBox = new VBox(10); buttonsBox.setPadding(new Insets(0, 0, 0, 15));
        Button btnShowAll = new Button("Show All Orders"); Button btnSearch = new Button("Search Order by ID");
        Button btnByCustomer = new Button("Show Orders by Customer"); Button btnByRest = new Button("Show Orders by Restaurant");
        Button btnHighest = new Button("Show Highest Price Order"); Button btnAssign = new Button("Assign Courier to Order");
        Button btnAddOrder = new Button("Add New Order");
        Button btnBack = new Button("Back to Admin Menu");
        
        Button[] btns = {btnShowAll, btnSearch, btnAddOrder, btnByCustomer, btnByRest, btnHighest, btnAssign, btnBack}; for (Button b : btns) b.setPrefWidth(200);
        btnAddOrder.setOnAction(e -> { showAdminAddOrderForm(); table.setItems(FXCollections.observableArrayList(db.getOrders())); });

        // שיוך שליח להזמנה ע"י מנהל המערכת - בודק שהשליח זמין ושההזמנה ללא שליח (דרך ה-DB)
        btnAssign.setOnAction(e -> {
            List<String> orderIds = db.getOrders().stream().filter(o -> o.getCourier() == null && !o.getStatus().equalsIgnoreCase("Delivered")).map(Order::getOrderID).collect(Collectors.toList());
            List<String> courierIds = db.getCouriers().stream().filter(Courier::isIs_avil).map(c -> c.getIdCourier() + " - " + c.getFirstName()).collect(Collectors.toList());
            if (orderIds.isEmpty()) { showAlert(Alert.AlertType.WARNING, "Notice", "There are no orders without a courier."); return; }
            if (courierIds.isEmpty()) { showAlert(Alert.AlertType.WARNING, "Notice", "No available couriers at the moment."); return; }
            ChoiceDialog<String> orderDialog = new ChoiceDialog<>(orderIds.get(0), orderIds); orderDialog.setHeaderText("Select Order:");
            orderDialog.showAndWait().ifPresent(orderId -> {
                ChoiceDialog<String> courierDialog = new ChoiceDialog<>(courierIds.get(0), courierIds); courierDialog.setHeaderText("Select Available Courier:");
                courierDialog.showAndWait().ifPresent(cStr -> {
                    String courierId = cStr.split(" - ")[0];
                    if (db.assignCourierToOrder(courierId, orderId)) { displayArea.setText("Courier " + courierId + " assigned to order " + orderId + ". Status: Sent"); table.refresh(); }
                    else showAlert(Alert.AlertType.ERROR, "Assignment Error", "Could not assign courier to this order.");
                });
            });
        });

        btnBack.setOnAction(e -> showSysAdminMenu());
        
        btnShowAll.setOnAction(e -> { table.setItems(FXCollections.observableArrayList(db.getOrders())); displayArea.clear(); });
        
        btnSearch.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Order ID:"); Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); Order found = db.getOrders().stream().filter(o -> o.getOrderID().equals(id)).findFirst().orElse(null);
                    if (found != null) { table.setItems(FXCollections.observableArrayList(found)); displayArea.setText("Order found."); keepSearching = false; }
                    else { showAlert(Alert.AlertType.ERROR, "Not Found", "Order not found. Try again."); }
                } else keepSearching = false;
            }
        });
        
        btnByCustomer.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Customer ID:"); Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); List<Order> customerOrders = db.getOrders().stream().filter(o -> o.getCustomerID().equals(id)).collect(Collectors.toList());
                    if (customerOrders.isEmpty()) { showAlert(Alert.AlertType.ERROR, "Not Found", "No orders found for this customer. Try again."); }
                    else { table.setItems(FXCollections.observableArrayList(customerOrders)); displayArea.setText("Showing orders for customer " + id); keepSearching = false; }
                } else keepSearching = false;
            }
        });
        
        btnByRest.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Restaurant ID:"); Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); List<Order> restOrders = db.getOrders().stream().filter(o -> o.getRestaurantID().equals(id)).collect(Collectors.toList());
                    if (restOrders.isEmpty()) { showAlert(Alert.AlertType.ERROR, "Not Found", "No orders found for this restaurant. Try again."); }
                    else { table.setItems(FXCollections.observableArrayList(restOrders)); displayArea.setText("Showing orders for restaurant " + id); keepSearching = false; }
                } else keepSearching = false;
            }
        });
        
        btnHighest.setOnAction(e -> {
            Order highest = db.getOrders().stream().max(Comparator.comparing(Order::getFinalPrice)).orElse(null);
            if (highest != null) { table.setItems(FXCollections.observableArrayList(highest)); displayArea.setText("Showing highest price order in the system."); } 
            else displayArea.setText("No orders in the system.");
        });

        buttonsBox.getChildren().addAll(btns); layout.setRight(buttonsBox); window.setScene(new Scene(layout, 850, 600));
    }

    private void showManageCouriersScreen() {
        BorderPane layout = new BorderPane(); layout.setPadding(new Insets(15));
        Label titleLabel = new Label("--- Manage Couriers ---"); titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        layout.setTop(titleLabel); BorderPane.setAlignment(titleLabel, Pos.CENTER);
        
        TableView<Courier> table = new TableView<>();
        TableColumn<Courier, String> idCol = new TableColumn<>("ID"); idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIdCourier()));
        TableColumn<Courier, String> fNameCol = new TableColumn<>("First Name"); fNameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFirstName()));
        TableColumn<Courier, String> lNameCol = new TableColumn<>("Last Name"); lNameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLastName()));
        TableColumn<Courier, String> phoneCol = new TableColumn<>("Phone"); phoneCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhoneNumber()));
        TableColumn<Courier, String> vehicleCol = new TableColumn<>("Vehicle"); vehicleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehicle()));
        TableColumn<Courier, String> availCol = new TableColumn<>("Status"); availCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isIs_avil() ? "Available" : "Busy"));

        table.getColumns().addAll(idCol, fNameCol, lNameCol, phoneCol, vehicleCol, availCol);
        table.setItems(FXCollections.observableArrayList(db.getCouriers())); layout.setCenter(table);
        
        TextArea displayArea = new TextArea(); displayArea.setEditable(false); displayArea.setPrefHeight(120); layout.setBottom(displayArea);
        
        VBox buttonsBox = new VBox(10); buttonsBox.setPadding(new Insets(0, 0, 0, 15));
        Button btnShowAll = new Button("Show All Couriers"); Button btnAdd = new Button("Add Courier");
        Button btnSearch = new Button("Search Courier by ID"); Button btnShowOrders = new Button("Show Courier's Orders");
        Button btnUpdateStatus = new Button("Update Order Status"); Button btnTopCourier = new Button("Show Top Courier");
        Button btnBack = new Button("Back to Admin Menu");
        Button[] btns = {btnShowAll, btnAdd, btnSearch, btnShowOrders, btnUpdateStatus, btnTopCourier, btnBack}; 
        for (Button b : btns) b.setPrefWidth(220);

        btnBack.setOnAction(e -> showSysAdminMenu());
        btnShowAll.setOnAction(e -> { table.setItems(FXCollections.observableArrayList(db.getCouriers())); displayArea.clear(); });
        
        btnSearch.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Courier ID:"); Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); 
                    Courier c = db.getCouriers().stream().filter(courier -> courier.getIdCourier().equals(id)).findFirst().orElse(null);
                    if (c != null) { table.setItems(FXCollections.observableArrayList(c)); displayArea.setText("Courier found."); keepSearching = false; } 
                    else { showAlert(Alert.AlertType.ERROR, "Not Found", "Courier not found. Try again."); }
                } else keepSearching = false;
            }
        });

        btnShowOrders.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Courier ID:"); Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); displayArea.clear(); Courier c = db.getCouriers().stream().filter(courier -> courier.getIdCourier().equals(id)).findFirst().orElse(null);
                    if (c != null) {
                        if (c.getOrders().isEmpty()) displayArea.setText("No orders delivered by this courier.");
                        else c.getOrders().forEach(o -> displayArea.appendText(o.toString() + "\n\n"));
                        keepSearching = false;
                    } else showAlert(Alert.AlertType.ERROR, "Not Found", "Courier not found. Try again.");
                } else keepSearching = false;
            }
        });
        
        btnUpdateStatus.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Order ID:"); Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); Order o = db.getOrders().stream().filter(order -> order.getOrderID().equals(id)).findFirst().orElse(null);
                    if (o != null) { showUpdateOrderStatusForm(o); table.refresh(); keepSearching = false; } 
                    else { showAlert(Alert.AlertType.ERROR, "Not Found", "Order not found. Try again."); }
                } else keepSearching = false;
            }
        });
        
        btnTopCourier.setOnAction(e -> {
            // שימוש בפונקציה ה' של DeliveryDataBase
            displayArea.clear(); Courier top = db.getCourierWithMostDeliveries();
            if (top != null) displayArea.setText("--- Top Courier ---\n\n" + top.toString() + "\nTotal Deliveries: " + top.getOrders().size()); else displayArea.setText("No couriers in the system.");
        });

        btnAdd.setOnAction(e -> { showAddCourierForm(); table.setItems(FXCollections.observableArrayList(db.getCouriers())); });
        buttonsBox.getChildren().addAll(btns); layout.setRight(buttonsBox); window.setScene(new Scene(layout, 900, 600));
    }

    private void showUpdateOrderStatusForm(Order o) {
        Stage formStage = new Stage(); formStage.setTitle("Update Order Status");
        GridPane grid = new GridPane(); grid.setPadding(new Insets(20)); grid.setVgap(10); grid.setHgap(10);
        Label infoLabel = new Label("Order Date: " + o.getOrderDay() + "/" + o.getOrderMonth() + "/" + o.getOrderYear());
        ComboBox<OrderStatus> statusBox = new ComboBox<>(); statusBox.getItems().addAll(OrderStatus.values()); statusBox.setValue(OrderStatus.DELIVERED);
        
        Label lblDay = new Label("Delivery Day:"); TextField dayField = new TextField(); dayField.setPromptText("1-31");
        Label lblMonth = new Label("Delivery Month:"); TextField monthField = new TextField(); monthField.setPromptText("1-12");
        Label lblYear = new Label("Delivery Year:"); TextField yearField = new TextField(); yearField.setPromptText("2000-2030");

        statusBox.setOnAction(e -> {
            boolean showDate = (statusBox.getValue() == OrderStatus.DELIVERED);
            lblDay.setVisible(showDate); dayField.setVisible(showDate); lblMonth.setVisible(showDate); monthField.setVisible(showDate); lblYear.setVisible(showDate); yearField.setVisible(showDate);
        });

        grid.addRow(0, infoLabel); grid.addRow(1, new Label("New Status:"), statusBox); grid.addRow(2, lblDay, dayField); grid.addRow(3, lblMonth, monthField); grid.addRow(4, lblYear, yearField);
        Button btnSave = new Button("Save Status"); grid.add(btnSave, 1, 5);

        btnSave.setOnAction(e -> {
            if (statusBox.getValue() == OrderStatus.DELIVERED) {
                try {
                    int dDay = Integer.parseInt(dayField.getText().trim()); int dMonth = Integer.parseInt(monthField.getText().trim()); int dYear = Integer.parseInt(yearField.getText().trim());
                    
                    if(!validateDate(dDay, dMonth, dYear)) {
                        showAlert(Alert.AlertType.ERROR, "Validation Error", "Invalid date! Day (1-31), Month (1-12), Year (2000-2030).");
                        return;
                    }

                    boolean isValidDate = true;
                    if (dYear < o.getOrderYear()) { isValidDate = false; }
                    else if (dYear == o.getOrderYear()) {
                        if (dMonth < o.getOrderMonth()) { isValidDate = false; }
                        else if (dMonth == o.getOrderMonth()) {
                            if (dDay < o.getOrderDay()) { isValidDate = false; }
                        }
                    }
                    if (!isValidDate) {
                        showAlert(Alert.AlertType.ERROR, "Validation Error", "Delivery date cannot be earlier than the Order date!");
                        return;
                    }

                    o.markAsDelivered(dDay, dMonth, dYear);
                    if (o.getCourier() != null) o.getCourier().setIs_avil(true); 
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Delivered!"); formStage.close();
                } catch (Exception ex) { showAlert(Alert.AlertType.ERROR, "Error", "Invalid numeric date."); }
            } else {
                o.setStatus(statusBox.getValue().toString());
                if (statusBox.getValue() == OrderStatus.ON_THE_WAY && o.getCourier() != null) o.getCourier().setIs_avil(false); 
                showAlert(Alert.AlertType.INFORMATION, "Success", "Updated!"); formStage.close();
            }
        });
        
        formStage.setScene(new Scene(grid, 350, 250));
        formStage.showAndWait();
    }

    private void showAddCourierForm() {
        Stage formStage = new Stage(); formStage.setTitle("Add New Courier");
        GridPane grid = new GridPane(); grid.setPadding(new Insets(20)); grid.setVgap(10); grid.setHgap(10);
        TextField fNameField = new TextField(); TextField lNameField = new TextField(); TextField phoneField = new TextField();
        ComboBox<VehicleType> vehicleBox = new ComboBox<>(); vehicleBox.getItems().addAll(VehicleType.values()); vehicleBox.setValue(VehicleType.MOTORBIKE); 
        grid.addRow(0, new Label("First Name:"), fNameField); grid.addRow(1, new Label("Last Name:"), lNameField); grid.addRow(2, new Label("Phone:"), phoneField); grid.addRow(3, new Label("Vehicle Type:"), vehicleBox);
        Button btnSave = new Button("Save"); grid.add(btnSave, 1, 4);
        btnSave.setOnAction(e -> {
            if (!validateCourierInput(fNameField.getText().trim(), lNameField.getText().trim(), phoneField.getText().trim())) return;
            Courier c = new Courier(fNameField.getText().trim(), lNameField.getText().trim(), vehicleBox.getValue().toString(), phoneField.getText().trim());
            if (db.addCourier(c)) { showAlert(Alert.AlertType.INFORMATION, "Success", "Added!"); formStage.close(); } else showAlert(Alert.AlertType.ERROR, "Error", "Exists!");
        });
        
        formStage.setScene(new Scene(grid, 350, 250));
        formStage.showAndWait();
    }

    private void showManageRestAdminsScreen() {
        BorderPane layout = new BorderPane(); layout.setPadding(new Insets(15));
        Label titleLabel = new Label("--- Manage Restaurant Admins ---"); titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;"); layout.setTop(titleLabel); BorderPane.setAlignment(titleLabel, Pos.CENTER);
        TextArea displayArea = new TextArea(); displayArea.setEditable(false); layout.setCenter(displayArea);
        VBox buttonsBox = new VBox(10); buttonsBox.setPadding(new Insets(0, 0, 0, 15));
        
        Button btnShowAll = new Button("Show All"); Button btnSearch = new Button("Search Admin by ID"); 
        Button btnAdd = new Button("Add Admin"); Button btnUpdateStatus = new Button("Assign Admin to Restaurant");
        Button btnBack = new Button("Back");
        Button[] btns = {btnShowAll, btnSearch, btnAdd, btnUpdateStatus, btnBack}; 
        for (Button b : btns) b.setPrefWidth(220);
        
        btnBack.setOnAction(e -> showSysAdminMenu());
        btnShowAll.setOnAction(e -> { displayArea.clear(); db.getRestAdmins().forEach(a -> displayArea.appendText(a.toString() + "\n\n")); });
        
        btnSearch.setOnAction(e -> {
            boolean keepSearching = true;
            while(keepSearching) {
                TextInputDialog dialog = new TextInputDialog(); dialog.setContentText("Enter Admin ID:"); Optional<String> res = dialog.showAndWait();
                if(res.isPresent()) {
                    String id = res.get().trim(); displayArea.clear(); RestAdmin admin = db.getRestAdmins().stream().filter(a -> a.getAdminID().equals(id)).findFirst().orElse(null);
                    if (admin != null) { displayArea.setText(admin.toString()); keepSearching = false; } 
                    else { showAlert(Alert.AlertType.ERROR, "Not Found", "Admin not found. Try again."); }
                } else keepSearching = false;
            }
        });
        
        btnAdd.setOnAction(e -> showAddRestAdminForm());
        // שיוך מנהל מסעדה למסעדה: קליטת קוד מנהל וקוד מסעדה ובדיקה ששניהם קיימים
        btnUpdateStatus.setOnAction(e -> {
            TextInputDialog adminDialog = new TextInputDialog(); adminDialog.setContentText("Enter Admin ID (e.g. A2):");
            adminDialog.showAndWait().ifPresent(adminId -> {
                TextInputDialog restDialog = new TextInputDialog(); restDialog.setContentText("Enter Restaurant ID (e.g. R5):");
                restDialog.showAndWait().ifPresent(restId -> {
                    try {
                        db.findRestaurantOrThrow(restId.trim()); // זורקת RestaurantNotFoundException אם לא קיימת
                        if (db.assignManagerToRestaurant(adminId.trim(), restId.trim())) displayArea.setText("Admin " + adminId.trim() + " now manages restaurant " + restId.trim());
                        else showAlert(Alert.AlertType.ERROR, "Error", "Admin ID not found.");
                    } catch (RestaurantNotFoundException ex) {
                        showAlert(Alert.AlertType.ERROR, "Error", ex.getMessage());
                    }
                });
            });
        });
        
        buttonsBox.getChildren().addAll(btns); layout.setRight(buttonsBox); window.setScene(new Scene(layout, 800, 500));
    }

    private void showAddRestAdminForm() {
        Stage formStage = new Stage(); formStage.setTitle("Add Admin");
        GridPane grid = new GridPane(); grid.setPadding(new Insets(20)); grid.setVgap(10); grid.setHgap(10);
        TextField nameField = new TextField(); TextField userField = new TextField(); PasswordField passField = new PasswordField(); TextField restIdField = new TextField();
        grid.addRow(0, new Label("Name:"), nameField); grid.addRow(1, new Label("User:"), userField); grid.addRow(2, new Label("Pass:"), passField); grid.addRow(3, new Label("Rest ID:"), restIdField);
        Button btnSave = new Button("Save"); grid.add(btnSave, 1, 4);
        btnSave.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (userField.getText().trim().isEmpty() || passField.getText().trim().isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Username and password cannot be empty.");
                return;
            }
            if (!name.matches("^[a-zA-Zא-ת\\s]+$")) { 
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Admin name must contain ONLY letters and spaces."); 
                return; 
            }
            
            // --- תחילת תיקון 5: בדיקת קיום המסעדה לפני יצירת המנהל ---
            String restId = restIdField.getText().trim();
            Restaurant targetRest = db.getRestaurants().stream()
                    .filter(r -> r.getRestaurantID().equals(restId))
                    .findFirst()
                    .orElse(null);

            // אם הוזן ID אבל המסעדה לא קיימת - נעצור ולא ניצור את המנהל
            if (targetRest == null && !restId.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Error", "Restaurant ID not found! Admin not created.");
                return;
            }

            // יצירת המנהל רק אחרי שווידאנו שהמסעדה קיימת (או שלא הוזן ID בכלל)
            RestAdmin admin = new RestAdmin(name, userField.getText().trim(), passField.getText().trim());
            if (db.addRestAdmin(admin)) { 
                if (targetRest != null) {
                    db.assignManagerToRestaurant(admin.getAdminID(), restId); 
                }
                showAlert(Alert.AlertType.INFORMATION, "Success", "Admin created!");
                formStage.close(); 
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Admin already exists or error saving.");
            }
            // --- סוף תיקון 5 ---
        });
        formStage.setScene(new Scene(grid, 350, 250));
        formStage.showAndWait();
    }

    private void showReportsScreen() {
        BorderPane layout = new BorderPane(); layout.setPadding(new Insets(15));
        Label titleLabel = new Label("--- Reports & Sorting (Streams API) ---"); titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;"); layout.setTop(titleLabel); BorderPane.setAlignment(titleLabel, Pos.CENTER);
        TextArea displayArea = new TextArea(); displayArea.setEditable(false); displayArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 14px;"); layout.setCenter(displayArea);
        
        GridPane buttonsGrid = new GridPane(); buttonsGrid.setPadding(new Insets(0, 0, 0, 15)); buttonsGrid.setVgap(10); buttonsGrid.setHgap(10);
        
        Button btnSortCustBal = new Button("Sort Customers by Balance"); Button btnSortCustName = new Button("Sort Customers by First Name");
        Button btnSortRestRating = new Button("Sort Restaurants by Rating"); Button btnSortOrdersPrice = new Button("Sort Orders by Final Price");
        Button btnSortCouriersDeliv = new Button("Sort Couriers by Deliveries"); Button btnShowOpenRests = new Button("Show Open Restaurants");
        Button btnMostExpRest = new Button("Most Expensive Restaurant"); Button btnAvailCouriers = new Button("Show Available Couriers");
        Button btnTotalPayments = new Button("Total System Payments Sum"); 
        
        // --- תוספת לתיקון 6 ---
        Button btnPremiumReport = new Button("Premium Restaurants Report");
        Button btnOrderDateLambda = new Button("Filter Orders By Year (Lambda)");
        Button btnWildcards = new Button("Wildcard Reports (SystemReports)");
        Button btnSortOrdersDate = new Button("Sort Orders by Date (Lambda)");
        // -----------------------
        
        Button btnBack = new Button("Back to Admin Menu");

        Button[] btns = {btnSortCustBal, btnSortCustName, btnSortRestRating, btnSortOrdersPrice, btnSortCouriersDeliv, 
                         btnShowOpenRests, btnMostExpRest, btnAvailCouriers, btnTotalPayments, btnPremiumReport, btnOrderDateLambda, btnSortOrdersDate, btnWildcards, btnBack};
        for (Button b : btns) b.setPrefWidth(220);

        buttonsGrid.add(btnSortCustBal, 0, 0); buttonsGrid.add(btnSortCustName, 0, 1);
        buttonsGrid.add(btnSortRestRating, 0, 2); buttonsGrid.add(btnSortOrdersPrice, 0, 3);
        buttonsGrid.add(btnSortCouriersDeliv, 0, 4); buttonsGrid.add(btnShowOpenRests, 0, 5);
        buttonsGrid.add(btnMostExpRest, 0, 6); buttonsGrid.add(btnAvailCouriers, 0, 7);
        buttonsGrid.add(btnTotalPayments, 0, 8); 
        buttonsGrid.add(btnPremiumReport, 0, 9); // תיקון 6
        buttonsGrid.add(btnOrderDateLambda, 0, 10); // תיקון 6
        buttonsGrid.add(btnSortOrdersDate, 0, 11);
        buttonsGrid.add(btnWildcards, 0, 12);
        buttonsGrid.add(btnBack, 0, 13); 

        // מיון הזמנות לפי תאריך הזמנה (שנה, חודש, יום) באמצעות Lambda - מהישן לחדש
        btnSortOrdersDate.setOnAction(e -> {
            displayArea.clear();
            displayArea.appendText("--- Orders Sorted by Order Date ---\n\n");
            db.getOrders().stream()
              .sorted((o1, o2) -> {
                  if (o1.getOrderYear() != o2.getOrderYear()) return Integer.compare(o1.getOrderYear(), o2.getOrderYear());
                  if (o1.getOrderMonth() != o2.getOrderMonth()) return Integer.compare(o1.getOrderMonth(), o2.getOrderMonth());
                  return Integer.compare(o1.getOrderDay(), o2.getOrderDay());
              })
              .forEach(o -> displayArea.appendText(o.toString() + "\n\n"));
        });

        // הפעלת ארבע פונקציות ה-Wildcard של SystemReports מתוך הממשק
        btnWildcards.setOnAction(e -> {
            ArrayList<FastFoodRestaurant> fastFood = new ArrayList<>();
            for (Restaurant r : db.getRestaurants()) if (r instanceof FastFoodRestaurant) fastFood.add((FastFoodRestaurant) r);
            StringBuilder sb = new StringBuilder("--- Fast Food Restaurants (? extends Restaurant) ---\n\n");
            sb.append(SystemReports.displayRestaurants(fastFood));
            sb.append("--- Sum of all final prices (? extends Order) ---\n₪ ").append(String.format("%.2f", SystemReports.sumOrderPrices(db.getOrders()))).append("\n\n");
            Customer richest = SystemReports.getLargestObject(db.getCustomers());
            sb.append("--- Highest balance customer (generic <T extends Comparable<T>>) ---\n").append(richest != null ? richest.toString() : "None").append("\n");
            displayArea.setText(sb.toString());
        });

        btnBack.setOnAction(e -> showSysAdminMenu());

        // --- תיקון 9.3: שימוש ב- Comparators שהבאת לי ממטלה 3 ---
        btnSortCustBal.setOnAction(e -> { 
            displayArea.clear(); 
            displayArea.appendText("--- Customers Sorted by Balance ---\n\n"); 
            db.getCustomers().stream()
              // שימוש ב-compareTo של הלקוח (הפוך, כדי שיתן מהגדול לקטן)
              // מחלקה אנונימית שמממשת Comparator ומשתמשת ב-compareTo של Customer בסדר הפוך (מהגבוה לנמוך)
              .sorted(new Comparator<Customer>() {
                  @Override
                  public int compare(Customer c1, Customer c2) {
                      return c2.compareTo(c1);
                  }
              }) 
              .forEach(c -> displayArea.appendText(c.toString() + "\n\n")); 
        });
        
        btnSortCustName.setOnAction(e -> { displayArea.clear(); displayArea.appendText("--- Customers Sorted by First Name ---\n\n"); db.getCustomers().stream().sorted((c1, c2) -> c1.getFirstName().compareToIgnoreCase(c2.getFirstName())).forEach(c -> displayArea.appendText(c.toString() + "\n\n")); });
        
        btnSortRestRating.setOnAction(e -> { 
            displayArea.clear(); 
            displayArea.appendText("--- Restaurants Sorted by Rating ---\n\n"); 
            db.getRestaurants().stream()
              .sorted(new Restaurant.RatingComparator()) // <--- ציון שם המחלקה החיצונית
              .forEach(r -> displayArea.appendText(r.toString() + "\n\n")); 
        });
        
        btnSortOrdersPrice.setOnAction(e -> { 
            displayArea.clear(); 
            displayArea.appendText("--- Orders Sorted by Final Price ---\n\n"); 
            db.getOrders().stream()
              .sorted(new Order.PriceComparator()) // <--- ציון שם המחלקה החיצונית
              .forEach(o -> displayArea.appendText(o.toString() + "\n\n")); 
        });
        // ---------------------------------------------------

        btnShowOpenRests.setOnAction(e -> { displayArea.clear(); displayArea.appendText("--- Open Restaurants ---\n\n"); db.getRestaurants().stream().filter(Restaurant::isOpened).forEach(r -> displayArea.appendText(r.toString() + "\n\n")); });
        btnMostExpRest.setOnAction(e -> { displayArea.clear(); Restaurant exp = db.getRestaurants().stream().max(Comparator.comparing(Restaurant::getDeliveryFee)).orElse(null); if (exp != null) displayArea.setText("--- Most Expensive Restaurant (by Fee) ---\n\n" + exp.toString()); });
        btnAvailCouriers.setOnAction(e -> { displayArea.clear(); displayArea.appendText("--- Available Couriers ---\n\n"); db.getCouriers().stream().filter(Courier::isIs_avil).forEach(c -> displayArea.appendText(c.toString() + "\n\n")); });
        btnTotalPayments.setOnAction(e -> { displayArea.clear(); double total = db.getOrders().stream().mapToDouble(Order::getFinalPrice).sum(); displayArea.setText("--- Total Payments in System ---\n\n₪ " + String.format("%.2f", total)); });
        
        btnSortCouriersDeliv.setOnAction(e -> { 
            displayArea.clear(); 
            displayArea.appendText("--- Couriers Sorted by Completed Deliveries ---\n\n"); 
            db.getCouriers().stream()
              .sorted((c1, c2) -> {
                  long count1 = c1.getOrders().stream().filter(o -> o.getStatus().equalsIgnoreCase("Delivered")).count();
                  long count2 = c2.getOrders().stream().filter(o -> o.getStatus().equalsIgnoreCase("Delivered")).count();
                  return Long.compare(count2, count1); // מיון יורד
              })
              .forEach(c -> displayArea.appendText(c.toString() + "\nCompleted: " + 
                  c.getOrders().stream().filter(o -> o.getStatus().equalsIgnoreCase("Delivered")).count() + "\n\n")); 
        });

        // --- פעולות של תיקון 6 ---
        btnPremiumReport.setOnAction(e -> {
            displayArea.clear();
            displayArea.appendText("--- Premium Restaurants ---\n\n");
            db.getRestaurants().stream()
              .filter(r -> r instanceof PremiumRestaurant)
              .forEach(r -> displayArea.appendText(r.toString() + "\n\n"));
        });

        btnOrderDateLambda.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setContentText("Enter Year to filter (e.g., 2026):");
            dialog.showAndWait().ifPresent(yearStr -> {
                try {
                    int year = Integer.parseInt(yearStr.trim());
                    displayArea.clear();
                    displayArea.appendText("--- Orders from " + year + " ---\n\n");
                    // שימוש בלמבדה Predicate כנדרש
                    java.util.function.Predicate<Order> dateFilter = o -> o.getOrderYear() == year;
                    db.getOrders().stream()
                      .filter(dateFilter)
                      .forEach(o -> displayArea.appendText(o.toString() + "\n\n"));
                } catch (Exception ex) { 
                    showAlert(Alert.AlertType.ERROR, "Error", "Invalid year format."); 
                }
            });
        });
        // -----------------------

        layout.setRight(buttonsGrid); window.setScene(new Scene(layout, 900, 720));
    }

    // מציגה חלון הודעה (הצלחה / שגיאה / אזהרה) למשתמש במקום הדפסה לקונסול
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type); alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(message); alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

// ===== Enums (עבודה 4) - משמשים לבחירה מתוך ComboBox בממשק =====
// סוג רכב של שליח
enum VehicleType { BICYCLE("Bicycle"), MOTORBIKE("Motorbike"), CAR("Car"); private final String d; VehicleType(String d) { this.d = d; } @Override public String toString() { return d; } }
// סטטוס הזמנה: נשלח, בדרך, נמסר
enum OrderStatus { SENT("Sent"), ON_THE_WAY("On The Way"), DELIVERED("Delivered"); private final String d; OrderStatus(String d) { this.d = d; } @Override public String toString() { return d; } }
// סוג מסעדה: רגילה, מהירה, יוקרה
enum RestaurantClass { REGULAR("Regular"), FAST_FOOD("Fast Food"), PREMIUM("Premium"); private final String c; RestaurantClass(String c) { this.c = c; } @Override public String toString() { return c; } }
