package bd.edu.seu.dress_collection;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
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
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.URL;
import java.sql.*;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class ListController implements Initializable , Drs {

    @FXML
    private Label avilablequantityLabel;

    @FXML
    private TableColumn<Dress, Boolean> boostedC;

    @FXML
    private Label boostingLabel;

    @FXML
    private Label codeLabel;

    @FXML
    private TableColumn<Dress, String> colorC;

    @FXML
    private Label colorLabel;

    @FXML
    private Label customerLabel;

    @FXML
    private Label dateLabel;

    @FXML
    private Label detailsLabel;

    @FXML
    private ImageView dressImage;

    @FXML
    private TableColumn<Dress, String> nameC;

    @FXML
    private Label nameLabel;

    @FXML
    private TableColumn<Dress, Number> priceC;

    @FXML
    private Label priceLabel;

    @FXML
    private TableColumn<Dress, String> purchaseC;

    @FXML
    private TableColumn<Dress,Number> quantityC;

    @FXML
    private Label quantityLabel;

    @FXML
    private TextField searchField;

    @FXML
    private Label sizeLabel;

    @FXML
    private Button deleteButton;

    @FXML
    private TableView<Dress> tableField;

    @FXML
    private TableColumn<Dress, String> typeC;

    @FXML
    private Label typeLabel;

    ObservableList<Dress> observableList = FXCollections.observableArrayList();
    ObservableList<Dress> filteredList = FXCollections.observableArrayList();

    @FXML
    public void backEvent(ActionEvent event) {
      HelloApplication.changeScene("form.fxml");
    }

    @FXML
    public void deleteEvent(ActionEvent event) {

    }

    @FXML
    public void editEvent(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setHeaderText(null);
        alert.setContentText("Feature is coming soon !");
        alert.showAndWait();
    }

    @FXML
    public void showEvent(ActionEvent event) {
      Dress selected = tableField.getSelectionModel().getSelectedItem();
      if (selected != null)
      {
          codeLabel.setText(selected.getDiscount());
          codeLabel.setStyle("-fx-text-fill: black");
      }
      else
      {
          codeLabel.setText("must select a row");
          codeLabel.setStyle("-fx-text-fill: red");
      }
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        deleteButton.setDisable(true);
        //loadData();
        loadDataFromDB();
        nameC.setCellValueFactory(c-> new SimpleStringProperty(c.getValue().getName()));
        typeC.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType()));
        colorC.setCellValueFactory(c-> new SimpleStringProperty(c.getValue().getColor()));
        priceC.setCellValueFactory(c-> new SimpleDoubleProperty(c.getValue().getPrice()));
        purchaseC.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getPurchaseDate()));
        quantityC.setCellValueFactory(c->new SimpleIntegerProperty(c.getValue().getQuantity()));
        boostedC.setCellValueFactory(c-> new SimpleBooleanProperty(c.getValue().isBoosted()));

        tableField.setItems(observableList);

        if(!observableList.isEmpty())
        {
            showDetails(observableList.get(observableList.size()-1));
        }

        tableField.getSelectionModel().selectedItemProperty().addListener((obs,old,val)->{
            if(val!=null)
                showDetails(val);
        });

        searchField.textProperty().addListener((obs,old,val)->{
            String search = val.toLowerCase().trim();
            if(search.isEmpty())
            {
                tableField.setItems(observableList);
            }
            else
            {
                filteredList.clear();
                for(Dress d: observableList)
                {
                    if(d.getName().toLowerCase().contains(search) ||
                     d.getType().toLowerCase().contains(search) ||
                      d.getColor().toLowerCase().contains(search)
                    || d.getCustomer().toLowerCase().contains(search))
                    {
                        filteredList.add(d);
                    }
                }
                tableField.setItems(filteredList);
            }
        });

        lambda();
    }

    public void lambda(){
        List<Dress> hoodies = observableList.stream().filter(d-> d.getType().equalsIgnoreCase("Hoodeie")).collect(Collectors.toList());
        System.out.println("Hoodie items : " + hoodies.size());

        OptionalDouble avgHoodie = observableList.stream().filter(d->d.getType().equalsIgnoreCase("Hoodie")).mapToDouble(Dress :: getPrice).average();
        avgHoodie.ifPresent(a -> System.out.printf("%.2f",a));

        int totalQty = observableList.stream().mapToInt(Dress::getQuantity).sum();
        System.out.println("Total available quantity " + totalQty);

        List<Dress> sorted = observableList.stream().sorted(Comparator.comparingDouble(Dress::getPrice).reversed()).limit(3).collect(Collectors.toList());
        System.out.println("Top 3 by price : ");
        sorted.forEach(d-> System.out.printf(" %s  - %.2f \n",d.getName(),d.getPrice()));

        List<Dress> expensive = observableList.stream().filter(d->d.getPrice() > 1000).collect(Collectors.toList());
        System.out.println("Price > 1000 count : "+ expensive.size());
    }

//    public void loadData()
//    {
//        observableList.clear();
//        try {
//            RandomAccessFile raf = new RandomAccessFile("dress.txt","r");
//            String line;
//            while ((line = raf.readLine()) != null)
//            {
//                String[] parts = line.split(",");
//                if(parts.length < 12 )
//                {
//                    System.out.println("Invalid Line Skip" + line);
//                    continue;
//                }
//                String name = parts[0];
//                String type = parts[1];
//                String size = parts[2];
//                String color = parts[3];
//                double price = Double.parseDouble(parts[4]);
//                String details = parts[5];
//                String date = parts[6];
//                int quantity = Integer.parseInt(parts[7]);
//                String discount = parts[8];
//                String customer = parts[9];
//                boolean boosted = Boolean.parseBoolean(parts[10]);
//                String imagePath = parts[11];
//
//                Dress d = new Dress(name,type,size,color,price,details,date,quantity,discount,customer,boosted,imagePath);
//                observableList.add(d);
//            }
//            raf.close();
//        }
//        catch (IOException e)
//        {
//            e.printStackTrace();
//        }
//    }

    private void loadDataFromDB() {
        observableList.clear();


        String sql = "SELECT * FROM dress";

        try  {
            Connection conn = ConnectionSingleton.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {

                String name       = rs.getString("name");
                String type       = rs.getString("type");
                String size       = rs.getString("size");
                String color      = rs.getString("color");
                double price      = rs.getDouble("price");
                String details    = rs.getString("details");
                String date       = rs.getDate("purchase_date").toString();
                int quantity      = rs.getInt("quantity");
                String discount   = rs.getString("discount_code");
                String customer   = rs.getString("customer_type");
                boolean boosted   = rs.getBoolean("boosted");
                String imagePath  = rs.getString("image_path");

                Dress d = new Dress(
                        name, type, size, color, price, details,
                        date, quantity, discount, customer, boosted, imagePath
                );
                observableList.add(d);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public void showDetails(Dress d)
    {
        nameLabel.setText(d.getName());
        typeLabel.setText(d.getType());
        sizeLabel.setText(d.getSize());
        codeLabel.setText(d.getColor());
        priceLabel.setText(String.format("%.2f",d.getPrice()) + " BDT");
        detailsLabel.setText(d.getDetails());
        dateLabel.setText(d.getPurchaseDate());
        quantityLabel.setText(String.valueOf(d.getQuantity()));
        codeLabel.setText("*********");
        codeLabel.setStyle("-fx-text-fill: black");
        colorLabel.setText(d.getColor());
        customerLabel.setText(d.getCustomer());
        boostingLabel.setText(d.isBoosted() ? "Enabled" : "Disabled");

        if (d.getQuantity() < 10)
        {
            quantityLabel.setStyle("-fx-text-fill: red");
            avilablequantityLabel.setStyle("-fx-text-fill: red");
        }
        else
        {
            quantityLabel.setStyle("-fx-text-fill: black");
            avilablequantityLabel.setStyle("-fx-text-fill: black");
        }

        String imagePath = d.getImagePath();

        System.out.println("Image Path " + imagePath);

        if(imagePath == null || imagePath.isEmpty())
        {
            dressImage.setImage(null);
            return;
        }
        if(imagePath.startsWith("file:/"))
        {
            imagePath = imagePath.substring(5);
        }



        File file = new File(imagePath);

        if(file.exists())
        {
            dressImage.setImage(new Image(file.toURI().toString()));
        }
        else
        {
            dressImage.setImage(null);
            System.out.println("Image not Found at: " + imagePath);
        }
    }
}
