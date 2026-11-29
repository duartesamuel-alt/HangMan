package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.HangmanModel;
import co.edu.univalle.poe.mvc.model.Record;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Random;

public class HangmanController {

    // Componentes del FXML
    @FXML
    private VBox panelPrincipal;
    @FXML
    private TextField txtNombre;
    @FXML
    private Label lblPalabra;
    @FXML
    private Label lblEstado;
    @FXML
    private Label lblIntentos;
    @FXML
    private TextArea txtHistorial;
    @FXML
    private ImageView ahorcadoImg;

    // Variables del juego
    private Record record = new Record();
    private HangmanModel juego;
    private Random random = new Random();
    private boolean partidaActiva = false;

    public HangmanController() {
    }

    // Inicia una nueva ronda
    @FXML
    public void onNuevaPartida() {
        ahorcadoImg.setVisible(false);
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            lblEstado.setText("Escribe tu nombre primero");
            return;
        }

        // Cargamos las palabras y elegimos una al azar
        List<String> palabras = record.cargarPalabras();
        String palabraElegida = palabras.get(random.nextInt(palabras.size()));

        // Creamos el juego con la palabra elegida
        juego = new HangmanModel(palabraElegida);
        partidaActiva = true;

        // Mostramos la palabra oculta con guiones usando el metodo del modelo
        lblPalabra.setText(juego.obtenerPalabraOculta());
        lblEstado.setText("Partida iniciada");
        lblIntentos.setText("Intentos restantes: 6 de 6");

        // Quitamos el foco del campo de texto para recibir las teclas
        panelPrincipal.requestFocus();
    }

    // Se ejecuta al teclear en cualquier parte de la ventana
    @FXML
    public void onTeclaEscrita(KeyEvent event) {
        // Si no hay juego activo o se esta escribiendo el nombre no hacemos nada
        if (!partidaActiva || juego.isJuegoTerminado() || txtNombre.isFocused()) {
            return;
        }

        if (event.getCharacter().isEmpty()) {
            return;
        }

        char letra = Character.toLowerCase(event.getCharacter().charAt(0));

        // Solo procesamos letras
        if (!Character.isLetter(letra)) {
            return;
        }

        // Probamos la letra en el modelo
        juego.probarLetra(letra);

        // Actualizamos la palabra oculta y los intentos
        lblPalabra.setText(juego.obtenerPalabraOculta());
        lblIntentos.setText("Intentos restantes: " + juego.getIntentosRestantes() + " de 6");

        // Si el juego termino guardamos el resultado
        if (juego.isJuegoTerminado()) {
            partidaActiva = false;
            int errores = 6 - juego.getIntentosRestantes();
            String resultado = juego.isGano() ? "GANO" : "PERDIO";

            record.saveRecord(txtNombre.getText().trim(), juego.getPalabraSecreta(), resultado, errores);

            if (juego.isGano()) {
                lblEstado.setText("¡Ganaste! La palabra era: " + juego.getPalabraSecreta());
            } else {
                lblEstado.setText("¡Perdiste! La palabra era: " + juego.getPalabraSecreta());
                lblPalabra.setText(juego.getPalabraSecreta());
            }
        }
    }

    // Muestra u oculta el historial de partidas
    @FXML
    public void onVerHistorial() {
        boolean visible = !txtHistorial.isVisible();
        txtHistorial.setVisible(visible);
        txtHistorial.setManaged(visible);

        if (visible) {
            List<String> historial = record.cargarHistorial();
            String texto = "";
            for (String linea : historial) {
                texto = texto + linea + "\n";
            }
            txtHistorial.setText(texto);
        }
    }
}
