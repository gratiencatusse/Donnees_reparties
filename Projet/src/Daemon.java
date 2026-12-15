import java.rmi.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import java.net.InetAddress;
import java.nio.file.*;


public class Daemon extends Thread {

    Directory baseDonnees;
    String username;
    List<String> filenames;

    public Daemon(String id){
        

        //le dossier des films
        Path folder = Path.of("shared");
        filenames = new ArrayList<String>();
        //parcourir le dossier
        try (Stream<Path> flux = Files.list(folder)) {
            flux.filter(Files::isRegularFile).forEach(fichier -> System.out.println(fichier.size()));
        } catch (Exception e) {e.printStackTrace();};

        try {
            //uri du Daemon
            this.username = "//"+InetAddress.getLocalHost().getHostName()+"2000/" + id + "/demon";

            //stub de la base de données
            this.baseDonnees = (Directory)Naming.lookup("//"+InetAddress.getLocalHost().getHostName()+":2000/directory");
            //envoyer les informations à la base de donnée
            this.baseDonnees.register(this.username, this.filenames);
        } catch (Exception e) { e.printStackTrace();}
    }

    public void run() {

    }
    public static void main(String[] args){
        new Daemon("morello").start();;
    }

}