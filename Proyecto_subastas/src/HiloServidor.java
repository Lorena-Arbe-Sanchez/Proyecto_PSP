import Clases.Articulo;
import Clases.Puja;
import Clases.Usuario;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.security.GeneralSecurityException;
import java.util.ArrayList;

// Gestionará las peticiones de un cliente conectado.

public class HiloServidor extends Thread {

    private Socket socket;
    private ArrayList<Usuario> listaUsuarios;
    private ArrayList<Articulo> listaArticulos;
    private ArrayList<Puja> listaPujas;

    // Usuario que ha iniciado sesión en esta conexión
    // El valor "-1" significa que no hay ningún usuario conectado
    private int idUsuarioActivo = -1;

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

//            salida.flush();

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

                                    try {
                                        // Generar salt y hash de la contraseña
                                        String salt = SeguridadContrasenas.generarSalt();

                                        String hash = SeguridadContrasenas.generarHash(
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

//                            salida.flush();

                            break;

                        case "LOGIN":

                            String username = (String) entrada.readObject();
                            String password = (String) entrada.readObject();

                            // Reiniciar la sesión antes de comprobar las credenciales
                            idUsuarioActivo = -1;

                            Usuario usuarioBusqueda = null;

                            synchronized (listaUsuarios) {
                                // Buscar las credenciales en el Arraylist
                                for (int i = 0; i < listaUsuarios.size(); i++) {

                                    Usuario usuarioExistente = listaUsuarios.get(i);

                                    try {

                                        if (usuarioExistente.getUsuario().equals(username) &&
                                                SeguridadContrasenas.verificarContrasena(
                                                        password,
                                                        usuarioExistente.getSaltContrasena(),
                                                        usuarioExistente.getHashContrasena())) {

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

                                            idUsuarioActivo = i;

                                            break;
                                        }
                                    } catch (GeneralSecurityException e) {
                                        e.printStackTrace();
                                        usuarioBusqueda = null;
                                        break;
                                    }
                                }
                            }

                            salida.writeObject(usuarioBusqueda);
//                            salida.flush();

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
                            /*}*/

//                            salida.flush();

                            break;

                        case "PUJAR":

                            /*
                            Se recibirán los datos, se validarán (que sean positivo y existente),
                            se asignará el estado, se creará la puja y se mandará la respuesta.
                             */

                            // Recibir los datos de la puja
                            int idArticulo = (int) entrada.readObject();
                            float importe = (float) entrada.readObject();

                            // Comprobar que hay una sesión iniciada
                            if (idUsuarioActivo == -1) {
                                salida.writeObject("Debes iniciar sesión para realizar una puja.");
//                                salida.flush();
                                break;
                            }

                            // Comprobar que el importe es válido
                            if (!Float.isFinite(importe) || importe <= 0) {
                                salida.writeObject("El importe de la puja debe ser un número positivo.");
//                                salida.flush();
                                break;
                            }

                            // Buscar el artículo
                            Articulo articuloBusqueda = null;

                            for (Articulo articulo : listaArticulos) {
                                if (articulo.getId() == idArticulo) {
                                    articuloBusqueda = articulo;
                                    break;
                                }
                            }

                            if (articuloBusqueda == null) {
                                salida.writeObject("\nNo existe ningún artículo con ese ID.");
//                                salida.flush();
                                break;
                            }

                            // Comprobar si la puja supera el precio actual
                            Puja.Estado estadoPuja;

                            if (importe > articuloBusqueda.getPrecioActual()) {

                                // Actualizar el artículo
                                articuloBusqueda.setPrecioActual(importe);
                                articuloBusqueda.setIdMejorPostor(idUsuarioActivo);

                                estadoPuja = Puja.Estado.ACEPTADA;

                            } else {
                                estadoPuja = Puja.Estado.SUPERADA;
                            }

                            // Generar un ID para la nueva puja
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
                                    new java.util.Date(),
                                    estadoPuja
                            );

                            listaPujas.add(nuevaPuja);

                            // Devolver el resultado
                            if (estadoPuja == Puja.Estado.ACEPTADA) {
                                salida.writeObject("¡Puja aceptada! Ahora eres el mejor postor del artículo " + idArticulo +
                                        ". Nuevo precio: " + importe + " €.");
                            } else {
                                salida.writeObject("Puja superada. El precio actual del artículo es " +
                                        articuloBusqueda.getPrecioActual() + " €.");
                            }

//                            salida.flush();

                            break;

                        case "LOGOUT":

                            idUsuarioActivo = -1;

                            salida.writeObject("\nLa sesión ha sido cerrada.");
//                            salida.flush();

                            break;

                        case "SALIR":

                            idUsuarioActivo = -1;
                            salida.writeObject("\nConexión cerrada.");
//                            salida.flush();

                            continuar = false;

                            break;

                        default:

                            salida.writeObject("\nOperación no reconocida.");
//                            salida.flush();

                            break;
                    }
                }
            }

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("\nCliente desconectado: " + socket.getInetAddress());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("\nError al cerrar la conexión.");
            }
        }
    }
}