package v1;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RemoteRecouvrement extends Remote {
    void transfererContenu(String contenu) throws RemoteException;
    
    String getAdresseLogique() throws RemoteException;
    
    void addCible(RemoteCible cible) throws RemoteException;
}
