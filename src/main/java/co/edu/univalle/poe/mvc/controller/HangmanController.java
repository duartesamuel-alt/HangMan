package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.Estado;
import co.edu.univalle.poe.mvc.model.HangmanModel;
import co.edu.univalle.poe.mvc.model.Record;
import co.edu.univalle.poe.mvc.model.ResultadoJugada;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.List;
import java.util.Random;

// Controlador que conecta la vista FXML con el modelo del ahorcado y el historial
public class HangmanController {

    // Componentes del FXML
    @FXML
    private VBox panelPrincipal;
    @FXML
    private TextField txtNombre;
    @FXML
    private HBox hbCasillas;
    @FXML
    private Label lblEstado;
    @FXML
    private Label lblIntentos;
    @FXML
    private Label lblMensaje;
    @FXML
    private TextArea txtHistorial;

    // Objetos del modelo y variables de control
    private Record record = new Record();
    private HangmanModel juego;
    private Random random = new Random();
    private boolean partidaActiva = false;
    private String nombreJugador = "";

    public HangmanController() {
    }

    // Inicia una nueva partida validando nombre y cargando palabras.txt
    @FXML
    public void onNuevaPartida() {
        String nombre = txtNombre.getText().trim();

        // Validamos que el nombre tenga texto y no contenga comas
        if (nombre.isEmpty()) {
            lblEstado.setText("Escribe tu nombre primero.");
            lblMensaje.setText("El nombre del jugador no puede estar vacio.");
            return;
        }
        if (!Record.nombreValido(nombre)) {
            lblEstado.setText("Nombre invalido.");
            lblMensaje.setText("El nombre del jugador no puede tener comas (,).");
            return;
        }

        // Cargamos las palabras del archivo sin respaldo
        List<String> palabras = record.cargarPalabras();
        if (palabras.isEmpty()) {
            lblEstado.setText("No se pudo iniciar la partida.");
            mostrarMensaje(record.getEstado());
            return;
        }

        // Elegimos una palabra al azar y preparamos el modelo
        String palabraElegida = palabras.get(random.nextInt(palabras.size()));
        juego = new HangmanModel(palabraElegida);
        nombreJugador = nombre;
        partidaActiva = true;

        // Creamos una casilla (Label) por cada letra de la palabra
        crearCasillas(palabraElegida.length());
        lblEstado.setText("Pulsa una letra en el teclado");
        lblIntentos.setText("Intentos restantes: " + juego.getIntentosRestantes() + " de 6");
        lblMensaje.setText("Palabra de " + palabraElegida.length() + " letras.");
        ajustarVentana();

        // Quitamos el foco del campo de nombre para escuchar el teclado
        panelPrincipal.requestFocus();
    }

    // Procesa cada tecla presionada durante la partida
    @FXML
    public void onTeclaEscrita(KeyEvent event) {
        if (txtNombre.isFocused() || !partidaActiva || juego == null) {
            return;
        }

        String texto = event.getCharacter();
        if (texto == null || texto.isEmpty()) {
            return;
        }

        char tecla = texto.charAt(0);
        // Ignoramos teclas de control como Enter, Tab o Backspace
        if (Character.isISOControl(tecla)) {
            return;
        }

        // Enviamos la tecla al modelo y revisamos que ocurrio
        ResultadoJugada resultado = juego.probarLetra(tecla);

        switch (resultado) {
            case JUEGO_TERMINADO:
                return;
            case DATO_INVALIDO:
                lblMensaje.setText("Dato invalido: debes pulsar una letra.");
                return;
            case LETRA_REPETIDA:
                lblMensaje.setText("La letra " + Character.toUpperCase(tecla) + " ya fue probada.");
                return;
            case ACIERTO:
                int cantidad = juego.contarApariciones(tecla);
                String veces = (cantidad == 1) ? " vez." : " veces.";
                lblMensaje.setText("La letra " + Character.toUpperCase(tecla) + " aparece " + cantidad + veces);
                break;
            case FALLO:
                lblMensaje.setText("La letra " + Character.toUpperCase(tecla) + " no esta en la palabra.");
                break;
        }

        // Actualizamos las casillas y los intentos restantes
        actualizarCasillas(false);
        lblIntentos.setText("Intentos restantes: " + juego.getIntentosRestantes() + " de 6");

        // Si la partida termino mostramos el resultado y guardamos en historial.txt
        if (juego.isJuegoTerminado()) {
            finalizarPartida();
        }
    }

    // Muestra el historial de partidas leyendolo cada vez que se pulsa el boton
    @FXML
    public void onVerHistorial() {
        txtHistorial.setVisible(true);
        txtHistorial.setManaged(true);

        List<String> historial = record.cargarHistorial();
        Estado estadoCarga = record.getEstado();

        if (estadoCarga == Estado.CARGADO_ERROR) {
            txtHistorial.setText("Error: no se pudo leer el historial.");
        } else if (historial.isEmpty()) {
            txtHistorial.setText("No hay partidas guardadas.");
        } else {
            String texto = "";
            for (String linea : historial) {
                texto = texto + linea + "\n";
            }
            txtHistorial.setText(texto);
        }

        ajustarVentana();
        if (partidaActiva) {
            panelPrincipal.requestFocus();
        }
    }

    // Crea un Label por cada letra de la palabra secreta dentro de hbCasillas
    private void crearCasillas(int longitud) {
        hbCasillas.getChildren().clear();
        for (int i = 0; i < longitud; i++) {
            Label casilla = new Label("_");
            casilla.setMinWidth(24);
            casilla.setAlignment(Pos.CENTER);
            casilla.setFont(Font.font("System", FontWeight.BOLD, 20));
            hbCasillas.getChildren().add(casilla);
        }
    }

    // Actualiza las casillas con las letras adivinadas o revela toda la palabra
    private void actualizarCasillas(boolean revelarTodo) {
        String secreta = juego.getPalabraSecreta();
        for (int i = 0; i < secreta.length(); i++) {
            char letra = secreta.charAt(i);
            Label casilla = (Label) hbCasillas.getChildren().get(i);
            if (revelarTodo || juego.getLetrasAdivinadas().contains(letra)) {
                casilla.setText(String.valueOf(Character.toUpperCase(letra)));
            } else {
                casilla.setText("_");
            }
        }
    }

    // Cierra la partida, revela la palabra y guarda el registro
    private void finalizarPartida() {
        partidaActiva = false;
        String resultado = juego.isGano() ? "Victoria" : "Derrota";
        int errores = 6 - juego.getIntentosRestantes();

        lblEstado.setText(resultado);
        actualizarCasillas(true);

        if (juego.isGano()) {
            lblMensaje.setText("Adivinaste la palabra: " + juego.getPalabraSecreta().toUpperCase());
        } else {
            lblMensaje.setText("La palabra secreta era: " + juego.getPalabraSecreta().toUpperCase());
        }

        Estado estadoGuardado = record.saveRecord(nombreJugador, juego.getPalabraSecreta(), resultado, errores);
        if (estadoGuardado != Estado.GUARDADO_OK) {
            mostrarMensaje(estadoGuardado);
        }
    }

    // Muestra un mensaje segun el estado devuelto por Record
    private void mostrarMensaje(Estado estado) {
        if (estado == null) {
            return;
        }
        switch (estado) {
            case CARGADO_ERROR:
                lblMensaje.setText("Error: no se encontro o no se pudo leer palabras.txt.");
                break;
            case ARCHIVO_VACIO:
                lblMensaje.setText("Error: el archivo palabras.txt esta vacio.");
                break;
            case GUARDADO_ERROR:
                lblMensaje.setText("Error al guardar el historial. El resultado sigue visible.");
                break;
            case GUARDADO_OK:
                lblMensaje.setText("Partida guardada en el historial.");
                break;
            default:
                break;
        }
    }

    // Ajusta el tamano de la ventana al contenido visible
    private void ajustarVentana() {
        if (panelPrincipal.getScene() != null && panelPrincipal.getScene().getWindow() instanceof Stage stage) {
            stage.sizeToScene();
        }
    }
}
