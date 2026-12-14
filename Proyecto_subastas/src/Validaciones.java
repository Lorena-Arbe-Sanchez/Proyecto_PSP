import Clases.Usuario;

import java.util.regex.Pattern;

public class Validaciones {

    public static String validarUsuario(Usuario usuario) {

        if (usuario == null) {
            return "El usuario no puede ser nulo.\n";
        }

        String cadenaMensajeError = "";

        cadenaMensajeError = validarTexto(usuario.getNombre(), "nombre", cadenaMensajeError);
        cadenaMensajeError = validarTexto(usuario.getApellido1(), "primer apellido", cadenaMensajeError);
        cadenaMensajeError = validarTexto(usuario.getApellido2(), "segundo apellido", cadenaMensajeError);
        cadenaMensajeError = validarEdad(usuario.getEdad(), cadenaMensajeError);
        cadenaMensajeError = validarEmail(usuario.getEmail(), cadenaMensajeError);
        cadenaMensajeError = validarUsername(usuario.getUsuario(), cadenaMensajeError);
        cadenaMensajeError = validarContrasena(usuario.getContrasena(), cadenaMensajeError);

        return cadenaMensajeError;
    }

    private static String validarTexto(String valor, String nombreTexto, String cadenaMensajeError) {

        Pattern patronTexto = Pattern.compile("^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ]{2,30}( [A-Za-zÁÉÍÓÚÜÑáéíóúüñ]{1,30})*$");

        if (valor == null || valor.isBlank()) {
            cadenaMensajeError += "El " + nombreTexto + " no puede estar vacío.\n";
        } else if (!valor.matches(patronTexto.pattern())) {
            cadenaMensajeError += "El " + nombreTexto + " debe estar formado por caracteres de texto y ser válido.\n";
        }

        return cadenaMensajeError;
    }

    private static String validarEdad(int valor, String cadenaMensajeError) {

        if (valor < 18 || valor > 100) {
            cadenaMensajeError += "La edad debe estar entre 18 y 100 años.\n";
        }

        return cadenaMensajeError;
    }

    private static String validarEmail(String valor, String cadenaMensajeError) {

        Pattern patronEmail = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.(com|es)$");

        if (valor == null || valor.isBlank()) {
            cadenaMensajeError += "El email no puede estar vacío.\n";
        } else if (!valor.matches(patronEmail.pattern())) {
            cadenaMensajeError += "El email debe ser correcto.\n";
        }

        return cadenaMensajeError;
    }

    private static String validarUsername(String valor, String cadenaMensajeError) {

        Pattern patronUsername = Pattern.compile("^[A-Za-z0-9_]{4,20}$");

        if (valor == null || valor.isBlank()) {
            cadenaMensajeError += "El nombre de usuario no puede estar vacío.\n";
        } else if (!valor.matches(patronUsername.pattern())) {
            cadenaMensajeError += "El nombre de usuario debe tener entre 4 y 20 caracteres alfanuméricos o guiones bajos.\n";
        }

        return cadenaMensajeError;
    }

    private static String validarContrasena(String valor, String cadenaMensajeError) {

        // Comprobar las especificaciones una a una, para evitar utilizar un patrón más complejo
        Pattern patronMayuscula = Pattern.compile(".*[A-Z].*");
        Pattern patronMinuscula = Pattern.compile(".*[a-z].*");
        Pattern patronNumero = Pattern.compile(".*[0-9].*");
        Pattern patronEspecial = Pattern.compile(".*[!@#$%^&+=].*");
        Pattern patronLongitud = Pattern.compile(".{8,}");

        if (valor == null || valor.isBlank()) {
            cadenaMensajeError += "La contraseña no puede estar vacía.\n";
        } else if (!valor.matches(patronMayuscula.pattern()) ||
                !valor.matches(patronMinuscula.pattern()) ||
                !valor.matches(patronNumero.pattern()) ||
                !valor.matches(patronEspecial.pattern()) ||
                !valor.matches(patronLongitud.pattern())) {
            cadenaMensajeError += "La contraseña debe tener al menos 8 caracteres, 1 mayúscula, 1 minúscula, 1 número y 1 carácter especial.\n";
        }

        return cadenaMensajeError;
    }

    // Validar cada dato individualmente desde el cliente

    public static String validarNombre(String valor) {
        return validarTexto(valor, "nombre", "");
    }

    public static String validarApellido1(String valor) {
        return validarTexto(valor, "primer apellido", "");
    }

    public static String validarApellido2(String valor) {
        return validarTexto(valor, "segundo apellido", "");
    }

    public static String validarEdad(int valor) {
        return validarEdad(valor, "");
    }

    public static String validarEmail(String valor) {
        return validarEmail(valor, "");
    }

    public static String validarUsername(String valor) {
        return validarUsername(valor, "");
    }

    public static String validarContrasena(String valor) {
        return validarContrasena(valor, "");
    }
}