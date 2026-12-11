package bd.edu.seu.dress_collection;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;

/**
 * Controller for the dress entry form ({@code form.fxml}).
 *
 * <p>Validation rules from the original assignment are preserved: every field
 * is required, colour must be black or white, price is 500–5000 BDT, details
 * are at most 50 characters, the purchase date cannot be in the future,
 * quantity is 0–500, and the discount code must be unique. A valid dress is
 * always appended to {@code dress.txt} and, when MySQL credentials are
 * configured, also inserted into the database.</p>
 */
public class FormController implements Initializable {

    @FXML private ComboBox<String> sizeField;
    @FXML private CheckBox boostingField;
    @FXML private PasswordField codeField;
    @FXML private Label codeLabel;
    @FXML private ColorPicker colorField;
    @FXML private Label colorLabel;
    @FXML private Label customerLabel;
    @FXML private ToggleGroup customerToggle;
    @FXML private DatePicker dateField;
    @FXML private TextArea detailsField;
    @FXML private Label detailsLabel;
    @FXML private Label dressLabel;
    @FXML private TextField nameField;
    @FXML private Label nameLabel;
    @FXML private Slider priceField;
    @FXML private Label priceLabel;
    @FXML private Label priceValueLabel;
    @FXML private Spinner<Integer> quantityField;
    @FXML private Label quantityLabel;
    @FXML private Label sizeLabel;
    @FXML private ChoiceBox<String> typeField;
    @FXML private Label typeLabel;
    @FXML private ImageView uploadField;
    @FXML private Label uploadLabel;

    private String imagePath = "";

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        typeField.setItems(FXCollections.observableArrayList(
                "Hoodie", "Sweater", "Cap", "Shirt", "Pant", "Shari"));
        sizeField.setItems(FXCollections.observableArrayList("Small", "Medium", "Large"));

        SpinnerValueFactory<Integer> valueFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 500, 1);
        quantityField.setValueFactory(valueFactory);
        quantityField.setEditable(true);

        priceField.setMin(500);
        priceField.setMax(5000);
        priceField.setValue(1500);
        updatePriceLabel(priceField.getValue());
        priceField.valueProperty().addListener((obs, old, val) -> updatePriceLabel(val.doubleValue()));

        dateField.setValue(LocalDate.now());
    }

    private void updatePriceLabel(double price) {
        if (priceValueLabel != null) {
            priceValueLabel.setText(String.format("%.0f BDT", price));
        }
    }

    @FXML
    public void saveEvent(ActionEvent event) {
        clearErrors();

        String name = nameField.getText().trim();
        String type = typeField.getValue();
        String size = sizeField.getValue();
        String color = readColor();
        double price = Math.round(priceField.getValue());
        String details = detailsField.getText().trim();
        LocalDate selectedDate = dateField.getValue();
        int quantity = quantityField.getValue() == null ? 0 : quantityField.getValue();
        String discount = codeField.getText().trim();
        RadioButton rb = (RadioButton) customerToggle.getSelectedToggle();
        String customer = rb == null ? "" : rb.getText();
        boolean boosted = boostingField.isSelected();
        if (uploadField.getImage() != null && uploadField.getImage().getUrl() != null) {
            imagePath = uploadField.getImage().getUrl();
        }

        boolean valid = true;
        if (name.isEmpty()) {
            valid = error(nameLabel, "Dress name is required.");
        } else if (!DressFileStore.isFieldSafe(name)) {
            valid = error(nameLabel, "Name cannot contain a comma.");
        }
        if (type == null) {
            valid = error(typeLabel, "Dress type is required.");
        }
        if (size == null) {
            valid = error(sizeLabel, "Available size is required.");
        }
        if (color.isEmpty()) {
            valid = error(colorLabel, "Colour must be black or white.");
        }
        if (price < 500) {
            valid = error(priceLabel, "Price can't be less than 500 BDT.");
        }
        if (details.length() > 50) {
            valid = error(detailsLabel, "Only 50 characters are allowed.");
        } else if (!DressFileStore.isFieldSafe(details)) {
            valid = error(detailsLabel, "Details cannot contain a comma.");
        }
        if (selectedDate == null) {
            valid = error(dressLabel, "Purchase date is required.");
        } else if (selectedDate.isAfter(LocalDate.now())) {
            valid = error(dressLabel, "Date can't be a future date.");
        }
        if (quantity < 0 || quantity > 500) {
            valid = error(quantityLabel, "Quantity must be between 0 and 500.");
        }
        if (customer.isEmpty()) {
            valid = error(customerLabel, "Targeted customer is required.");
        }
        if (discount.isEmpty()) {
            valid = error(codeLabel, "Discount code cannot be empty.");
        } else if (!DressFileStore.isFieldSafe(discount)) {
            valid = error(codeLabel, "Code cannot contain a comma.");
        } else if (discountCodeAlreadyUsed(discount)) {
            valid = error(codeLabel, "Same code already exists.");
        }
        if (imagePath == null || imagePath.isEmpty()) {
            valid = error(uploadLabel, "Picture is required!");
        }
        if (!valid) {
            return;
        }

        Dress dress = new Dress(name, type, size, color, price, details,
                selectedDate.toString(), quantity, discount, customer, boosted, imagePath);

        boolean savedToFile = false;
        boolean savedToDb = false;
        try {
            DressFileStore.append(dress);
            savedToFile = true;
        } catch (IOException e) {
            System.err.println("Could not write dress.txt: " + e.getMessage());
        }
        savedToDb = insertIntoDatabase(dress, selectedDate);

        if (!savedToFile && !savedToDb) {
            showAlert(Alert.AlertType.ERROR, "Save failed",
                    "The dress could not be saved to the file or the database. "
                            + "Check that the app folder is writable and try again.");
            return;
        }

        String where = savedToFile && savedToDb ? "dress.txt and the MySQL database"
                : savedToDb ? "the MySQL database"
                : "dress.txt" + (ConnectionSingleton.isConfigured()
                        ? " (database insert failed — check the DB settings)" : "");
        showAlert(Alert.AlertType.INFORMATION, "Saved",
                "Dress saved successfully to " + where + ".");
        HelloApplication.changeScene("list.fxml");
    }

    /** @return "Black"/"White", or "" when any other colour is picked. */
    private String readColor() {
        Color picked = colorField.getValue();
        if (picked == null) {
            return "";
        }
        if (picked.equals(Color.BLACK)) {
            return "Black";
        }
        if (picked.equals(Color.WHITE)) {
            return "White";
        }
        return "";
    }

    private boolean discountCodeAlreadyUsed(String discount) {
        if (DressFileStore.discountCodeExists(discount)) {
            return true;
        }
        Connection connection = ConnectionSingleton.getConnection();
        if (connection == null) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM dress WHERE LOWER(discount_code) = LOWER(?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, discount);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Discount-code check failed: " + e.getMessage());
            return false;
        }
    }

    private boolean insertIntoDatabase(Dress dress, LocalDate purchaseDate) {
        Connection connection = ConnectionSingleton.getConnection();
        if (connection == null) {
            return false;
        }
        String sql = "INSERT INTO dress(name,type,size,color,price,details,purchase_date,"
                + "quantity,discount_code,customer_type,boosted,image_path) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, dress.getName());
            ps.setString(2, dress.getType());
            ps.setString(3, dress.getSize());
            ps.setString(4, dress.getColor());
            ps.setDouble(5, dress.getPrice());
            ps.setString(6, dress.getDetails());
            ps.setDate(7, java.sql.Date.valueOf(purchaseDate));
            ps.setInt(8, dress.getQuantity());
            ps.setString(9, dress.getDiscount());
            ps.setString(10, dress.getCustomer());
            ps.setBoolean(11, dress.isBoosted());
            ps.setString(12, dress.getImagePath());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database insert failed: " + e.getMessage());
            return false;
        }
    }

    @FXML
    public void showEvent(ActionEvent event) {
        HelloApplication.changeScene("list.fxml");
    }

    @FXML
    public void uploadEvent(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Dress Picture");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File selectedFile = fileChooser.showOpenDialog(HelloApplication.stage);
        if (selectedFile != null) {
            imagePath = selectedFile.toURI().toString();
            uploadField.setImage(new Image(imagePath));
            uploadLabel.setText(selectedFile.getName());
            uploadLabel.setStyle("-fx-text-fill: #2e7d32;");
        } else {
            uploadLabel.setText("No file selected");
            uploadLabel.setStyle("-fx-text-fill: #b3261e;");
        }
    }

    private void clearErrors() {
        for (Label label : new Label[]{nameLabel, typeLabel, sizeLabel, colorLabel, priceLabel,
                detailsLabel, dressLabel, quantityLabel, customerLabel, codeLabel, uploadLabel}) {
            if (label != null) {
                label.setText("");
            }
        }
    }

    /** Marks a field invalid and returns false, for chaining into {@code valid}. */
    private boolean error(Label label, String message) {
        label.setText(message);
        label.setStyle("-fx-text-fill: #b3261e;");
        return false;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
