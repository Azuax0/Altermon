package entities;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import systems.*;

public class Altermon extends Application {

    @Override
    public void start(Stage stage) {
        stage.setWidth(1280);
        stage.setHeight(800);
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.setScene(MainMenu.createMainMenu(stage));
        stage.setTitle("Altermon — Les Échos du réseau");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
