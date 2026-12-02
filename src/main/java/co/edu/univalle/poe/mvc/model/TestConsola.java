package co.edu.univalle.poe.mvc.model;

public class TestConsola {
    public static void main(String[] args) {
        System.out.println("--- INICIANDO TEST DEL JUEGO ---");

        HangmanModel juego = new HangmanModel("java");

        System.out.println("Palabra al inicio: " + juego.obtenerPalabraOculta());

        // Simulamos que el jugador presiona la letra 'a'
        System.out.println("\n-- El jugador presiona 'a' --");
        System.out.println("Resultado: " + juego.probarLetra('a'));
        System.out.println("Palabra ahora: " + juego.obtenerPalabraOculta());

        // Simulamos que presiona la 'a' otra vez (no deberia restar intentos)
        System.out.println("\n-- El jugador presiona 'a' otra vez --");
        System.out.println("Resultado: " + juego.probarLetra('a'));

        // Simulamos que presiona una letra que no esta ('z')
        System.out.println("\n-- El jugador presiona 'z' --");
        System.out.println("Resultado: " + juego.probarLetra('z'));
        System.out.println("Intentos restantes: " + juego.getIntentosRestantes());
    }
}
