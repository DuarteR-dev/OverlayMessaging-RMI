package v3;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Map;

public interface RemoteRecouvrement extends Remote {
    void diffuserContenuArbre(String contenu, String chemin) throws RemoteException;
    
    String getAdresseLogique() throws RemoteException;
    
    void addCible(RemoteCible cible) throws RemoteException;
    
    Map<String, ApplicationRecouvrement.RoutingEntry> getRoutingTable() throws RemoteException;
}
