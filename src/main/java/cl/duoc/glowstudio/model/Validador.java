package cl.duoc.glowstudio.model;

import cl.duoc.glowstudio.exception.ValidacionException;

public final class Validador {

    private Validador(){
        //no se crea objetos en esta clase, solo usan metodos.
    }

    public static String texto(String campo, String valor, int largoMaximo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException(campo + ": no puede estar vacío.");
        }
        String limpio = valor.trim();
        if (limpio.length() > largoMaximo) {
            throw new ValidacionException(campo + ": máximo " + largoMaximo + "caracteres.");
        }
        return limpio;
    }

    public static int rango(String campo, int valor, int minimo, int maximo) {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException(
                    campo + ": debe estar entre " + minimo + "y" + maximo + ".");
        }
        return valor;
    }

    public static int rango (String campo, String textoIngresado, int minimo, int maximo) {
        String limpio = texto (campo, textoIngresado, 10);
        try{
            return rango(campo, Integer.parseInt(limpio), minimo, maximo);
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + ": debe ser un número entero.");
        }
    }
    public static String formato(String campo, String valor, String regex, String ejemplo) {
        String limpio = texto(campo, valor, 80);
        if (!limpio.matches(regex)) {
            throw new ValidacionException(
                    campo + ": formato inválido. Ejemplo válido: " + ejemplo + ".");
        }
        return limpio;
    }

    public static <T> T seleccion(String campo, T valor) {
        if (valor == null) {
            throw new ValidacionException(campo + ": debe seleccionar una opción.");
        }
        return valor;
    }
}
