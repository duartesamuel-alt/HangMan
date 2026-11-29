package co.edu.univalle.poe.mvc;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HangmanApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Cargamos la vista del juego del ahorcado
        FXMLLoader fxmlLoader = new FXMLLoader(HangmanApplication.class.getResource("view/HangmanView.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 480, 420);

        // Configuramos el titulo y la ventana
        stage.setTitle("Juego del Ahorcado");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}
