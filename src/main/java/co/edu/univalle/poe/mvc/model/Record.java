package co.edu.univalle.poe.mvc.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Record {
    private static final Path RUTA_PALABRAS = Path.of("src", "main", "resources", "palabras.txt");
    private static final Path RUTA_HISTORIAL = Path.of("src", "main", "resources", "historial.txt");
    private BufferedWriter writer;
    private BufferedReader reader;

    private Estado estado;

    // Guarda el resultado de la partida en historial.txt
    public Estado saveRecord(String nombre, String palabra, String resultado, int errores) {
        String linea = nombre + "," + palabra + "," + resultado + "," + errores;

        try {
            writer = Files.newBufferedWriter(RUTA_HISTORIAL, StandardCharsets.UTF_8, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
            writer.write(linea);
            writer.newLine();
            writer.close();
            estado = Estado.GUARDADO_OK;
        } catch (IOException e) {
            estado = Estado.GUARDADO_ERROR;
        }
        return estado;
    }

    // Lee las palabras del archivo palabras.txt
    public List<String> cargarPalabras() {
        List<String> listaPalabras = new ArrayList<>();
        try {
            reader = Files.newBufferedReader(RUTA_PALABRAS);
            String linea = reader.readLine();

            while (linea != null) {
                listaPalabras.add(linea);
                linea = reader.readLine();
            }
            reader.close();
        } catch (IOException e) {
            // Si no carga el archivo, metemos palabras de respaldo
            listaPalabras.add("java");
            listaPalabras.add("computador");
            listaPalabras.add("univalle");
        }
        return listaPalabras;
    }

    // Lee las partidas registradas en historial.txt
    public List<String> cargarHistorial() {
        List<String> historial = new ArrayList<>();
        try {
            reader = Files.newBufferedReader(RUTA_HISTORIAL);
            String linea = reader.readLine();

            while (linea != null) {
                historial.add(linea);
                linea = reader.readLine();
            }
            reader.close();
        } catch (IOException e) {
            // Si el archivo todavia no existe no pasa nada
        }
        return historial;
    }
}
