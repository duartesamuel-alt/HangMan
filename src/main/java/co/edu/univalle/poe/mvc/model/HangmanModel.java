package co.edu.univalle.poe.mvc.model;

import java.util.HashSet;
import java.util.Set;

// Modelo con la logica de una partida de ahorcado
public class HangmanModel {
    private String palabraSecreta;
    private Set<Character> letrasAdivinadas;
    private int intentosRestantes;
    private boolean juegoTerminado;
    private boolean gano;

    // Constructor que inicia la partida con 6 intentos
    public HangmanModel(String palabraSecreta) {
        this.palabraSecreta = palabraSecreta.toLowerCase();
        this.letrasAdivinadas = new HashSet<>();
        this.intentosRestantes = 6;
        this.juegoTerminado = false;
        this.gano = false;
    }

    // Procesa una letra y devuelve el resultado de la jugada
    public ResultadoJugada probarLetra(char letra) {
        // Si la partida ya termino no procesamos mas letras
        if (juegoTerminado) {
            return ResultadoJugada.JUEGO_TERMINADO;
        }

        letra = Character.toLowerCase(letra);

        // Validamos que el caracter sea una letra
        if (!Character.isLetter(letra)) {
            return ResultadoJugada.DATO_INVALIDO;
        }

        // Si la letra ya se habia probado, conservamos los intentos
        if (letrasAdivinadas.contains(letra)) {
            return ResultadoJugada.LETRA_REPETIDA;
        }

        // Guardamos la letra probada
        letrasAdivinadas.add(letra);

        // Si la letra no esta en la palabra descontamos un intento
        if (palabraSecreta.indexOf(letra) < 0) {
            intentosRestantes--;
            verificarEstadoJuego();
            return ResultadoJugada.FALLO;
        }

        verificarEstadoJuego();
        return ResultadoJugada.ACIERTO;
    }

    // Cuenta cuantas veces aparece una letra en la palabra secreta
    public int contarApariciones(char letra) {
        letra = Character.toLowerCase(letra);
        int contador = 0;
        for (int i = 0; i < palabraSecreta.length(); i++) {
            if (palabraSecreta.charAt(i) == letra) {
                contador++;
            }
        }
        return contador;
    }

    public int getIntentosRestantes() {
        return intentosRestantes;
    }

    public boolean isJuegoTerminado() {
        return juegoTerminado;
    }

    public boolean isGano() {
        return gano;
    }

    public String getPalabraSecreta() {
        return palabraSecreta;
    }

    public Set<Character> getLetrasAdivinadas() {
        return letrasAdivinadas;
    }

    // Devuelve la palabra oculta con guiones bajos y espacios
    public String obtenerPalabraOculta() {
        String resultado = "";
        for (int i = 0; i < palabraSecreta.length(); i++) {
            char letraActual = palabraSecreta.charAt(i);
            if (letrasAdivinadas.contains(letraActual)) {
                resultado = resultado + letraActual + " ";
            } else {
                resultado = resultado + "_ ";
            }
        }
        return resultado;
    }

    // Revisa si el jugador gano o perdio la partida
    private void verificarEstadoJuego() {
        if (intentosRestantes <= 0) {
            juegoTerminado = true;
            gano = false;
            return;
        }

        String palabraOculta = obtenerPalabraOculta().replace(" ", "");
        if (palabraOculta.equals(palabraSecreta)) {
            juegoTerminado = true;
            gano = true;
        }
    }
}
