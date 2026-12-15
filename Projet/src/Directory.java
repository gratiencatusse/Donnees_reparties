import java.rmi.*;
import java.util.List;

public interface Directory extends Remote {
    public void register(String daemon, List<String> filenames) throws RemoteException;
    public List<String> whohas(String filename) throws RemoteException;
    public void unregister(String daemon) throws RemoteException;
    public long getsize(String filename) throws RemoteException;
}
