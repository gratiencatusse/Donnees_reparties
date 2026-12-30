import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.net.*;
import java.io.*;
import java.rmi.*;
import java.rmi.Naming;


public class Download extends Thread {

    static Random rand = new Random();
    static int numPort = 2000;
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
            nomMachines = p.whohas(nomFilm);
            Taillefilm = p.getsize(nomFilm);
            int nbMachines = Math.min(nomMachines.size(), max);
            if (nbMachines == 0) {
                System.out.println("Personne a le film sur son pc");
                return;
            }
            new RandomAccessFile(nomFilm, "rw").setLength(Taillefilm);
            System.out.println("Downloading files..."); 
            long tailleMorceau = Taillefilm / nbMachines;
            Thread[] threads = new Thread[nbMachines];

            //while (true) {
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

            //}
        	} catch (Exception ex) {
            	ex.printStackTrace();
        	}


    }

    public void run() {
        try {
            System.out.println("Downloading files..."); 
            String host = nomPersonne.replaceFirst("^//", "").split("[:/]")[0];
            Socket s = new Socket(host, numPort);
            InputStream cis = s.getInputStream();
            OutputStream cos = s.getOutputStream();
            cos.write((nomFilm + ":" + debut + ":" + fin + "\n").getBytes());
            cos.flush();
            RandomAccessFile raf = new RandomAccessFile(nomFilm, "rw");
            raf.seek(debut);
            byte buff[] = new byte[1024];
            long aLire = fin - debut;
            long totalRead = 0;
            int i = 1;
            while (totalRead < aLire) {
                i++;
                int r = cis.read(buff, 0, (int) Math.min(buff.length, aLire - totalRead));
                if( r != -1 ) {
                    break;
                }
                raf.write(buff, 0, r);
                totalRead += r;
                System.out.println("Morceau" + i + "téléchargé depuis " + host);
            }
            raf.close();
            s.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



                //ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
                //OutputStream os = s.getOutputStream();
                //int bloc =(int) ois.readObject();
                //s.getOutputStream().write(film[bloc]);
}
