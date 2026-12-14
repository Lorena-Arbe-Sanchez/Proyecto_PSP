import Clases.Articulo;
import Clases.Puja;
import Clases.Usuario;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.Socket;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

// Abrirá el servidor y aceptará conexiones.

public class Servidor {

    private static final Logger logger = Logger.getLogger(Servidor.class.getName());

    public static void main(String[] args) throws IOException {

        // Crear Base de Datos local

        // ArrayList para guardar los usuarios
        ArrayList<Usuario> listaUsuarios = new ArrayList<>();

        FileHandler fh = null;

        try {

            // Abrir el fichero de auditoría sin borrar los registros anteriores
            fh = new FileHandler("auditoria_pujas.log", true);
            fh.setFormatter(new SimpleFormatter());

            logger.addHandler(fh);
            logger.setUseParentHandlers(false);
            logger.setLevel(Level.INFO);
            fh.setLevel(Level.ALL);

            listaUsuarios.add(crearUsuarioInicial(
                    "Lucía", "Martín", "Pérez", 24,
                    "lucia.martin@gmail.com", "Usuario1", "Usuario1+"
            ));

            listaUsuarios.add(crearUsuarioInicial(
                    "Íñigo", "García", "López", 32,
                    "inigo.garcia@outlook.es", "Usuario2", "Usuario2+"
            ));

            listaUsuarios.add(crearUsuarioInicial(
                    "Ane", "Fernández", "Ruiz", 28,
                    "ane.fernandez@hotmail.com", "Usuario3", "Usuario3+"
            ));


            // ArrayList para guardar el listado de artículos en subasta
            ArrayList<Articulo> listaArticulos = new ArrayList<>();

            // Si todavía no hay ningún mejor postor, al ID del usuario se le asignará un "-1"
            listaArticulos.add(new Articulo(0, "Auriculares inalámbricos", "Auriculares Bluetooth con cancelación de ruido y estuche de carga.", 18f, 2));
            listaArticulos.add(new Articulo(1, "Reloj inteligente", "Smartwatch con monitorización de actividad física, notificaciones y pantalla táctil.", 30f, 1));
            listaArticulos.add(new Articulo(2, "Cámara instantánea", "Cámara fotográfica instantánea en buen estado, con flash integrado.", 45f, -1));
            listaArticulos.add(new Articulo(3, "Teclado mecánico", "Teclado mecánico gaming con iluminación RGB y conexión USB.", 40f, 0));
            listaArticulos.add(new Articulo(4, "Consola retro", "Consola de videojuegos clásica con varios juegos incluidos.", 60f, 2));
            listaArticulos.add(new Articulo(5, "Altavoz Bluetooth", "Altavoz portátil inalámbrico con batería recargable y sonido estéreo.", 22f, -1));
            listaArticulos.add(new Articulo(6, "Tablet", "Tablet de 10 pulgadas con pantalla táctil y conexión Wi-Fi.", 35f, 2));
            listaArticulos.add(new Articulo(7, "Monitor", "Monitor LED de 24 pulgadas con resolución Full HD.", 120f, -1));
            listaArticulos.add(new Articulo(8, "Bicicleta", "Bicicleta de montaña con cuadro de aluminio y 21 velocidades.", 150f, -1));
            listaArticulos.add(new Articulo(9, "Silla gaming", "Silla ergonómica reclinable con reposabrazos ajustables.", 80f, -1));

            // ArrayList para guardar las pujas
            ArrayList<Puja> listaPujas = new ArrayList<>();

            // Artículo 0: dos pujas, la segunda supera a la primera
            listaPujas.add(new Puja(0, 0, 1, 15f, new GregorianCalendar(2026, Calendar.DECEMBER, 9).getTime(), Puja.Estado.SUPERADA));
            listaPujas.add(new Puja(1, 0, 2, 18f, new GregorianCalendar(2026, Calendar.DECEMBER, 10).getTime(), Puja.Estado.ACEPTADA));

            // Artículo 1: dos pujas, la segunda supera a la primera
            listaPujas.add(new Puja(2, 1, 0, 25f, new GregorianCalendar(2026, Calendar.DECEMBER, 8).getTime(), Puja.Estado.SUPERADA));
            listaPujas.add(new Puja(3, 1, 1, 30f, new GregorianCalendar(2026, Calendar.DECEMBER, 9).getTime(), Puja.Estado.ACEPTADA));

            // Artículo 2: puja rechazada
            listaPujas.add(new Puja(4, 2, 0, 43f, new GregorianCalendar(2026, Calendar.DECEMBER, 10).getTime(), Puja.Estado.RECHAZADA));

            // Artículo 3: una puja aceptada
            listaPujas.add(new Puja(5, 3, 0, 40f, new GregorianCalendar(2026, Calendar.DECEMBER, 10).getTime(), Puja.Estado.ACEPTADA));

            // Artículo 4: dos pujas, la segunda supera a la primera
            listaPujas.add(new Puja(6, 4, 1, 55f, new GregorianCalendar(2026, Calendar.DECEMBER, 8).getTime(), Puja.Estado.SUPERADA));
            listaPujas.add(new Puja(7, 4, 2, 60f, new GregorianCalendar(2026, Calendar.DECEMBER, 11).getTime(), Puja.Estado.ACEPTADA));

            // Artículo 5: puja rechazada
            listaPujas.add(new Puja(8, 5, 1, 21f, new GregorianCalendar(2026, Calendar.DECEMBER, 11).getTime(), Puja.Estado.RECHAZADA));

            // Artículo 6: una puja aceptada
            listaPujas.add(new Puja(9, 6, 2, 35f, new GregorianCalendar(2026, Calendar.DECEMBER, 11).getTime(), Puja.Estado.ACEPTADA));


            // Configurar el almacén de claves del servidor
            System.setProperty("javax.net.ssl.keyStore", "src/FicherosSeguridad/AlmacenSSL.jks");
            System.setProperty("javax.net.ssl.keyStorePassword", "1234567");

            int puerto = 6000;

            // Crear el servidor SSL
            SSLServerSocketFactory fabrica = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

            SSLServerSocket servidor = (SSLServerSocket) fabrica.createServerSocket(puerto);

            // Permitir TLS 1.3 y TLS 1.2
            servidor.setEnabledProtocols(new String[]{"TLSv1.3", "TLSv1.2"});

            System.out.println("Servidor TCP seguro multicliente escuchando en el puerto " + puerto);

            // Aceptar conexiones continuamente
            while (true) {
                Socket socket = servidor.accept();

                System.out.println("Cliente conectado desde " + socket.getInetAddress());

                // Crear un hilo independiente para cada cliente
                HiloServidor hilo = new HiloServidor(socket, listaUsuarios, listaArticulos, listaPujas, logger);
                hilo.start();
            }

            // TODO : ¿Cerrar?
            /*socket.close();
            servidor.close();*/

        } catch (GeneralSecurityException e) {
            System.out.println("\nError al proteger las contraseñas de los usuarios iniciales.");
            e.printStackTrace();
        } catch (IOException e) {
            System.out.println("Error en el servidor: " + e.getMessage());

        } finally {
            if (fh != null) {
                fh.close();
            }
        }
    }

    // Crear un usuario inicial almacenando su contraseña protegida
    private static Usuario crearUsuarioInicial(
            String nombre,
            String apellido1,
            String apellido2,
            int edad,
            String email,
            String username,
            String contrasena) throws GeneralSecurityException {

        // Crear el usuario
        Usuario usuario = new Usuario(
                nombre,
                apellido1,
                apellido2,
                edad,
                email,
                username,
                contrasena
        );

        // Generar salt y hash
        String salt = Seguridad.generarSalt();
        String hash = Seguridad.generarHash(contrasena, salt);

        // Guardar las credenciales protegidas
        usuario.setSaltContrasena(salt);
        usuario.setHashContrasena(hash);
        usuario.setContrasena(null);

        return usuario;
    }
}