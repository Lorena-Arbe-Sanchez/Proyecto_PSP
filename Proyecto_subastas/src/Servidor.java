import Clases.Usuario;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

// Abrirá el servidor y aceptará conexiones.

public class Servidor {

    static void main(String[] args) throws IOException, ClassNotFoundException {

        int puerto = 6000;

        ServerSocket servidor = new ServerSocket(puerto);

        Socket socket = servidor.accept();

        // Crearlo ya que hay que declararlo antes que el input (aunque lo utilizaremos después)
        ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());

        System.out.println("Servidor TCP multicliente escuchando en el puerto " + puerto);

        // TODO : Recibir objeto desde el cliente
        ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream());
        Usuario usuario = (Usuario) entrada.readObject();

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