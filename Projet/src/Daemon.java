import java.rmi.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import java.io.IOException;
import java.net.InetAddress;
import java.io.BufferedReader;
import java.io.File;
import java.util.HashMap;
import java.util.Scanner;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;


public class Daemon extends Thread {

    private Directory baseDonnees;
    private String username;
    private File folder;
    private HashMap<String,Long> filedata;
    protected Socket clientskt;

    public Daemon(String id){
        

        //le dossier des films
        this.folder = new File("../shared");
        this.filedata = new HashMap<String,Long>();
        //parcourir le dossier
        for (File item : this.folder.listFiles()){
            if (item.isFile()) {
                this.filedata.put(item.getName(),item.length());
            }
        }
        try {
            //uri du Daemon
            this.username = "//"+InetAddress.getLocalHost().getHostName()+":2000/" + id + "/demon";

            //stub de la base de données
            this.baseDonnees = (Directory)Naming.lookup("//"+InetAddress.getLocalHost().getHostName()+":2000/directory");
            //envoyer les informations à la base de donnée
            this.baseDonnees.register(this.username, this.filedata);
        } catch (Exception e) { e.printStackTrace();}
    }

    public void run() {
        try {
            InputStream inclient = this.clientskt.getInputStream();
            OutputStream toclient = this.clientskt.getOutputStream();
            //trouver le fichier et sa section a envoyer
            byte[] buffer = new byte[1024];
            String request = "";
            int lu;

        
            while ((lu = inclient.read(buffer)) != -1) {
                request += new String(buffer, 0, lu);
            }
            System.out.println("request : " + request);
            String[] requestinfos = request.split(":");
            String filenametosend = requestinfos[0];
            //(meilleure conversion à faire);
            long beginsection = Long.parseLong(requestinfos[1]);
            long endsection = Long.parseLong(requestinfos[2]);
            
            //parcourir les fichiers
            boolean filefound = false;
            for (File item : this.folder.listFiles()) {
                if (item.isFile() && item.getName() == filenametosend){
                    //envoyer le segment du fichier
                    //item n'a pas le bon type (à corriger)
                    //toclient.write(item,beginsection,endsection);
                    try (RandomAccessFile raf = new RandomAccessFile(item, "r")) {
                        //mise du curseur au début de la section
                        raf.seek(beginsection);
                        //initialisation de la taille restante à envoyer
                        long remaining = endsection - beginsection;
                        byte[] buf = new byte[8192];
                        while (remaining > 0) {
                            int n = raf.read(buf, 0, (int) Math.min(buf.length, remaining));
                            if (n == -1) break;
                            System.out.println("remaining : " + remaining);
                            toclient.write(buf, 0, n);
                            remaining -= n;
                        }
                        toclient.flush();
                    } catch (IOException e) {e.printStackTrace();}
                    //fichier bien trouvé
                    filefound = true;
                    //on peut arrêter de chercher le fichier
                    break;
                }
            }
            if (!filefound){
                //cas dd'erreur à développer
                toclient.write("ERR\n".getBytes());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args){
        String id;
        try {
            id = args[0];
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("entrez un identifiant : ");
            Scanner scan = new Scanner(System.in);
            id = scan.nextLine();
            scan.close();
        }
        //new Daemon(id).start();;
        try {
            Daemon d = new Daemon(id);
            ServerSocket ss = new ServerSocket(2001);
            while (true) {
                    //initialiser la socket de communication avec le client
                    d.clientskt = ss.accept();
                    System.out.println("signal reçu");
                    //
                    d.start();
            }
        } catch (Exception e) { e.printStackTrace();}
    }

}
