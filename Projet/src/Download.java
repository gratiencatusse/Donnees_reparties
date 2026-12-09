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
    static int max = 10;

    Socket s;
    String nomPersonne;
    public Download (Socket s, String nomPersonne) {this.s = s; this.nomPersonne = nomPersonne;};

    public static byte[][] chargerFilm {

    }
    public static void main(String[] args) throws Exception {
        nomFilm = args[0];
        ServerSocket ss;

        try {
            ss =  new ServerSocket(2000);
            Directory p = (Directory)Naming.lookup("//localhost:2000/directory");
            nomMachines = p.whohas(nomFilm);
            Byte [][] film = chargerFilm(nomFilm);
            int nbuser = nomMachines.size();
            for (int i = 0 ; i <(Math.min(nbuser,max)); i++) {
                Socket s = ss.accept();
                new Download(s).start();
            }
            while (true) {
                ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                OutputStream os = s.getOutputStream();
                int bloc =(int) ois.readObject();
                s.getOutputStream().write(film[bloc]);
            }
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
