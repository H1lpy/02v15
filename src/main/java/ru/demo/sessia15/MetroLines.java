package ru.demo.sessia15;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MetroLines extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("metro-view.fxml"));
        Scene scene = new Scene(loader.load(), 800, 400);
        stage.setTitle("Метро");
        stage.setScene(scene);
        stage.show();
    }
}
