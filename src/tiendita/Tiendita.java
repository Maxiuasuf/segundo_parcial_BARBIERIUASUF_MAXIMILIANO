
package tiendita;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Tiendita extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/views/vista.fxml"));
        stage.setScene(new Scene(root));
        stage.setTitle("Tiendita");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}