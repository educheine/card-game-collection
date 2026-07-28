package com.cardgames.ui;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Swaps the root content on the single primary Stage and keeps the shared stylesheet applied. */
public final class SceneManager {

    private static Stage primaryStage;
    private static Scene scene;

    private SceneManager() {
    }

    public static void init(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Card Game Collection");
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
    }

    public static Stage getStage() {
        return primaryStage;
    }

    public static void setRoot(Parent root) {
        setRoot(root, 960, 640);
    }

    public static void setRoot(Parent root, double width, double height) {
        if (scene == null) {
            scene = new Scene(root, width, height);
            scene.getStylesheets().add(SceneManager.class.getResource("/com/cardgames/styles.css").toExternalForm());
            primaryStage.setScene(scene);
        } else {
            scene.setRoot(root);
        }
        primaryStage.show();
    }
}
