package bd.edu.seu.dress_collection;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.ResourceBundle;

/**
 * Controller for the dress list scene ({@code list.fxml}).
 *
 * <p>Loads from MySQL when credentials are configured and the table has
 * rows, otherwise from {@code dress.txt}, so the app always shows data.
 * Search filters live as you type; selecting a row shows its details with
 * the discount code masked until <b>Show</b> is pressed; quantity below 10
 * is highlighted red; Delete removes the selected dress after confirmation.</p>
 */
public class ListController implements Initializable, Drs {

    @FXML private Label avilablequantityLabel;
    @FXML private TableColumn<Dress, Boolean> boostedC;
    @FXML private Label boostingLabel;
    @FXML private Label codeLabel;
    @FXML private TableColumn<Dress, String> colorC;
    @FXML private Label colorLabel;
    @FXML private Label customerLabel;
    @FXML private Label dateLabel;
    @FXML private Label detailsLabel;
    @FXML private ImageView dressImage;
    @FXML private TableColumn<Dress, String> nameC;
    @FXML private Label nameLabel;
    @FXML private TableColumn<Dress, Number> priceC;
    @FXML private Label priceLabel;
    @FXML private TableColumn<Dress, String> purchaseC;
    @FXML private TableColumn<Dress, Number> quantityC;
    @FXML private Label quantityLabel;
    @FXML private TextField searchField;
    @FXML private Label sizeLabel;
    @FXML private Button deleteButton;
    @FXML private TableView<Dress> tableField;
    @FXML private TableColumn<Dress, String> typeC;
    @FXML private Label typeLabel;
    @FXML private Label statusLabel;
    @FXML private Label statsLabel;

    private final ObservableList<Dress> observableList = FXCollections.observableArrayList();
    private FilteredList<Dress> filteredList;
    private boolean loadedFromDatabase;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loadData();

        nameC.setCellValueFactory(c -> new SimpleStringProperty(text(c.getValue().getName())));
        typeC.setCellValueFactory(c -> new SimpleStringProperty(text(c.getValue().getType())));
        colorC.setCellValueFactory(c -> new SimpleStringProperty(text(c.getValue().getColor())));
        priceC.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getPrice()));
        purchaseC.setCellValueFactory(c -> new SimpleStringProperty(text(c.getValue().getPurchaseDate())));
        quantityC.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getQuantity()));
        boostedC.setCellValueFactory(c -> new SimpleBooleanProperty(c.getValue().isBoosted()));

        filteredList = new FilteredList<>(observableList, d -> true);
        tableField.setItems(filteredList);
        tableField.setPlaceholder(new Label("No dresses yet — go Back and save one."));

        tableField.getSelectionModel().selectedItemProperty().addListener((obs, old, val) -> {
            if (val != null) {
                showDetails(val);
            }
            deleteButton.setDisable(val == null);
        });

        searchField.textProperty().addListener((obs, old, val) -> {
            String search = val == null ? "" : val.toLowerCase(Locale.ROOT).trim();
            filteredList.setPredicate(d -> search.isEmpty()
                    || contains(d.getName(), search)
                    || contains(d.getType(), search)
                    || contains(d.getColor(), search)
                    || contains(d.getSize(), search)
                    || contains(d.getCustomer(), search)
                    || contains(d.getDetails(), search));
            updateStatus();
        });

        if (!observableList.isEmpty()) {
            // Assignment behaviour: last entered product shown by default.
            tableField.getSelectionModel().select(observableList.get(observableList.size() - 1));
        }
        deleteButton.setDisable(tableField.getSelectionModel().getSelectedItem() == null);
        updateStatus();
        lambda();
    }

    /** Database first (when configured and non-empty), file as the fallback. */
    private void loadData() {
        observableList.clear();
        loadedFromDatabase = loadDataFromDB();
        if (!loadedFromDatabase || observableList.isEmpty()) {
            loadedFromDatabase = false;
            observableList.setAll(DressFileStore.loadAll());
        }
    }

    private boolean loadDataFromDB() {
        Connection conn = ConnectionSingleton.getConnection();
        if (conn == null) {
            return false;
        }
        String sql = "SELECT name,type,size,color,price,details,purchase_date,quantity,"
                + "discount_code,customer_type,boosted,image_path FROM dress ORDER BY id";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Date date = rs.getDate("purchase_date");
                observableList.add(new Dress(
                        rs.getString("name"), rs.getString("type"), rs.getString("size"),
                        rs.getString("color"), rs.getDouble("price"), rs.getString("details"),
                        date == null ? "" : date.toString(), rs.getInt("quantity"),
                        rs.getString("discount_code"), rs.getString("customer_type"),
                        rs.getBoolean("boosted"), rs.getString("image_path")));
            }
            return true;
        } catch (SQLException e) {
            System.err.println("Database load failed, using dress.txt: " + e.getMessage());
            observableList.clear();
            return false;
        }
    }

    @FXML
    public void backEvent(ActionEvent event) {
        HelloApplication.changeScene("form.fxml");
    }

    @FXML
    public void deleteEvent(ActionEvent event) {
        Dress selected = tableField.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + selected.getName() + "\" from the collection?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Delete dress");
        confirm.setHeaderText(null);
        Optional<ButtonType> answer = confirm.showAndWait();
        if (answer.isEmpty() || answer.get() != ButtonType.YES) {
            return;
        }

        boolean removedFromDb = deleteFromDatabase(selected.getDiscount());
        boolean removedFromFile = false;
        try {
            removedFromFile = DressFileStore.deleteByDiscountCode(selected.getDiscount());
        } catch (IOException e) {
            System.err.println("File delete failed: " + e.getMessage());
        }
        if (removedFromDb || removedFromFile || !loadedFromDatabase) {
            observableList.remove(selected);
            clearDetails();
            updateStatus();
            lambda();
        }
    }

    private boolean deleteFromDatabase(String discountCode) {
        Connection conn = ConnectionSingleton.getConnection();
        if (conn == null) {
            return false;
        }
        try (PreparedStatement ps =
                     conn.prepareStatement("DELETE FROM dress WHERE discount_code = ?")) {
            ps.setString(1, discountCode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database delete failed: " + e.getMessage());
            return false;
        }
    }

    @FXML
    public void editEvent(ActionEvent event) {
        Dress selected = tableField.getSelectionModel().getSelectedItem();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Edit");
        alert.setHeaderText(null);
        alert.setContentText(selected == null
                ? "Select a dress first. Editing is coming soon — for now, "
                        + "delete the row and save it again with the new values."
                : "Editing \"" + selected.getName() + "\" is coming soon — for now, "
                        + "delete the row and save it again with the new values.");
        alert.showAndWait();
    }

    @FXML
    public void showEvent(ActionEvent event) {
        Dress selected = tableField.getSelectionModel().getSelectedItem();
        if (selected != null) {
            codeLabel.setText(text(selected.getDiscount()));
            codeLabel.setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
        } else {
            codeLabel.setText("Select a row first");
            codeLabel.setStyle("-fx-text-fill: #b3261e;");
        }
    }

    public void showDetails(Dress d) {
        nameLabel.setText(text(d.getName()));
        typeLabel.setText(text(d.getType()));
        sizeLabel.setText(text(d.getSize()));
        colorLabel.setText(text(d.getColor()));
        priceLabel.setText(String.format("%.2f BDT", d.getPrice()));
        detailsLabel.setText(text(d.getDetails()));
        dateLabel.setText(text(d.getPurchaseDate()));
        quantityLabel.setText(String.valueOf(d.getQuantity()));
        codeLabel.setText("*********");
        codeLabel.setStyle("-fx-text-fill: #44403c;");
        customerLabel.setText(text(d.getCustomer()));
        boostingLabel.setText(d.isBoosted() ? "Enabled" : "Disabled");

        String stockStyle = d.isLowStock()
                ? "-fx-text-fill: #b3261e; -fx-font-weight: bold;"
                : "-fx-text-fill: #2e7d32; -fx-font-weight: bold;";
        quantityLabel.setStyle(stockStyle);
        avilablequantityLabel.setStyle(stockStyle);

        dressImage.setImage(loadImage(d.getImagePath()));
    }

    private void clearDetails() {
        for (Label label : new Label[]{nameLabel, typeLabel, sizeLabel, colorLabel, priceLabel,
                detailsLabel, dateLabel, quantityLabel, codeLabel, customerLabel, boostingLabel}) {
            label.setText("");
        }
        dressImage.setImage(null);
    }

    /** Accepts a file URI, a Windows path, or a plain relative path. */
    private Image loadImage(String imagePath) {
        if (imagePath == null || imagePath.isBlank()) {
            return null;
        }
        try {
            if (imagePath.startsWith("file:")) {
                return new Image(imagePath);
            }
            File file = new File(imagePath);
            return file.exists() ? new Image(file.toURI().toString()) : null;
        } catch (RuntimeException e) {
            System.err.println("Image not loadable: " + imagePath);
            return null;
        }
    }

    private void updateStatus() {
        if (statusLabel != null) {
            statusLabel.setText(filteredList.size() + " of " + observableList.size()
                    + " dresses · source: " + (loadedFromDatabase ? "MySQL database" : "dress.txt"));
        }
    }

    /** Stream-API summary from the original assignment, now also shown in the UI. */
    @Override
    public void lambda() {
        List<Dress> hoodies = observableList.stream()
                .filter(d -> isHoodie(d.getType()))
                .toList();
        OptionalDouble avgHoodie = hoodies.stream().mapToDouble(Dress::getPrice).average();
        int totalQty = observableList.stream().mapToInt(Dress::getQuantity).sum();
        List<Dress> top3 = observableList.stream()
                .sorted(Comparator.comparingDouble(Dress::getPrice).reversed())
                .limit(3)
                .toList();
        long expensive = observableList.stream().filter(d -> d.getPrice() > 1000).count();
        long lowStock = observableList.stream().filter(Dress::isLowStock).count();

        System.out.println("Hoodie items: " + hoodies.size());
        avgHoodie.ifPresent(a -> System.out.printf("Average hoodie price: %.2f BDT%n", a));
        System.out.println("Total available quantity: " + totalQty);
        System.out.println("Top 3 by price:");
        top3.forEach(d -> System.out.printf(" %s - %.2f%n", d.getName(), d.getPrice()));
        System.out.println("Price > 1000 count: " + expensive);

        if (statsLabel != null) {
            statsLabel.setText("Total stock: " + totalQty
                    + " · Hoodies: " + hoodies.size()
                    + (avgHoodie.isPresent()
                            ? String.format(" (avg %.0f BDT)", avgHoodie.getAsDouble()) : "")
                    + " · Above 1000 BDT: " + expensive
                    + " · Low stock (<10): " + lowStock);
        }
    }

    /** Legacy rows may still spell the type "Hoddie". */
    private boolean isHoodie(String type) {
        return type != null && (type.equalsIgnoreCase("Hoodie") || type.equalsIgnoreCase("Hoddie"));
    }

    private boolean contains(String value, String search) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(search);
    }

    private String text(String value) {
        return value == null ? "" : value;
    }
}
