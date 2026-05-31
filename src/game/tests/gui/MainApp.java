package game.tests.gui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        MainMenuController menuController = new MainMenuController(primaryStage);
        
        // Ensure the game terminates completely when the window is closed
        primaryStage.setOnCloseRequest(event -> {
            Platform.exit();
            System.exit(0);
        });

        // Start with the splash screen
        menuController.showSplashScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}