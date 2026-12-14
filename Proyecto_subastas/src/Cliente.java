import Clases.Usuario;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.*;
import java.net.InetAddress;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.util.Scanner;
import java.util.UUID;

// Gestionará la conexión con el servidor y las peticiones.

// TODO : Utilizar "if/else" para salir anticipadamente de una operación en vez de "break"

public class Cliente {

    // Variable global para controlar si el usuario se ha logueado o no
    private static Usuario usuarioActivo = null;

    private static PrivateKey clavePrivadaActiva = null;

    // Si se añaden estas variables a los "System.out.println", se puede cambiar el color de la salida de texto
    static final String COLOR_AZUL = "\u001B[34m";
    static final String RESET_COLOR = "\u001B[0m";

    public static void main(String[] args) throws IOException, ClassNotFoundException, GeneralSecurityException {

        // Configurar el almacén de confianza del cliente
        System.setProperty("javax.net.ssl.trustStore", "src/FicherosSeguridad/UsuarioAlmacenSSL");
        System.setProperty("javax.net.ssl.trustStorePassword", "890123");

        // --- Parte de conexión ---

        InetAddress direccion = InetAddress.getByName("127.0.0.1");
        int puerto = 6000;

        // Crear la conexión SSL
        SSLSocketFactory fabrica = (SSLSocketFactory) SSLSocketFactory.getDefault();

        SSLSocket socket = (SSLSocket) fabrica.createSocket(direccion, puerto);

        // Permitir TLS 1.3 y TLS 1.2
        socket.setEnabledProtocols(new String[]{"TLSv1.3", "TLSv1.2"});

        // Iniciar la negociación TLS
        socket.startHandshake();

        // --- Parte de entrada y salida de datos ---

        // Para leer por teclado
        Scanner sc = new Scanner(System.in);

        // Crear el "ObjectOutputStream" ya que hay que declararlo antes que el "ObjectInputStream"
        ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
        salida.flush();
        ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream());

        String opcionMenu;

        do {

            // Si no hay una sesión iniciada se mostrará un menú reducido
            if (usuarioActivo == null) {
                System.out.println("""
                        \nPosibles acciones a realizar:
                        1. Dar de alta un usuario
                        2. Autenticarse
                        6. Salir
                        
                        Elige una opción del menú:""");
            } else {
                System.out.println("""
                        \nPosibles acciones a realizar:
                        1. Dar de alta un usuario
                        2. Autenticarse
                        3. Ver catálogo de subastas
                        4. Realizar una puja
                        5. Cerrar sesión
                        6. Salir
                        
                        Elige una opción del menú:""");
            }

//        String opcionMenu = teclado.readLine();

            opcionMenu = sc.nextLine();

            switch (opcionMenu) {

                case "1":
                    // Habrá que pedir los datos, crear el objeto, enviarlo cifrado al servidor y validarlo allí

                    // Pedir los datos

                    // Pedir el nombre
                    String nombre;
                    do {
                        System.out.println("\nIngresa tu nombre:");
                        nombre = sc.nextLine();

                        String error = Validaciones.validarNombre(nombre);
                        if (!error.isEmpty()) {
                            System.out.println(error);
                        }
                    } while (!Validaciones.validarNombre(nombre).isEmpty());

                    // Pedir el primer apellido
                    String apellido1;
                    do {
                        System.out.println("Ingresa tu primer apellido:");
                        apellido1 = sc.nextLine();

                        String error = Validaciones.validarApellido1(apellido1);
                        if (!error.isEmpty()) {
                            System.out.println(error);
                        }
                    } while (!Validaciones.validarApellido1(apellido1).isEmpty());

                    // Pedir el segundo apellido
                    String apellido2;
                    do {
                        System.out.println("Ingresa tu segundo apellido:");
                        apellido2 = sc.nextLine();

                        String error = Validaciones.validarApellido2(apellido2);
                        if (!error.isEmpty()) {
                            System.out.println(error);
                        }
                    } while (!Validaciones.validarApellido2(apellido2).isEmpty());

                    // Pedir la edad
                    int edad = -1;
                    boolean edadValida = false;

                    do {
                        System.out.println("Ingresa tu edad:");

                        try {
                            edad = Integer.parseInt(sc.nextLine());

                            String error = Validaciones.validarEdad(edad);
                            if (error.isEmpty()) {
                                edadValida = true;
                            } else {
                                System.out.println(error);
                            }

                        } catch (NumberFormatException e) {
                            System.out.println("La edad debe ser un número entero.\n");
                        }

                    } while (!edadValida);

                    // Pedir el email
                    String email;
                    do {
                        System.out.println("Ingresa tu email:");
                        email = sc.nextLine();

                        String error = Validaciones.validarEmail(email);
                        if (!error.isEmpty()) {
                            System.out.println(error);
                        }
                    } while (!Validaciones.validarEmail(email).isEmpty());

                    // Pedir el nombre de usuario
                    String username;
                    do {
                        System.out.println("Ingresa tu nombre de usuario:");
                        username = sc.nextLine();

                        String error = Validaciones.validarUsername(username);
                        if (!error.isEmpty()) {
                            System.out.println(error);
                        }
                    } while (!Validaciones.validarUsername(username).isEmpty());

                    // Pedir la contraseña
                    String contrasena;
                    do {
                        System.out.println("Ingresa tu contraseña:");
                        contrasena = sc.nextLine();

                        String error = Validaciones.validarContrasena(contrasena);
                        if (!error.isEmpty()) {
                            System.out.println(error);
                        }
                    } while (!Validaciones.validarContrasena(contrasena).isEmpty());

                    // Crear el objeto
                    Usuario usuario = new Usuario(nombre, apellido1, apellido2, edad, email, username, contrasena);

                    // Enviarlo cifrado (principalmente la contraseña) al servidor
                    // TODO : Antes de enviarlo hay que cifrarlo... ¿Pero hay q mandarlo cifrado o se cifra en el HiloServidor?

                    // Enviar petición de registro
                    salida.writeObject("REGISTRO");
                    salida.writeObject(usuario);
                    salida.flush();

                    // Recibir resultado
                    String mensajeRegistro = (String) entrada.readObject();
                    System.out.println(mensajeRegistro);

                    break;

                case "2":
                    if (usuarioActivo != null) {
                        System.out.println("\nYa hay una sesión iniciada.");
                        break;
                    }

                    // Habrá que pedir el username y contraseña, y comprobar con lo del servidor

                    System.out.println("\nIngresa tu nombre de usuario:");
                    String user = sc.nextLine();
                    System.out.println("Ingresa tu contraseña:");
                    String password = sc.nextLine();

                    // Generar un par de claves para esta sesión
                    KeyPair parClaves = Seguridad.generarParClaves();

                    String clavePublicaBase64 = Seguridad.convertirClavePublica(parClaves.getPublic());

                    // Enviar petición de login
                    salida.writeObject("LOGIN");

                    // Mandar al servidor para buscarlo y si existe, devolver el objeto
                    salida.writeObject(user);
                    salida.writeObject(password);
                    salida.writeObject(clavePublicaBase64);
                    salida.flush();

                    // Recibir mensaje del servidor sobre el usuario mandado anteriormente
                    Usuario usuarioBusqueda = (Usuario) entrada.readObject();

                    // Solo si tiene contenido (si se ha encontrado en la BD) se asignará a la variable global
                    if (usuarioBusqueda != null) {
                        usuarioActivo = usuarioBusqueda;
                        clavePrivadaActiva = parClaves.getPrivate();

                        System.out.println("\nSesión iniciada correctamente. ¡Bienvenid@, " +
                                usuarioActivo.getNombre() + "!");
                    } else {
                        usuarioActivo = null;
                        clavePrivadaActiva = null;

                        System.out.println("\nUsuario o contraseña incorrectos.");
                    }

                    break;

                case "3":
                    // Solo los usuarios logueados podrán acceder a esta opción
                    if (usuarioActivo == null) {
                        System.out.println("\nSe debe estar logueado para acceder a esta opción.");
                    } else {
                        /*
                        Artículos en subasta:
                        - 1, nombre, precio, mejor postor
                        - 2, nombre, precio, mejor postor
                        - 3, nombre, precio, mejor postor
                         */

                        salida.writeObject("CATALOGO");
                        salida.flush();

                        String listadoSubastas = (String) entrada.readObject();

                        System.out.println(listadoSubastas);
                    }

                    break;

                case "4":
                    // Solo los usuarios logueados podrán acceder a esta opción
                    if (usuarioActivo == null) {
                        System.out.println("\nSe debe estar logueado para acceder a esta opción.");
                    } else {
                        /*
                        Introducir: id artículo
                        Introducir: importe puja
                        Sacar: estado
                         */

                        // todo : pedir datos de la puja y mandar CIFRADOS Y CON FIRMA al servidor / hilo...
                        // todo : 4. Realizar una puja (que se firmará digitalmente)

                        // Pedir los datos de la puja

                        int idArticulo = -1;
                        boolean idValido = false;

                        while (!idValido) {
                            System.out.println("\nIntroduce el ID del artículo al que quieres pujar:");

                            try {
                                idArticulo = Integer.parseInt(sc.nextLine());

                                if (idArticulo >= 0) {
                                    idValido = true;
                                } else {
                                    System.out.println("\nEl ID no puede ser negativo.");
                                }

                            } catch (NumberFormatException e) {
                                System.out.println("\nDebes introducir un número entero.");
                            }
                        }

                        float importePuja = 0;
                        boolean importeValido = false;

                        while (!importeValido) {
                            System.out.println("Introduce el importe de la puja:");

                            try {
                                importePuja = Float.parseFloat(sc.nextLine());

                                if (Float.isFinite(importePuja) && importePuja > 0) {
                                    importeValido = true;
                                } else {
                                    System.out.println("El importe debe ser un número positivo y válido.");
                                }

                            } catch (NumberFormatException e) {
                                System.out.println("\nDebes introducir un importe numérico.\n");
                            }
                        }

                        // Comprobar que existe una clave privada para firmar
                        if (clavePrivadaActiva == null) {
                            System.out.println("\nNo se puede realizar la puja: no hay una clave privada activa.");
                            break;
                        }

                        // Generar un identificador único para la transacción
                        String idTransaccion = UUID.randomUUID().toString();

                        // Preparar los datos que se van a firmar
                        String datos = idTransaccion + "|"
                                + usuarioActivo.getUsuario() + "|"
                                + idArticulo + "|"
                                + Float.toString(importePuja);

                        // Firmar los datos con la clave privada
                        String firmaDigital = Seguridad.firmar(datos, clavePrivadaActiva);

                        // Enviar la petición al servidor
                        salida.writeObject("PUJAR");
                        salida.writeObject(idArticulo);
                        salida.writeObject(importePuja);
                        salida.writeObject(idTransaccion);
                        salida.writeObject(firmaDigital);
                        salida.flush();

                        // Recibir el resultado
                        String resultadoPuja = (String) entrada.readObject();

                        System.out.println(resultadoPuja);
                    }

                    break;

                case "5":
                    // Solo los usuarios logueados podrán acceder a esta opción
                    if (usuarioActivo == null) {
                        System.out.println("\nSe debe estar logueado para acceder a esta opción.");
                    } else {
                        salida.writeObject("LOGOUT");
                        salida.flush();

                        String mensajeLogout = (String) entrada.readObject();
                        System.out.println(mensajeLogout);

                        usuarioActivo = null;
                        clavePrivadaActiva = null;
                    }

                    break;

                case "6":
                    salida.writeObject("SALIR");
                    salida.flush();

                    String mensajeSalir = (String) entrada.readObject();
                    System.out.println(mensajeSalir);

                    System.out.println("Agur.");

                    break;

                default:
                    System.out.println("\nOpción no válida.");
            }

        }
        while (!opcionMenu.equals("6"));

        // TODO : Cerrar todo lo abierto
        socket.close();
    }
}