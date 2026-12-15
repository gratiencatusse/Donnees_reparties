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

    Directory baseDonnees;
    String username;
    HashMap<String,Long> filedata;

    public Daemon(String id){
        

        //le dossier des films
        File folder = new File("shared");
        this.filedata = new HashMap<String,Long>();
        //parcourir le dossier
        for (File item : folder.listFiles()){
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