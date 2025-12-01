package entities;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import systems.*;

public class Altermon extends Application {

    @Override
    public void start(Stage stage) {
        stage.setScene(MainMenu.createMainMenu(stage));
        stage.setTitle("Altermon");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
