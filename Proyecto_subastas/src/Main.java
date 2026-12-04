import java.util.Scanner;

// TODO : Si hacemos lo de SSL hay q guardarlo todo en rutas donde Eider pueda acceder (debe poder tenerlo, así que añadirlo al proyecto donde sea necesario)

public class Main {

    // TODO : Esto se supone que tendría q estar en el servidor

    static void main(String[] args) {

        // TODO : Almacenar los datos como queramos (array) --> Tener unos 3 datos de prueba (10 artículos y 3 usuarios) y luego en la ejecución probar a crear 1

        Scanner sc = new Scanner(System.in);

        boolean salir = false;

        while (!salir) {

            System.out.println("""
                    Posibles acciones a realizar:
                    1. Dar de alta un usuario
                    2. Autenticarse
                    3. Ver catálogo de subastas
                    4. Realizar una puja (que se firmará digitalmente)
                    5. Cerrar sesión
                    6. Salir
                    
                    Elige una opción del menú:""");

            String opcionMenu = sc.nextLine();

            switch (opcionMenu) {
                case "1":
                    System.out.println("Dar de alta un usuario");
                    break;

                case "2":
                    System.out.println("Autenticarse");
                    break;

                case "3":
                    System.out.println("Ver catálogo de subastas");
                    break;

                case "4":
                    System.out.println("Realizar una puja");
                    break;

                case "5":
                    // todo
                    break;

                case "6":
                    salir = true;
                    System.out.println("Agur.");
                    break;

                default:
                    System.out.println("Opción no válida.");
            }
        }

        //
    }
}

// TODO : Mirar el ej de guardar usuarios (el de loguearse y tal)
// TODO : Mirar los ejs de validar datos
// TODO : Mirar el ej más explicado / mejor hecho (¿será de los últimos?) de compartición de datos y envios/recepciones
// TODO : Mirar los ejs de Eider que tengan hasheos y demás

/*
Elegir opción del menú:
1) Ver catalogo de subastas
2) Hacer puja (firmada digitalmente)
3) Salir

1) →
Artículos en subasta:
- 1, nombre, precio, mejor postor
- 2, nombre, precio, mejor postor
- 3, nombre, precio, mejor postor

2) →
Introducir: id artículo
Introducir: importe puja
Sacar: estado

Menú otra vez
 */