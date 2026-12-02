import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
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

        // public void run() {
        // int target = LoadBalancer.rand.nextInt(LoadBalancer.nbHosts);
        // try {
        //     Socket s2 = new Socket(LoadBalancer.hosts[target],LoadBalancer.ports[target]);
        //     InputStream cis = s.getInputStream();
        //     OutputStream cos = s.getOutputStream();
        //     InputStream sis = s2.getInputStream();
        //     OutputStream sos = s2.getOutputStream();
        //     byte buff[] = new byte[1024];
        //     int r = cis.read(buff);
        //     sos.write(buff,0,r);
        //     r = sis.read(buff);
        //     cos.write(buff,0,r);
        //     s.close();
        //     s2.close();
                        
        // } catch (UnknownHostException e) {
        //     e.printStackTrace();
        // } catch (IOException e) {
        //     e.printStackTrace();
        // }
}
