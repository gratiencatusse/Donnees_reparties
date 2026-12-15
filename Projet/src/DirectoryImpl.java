import java.net.InetAddress;
import java.rmi.*;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class DirectoryImpl extends java.rmi.server.UnicastRemoteObject implements Directory {
    private HashMap<String, List<String>> files ;

    public DirectoryImpl() throws RemoteException{
        this.files = new HashMap<String, List<String>>();
    }

    public void register(String daemon, List<String> filenames) throws RemoteException{

        List<String> new_files = filenames; //la liste des fichiers que personne n'a pour les créer à la fin
        
        //enregistrer le nom sur les fichiers déjà existants
        //on parcours l'ensemble des fichiers et leurs utilisateurs associés
        for (Map.Entry<String, List<String>> file : this.files.entrySet()){
            //on parcour les fichiers         
            if (filenames.contains(file.getKey())) {
                //le fichier est trouvé, ce n'est donc pas un nouveau fichier
                file.getValue().add(daemon);
                new_files.remove(file.getKey());
            }
        }
        //créer de nouveaux film et y assigner leur proprio
        for (String file : new_files){
            List<String> users = new ArrayList<String>();
            users.add(daemon);
            this.files.put(file,users);
        }
        
    }

    public List<String> whohas(String filename) throws RemoteException{
        // retourner la liste des utilisateurs associés à un fichier
        return this.files.get(filename);
    }

    public void unregister(String daemon) throws RemoteException {

        List<String> files_to_supp = new ArrayList<String>(); //liste des fichiers à enlever car personne ne les a

        for (Map.Entry<String, List<String>> file : this.files.entrySet()){
            List<String> users = file.getValue();        
            if (users.contains(daemon)) {
                // si ce film est posséder par l'utilisateur, on le désenregistre
                users.remove(daemon);
                if (users.isEmpty()) {
                    files_to_supp.add(file.getKey());
                }
            }
        }

        //supprimer les nom de fichiers qui n'appartiennent plus à personne 
        for (String file : files_to_supp) {
            this.files.remove(file);
        }
    }

    public long getsize(String filename) throws RemoteException{
        //todo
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
