package co.edu.univalle.poe.mvc.model;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class HangmanModelTest {

    // Prueba basica de adivinar palabra y victoria
    @Test
    public void testAdivinarPalabraVictoria() {
        HangmanModel juego = new HangmanModel("java");
        assertEquals(6, juego.getIntentosRestantes());
        assertFalse(juego.isJuegoTerminado());

        // Adivinamos las letras j, a, v
        juego.probarLetra('j');
        juego.probarLetra('a');
        juego.probarLetra('v');

        assertTrue(juego.isJuegoTerminado());
        assertTrue(juego.isGano());
        assertEquals(6, juego.getIntentosRestantes());
    }

    // Prueba de fallo y derrota al acabarse los intentos
    @Test
    public void testDerrotaSinIntentos() {
        HangmanModel juego = new HangmanModel("sol");
        juego.probarLetra('z');
        juego.probarLetra('x');
        juego.probarLetra('w');
        juego.probarLetra('q');
        juego.probarLetra('p');
        juego.probarLetra('m');

        assertEquals(0, juego.getIntentosRestantes());
        assertTrue(juego.isJuegoTerminado());
        assertFalse(juego.isGano());
    }

    // Prueba de que la carga de palabras y guardado de record funcionan
    @Test
    public void testRecordGuardarYCargar() {
        Record record = new Record();
        List<String> palabras = record.cargarPalabras();
        assertFalse(palabras.isEmpty(), "La lista de palabras no deberia estar vacia");

        Estado estado = record.saveRecord("Tester", "java", "GANO", 0);
        assertEquals(Estado.GUARDADO_OK, estado);

        List<String> historial = record.cargarHistorial();
        assertFalse(historial.isEmpty(), "El historial deberia tener al menos una entrada");
    }
}
