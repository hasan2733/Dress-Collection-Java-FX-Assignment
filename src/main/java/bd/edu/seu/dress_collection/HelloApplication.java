package bd.edu.seu.dress_collection;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/** Entry point: opens the dress entry form, styled with {@code app.css}. */
public class HelloApplication extends Application {

    public static Stage stage;

    private static final double WIDTH = 920;
    private static final double HEIGHT = 640;

    @Override
    public void start(Stage stage) throws IOException {
        HelloApplication.stage = stage;
        stage.setTitle("Dress Collection Manager");
        stage.setMinWidth(760);
        stage.setMinHeight(560);
        stage.setScene(buildScene("form.fxml"));
        stage.show();
    }

    /** Switches the current window to another FXML scene, keeping its size. */
    public static void changeScene(String fxml) {
        try {
            double width = stage.getScene() != null ? stage.getScene().getWidth() : WIDTH;
            double height = stage.getScene() != null ? stage.getScene().getHeight() : HEIGHT;
            Scene scene = buildScene(fxml);
            stage.setScene(scene);
            stage.setWidth(Math.max(width, 760));
            stage.setHeight(Math.max(height, 560));
        } catch (IOException e) {
            System.err.println("Could not load scene: " + fxml);
            e.printStackTrace();
        }
    }

    private static Scene buildScene(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource(fxml));
        Scene scene = new Scene(loader.load(), WIDTH, HEIGHT);
        scene.getStylesheets().add(Objects.requireNonNull(
                HelloApplication.class.getResource("app.css")).toExternalForm());
        return scene;
    }

    public static void main(String[] args) {
        launch();
    }
}
