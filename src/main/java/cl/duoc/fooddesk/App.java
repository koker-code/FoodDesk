package cl.duoc.fooddesk;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    public App() {
    }

    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene((Parent)loader.load());
        stage.setTitle("FoodDesk — Sistema de gestión para locales de comida");
        stage.setScene(scene);
        stage.show();
    }
}
