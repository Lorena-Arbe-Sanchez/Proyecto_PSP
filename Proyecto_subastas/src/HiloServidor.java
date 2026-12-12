import Clases.Articulo;
import Clases.Puja;
import Clases.Usuario;

import java.net.Socket;
import java.util.ArrayList;

// Gestionará las peticiones de un cliente conectado.

public class HiloServidor extends Thread {

    private Socket socket;
    private ArrayList<Usuario> listaUsuarios;
    private ArrayList<Articulo> listaArticulos;
    private ArrayList<Puja> listaPujas;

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

        //
    }
}