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
    static long Taillefilm;


    //Socket s;
    String nomPersonne;
    long debut;
    long fin;
    public Download (String nomPersonne, long debut, long fin) {this.nomPersonne = nomPersonne; this.debut = debut; this.fin = fin;};


    public static void main(String[] args) throws Exception {
        nomFilm = args[0];
        //ServerSocket ss;

        try {
            //ss =  new ServerSocket(2000);
            Directory p = (Directory)Naming.lookup("//localhost:2000/directory");
            List<String> nomMachines = p.whohas(nomFilm);
            Taillefilm = p.getsize(nomFilm);
            int nbMachines = Math.min(nomMachines.size(), max);
            if (nbMachines == 0) {
                System.out.println("Personne a le film sur son pc");
                return;
            }
            System.out.println("Downloading files..."); 
            long tailleMorceau = Taillefilm / nbMachines;
            Thread[] threads = new Thread[nbMachines];

            while (true) {
                for (int i = 0 ; i < nbMachines; i++) {
                    long debut = i * tailleMorceau;
                    long fin;
                    if (i == nbMachines - 1) {
                        fin = Taillefilm;
                    } else {
                        fin = (i + 1) * tailleMorceau;
                    }
                    //Socket s = ss.accept();
                    threads[i] = new Download(nomMachines.get(i), debut, fin);
                    threads[i].start();
                }
                for (int i = 0 ; i < nbMachines; i++) {
                    threads[i].join();
                }
                System.out.println("Download fini"); 

            }
        	} catch (Exception ex) {
            	ex.printStackTrace();
        	}


    }

    public void run() {
        try {
            Socket s2 = new Socket("localhost", 2000);
            System.out.println("Downloading files..."); 
            Byte [][] film = chargerFilm(nomFilm);
            InputStream cis = s.getInputStream();
            OutputStream cos = s.getOutputStream();
            InputStream sis = s2.getInputStream();
            OutputStream sos = s2.getOutputStream();
            byte buff[] = new byte[1024];
            long totalRead = 0;
            while (totalRead < Taillefilm) {
                int r = cis.read(buff); 
                r = sis.read(buff);
                if( r != -1 ) {
                    sos.write(buff,0,r);
                    cos.write(buff,0,r); //socket outputstream
                    totalRead += r;
                }
            }
            s.close();
            s2.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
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


                //ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                //OutputStream os = s.getOutputStream();
                //int bloc =(int) ois.readObject();
                //s.getOutputStream().write(film[bloc]);
}
