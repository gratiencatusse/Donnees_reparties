import java.rmi.*;
import java.util.HashMap;
import java.util.List;

public interface Directory extends Remote {
    //daemon : uri du demon client
    //filenames : map des nomdes des fichiers clients associés à leur taile
    public void register(String daemon, HashMap<String,Long> filenames) throws RemoteException;
    public List<String> whohas(String filename) throws RemoteException;
    public void unregister(String daemon) throws RemoteException;
    public long getsize(String filename) throws RemoteException;
}
