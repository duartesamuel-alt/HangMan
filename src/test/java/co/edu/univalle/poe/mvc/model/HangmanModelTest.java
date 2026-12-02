package co.edu.univalle.poe.mvc.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class HangmanModelTest {

    // Carpeta temporal inyectada por JUnit 5
    @TempDir
    Path tempDir;

    // Prueba basica de adivinar palabra y que no cambie despues de ganar
    @Test
    public void testAdivinarPalabraVictoria() {
        HangmanModel juego = new HangmanModel("java");
        assertEquals(6, juego.getIntentosRestantes());
        assertFalse(juego.isJuegoTerminado());

        assertEquals(ResultadoJugada.ACIERTO, juego.probarLetra('j'));
        assertEquals(ResultadoJugada.ACIERTO, juego.probarLetra('a'));
        assertEquals(2, juego.contarApariciones('a'));
        assertEquals(ResultadoJugada.ACIERTO, juego.probarLetra('v'));

        assertTrue(juego.isJuegoTerminado());
        assertTrue(juego.isGano());
        assertEquals(6, juego.getIntentosRestantes());

        // Probar otra letra despues de terminar no debe restar intentos
        assertEquals(ResultadoJugada.JUEGO_TERMINADO, juego.probarLetra('z'));
        assertEquals(6, juego.getIntentosRestantes());
    }

    // Prueba de fallo y derrota al acabarse los intentos
    @Test
    public void testDerrotaSinIntentos() {
        HangmanModel juego = new HangmanModel("sol");
        assertEquals(ResultadoJugada.FALLO, juego.probarLetra('z'));
        assertEquals(ResultadoJugada.FALLO, juego.probarLetra('x'));
        assertEquals(ResultadoJugada.FALLO, juego.probarLetra('w'));
        assertEquals(ResultadoJugada.FALLO, juego.probarLetra('q'));
        assertEquals(ResultadoJugada.FALLO, juego.probarLetra('p'));
        assertEquals(ResultadoJugada.FALLO, juego.probarLetra('m'));

        assertEquals(0, juego.getIntentosRestantes());
        assertTrue(juego.isJuegoTerminado());
        assertFalse(juego.isGano());
        assertEquals(ResultadoJugada.JUEGO_TERMINADO, juego.probarLetra('s'));
    }

    // Prueba letra repetida y dato invalido sin descontar intentos
    @Test
    public void testLetraRepetidaYInvalida() {
        HangmanModel juego = new HangmanModel("palabra");
        assertEquals(ResultadoJugada.ACIERTO, juego.probarLetra('a'));
        assertEquals(3, juego.contarApariciones('a'));
        assertEquals(ResultadoJugada.LETRA_REPETIDA, juego.probarLetra('a'));
        assertEquals(ResultadoJugada.DATO_INVALIDO, juego.probarLetra('5'));
        assertEquals(ResultadoJugada.DATO_INVALIDO, juego.probarLetra(','));
        assertEquals(6, juego.getIntentosRestantes());
    }

    // Prueba de carga de palabras y guardado de historial usando carpeta temporal
    @Test
    public void testRecordGuardarYCargar() throws IOException {
        boolean creadaManualmente = (tempDir == null);
        Path carpeta = creadaManualmente ? Files.createTempDirectory("hangman-test") : tempDir;

        try {
            Path palabrasPath = carpeta.resolve("palabras.txt");
            Path historialPath = carpeta.resolve("historial.txt");
            Files.writeString(palabrasPath, "java\nunivalle\n");

            Record record = new Record(palabrasPath, historialPath);

            List<String> palabras = record.cargarPalabras();
            assertEquals(Estado.CARGADO_OK, record.getEstado());
            assertEquals(2, palabras.size());

            Estado estado = record.saveRecord("Tester", "java", "Victoria", 0);
            assertEquals(Estado.GUARDADO_OK, estado);

            List<String> historial = record.cargarHistorial();
            assertEquals(Estado.CARGADO_OK, record.getEstado());
            assertEquals(1, historial.size());
            assertEquals("Tester,java,Victoria,0", historial.get(0));
        } finally {
            if (creadaManualmente) {
                borrarCarpeta(carpeta);
            }
        }
    }

    // Prueba archivos faltantes, vacios, error al guardar y validacion de nombre
    @Test
    public void testRecordErroresYValidacionNombre() throws IOException {
        boolean creadaManualmente = (tempDir == null);
        Path carpeta = creadaManualmente ? Files.createTempDirectory("hangman-test") : tempDir;

        try {
            Path palabrasFaltante = carpeta.resolve("no_existe.txt");
            Path historialFaltante = carpeta.resolve("historial_no_existe.txt");

            Record recordFaltante = new Record(palabrasFaltante, historialFaltante);
            assertTrue(recordFaltante.cargarPalabras().isEmpty());
            assertEquals(Estado.CARGADO_ERROR, recordFaltante.getEstado());

            assertTrue(recordFaltante.cargarHistorial().isEmpty());
            assertEquals(Estado.ARCHIVO_NO_EXISTE, recordFaltante.getEstado());

            // Archivo de palabras vacio
            Path palabrasVacio = carpeta.resolve("vacio.txt");
            Files.writeString(palabrasVacio, "   \n");
            Record recordVacio = new Record(palabrasVacio, historialFaltante);
            assertTrue(recordVacio.cargarPalabras().isEmpty());
            assertEquals(Estado.ARCHIVO_VACIO, recordVacio.getEstado());

            // Error al guardar cuando la ruta apunta a un directorio
            Record recordErrorGuardado = new Record(palabrasVacio, carpeta);
            assertEquals(Estado.GUARDADO_ERROR, recordErrorGuardado.saveRecord("Sara", "java", "Victoria", 1));

            // Validacion de nombres
            assertTrue(Record.nombreValido("Sara"));
            assertFalse(Record.nombreValido(""));
            assertFalse(Record.nombreValido("   "));
            assertFalse(Record.nombreValido("Sa,ra"));
        } finally {
            if (creadaManualmente) {
                borrarCarpeta(carpeta);
            }
        }
    }

    // Borra la carpeta temporal si la prueba la creo manualmente
    private void borrarCarpeta(Path carpeta) throws IOException {
        try (Stream<Path> walk = Files.walk(carpeta)) {
            walk.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                }
            });
        }
    }
}
