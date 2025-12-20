package bd.edu.seu.dress_collection;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;



public class FormController implements Initializable {
    @FXML
    private ComboBox<String> sizeField;

    @FXML
    private CheckBox boostingField;

    @FXML
    private PasswordField codeField;

    @FXML
    private Label codeLabel;

    @FXML
    private ColorPicker colorField;

    @FXML
    private Label colorLabel;

    @FXML
    private Label customerLabel;

    @FXML
    private ToggleGroup customerToggle;

    @FXML
    private DatePicker dateField;

    @FXML
    private TextArea detailsField;

    @FXML
    private Label detailsLabel;

    @FXML
    private Label dressLabel;

    @FXML
    private TextField nameField;

    @FXML
    private Label nameLabel;

    @FXML
    private Slider priceField;

    @FXML
    private Label priceLabel;

    @FXML
    private Spinner<Integer> quantityField;

    @FXML
    private Label quantityLabel;

    @FXML
    private Label sizeLabel;

    @FXML
    private ChoiceBox<String> typeField;

    @FXML
    private Label typeLabel;

    @FXML
    private ImageView uploadField;

    @FXML
    private Label uploadLabel;

    private String imagePath = "";

    @FXML
    public void saveEvent(ActionEvent event) {
        String name = nameField.getText().trim();
        String type = typeField.getValue();
        String size = sizeField.getValue();
        String color = "";
        if(colorField.getValue() != null)
        {
            int r = (int) (colorField.getValue().getRed()*255);
            int g = (int) (colorField.getValue().getGreen()*255);
            int b = (int) (colorField.getValue().getBlue()*255);
            color = String.format("#%02X%02X%02X",r,g,b);
        }
        double price = priceField.getValue();
        String details = detailsField.getText().trim();

        LocalDate selectedDate = dateField.getValue();
        String date = "";
        if(selectedDate!=null)
        {
            date = selectedDate.toString();
        }
        int quantity = quantityField.getValue();
        String discount = codeField.getText().trim();
        RadioButton rb = (RadioButton) customerToggle.getSelectedToggle();
        String customer ="" ;
        if(rb!=null)
        {
            customer = rb.getText();
        }
        boolean boosted = boostingField.isSelected();

        if(uploadField.getImage()!=null)
        {
            imagePath = uploadField.getImage().getUrl();
        }

        boolean valid = true;

        if(name.isEmpty())
        {
            nameLabel.setText("Dress name is required.");
            nameLabel.setStyle("-fx-text-fill: red;");
            valid = false;
        }
        if(type == null)
        {
            typeLabel.setText("Dress type is required.");
            typeLabel.setStyle("-fx-text-fill: red;");
            valid = false;
        }
        if(size == null)
        {
            sizeLabel.setText("Available size is required.");
            sizeLabel.setStyle("-fx-text-fill: red;");
            valid = false;
        }
        if(color.isEmpty())
        {
            colorLabel.setText("Dress color is required.");
            colorLabel.setStyle("-fx-text-fill: red;");
            valid = false;
        }
        else
        {
            if(color.equalsIgnoreCase("#000000") || color.equalsIgnoreCase("#FFFFFF"))
            {
                if(color.charAt(1) == '0')
                {
                    color = "Black";
                }
                else
                {
                    color = "White";
                }
            }
            else
            {
                colorLabel.setText("Color must be black and white");
                colorLabel.setStyle("-fx-text-fill: red;");
                valid = false;
            }
        }
        if(price<500)
        {
            priceLabel.setText("Price can't be less than 500. ");
            priceLabel.setStyle("-fx-text-fill: red;");
            valid = false;
        }
        if(details.length()>50)
        {
            detailsLabel.setText("Only 50 characters is allowed");
            detailsLabel.setStyle("-fx-text-fill: red;");
            valid = false;
        }
        if(date.isEmpty())
        {
            dressLabel.setText("Purchase date is required");
            dressLabel.setStyle("-fx-text-fill: red;");
            valid = false;
        }
        else
        {
            LocalDate today = LocalDate.now();
            if(selectedDate!=null)
            {
                if(selectedDate.isAfter(today))
                {
                    dressLabel.setText("Date can't be future date.");
                    dressLabel.setStyle("-fx-text-fill: red;");
                    valid = false;
                }
            }
        }
        if(quantity<0)
        {
            quantityLabel.setText("Quantity can't be less than zero");
            quantityLabel.setStyle("-fx-text-fill: red;");
            valid = false;
        }

        if(customer.isEmpty())
        {
            customerLabel.setText("Targeted customer is required.");
            customerLabel.setStyle("-fx-text-fill: red;");
            valid = false;
        }
        if(discount.isEmpty())
        {
            codeLabel.setText("Discount can not be empty");
            codeLabel.setStyle("-fx-text-fill: red;");
            valid = false;
        }
        else
        {
            boolean exit = false;
            try {
                RandomAccessFile raf = new RandomAccessFile("dress.txt","r");
                try {
                    String line;
                    while ((line = raf.readLine()) != null) {
                        String[] parts = line.split(",");
                        if (parts.length >= 12) {
                            String existing = parts[8];
                            if (existing.equalsIgnoreCase(discount)) {
                                exit = true;
                                break;
                            }
                        }
                    }
                }
                finally {
                    raf.close();
                }
            }
            catch (IOException e)
            {
                e.printStackTrace();
            }
            if(exit)
            {
                codeLabel.setText("Same code already exit");
                codeLabel.setStyle("-fx-text-fill: red;");
                valid = false;
            }
        }
        if( imagePath == null||imagePath.isEmpty())
        {
            uploadLabel.setText("Picture is required!");
            uploadLabel.setStyle("-fx-text-fill: red;");
            valid = false;
        }

        if(!valid)
        {
            return;
        }
        //if(color.charAt())
        String record  = name + ","+type+","+size+","+color+","+price
                +","+details+","+date+","+quantity+","+discount+","
                +customer+","+boosted+","+imagePath+"\n";
        try {
            Connection connection = ConnectionSingleton.getConnection();
            String sql = "INSERT INTO dress(name,type,size,color,price,details,purchase_date,quantity,discount_code,customer_type,boosted,image_path) " +
                    "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1,name);
            preparedStatement.setString(2,type);
            preparedStatement.setString(3,size);
            preparedStatement.setString(4,color);
            preparedStatement.setDouble(5,price);
            preparedStatement.setString(6,details);
            preparedStatement.setDate(7,java.sql.Date.valueOf(selectedDate));
            preparedStatement.setInt(8,quantity);
            preparedStatement.setString(9,discount);
            preparedStatement.setString(10,customer);
            preparedStatement.setBoolean(11,boosted);
            preparedStatement.setString(12,imagePath);

            preparedStatement.execute();

        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        Alert ok = new Alert(Alert.AlertType.INFORMATION);
        ok.setTitle("Info");
        ok.setContentText("Dress saved successfully");
        ok.showAndWait();
        HelloApplication.changeScene("list.fxml");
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
               "Image Files","*.png","*.jpg","*.jpeg"));
       File slectedfile = fileChooser.showOpenDialog(HelloApplication.stage);

       if(slectedfile!=null)
       {
           imagePath = slectedfile.getAbsolutePath();
           uploadField.setImage(new Image(slectedfile.toURI().toString()));
           uploadLabel.setText("");
       }
       else
       {
           uploadLabel.setText("No file selected");
       }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        ObservableList<String> ob1 = FXCollections.observableArrayList();
        ob1.add("Hoddie");
        ob1.add("Sweater");
        ob1.add("Cap");
        ob1.add("Shirt");
        ob1.add("Pant");
        ob1.add("Shari");
        typeField.setItems(ob1);
        ObservableList<String> ob2 = FXCollections.observableArrayList();
        ob2.add("Small");
        ob2.add("Medium");
        ob2.add("Large");
        sizeField.setItems(ob2);
        SpinnerValueFactory<Integer> valueFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(-10,500);
        valueFactory.setValue(1);
        quantityField.setValueFactory(valueFactory);
    }
}
