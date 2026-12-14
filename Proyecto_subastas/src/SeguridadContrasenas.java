import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

// Gestionará la generación y comprobación de contraseñas
public class SeguridadContrasenas {

    private static final int ITERACIONES = 600000;
    private static final int LONGITUD_HASH = 256;
    private static final int LONGITUD_SALT = 16;

    // Generar un salt aleatorio para cada usuario
    public static String generarSalt() {

        byte[] salt = new byte[LONGITUD_SALT];
        new SecureRandom().nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    // Generar el hash de una contraseña utilizando su salt
    public static String generarHash(String contrasena, String saltBase64) throws GeneralSecurityException {

        byte[] salt = Base64.getDecoder().decode(saltBase64);
        char[] password = contrasena.toCharArray();

        PBEKeySpec spec = new PBEKeySpec(
                password,
                salt,
                ITERACIONES,
                LONGITUD_HASH
        );

        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder().encodeToString(hash);

        } finally {
            spec.clearPassword();
            java.util.Arrays.fill(password, '\0');
        }
    }

    // Comprobar si una contraseña coincide con el hash almacenado
    public static boolean verificarContrasena(String contrasena, String salt, String hashAlmacenado) throws GeneralSecurityException {

        String hashCalculado = generarHash(contrasena, salt);

        byte[] hash1 = Base64.getDecoder().decode(hashCalculado);
        byte[] hash2 = Base64.getDecoder().decode(hashAlmacenado);

        return MessageDigest.isEqual(hash1, hash2);
    }
}