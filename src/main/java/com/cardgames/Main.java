package com.cardgames;

import com.cardgames.db.DatabaseManager;
import com.cardgames.ui.LoginView;
import com.cardgames.ui.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        DatabaseManager.getInstance();
        SceneManager.init(primaryStage);
        LoginView.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
