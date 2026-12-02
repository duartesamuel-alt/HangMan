package co.edu.univalle.poe.mvc.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

// Clase encargada de leer palabras y guardar el historial en archivos de texto
public class Record {
    private Path rutaPalabras;
    private Path rutaHistorial;
    private Estado estado;

    // Constructor por defecto con las rutas del proyecto
    public Record() {
        this.rutaPalabras = Path.of("src", "main", "resources", "palabras.txt");
        this.rutaHistorial = Path.of("src", "main", "resources", "historial.txt");
    }

    // Constructor con rutas personalizadas (util para pruebas)
    public Record(Path rutaPalabras, Path rutaHistorial) {
        this.rutaPalabras = rutaPalabras;
        this.rutaHistorial = rutaHistorial;
    }

    // Valida que el nombre tenga texto y no contenga comas
    public static boolean nombreValido(String nombre) {
        if (nombre == null) {
            return false;
        }
        String limpio = nombre.trim();
        return !limpio.isEmpty() && !limpio.contains(",");
    }

    // Guarda el resultado de la partida al final de historial.txt
    public Estado saveRecord(String nombre, String palabra, String resultado, int errores) {
        String linea = nombre + "," + palabra + "," + resultado + "," + errores;

        try (BufferedWriter writer = Files.newBufferedWriter(
                rutaHistorial,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            writer.write(linea);
            writer.newLine();
            estado = Estado.GUARDADO_OK;
        } catch (IOException e) {
            estado = Estado.GUARDADO_ERROR;
        }
        return estado;
    }

    // Lee las palabras de palabras.txt sin usar palabras de respaldo
    public List<String> cargarPalabras() {
        List<String> listaPalabras = new ArrayList<>();

        if (!Files.exists(rutaPalabras) || !Files.isReadable(rutaPalabras)) {
            estado = Estado.CARGADO_ERROR;
            return listaPalabras;
        }

        try (BufferedReader reader = Files.newBufferedReader(rutaPalabras, StandardCharsets.UTF_8)) {
            String linea = reader.readLine();
            while (linea != null) {
                String palabra = linea.trim();
                if (!palabra.isEmpty()) {
                    listaPalabras.add(palabra);
                }
                linea = reader.readLine();
            }
        } catch (IOException e) {
            estado = Estado.CARGADO_ERROR;
            return new ArrayList<>();
        }

        if (listaPalabras.isEmpty()) {
            estado = Estado.ARCHIVO_VACIO;
        } else {
            estado = Estado.CARGADO_OK;
        }
        return listaPalabras;
    }

    // Lee las partidas registradas en historial.txt
    public List<String> cargarHistorial() {
        List<String> historial = new ArrayList<>();

        if (!Files.exists(rutaHistorial)) {
            estado = Estado.ARCHIVO_NO_EXISTE;
            return historial;
        }

        try (BufferedReader reader = Files.newBufferedReader(rutaHistorial, StandardCharsets.UTF_8)) {
            String linea = reader.readLine();
            while (linea != null) {
                if (!linea.trim().isEmpty()) {
                    historial.add(linea);
                }
                linea = reader.readLine();
            }
            estado = historial.isEmpty() ? Estado.ARCHIVO_VACIO : Estado.CARGADO_OK;
        } catch (IOException e) {
            estado = Estado.CARGADO_ERROR;
            return new ArrayList<>();
        }
        return historial;
    }

    public Estado getEstado() {
        return estado;
    }
}
