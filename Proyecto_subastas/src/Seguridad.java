import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;

// Gestionará la generación y comprobación de contraseñas, además de las firmas digitales para las pujas
public class Seguridad {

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
            // "PBKDF2WithHmacSHA256" es un algoritmo de hash y protección de contraseñas
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder().encodeToString(hash);

        } finally {
            spec.clearPassword();
            Arrays.fill(password, '\0');
        }
    }

    // Comprobar si una contraseña coincide con el hash almacenado
    public static boolean verificarContrasena(String contrasena, String salt, String hashAlmacenado) throws GeneralSecurityException {

        String hashCalculado = generarHash(contrasena, salt);

        byte[] hash1 = Base64.getDecoder().decode(hashCalculado);
        byte[] hash2 = Base64.getDecoder().decode(hashAlmacenado);

        return MessageDigest.isEqual(hash1, hash2);
    }

    // Generar un par de claves RSA para las firmas digitales
    public static KeyPair generarParClaves() throws GeneralSecurityException {
        KeyPairGenerator generador = KeyPairGenerator.getInstance("RSA");
        generador.initialize(2048);
        return generador.generateKeyPair();
    }

    // Convertir la clave pública a Base64 para enviarla al servidor
    public static String convertirClavePublica(PublicKey clavePublica) {
        return Base64.getEncoder().encodeToString(clavePublica.getEncoded());
    }

    // Reconstruir la clave pública recibida del cliente
    public static PublicKey reconstruirClavePublica(String clavePublicaBase64) throws GeneralSecurityException {
        byte[] claveBytes = Base64.getDecoder().decode(clavePublicaBase64);

        X509EncodedKeySpec especificacion = new X509EncodedKeySpec(claveBytes);
        KeyFactory generador = KeyFactory.getInstance("RSA");

        return generador.generatePublic(especificacion);
    }

    // Firmar los datos de una puja utilizando la clave privada
    public static String firmar(String datos, PrivateKey clavePrivada) throws GeneralSecurityException {
        Signature firma = Signature.getInstance("SHA256withRSA");
        firma.initSign(clavePrivada);
        firma.update(datos.getBytes(StandardCharsets.UTF_8));

        return Base64.getEncoder().encodeToString(firma.sign());
    }

    // Comprobar la firma de una puja utilizando la clave pública
    public static boolean verificarFirma(String datos, String firmaBase64, PublicKey clavePublica)
            throws GeneralSecurityException {

        byte[] firmaBytes = Base64.getDecoder().decode(firmaBase64);

        Signature firma = Signature.getInstance("SHA256withRSA");
        firma.initVerify(clavePublica);
        firma.update(datos.getBytes(StandardCharsets.UTF_8));

        return firma.verify(firmaBytes);
    }
}