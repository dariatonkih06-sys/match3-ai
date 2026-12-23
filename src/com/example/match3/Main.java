package com.example.match3;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Три в ряд");
        primaryStage.setResizable(true);

        MainMenu mainMenu = new MainMenu(primaryStage);
        mainMenu.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}