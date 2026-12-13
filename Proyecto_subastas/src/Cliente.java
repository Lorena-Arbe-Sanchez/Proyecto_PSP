import Clases.Usuario;

import java.io.*;
import java.net.InetAddress;
import java.net.Socket;
import java.util.Scanner;

// Gestionará la conexión con el servidor y las peticiones.

public class Cliente {

    private static Usuario usuarioActivo = null;

    public static void main(String[] args) throws IOException, ClassNotFoundException {

        Scanner sc = new Scanner(System.in);

        InetAddress direccion = InetAddress.getByName("127.0.0.1");
        int puerto = 6000;

        Socket socket = new Socket(direccion, puerto);

        // Para leer por teclado
        BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));

        ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
//        salida.flush(); // todo : mirar si aparece en teoría (y si no; intentar no ponerlo y buscarle sustitutos de cosas aprendidas)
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

                    // TODO : Cuando funcione, hacer que vaya validando según se teclean los datos, para poder hacer bucle de volver a pedirlos

                    // Pedir los datos
                    System.out.println("\nIngresa tu nombre:");
                    String nombre = sc.nextLine();

                    System.out.println("Ingresa tu primer apellido:");
                    String apellido1 = sc.nextLine();

                    System.out.println("Ingresa tu segundo apellido:");
                    String apellido2 = sc.nextLine();

                    System.out.println("Ingresa tu edad:");
                    int edad = Integer.parseInt(sc.nextLine());

                    System.out.println("Ingresa tu email:");
                    String email = sc.nextLine();

                    System.out.println("Ingresa tu nombre de usuario:");
                    String username = sc.nextLine();

                    System.out.println("Ingresa tu contraseña:");
                    String contrasena = sc.nextLine();

                    // Crear el objeto
                    Usuario usuario = new Usuario(nombre, apellido1, apellido2, edad, email, username, contrasena);

                    // Enviarlo cifrado (principalmente la contraseña) al servidor
                    // TODO : Antes de enviarlo hay que cifrarlo

                    // Enviar petición de registro
                    salida.writeObject("REGISTRO");
                    salida.writeObject(usuario);
//                    salida.flush();

                    // Recibir resultado
                    String mensajeRegistro = (String) entrada.readObject();
                    System.out.println(mensajeRegistro);

                    break;
                case "2":
                    // Habrá que pedir el username y contraseña, y comprobar con lo del servidor

                    System.out.println("\nIngresa tu nombre de usuario:");
                    String user = sc.nextLine();
                    System.out.println("Ingresa tu contraseña:");
                    String password = sc.nextLine();

                    // Enviar petición de login
                    salida.writeObject("LOGIN");

                    // Mandar al servidor para buscarlo y si existe, devolver el objeto
                    salida.writeObject(user);
                    salida.writeObject(password);
//                    salida.flush();

                    // Recibir mensaje del servidor sobre el usuario mandado anteriormente
                    Usuario usuarioBusqueda = (Usuario) entrada.readObject();

                    // Solo si tiene contenido (si se ha encontrado en la BD) se asignará a la variable global
                    if (usuarioBusqueda != null) {
                        usuarioActivo = usuarioBusqueda;
                        System.out.println("\nSesión iniciada correctamente. ¡Bienvenid@, " +
                                usuarioActivo.getNombre() + "!");
                    } else {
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
//                        salida.flush();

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
                        System.out.println("\nIngresa el ID del artículo al que quieres pujar:");
                        int idArticulo = Integer.parseInt(sc.nextLine());

                        System.out.println("Ingresa el importe de la puja:");
                        float importePuja = Float.parseFloat(sc.nextLine());

                        // Enviar la petición al servidor
                        salida.writeObject("PUJAR");
                        salida.writeObject(idArticulo);
                        salida.writeObject(importePuja);
//                        salida.flush();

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
//                        salida.flush();

                        String mensajeLogout = (String) entrada.readObject();
                        System.out.println(mensajeLogout);

                        usuarioActivo = null;
                    }

                    break;

                case "6":
                    salida.writeObject("SALIR");
//                    salida.flush();

                    String mensajeSalir = (String) entrada.readObject();
                    System.out.println(mensajeSalir);

                    System.out.println("Agur.");

                    break;

                default:
                    System.out.println("\nOpción no válida.");
            }

        }
        while (!opcionMenu.equals("6"));


// ------------------------------------------------------------------------------- (apuntes de otros ejs)
        /*// Crear objeto con los 2 primeros valores
        Multiplicacion multiplicacion = new Multiplicacion();
        multiplicacion.setParametro1(parametro1);
        multiplicacion.setParametro2(parametro2);

        // Enviar objeto al servidor
        ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
        salida.writeObject(multiplicacion);
        System.out.println("Objeto enviado al servidor: Datos{parametro1=" + multiplicacion.getParametro1() +
                ", parametro2=" + multiplicacion.getParametro2() + ", resultado=" + multiplicacion.getResultado() + "}");

        // Recibir objeto actualizado del cliente
        ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream());
        Multiplicacion multiplicacionUpdate = (Multiplicacion) entrada.readObject();
        System.out.println("Objeto recibido del servidor:" +
                "\nparametro1 = " + multiplicacionUpdate.getParametro1() +
                "\nparametro1 = " + multiplicacionUpdate.getParametro2() +
                "\nresultado = " + multiplicacionUpdate.getResultado());*/

        // TODO : Cerrar todo lo abierto
        socket.close();
    }
}