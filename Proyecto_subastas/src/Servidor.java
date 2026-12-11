import Clases.Articulo;
import Clases.Usuario;

import javax.swing.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// Abrirá el servidor y aceptará conexiones.

public class Servidor {

    static void main(String[] args) throws IOException, ClassNotFoundException {

        // Crear Base de Datos local

        // todo : guardar usuarios, articulos y pujas (11/12/2026)

        // ArrayList para guardar los usuarios
        ArrayList<Usuario> listaUsuarios = new ArrayList<>();
        listaUsuarios.add(new Usuario("", "", "", 20, "", "Usuario1", "Usuario1+"));
        listaUsuarios.add(new Usuario("", "", "", 20, "", "Usuario2", "Usuario2+"));
        listaUsuarios.add(new Usuario("", "", "", 20, "", "Usuario3", "Usuario3+"));

        // ArrayList para guardar el listado de artículos en subasta
        ArrayList<Articulo> listaArticulos = new ArrayList<>();
        listaArticulos.add(new Articulo(1, "", 1f, listaUsuarios.get(0)));
        // todo : hacer 10 (11/12/2026)


        int puerto = 6000;

        ServerSocket servidor = new ServerSocket(puerto);

        Socket socket = servidor.accept();

        // Crearlo ya que hay que declararlo antes que el input (aunque lo utilizaremos después)
        ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());

        System.out.println("Servidor TCP multicliente escuchando en el puerto " + puerto);

        // Recibir objeto desde el cliente
        ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream());
        Usuario usuario = (Usuario) entrada.readObject();

        // Validar los datos del usuario para poder continuar
        String mensajeError = Validaciones.validarUsuario(usuario);

        // Si el mensaje de error tiene contenido, se mostrará el error
        // TODO : Hacer que lo muestre en bucle o como "throw Exception" o algo
        if (!mensajeError.isBlank()) {
            System.out.println(mensajeError);
        } else {
            // Continuar con el programa
            listaUsuarios.add(usuario);
            // todo : ¿algo más? (11/12/2026)
        }


        System.out.println("Cliente conectado desde " + socket.getInetAddress());

        System.out.println("Objeto recibido: parametro1=" + multiplicacion.getParametro1() +
                ", parametro2=" + multiplicacion.getParametro2());

        // Calcular resultado para poder mostrarlo y actualizar objeto
        int resultado = multiplicacion.getParametro1() * multiplicacion.getParametro2();
        System.out.println("Resultado calculado: " + resultado);
        multiplicacion.setResultado(resultado);

        // Enviar objeto actualizado al cliente
        salida.writeObject(multiplicacion);

        System.out.println("Objeto enviado al cliente.");

        socket.close();
        servidor.close();
    }
}