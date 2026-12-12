import Clases.Articulo;
import Clases.Puja;
import Clases.Usuario;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;

// Gestionará las peticiones de un cliente conectado.

public class HiloServidor extends Thread {

    private Socket socket;
    private ArrayList<Usuario> listaUsuarios;
    private ArrayList<Articulo> listaArticulos;
    private ArrayList<Puja> listaPujas;

    // Usuario que ha iniciado sesión en esta conexión
//    private Usuario usuarioActivo = null;

    public HiloServidor(Socket socket, ArrayList<Usuario> listaUsuarios,
                        ArrayList<Articulo> listaArticulos, ArrayList<Puja> listaPujas) {
        this.socket = socket;
        this.listaUsuarios = listaUsuarios;
        this.listaArticulos = listaArticulos;
        this.listaPujas = listaPujas;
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

                            String mensajeError = Validaciones.validarUsuario(usuario);

                            // Comprobar si el username o email ya existen
                            synchronized (listaUsuarios) {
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
                                    listaUsuarios.add(usuario);
                                }
                            }

                            if (mensajeError.isBlank()) {
                                salida.writeObject("\nUsuario registrado correctamente.");
                            } else {
                                salida.writeObject(mensajeError);
                            }

                            salida.flush();

                            break;

                        case "LOGIN":

                            String username = (String) entrada.readObject();
                            String password = (String) entrada.readObject();

                            // todo : primero hay que validar las credenciales para ver si cumplen los patrones

                            Usuario usuarioBusqueda = null;

                            synchronized (listaUsuarios) {
                                for (Usuario usuarioExistente : listaUsuarios) {

                                    if (usuarioExistente.getUsuario().equals(username) &&
                                            usuarioExistente.getContrasena().equals(password)) {

                                        // Crear una copia sin contraseña
                                        usuarioBusqueda = new Usuario(
                                                usuarioExistente.getNombre(),
                                                usuarioExistente.getApellido1(),
                                                usuarioExistente.getApellido2(),
                                                usuarioExistente.getEdad(),
                                                usuarioExistente.getEmail(),
                                                usuarioExistente.getUsuario(),
                                                null
                                        );

//                                        usuarioActivo = usuarioBusqueda;
                                        break;
                                    }
                                }
                            }

                            salida.writeObject(usuarioBusqueda);
                            salida.flush();

                            break;

                        case "CATALOGO":

                            /*if (usuarioActivo == null) {
                                salida.writeObject("Debes iniciar sesión para consultar el catálogo.");
                            } else {*/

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
                            /*}*/

                            salida.flush();

                            break;

                        case "LOGOUT":

//                            usuarioActivo = null;

                            salida.writeObject("\nLa sesión ha sido cerrada.");
                            salida.flush();

                            break;

                        case "SALIR":

                            salida.writeObject("\nConexión cerrada.");
                            salida.flush();

                            continuar = false;

                            break;

                        default:

                            salida.writeObject("Operación no reconocida.");
                            salida.flush();

                            break;
                    }
                }
            }

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Cliente desconectado: " + socket.getInetAddress());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("Error al cerrar la conexión.");
            }
        }
    }
}