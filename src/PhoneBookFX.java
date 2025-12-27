// Enhanced JavaFX UI for the phone book
// - TableView with sortable columns and live search
// - FilteredList + SortedList for responsive filtering/sorting
// - Validation with Alerts and field highlights
// - Context menu + keyboard shortcuts
// - Light/Dark theme toggle
// Uses Main.contacts (ArrayList<String[]>) as the data source

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import javafx.application.Application;
import javafx.animation.ScaleTransition;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

public class PhoneBookFX extends Application {

    private boolean darkMode = false;

    // Model used by TableView (kept in sync with Main.contacts)
    private final ObservableList<Contact> contactsFX = FXCollections.observableArrayList();

    // UI controls
    private final TableView<Contact> table = new TableView<>();

    private final TextField searchField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField addressField = new TextField();

    private final Button addButton = new Button("Add");
    private final Button editButton = new Button("Edit");
    private final Button updateButton = new Button("Update");
    private final Button deleteButton = new Button("Delete");
    private final Button clearButton = new Button("Clear");

    private final Label statusBar = new Label("Ready");

    @Override
    public void start(Stage stage) {
        stage.setTitle("Phone Book");

        // Top: search bar with theme toggle
        HBox topBar = new HBox(8);
        topBar.setPadding(new Insets(10));
        searchField.setPromptText("Search by name, phone, email or address");
        Button searchBtn = new Button("Search");
        Button resetBtn = new Button("Reset");
        Button themeBtn = new Button("🌙 Dark");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topBar.getChildren().addAll(new Label("Search:"), searchField, searchBtn, resetBtn, spacer, themeBtn);

        // TableView with columns
        TableColumn<Contact, String> colName = new TableColumn<>("Name");
        TableColumn<Contact, String> colPhone = new TableColumn<>("Phone");
        TableColumn<Contact, String> colEmail = new TableColumn<>("Email");
        TableColumn<Contact, String> colAddress = new TableColumn<>("Address");
        colName.setCellValueFactory(data -> data.getValue().name);
        colPhone.setCellValueFactory(data -> data.getValue().phone);
        colEmail.setCellValueFactory(data -> data.getValue().email);
        colAddress.setCellValueFactory(data -> data.getValue().address);
        colName.setPrefWidth(180);
        colPhone.setPrefWidth(140);
        colEmail.setPrefWidth(220);
        colAddress.setPrefWidth(260);
        table.getColumns().addAll(colName, colPhone, colEmail, colAddress);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No contacts yet. Use Add to create a new contact."));

        // Map Main.contacts -> contactsFX
        syncFromMain();

        // Filtering + sorting
        FilteredList<Contact> filtered = new FilteredList<>(contactsFX, c -> true);
        SortedList<Contact> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);

        // Right: editor form
        GridPane form = new GridPane();
        form.setPadding(new Insets(12));
        form.setHgap(10);
        form.setVgap(10);
        nameField.setPromptText("Name");
        phoneField.setPromptText("Phone");
        emailField.setPromptText("Email");
        addressField.setPromptText("Address (optional)");

        form.add(new Label("Name"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(new Label("Phone"), 0, 1);
        form.add(phoneField, 1, 1);
        form.add(new Label("Email"), 0, 2);
        form.add(emailField, 1, 2);
        form.add(new Label("Address"), 0, 3);
        form.add(addressField, 1, 3);

        HBox buttons = new HBox(8);
        buttons.getChildren().addAll(addButton, editButton, updateButton, deleteButton, clearButton);
        form.add(buttons, 1, 4);

        // Style buttons and top controls
        styleButton(addButton, "#2ecc71");    // green
        styleButton(editButton, "#9b59b6");   // purple
        styleButton(updateButton, "#3498db"); // blue
        styleButton(deleteButton, "#e74c3c"); // red
        styleButton(clearButton, "#95a5a6");  // gray

        searchBtn.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 6 12;");
        resetBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 6 12;");
        themeBtn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 6 12;");
        addHoverAnimation(searchBtn);
        addHoverAnimation(resetBtn);
        addHoverAnimation(themeBtn);

        // Split layout: table on left, form on right
        SplitPane split = new SplitPane(table, form);
        split.setDividerPositions(0.6);

        // Status bar
        HBox statusArea = new HBox();
        statusArea.setPadding(new Insets(6, 10, 6, 10));
        statusArea.setAlignment(Pos.CENTER_LEFT);
        statusBar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(statusBar, Priority.ALWAYS);
        statusArea.getChildren().add(statusBar);

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(split);
        root.setBottom(statusArea);
        applyLightTheme(root, topBar, form, statusArea);

        // Context menu for table
        ContextMenu ctx = new ContextMenu();
        MenuItem miEdit = new MenuItem("Edit");
        MenuItem miDelete = new MenuItem("Delete");
        ctx.getItems().addAll(miEdit, miDelete);
        table.setRowFactory(tv -> {
            TableRow<Contact> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    table.getSelectionModel().select(row.getItem());
                    loadSelectedIntoForm();
                }
            });
            row.contextMenuProperty().bind(
                Bindings.when(row.emptyProperty())
                        .then((ContextMenu) null)
                        .otherwise(ctx)
            );
            return row;
        });

        // Event wiring
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                loadSelectedIntoForm();
            }
        });

        addButton.setOnAction(e -> onAdd());
        editButton.setOnAction(e -> loadSelectedIntoForm());
        updateButton.setOnAction(e -> onUpdate());
        deleteButton.setOnAction(e -> onDelete());
        clearButton.setOnAction(e -> clearForm());

        miEdit.setOnAction(e -> loadSelectedIntoForm());
        miDelete.setOnAction(e -> onDelete());

        searchBtn.setOnAction(e -> applyFilter(filtered));
        resetBtn.setOnAction(e -> {
            searchField.clear();
            filtered.setPredicate(c -> true);
            status("Filter cleared.");
        });
        searchField.textProperty().addListener((obs, o, n) -> applyFilter(filtered));

        themeBtn.setOnAction(e -> {
            darkMode = !darkMode;
            if (darkMode) {
                applyDarkTheme(root, topBar, form, statusArea);
                themeBtn.setText("☀️ Light");
            } else {
                applyLightTheme(root, topBar, form, statusArea);
                themeBtn.setText("🌙 Dark");
            }
        });

        // Keyboard shortcuts
        Scene scene = new Scene(root, 1100, 600);
        scene.getAccelerators().put(new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN), this::onAdd);
        scene.getAccelerators().put(new KeyCodeCombination(KeyCode.F, KeyCombination.CONTROL_DOWN), () -> searchField.requestFocus());
        scene.getAccelerators().put(new KeyCodeCombination(KeyCode.DELETE), this::onDelete);
        stage.setScene(scene);
        stage.show();
    }

    // Sync helpers
    private void syncFromMain() {
        contactsFX.clear();
        for (String[] c : Main.contacts) {
            contactsFX.add(Contact.of(c));
        }
        status("Loaded " + contactsFX.size() + " contact(s).");
    }

    private void syncToMain() {
        Main.contacts.clear();
        for (Contact c : contactsFX) {
            Main.contacts.add(c.toArray());
        }
    }

    // Actions
    private void onAdd() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressField.getText().trim();

        clearValidation();
        List<String> problems = validate(name, phone, email);
        if (!problems.isEmpty()) {
            highlightValidation(problems, name, phone, email);
            showAlert(Alert.AlertType.WARNING, "Invalid input", String.join("\n", problems));
            return;
        }

        Contact nc = new Contact(name, phone, email, address);
        contactsFX.add(nc);
        syncToMain();
        status("Added contact: " + name);
        clearForm();
    }

    private void onUpdate() {
        Contact selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "No selection", "Select a contact in the table to update.");
            return;
        }

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressField.getText().trim();

        clearValidation();
        List<String> problems = validate(name, phone, email);
        if (!problems.isEmpty()) {
            highlightValidation(problems, name, phone, email);
            showAlert(Alert.AlertType.WARNING, "Invalid input", String.join("\n", problems));
            return;
        }

        selected.name.set(name);
        selected.phone.set(phone);
        selected.email.set(email);
        selected.address.set(address);
        table.refresh();
        syncToMain();
        status("Updated contact: " + name);
    }

    private void onDelete() {
        Contact selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete contact '" + selected.name.get() + "'?", ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText("Confirm delete");
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                contactsFX.remove(selected);
                syncToMain();
                status("Deleted contact.");
                clearForm();
            }
        });
    }

    private void loadSelectedIntoForm() {
        Contact c = table.getSelectionModel().getSelectedItem();
        if (c == null) return;
        nameField.setText(c.name.get());
        phoneField.setText(c.phone.get());
        emailField.setText(c.email.get());
        addressField.setText(c.address.get());
    }

    private void clearForm() {
        nameField.clear();
        phoneField.clear();
        emailField.clear();
        addressField.clear();
        table.getSelectionModel().clearSelection();
        clearValidation();
    }

    private void applyFilter(FilteredList<Contact> filtered) {
        String q = searchField.getText();
        Predicate<Contact> pred;
        if (q == null || q.trim().isEmpty()) {
            pred = c -> true;
        } else {
            String s = q.trim().toLowerCase();
            pred = c -> c.name.get().toLowerCase().contains(s)
                    || c.phone.get().toLowerCase().contains(s)
                    || c.email.get().toLowerCase().contains(s)
                    || c.address.get().toLowerCase().contains(s);
        }
        filtered.setPredicate(pred);
        status("Showing " + filtered.size() + " of " + contactsFX.size() + " contact(s).");
    }

    // Validation utilities
    private List<String> validate(String name, String phone, String email) {
        List<String> problems = new ArrayList<>();
        if (name.isEmpty()) problems.add("Name is required");
        if (phone.isEmpty()) problems.add("Phone is required");
        else if (!phone.matches("[+0-9()\\s\\-]{5,}")) problems.add("Phone looks invalid");
        if (!email.isEmpty() && !email.matches("^[^@\\n]+@[^@\\n]+\\.[^@\\n]+$")) problems.add("Email looks invalid");
        return problems;
    }

    private void clearValidation() {
        nameField.setStyle("");
        phoneField.setStyle("");
        emailField.setStyle("");
    }

    private void highlightValidation(List<String> problems, String name, String phone, String email) {
        String errStyle = "-fx-border-color: #e74c3c; -fx-border-width: 1.2; -fx-background-color: rgba(231,76,60,0.06);";
        if (name.isEmpty()) nameField.setStyle(errStyle);
        if (phone.isEmpty() || !phone.matches("[+0-9()\\s\\-]{5,}")) phoneField.setStyle(errStyle);
        if (!email.isEmpty() && !email.matches("^[^@\\n]+@[^@\\n]+\\.[^@\\n]+$")) emailField.setStyle(errStyle);
    }

    private void status(String msg) {
        statusBar.setText(msg);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Styling & animations
    private void styleButton(Button btn, String baseColor) {
        btn.setStyle("-fx-background-color: " + baseColor + ";" +
                " -fx-text-fill: white; -fx-font-weight: bold;" +
                " -fx-background-radius: 6; -fx-padding: 8 14;" +
                " -fx-cursor: hand;");
        addHoverAnimation(btn);
    }

    private void addHoverAnimation(Button btn) {
        DropShadow shadow = new DropShadow(12, Color.rgb(0, 0, 0, 0.25));
        btn.setOnMouseEntered(e -> {
            ScaleTransition stIn = new ScaleTransition(Duration.millis(120), btn);
            stIn.setToX(1.06);
            stIn.setToY(1.06);
            stIn.play();
            btn.setEffect(shadow);
        });
        btn.setOnMouseExited(e -> {
            ScaleTransition stOut = new ScaleTransition(Duration.millis(120), btn);
            stOut.setToX(1.0);
            stOut.setToY(1.0);
            stOut.play();
            btn.setEffect(null);
        });
    }

    private void applyLightTheme(BorderPane root, HBox topBar, GridPane form, HBox statusArea) {
        root.setStyle("-fx-background-color: #f5f5f5;");
        topBar.setStyle("-fx-background-color: linear-gradient(to right, #f0f4ff, #ffffff); -fx-background-radius: 8;");
        form.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 8; -fx-border-color: #e6eaf2; -fx-border-radius: 8; -fx-border-width: 1;");
        table.setStyle("-fx-background-color: #ffffff; -fx-control-inner-background: #ffffff; -fx-text-fill: #000000;");
        statusArea.setStyle("-fx-background-color: #eef3fb; -fx-border-color: #d6e0f0; -fx-border-width: 1 0 0 0;");
    }

    private void applyDarkTheme(BorderPane root, HBox topBar, GridPane form, HBox statusArea) {
        root.setStyle("-fx-background-color: #1e1e1e;");
        topBar.setStyle("-fx-background-color: linear-gradient(to right, #2d2d2d, #3d3d3d); -fx-background-radius: 8;");
        form.setStyle("-fx-background-color: #2d2d2d; -fx-background-radius: 8; -fx-border-color: #444444; -fx-border-radius: 8; -fx-border-width: 1;");
        table.setStyle("-fx-background-color: #3d3d3d; -fx-control-inner-background: #3d3d3d; -fx-text-fill: #e0e0e0;");
        statusArea.setStyle("-fx-background-color: #2a2a2a; -fx-border-color: #444444; -fx-border-width: 1 0 0 0;");
    }

    // Contact model used by TableView
    static class Contact {
        final SimpleStringProperty name = new SimpleStringProperty("");
        final SimpleStringProperty phone = new SimpleStringProperty("");
        final SimpleStringProperty email = new SimpleStringProperty("");
        final SimpleStringProperty address = new SimpleStringProperty("");
        Contact(String n, String p, String e, String a) {
            name.set(n == null ? "" : n);
            phone.set(p == null ? "" : p);
            email.set(e == null ? "" : e);
            address.set(a == null ? "" : a);
        }
        static Contact of(String[] arr) {
            String n = arr.length > 0 ? arr[0] : "";
            String p = arr.length > 1 ? arr[1] : "";
            String e = arr.length > 2 ? arr[2] : "";
            String a = arr.length > 3 ? arr[3] : "";
            return new Contact(n, p, e, a);
        }
        String[] toArray() {
            return new String[]{name.get(), phone.get(), email.get(), address.get()};
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
