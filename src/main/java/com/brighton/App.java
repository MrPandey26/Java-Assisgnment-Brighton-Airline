package com.brighton;

//import com.brighton.views.LoginView;

import com.brighton.MainShell;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class App extends Application {
    public void start(Stage stage) {
//        Scene scene = new Scene(new LoginView(), 1280, 800);
        Scene scene = new Scene(new MainShell(), 1280, 800);
        scene.getStylesheets().add(
                getClass().getResource("/styles/app.css").toExternalForm());
        stage.setTitle("Brighton Airline - Flight Timetabling");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}