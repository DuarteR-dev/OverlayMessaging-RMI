package v4;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Map;

public interface RemoteRecouvrement extends Remote {
    // Diffusion classique
    void diffuserContenuArbre(String messageId, String source, String contenu, String chemin, int cost, String sender) throws RemoteException;
    
    // Diffusion restreinte -> diffuser qu'à un groupe
    void diffuserContenuArbreRestreint(String messageId, String source, String contenu, String chemin, int cost, String sender, String groupeCible) throws RemoteException;
    
    String getAdresseLogique() throws RemoteException;
    
    void addCible(RemoteCible cible) throws RemoteException;
    
    Map<String, ApplicationRecouvrement.RoutingEntry> getRoutingTable() throws RemoteException;
}
