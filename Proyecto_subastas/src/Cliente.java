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
//        salida.flush(); // todo ???
        ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream());

        String opcionMenu;

        do {

            // Si no hay una sesión iniciada se mostrará un menú reducido
            if (usuarioActivo == null) {
                System.out.println("""
                        Posibles acciones a realizar:
                        1. Dar de alta un usuario
                        2. Autenticarse
                        6. Salir
                        
                        Elige una opción del menú:""");
            } else {
                System.out.println("""
                        Posibles acciones a realizar:
                        1. Dar de alta un usuario
                        2. Autenticarse
                        3. Ver catálogo de subastas
                        4. Realizar una puja (que se firmará digitalmente)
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
                    System.out.println("Ingresa tu nombre:");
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
                    salida.writeObject(usuario);

                    break;
                case "2":
                    // Habrá que pedir el username y contraseña, y comprobar con lo del servidor

                    System.out.println("Ingresa tu nombre de usuario:");
                    String user = sc.nextLine();
                    System.out.println("Ingresa tu contraseña:");
                    String password = sc.nextLine();

                    // Mandar al servidor para buscarlo y si existe, devolver el objeto
                    salida.writeObject(user);
                    salida.writeObject(password);

                    // Recibir mensaje del servidor sobre el usuario mandado anteriormente
                    Usuario usuarioBusqueda = (Usuario) entrada.readObject();
                    // Solo si tiene contenido (si se ha encontrado en la BD) se asignará a la variable global
                    if (usuarioBusqueda != null) {
                        usuarioActivo = usuarioBusqueda;
                    }

                    break;

                case "3":
                    // Solo los usuarios logueados podrán acceder a esta opción
                    if (usuarioActivo == null) {
                        System.out.println("Se debe estar logueado para acceder a esta opción.");
                    } else {
                        // todo : mandar al servidor q esta ha sido la opción elegida (para que se manden y reciban aquí los artículos)
                        /*
                        Artículos en subasta:
                        - 1, nombre, precio, mejor postor
                        - 2, nombre, precio, mejor postor
                        - 3, nombre, precio, mejor postor
                         */

                        String listadoSubastas = "";

                        System.out.println(listadoSubastas);
                    }

                    break;

                case "4":
                    // Solo los usuarios logueados podrán acceder a esta opción
                    if (usuarioActivo == null) {
                        System.out.println("Se debe estar logueado para acceder a esta opción.");
                    } else {
                        /*
                        Introducir: id artículo
                        Introducir: importe puja
                        Sacar: estado
                         */

                        // todo : pedir datos de la puja y mandar CIFRADOS Y CON FIRMA al servidor / hilo...

                        // Pedir datos de la puja
                        System.out.println("Ingresa el ID del artículo al que quieres pujar:");
                        int idArticulo = Integer.parseInt(sc.nextLine());
                        System.out.println("Ingresa el importe de ese artículo:");
                        float importePuja = Float.parseFloat(sc.nextLine());

                        // todo : en el servidor habrá que validar para ver si cumplen patrones
                    }

                    break;

                case "5":
                    // Solo los usuarios logueados podrán acceder a esta opción
                    if (usuarioActivo == null) {
                        System.out.println("Se debe estar logueado para acceder a esta opción.");
                    } else {
                        usuarioActivo = null;
                        System.out.println("La sesión ha sido cerrada.");
                    }

                    break;

                case "6":
                    System.out.println("Agur.");
                    break;

                default:
                    System.out.println("Opción no válida.");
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