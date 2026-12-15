import java.net.InetAddress;
import java.rmi.*;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class DirectoryImpl extends java.rmi.server.UnicastRemoteObject implements Directory {
    private HashMap<String, List<String>> files ;
    private HashMap<String, Long> filessizes ;


    public DirectoryImpl() throws RemoteException{
        this.files = new HashMap<String, List<String>>();
        this.filessizes = new HashMap<String, Long>();
    }

    public void register(String daemon, HashMap<String,Long> filenames) throws RemoteException{

        HashMap<String,Long> new_files = filenames; //la liste des fichiers que personne n'a pour les créer à la fin
        
        //enregistrer le nom sur les fichiers déjà existants
        //on parcours l'ensemble des fichiers et leurs utilisateurs associés
        for (Map.Entry<String, List<String>> file : this.files.entrySet()){
            //on parcour les fichiers         
            if (filenames.containsKey(file.getKey())) {
                //le fichier est trouvé, ce n'est donc pas un nouveau fichier
                //on ajoute le nom au fichier correspondant
                this.files.get(file.getKey()).add(daemon);
                new_files.remove(file.getKey());
            }
        }
        //créer de nouveaux film et y assigner leur proprio
        for (Map.Entry<String,Long> filesize : new_files.entrySet()){
            List<String> users = new ArrayList<String>();
            users.add(daemon);
            //ajouter le nouveau film
            this.files.put(filesize.getKey(),users);
            //ajoute la nouvelle taille du film
            this.filessizes.put(filesize.getKey(),filesize.getValue());
        }
        System.out.println(this.files);
        System.out.println(this.filessizes);
        System.out.println("enregistrement fini !");
        
    }

    public List<String> whohas(String filename) throws RemoteException{
        // retourner la liste des utilisateurs associés à un fichier
        return this.files.get(filename);
    }

    public void unregister(String daemon) throws RemoteException {

        List<String> files_to_supp = new ArrayList<String>(); //liste des fichiers à enlever car personne ne les a
        
        //on parcours les fichiers de la base de donnée
        for (Map.Entry<String, List<String>> file : this.files.entrySet()){
            List<String> users = file.getValue();        
            if (users.contains(daemon)) {
                // si ce film est possédé par l'utilisateur, on le désenregistre
                users.remove(daemon);
                if (users.isEmpty()) {
                    files_to_supp.add(file.getKey());
                }
            }
        }

        //supprimer les nom de fichiers qui n'appartiennent plus à personne 
        for (String file : files_to_supp) {
            this.files.remove(file);
            this.filessizes.remove(file);
        }
    }

    public long getsize(String filename) throws RemoteException{
        return this.filessizes.get(filename);
    }

    public static void main(String[] args){
        try {
            String uri =  "//" +InetAddress.getLocalHost().getHostName()+":2000/directory";
            DirectoryImpl d = new DirectoryImpl();

            java.rmi.registry.LocateRegistry.createRegistry(2000);
            Naming.rebind(uri,d);

        } catch (Exception e) {e.printStackTrace();}
    }

    
}
