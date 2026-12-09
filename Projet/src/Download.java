import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.net.*;
import java.io.*;
import java.rmi.*;
import java.rmi.Naming;


public class Download extends Thread {

    static Random rand = new Random();
    static int numPort = 8080;
    static String nomFilm;
    static int nbHosts;
    static List<String> nomMachines = new ArrayList<>();

    Socket s;
    public Download (Socket s) {this.s = s;};

    public static byte[][] chargerFilm {

    }
    public static void main(String[] args) throws Exception {
        nomFilm = args[0];
        ServerSocket ss;
        try {
            ss =  new ServerSocket(2000);
            Byte [][] film = chargerFilm(nomFilm);

            while (true) {
                Socket s = ss.accept();
                ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                OutputStream os = s.getOutputStream();
                int bloc =(int) ois.readObject();
                s.getOutputStream().write(film[bloc]);
                new Download(s).start();
            }
            } catch (IOException e) {
                e.printStackTrace();
            }

        try {
            Directory p = (Directory)Naming.lookup("//localhost:2000/directory");
            nomMachines = p.whoas(nomFilm);
        	} catch (Exception ex) {
            	ex.printStackTrace();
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
