package com.example.euterpediscos;

import com.example.euterpediscos.Controllers.SceneManager;
import com.example.euterpediscos.Negocio.Fachada;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {

        Fachada.getInstance();


        SceneManager.setStage(primaryStage);
        SceneManager sceneManager = SceneManager.getInstance();


        sceneManager.trocarParaLogin();


        primaryStage.show();
    }
}