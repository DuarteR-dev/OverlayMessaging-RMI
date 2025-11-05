package v4;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface RemoteCible extends Remote {
    void recevoirContenu(String contenu, String recouvrementEmetteur) throws RemoteException;
    
    String getAdresseLogique() throws RemoteException;

	List<String> getGroupes() throws RemoteException;
}
