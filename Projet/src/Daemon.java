import java.rmi.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import java.io.IOException;
import java.net.InetAddress;
import java.io.File;
import java.util.HashMap;
import java.util.Scanner;


public class Daemon extends Thread {

    private Directory baseDonnees;
    private String username;
    private File folder;
    private HashMap<String,Long> filedata;

    public Daemon(String id){
        

        //le dossier des films
        this.folder = new File("shared");
        this.filedata = new HashMap<String,Long>();
        //parcourir le dossier
        for (File item : this.folder.listFiles()){
            if (item.isFile()) {
                this.filedata.put(item.getName(),item.length());
            }
        }
        try {
            //uri du Daemon
            this.username = "//"+InetAddress.getLocalHost().getHostName()+"2000/" + id + "/demon";

            //stub de la base de données
            this.baseDonnees = (Directory)Naming.lookup("//"+InetAddress.getLocalHost().getHostName()+":2000/directory");
            //envoyer les informations à la base de donnée
            this.baseDonnees.register(this.username, this.filedata);
        } catch (Exception e) { e.printStackTrace();}
    }

    public void run() {
        ServerSocket ss = new ServerSocket(2000);
        while (true) {
                //tabulation bizarre
                //connection au client
                Socket clientskt = ss.accept();
                InputStream inclient = clientskt.getInputStream();
                OutputStream toclient = clientskt.getOutputStream();

                //trouver le fichier et sa section a envoyer
                byte buffer = new byte[1024];
                String request;
                String output;
                while (output = inclient.read(buffer) != -1){
                        request +=output;
                }
                String[] requestinfos = request.split(":");
                String filenametosend = requestinfos[0];
                //(meilleure conversion à faire);
                String beginsection = Integer.valueOf(requestinfos[1]);
                Sstring endsection = Integer.valueOf(requestinfos[2]);
                
                //parcourir les fichiers
                boolean filefound = false;
                for (File item : this.folder.listFiles()) {
                        if (item.isFile() && item.getName() == filenametosend){
                                //envoyer le segment du fichier
                                //item n'a pas le bon type (à corriger)
                                toclient.write(item,beginsection,endsection);
                                filefound = true;
                                break;
                        }
                }
                if (!filfound){
                        //cas dd'erreur à développer
                        toclient.write("");
                }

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
        new Daemon(id).start();;
    }

}
