import Clases.Articulo;
import Clases.Puja;
import Clases.Usuario;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.Date;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

// Gestionará las peticiones de un cliente conectado.

public class HiloServidor extends Thread {

    private final Socket socket;
    private final ArrayList<Usuario> listaUsuarios;
    private final ArrayList<Articulo> listaArticulos;
    private final ArrayList<Puja> listaPujas;
    private final Logger logger;

    // Usuario que ha iniciado sesión en esta conexión
    // El valor "-1" significa que no hay ningún usuario conectado
    private int idUsuarioActivo = -1;

    private PublicKey clavePublicaActiva = null;

    private static final String COLOR_AZUL = "\u001B[94m";
    private static final String RESET_COLOR = "\u001B[0m";

    public HiloServidor(Socket socket, ArrayList<Usuario> listaUsuarios,
                        ArrayList<Articulo> listaArticulos,
                        ArrayList<Puja> listaPujas, Logger logger) {
        this.socket = socket;
        this.listaUsuarios = listaUsuarios;
        this.listaArticulos = listaArticulos;
        this.listaPujas = listaPujas;
        this.logger = logger;
    }

    // Aquí se gestionará la comunicación con el cliente.
    @Override
    public void run() {

        try (ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream())) {

            salida.flush();

            try (ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream())) {

                boolean continuar = true;

                // Recibir peticiones del cliente mientras siga conectado
                while (continuar) {

                    String operacion = (String) entrada.readObject();

                    // Cada nombre de petición corresponderá a una opción del menú de la app
                    switch (operacion) {

                        case "REGISTRO":

                            Usuario usuario = (Usuario) entrada.readObject();

                            // TODO : Se podría hacer con StringBuilder
                            String mensajeError = Validaciones.validarUsuario(usuario);

                            // Comprobar si el username o email ya existen
                            synchronized (listaUsuarios) {
                                // Sección crítica

                                for (Usuario usuarioExistente : listaUsuarios) {
                                    if (usuarioExistente.getUsuario().equals(usuario.getUsuario())) {
                                        mensajeError += "\nEl nombre de usuario ya existe.\n";
                                    }

                                    if (usuarioExistente.getEmail().equals(usuario.getEmail())) {
                                        mensajeError += "El email ya está registrado.\n";
                                    }
                                }

                                // Guardar el usuario si no hay errores
                                if (mensajeError.isBlank()) {

                                    try {
                                        // Generar salt y hash de la contraseña
                                        String salt = Seguridad.generarSalt();

                                        String hash = Seguridad.generarHash(
                                                usuario.getContrasena(),
                                                salt
                                        );

                                        // Guardar las credenciales protegidas
                                        usuario.setSaltContrasena(salt);
                                        usuario.setHashContrasena(hash);

                                        // No conservar la contraseña original
                                        usuario.setContrasena(null);

                                        listaUsuarios.add(usuario);

                                    } catch (GeneralSecurityException e) {
                                        mensajeError = "Error al proteger la contraseña. No se ha podido registrar el usuario.";
                                        e.printStackTrace();
                                    }
                                }
                            }

                            if (mensajeError.isBlank()) {
                                salida.writeObject("\nUsuario registrado correctamente.");
                            } else {
                                // Si el mensaje de error tiene contenido, se enviará al cliente para mostrarlo
                                salida.writeObject(mensajeError);
                            }

                            salida.flush();

                            break;

                        case "LOGIN":

                            String username = (String) entrada.readObject();
                            String password = (String) entrada.readObject();
                            String clavePublicaBase64 = (String) entrada.readObject();

                            // Reiniciar la sesión antes de comprobar las credenciales
                            idUsuarioActivo = -1;
                            clavePublicaActiva = null;

                            Usuario usuarioBusqueda = null;

                            synchronized (listaUsuarios) {
                                // Buscar las credenciales en el Arraylist
                                for (int i = 0; i < listaUsuarios.size(); i++) {

                                    Usuario usuarioExistente = listaUsuarios.get(i);

                                    try {

                                        if (usuarioExistente.getUsuario().equals(username) &&
                                                Seguridad.verificarContrasena(
                                                        password,
                                                        usuarioExistente.getSaltContrasena(),
                                                        usuarioExistente.getHashContrasena())) {

                                            // Reconstruir la clave pública de la sesión
                                            PublicKey clavePublica = Seguridad.reconstruirClavePublica(clavePublicaBase64);

                                            // Guardar los datos de la sesión
                                            idUsuarioActivo = i;
                                            clavePublicaActiva = clavePublica;

                                            // Crear una copia del usuario sin datos de seguridad
                                            usuarioBusqueda = new Usuario(
                                                    usuarioExistente.getNombre(),
                                                    usuarioExistente.getApellido1(),
                                                    usuarioExistente.getApellido2(),
                                                    usuarioExistente.getEdad(),
                                                    usuarioExistente.getEmail(),
                                                    usuarioExistente.getUsuario(),
                                                    null
                                            );

                                            break;
                                        }
                                    } catch (GeneralSecurityException | IllegalArgumentException e) {
                                        idUsuarioActivo = -1;
                                        clavePublicaActiva = null;
                                        e.printStackTrace();
                                        break;
                                    }
                                }
                            }

                            salida.writeObject(usuarioBusqueda);
                            salida.flush();

                            break;

                        case "CATALOGO":

                            // Comprobar que hay una sesión iniciada
                            if (idUsuarioActivo == -1) {
                                salida.writeObject("Debes iniciar sesión para consultar el catálogo.");
                                break;
                            }

                            StringBuilder listado = new StringBuilder();

                            listado.append("\nARTÍCULOS EN SUBASTA:\n\n");

                            for (Articulo articulo : listaArticulos) {

                                listado.append("ID: ").append(articulo.getId()).append("\n");
                                listado.append("Nombre: ").append(articulo.getNombre()).append("\n");
                                listado.append("Descripción: ").append(articulo.getDescripcion()).append("\n");
                                listado.append("Precio actual: ").append(articulo.getPrecioActual()).append(" €\n");

                                int idMejorPostor = articulo.getIdMejorPostor();

                                if (idMejorPostor == -1) {
                                    listado.append("Mejor postor: Ninguno\n");
                                } else {
                                    synchronized (listaUsuarios) {
                                        if (idMejorPostor >= 0 && idMejorPostor < listaUsuarios.size()) {
                                            listado.append("Mejor postor: ")
                                                    .append(listaUsuarios.get(idMejorPostor).getNombre())
                                                    .append(" ")
                                                    .append(listaUsuarios.get(idMejorPostor).getApellido1())
                                                    .append(" ")
                                                    .append(listaUsuarios.get(idMejorPostor).getApellido2())
                                                    .append("\n");
                                        }
                                    }
                                }

                                listado.append("-----------------------------\n");
                            }

                            salida.writeObject(listado.toString());

                            salida.flush();

                            break;

                        case "PUJAR":

                            /*
                            Se recibirán los datos, se validarán (que sean positivos y existentes),
                            se generará el identificador de transacción, se verificará la firma,
                            se asignará el estado, se creará la puja y se mandará la respuesta.
                            */

                            // Recibir los datos de la puja
                            int idArticulo = (int) entrada.readObject();
                            float importe = (float) entrada.readObject();

                            // Comprobar que hay una sesión iniciada
                            if (idUsuarioActivo == -1 || clavePublicaActiva == null) {
                                salida.writeObject(null);
                                salida.flush();
                                break;
                            }

                            // Obtener el nombre del usuario autenticado
                            String nombreUsuario;

                            synchronized (listaUsuarios) {
                                nombreUsuario = listaUsuarios.get(idUsuarioActivo).getUsuario();
                            }

                            // Generar un identificador único para la transacción
                            String idTransaccion = UUID.randomUUID().toString();

                            // Enviar el identificador al cliente
                            salida.writeObject(idTransaccion);
                            salida.flush();

                            // Recibir la firma digital del cliente
                            String firmaDigital = (String) entrada.readObject();

                            // Reconstruir los datos firmados
                            String datos = idTransaccion + "|"
                                    + nombreUsuario + "|"
                                    + idArticulo + "|"
                                    + Float.toString(importe);

                            // Verificar la firma digital
                            boolean firmaValida;

                            try {
                                firmaValida = Seguridad.verificarFirma(
                                        datos,
                                        firmaDigital,
                                        clavePublicaActiva
                                );
                            } catch (GeneralSecurityException | IllegalArgumentException e) {
                                firmaValida = false;
                            }

                            if (!firmaValida) {

                                // Registrar la puja como rechazada
                                synchronized (listaPujas) {

                                    // TODO : Se puede reutilizar código
                                    int idPuja = 0;

                                    // Obtener el último ID y sumarle 1 unidad
                                    for (Puja puja : listaPujas) {
                                        if (puja.getId() >= idPuja) {
                                            idPuja = puja.getId() + 1;
                                        }
                                    }

                                    // Crear y guardar la puja
                                    Puja nuevaPuja = new Puja(
                                            idPuja,
                                            idArticulo,
                                            idUsuarioActivo,
                                            importe,
                                            new Date(),
                                            Puja.Estado.RECHAZADA
                                    );

                                    nuevaPuja.setIdTransaccion(idTransaccion);
                                    nuevaPuja.setFirmaDigital(firmaDigital);
                                    nuevaPuja.setClavePublica(
                                            Seguridad.convertirClavePublica(clavePublicaActiva)
                                    );

                                    listaPujas.add(nuevaPuja);
                                }

                                logger.log(Level.WARNING,
                                        "Transacción {0} | Usuario: {1} | Artículo: {2} | Importe: {3} | Estado: RECHAZADA | Motivo: firma digital no válida",
                                        new Object[]{idTransaccion, nombreUsuario, idArticulo, importe});

                                salida.writeObject("Puja rechazada: la firma digital no es válida.");
                                salida.flush();
                                break;
                            }

                            // Variables para guardar el resultado de la puja
                            Puja.Estado estadoPuja;
                            Articulo articuloBusqueda = null;

                            // Proteger el procesamiento de las pujas
                            synchronized (listaArticulos) {

                                // Comprobar si la transacción ya ha sido procesada
                                boolean transaccionRepetida = false;

                                synchronized (listaPujas) {
                                    for (Puja puja : listaPujas) {
                                        if (idTransaccion.equals(puja.getIdTransaccion())) {
                                            transaccionRepetida = true;
                                            break;
                                        }
                                    }
                                }

                                if (transaccionRepetida) {
                                    logger.log(Level.WARNING,
                                            "Transacción {0} | Usuario: {1} | Artículo: {2} | Importe: {3} | Estado: RECHAZADA | Motivo: transacción repetida",
                                            new Object[]{idTransaccion, nombreUsuario, idArticulo, importe});

                                    salida.writeObject("Puja no realizada: la transacción ya ha sido procesada.");
                                    salida.flush();
                                    break;
                                }

                                // Comprobar que el importe es válido
                                if (!Float.isFinite(importe) || importe <= 0) {
                                    logger.log(Level.WARNING,
                                            "Transacción {0} | Usuario: {1} | Artículo: {2} | Importe: {3} | Estado: RECHAZADA | Motivo: importe no válido",
                                            new Object[]{idTransaccion, nombreUsuario, idArticulo, importe});

                                    salida.writeObject("El importe de la puja debe ser un número positivo.");
                                    salida.flush();
                                    break;
                                }

                                // Buscar el artículo
                                for (Articulo articulo : listaArticulos) {
                                    if (articulo.getId() == idArticulo) {
                                        articuloBusqueda = articulo;
                                        break;
                                    }
                                }

                                if (articuloBusqueda == null) {
                                    logger.log(Level.WARNING,
                                            "Transacción {0} | Usuario: {1} | Artículo: {2} | Importe: {3} | Estado: RECHAZADA | Motivo: artículo inexistente",
                                            new Object[]{idTransaccion, nombreUsuario, idArticulo, importe});

                                    salida.writeObject("\nNo existe ningún artículo con ese ID.");
                                    salida.flush();
                                    break;
                                }

                                // Comprobar si la puja supera el precio actual
                                if (importe > articuloBusqueda.getPrecioActual()) {

                                    // Actualizar el artículo
                                    articuloBusqueda.setPrecioActual(importe);
                                    articuloBusqueda.setIdMejorPostor(idUsuarioActivo);

                                    estadoPuja = Puja.Estado.ACEPTADA;

                                } else {
                                    estadoPuja = Puja.Estado.SUPERADA;
                                }

                                // Generar el ID y guardar la puja
                                synchronized (listaPujas) {

                                    int idPuja = 0;

                                    for (Puja puja : listaPujas) {
                                        if (puja.getId() >= idPuja) {
                                            idPuja = puja.getId() + 1;
                                        }
                                    }

                                    Puja nuevaPuja = new Puja(
                                            idPuja,
                                            idArticulo,
                                            idUsuarioActivo,
                                            importe,
                                            new Date(),
                                            estadoPuja
                                    );

                                    nuevaPuja.setIdTransaccion(idTransaccion);
                                    nuevaPuja.setFirmaDigital(firmaDigital);
                                    nuevaPuja.setClavePublica(
                                            Seguridad.convertirClavePublica(clavePublicaActiva)
                                    );

                                    listaPujas.add(nuevaPuja);
                                }
                            }

                            // Devolver el resultado
                            if (estadoPuja == Puja.Estado.ACEPTADA) {
                                logger.log(Level.INFO,
                                        "Transacción {0} | Usuario: {1} | Artículo: {2} | Importe: {3} | Estado: ACEPTADA",
                                        new Object[]{idTransaccion, nombreUsuario, idArticulo, importe});

                                salida.writeObject(COLOR_AZUL + "¡Puja aceptada! Ahora eres el mejor postor del artículo " + idArticulo +
                                        ". Nuevo precio: " + importe + " €." + RESET_COLOR);
                            } else {
                                logger.log(Level.INFO,
                                        "Transacción {0} | Usuario: {1} | Artículo: {2} | Importe: {3} | Estado: SUPERADA",
                                        new Object[]{idTransaccion, nombreUsuario, idArticulo, importe});

                                salida.writeObject("\nPuja superada. El precio actual del artículo es " +
                                        articuloBusqueda.getPrecioActual() + " €.");
                            }

                            salida.flush();

                            break;

                        case "LOGOUT":

                            idUsuarioActivo = -1;
                            clavePublicaActiva = null;

                            salida.writeObject("\nLa sesión ha sido cerrada.");
                            salida.flush();

                            break;

                        case "SALIR":

                            idUsuarioActivo = -1;
                            clavePublicaActiva = null;
                            salida.writeObject("\nConexión cerrada.");
                            salida.flush();

                            continuar = false;

                            break;

                        default:

                            salida.writeObject("\nOperación no reconocida.");
                            salida.flush();

                            break;
                    }
                }
            }

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("\nCliente desconectado: " + socket.getInetAddress());
        } finally {
            try {
                if (socket != null && !socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException e) {
                System.out.println("\nError al cerrar la conexión: " + e.getMessage());
            }
        }
    }
}