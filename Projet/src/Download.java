import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Download extends Thread {

    Socket s;
    public Download (Socket s) {this.s = s;};

    public static void main(String[] args) throws Exception {
        ServerSocket ss;
        try {
            ss =  new ServerSocket(8080);
            while (true) {
                Socket s = ss.accept();
                new Download(s).start();
            }
            } catch (IOException e) {
                e.printStackTrace();
            }
    }

    public void run() {
        System.out.println("Downloading files...");
    }
}
