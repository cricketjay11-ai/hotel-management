package hotel;

import hotel.ui.LoginDialog;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        new LoginDialog().show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
