package v2;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RemoteCible extends Remote {
    void recevoirContenu(String contenu, String recouvrementEmetteur) throws RemoteException;
    
    String getAdresseLogique() throws RemoteException;
}
