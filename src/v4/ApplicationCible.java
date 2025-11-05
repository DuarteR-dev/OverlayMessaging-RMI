package v4;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;

public class ApplicationCible extends UnicastRemoteObject implements RemoteCible {
    private static final long serialVersionUID = 8501579734433908135L;
    private String adresseLogique;
    private List<RemoteRecouvrement> recouvrements;
    private List<String> messagesRecus;
    private List<String> groupes;
    
    public ApplicationCible(String adresseLogique, List<String> groupes) throws RemoteException {
        super();
        this.adresseLogique = adresseLogique;
        this.recouvrements = new ArrayList<>();
        this.messagesRecus = new ArrayList<>();
        this.groupes = groupes;
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    synchronized (messagesRecus) {
                        if (!messagesRecus.isEmpty()) {
                            for (String message : messagesRecus) {
                                System.out.println("[" + adresseLogique + "] Nouveau message reçu: " + message);
                            }
                            messagesRecus.clear();
                        }
                    }
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
    
    public ApplicationCible(String adresseLogique) throws RemoteException {
        this(adresseLogique, new ArrayList<>());
        this.groupes.add("default");
    }
    
    @Override
    public String getAdresseLogique() throws RemoteException {
        return adresseLogique;
    }
    
    @Override
    public List<String> getGroupes() throws RemoteException {
        return groupes;
    }
    
    public void addRecouvrement(RemoteRecouvrement recouvrement) {
        recouvrements.add(recouvrement);
    }
    
    @Override
    public void recevoirContenu(String contenu, String recouvrementEmetteur) throws RemoteException {
        synchronized (messagesRecus) {
//            messagesRecus.add(contenu + " (transmis par " + recouvrementEmetteur + ")");
        	messagesRecus.add(contenu);
        }
    }
    
    /**
     * Envoi normal
     */
    public void envoyerContenu(String contenu) throws RemoteException {
        String messageId = UUID.randomUUID().toString();
        System.out.println("[" + adresseLogique + "] Initie la diffusion du message: " + contenu + " (ID: " + messageId + ")");
        for (RemoteRecouvrement recouvrement : recouvrements) {
            recouvrement.diffuserContenuArbre(messageId, adresseLogique, contenu, "", 0, adresseLogique);
        }
    }
    
    /**
     * Envoi restreint a un groupe
     */
    public void envoyerContenuRestreint(String contenu, String groupeCible) throws RemoteException {
        String messageId = UUID.randomUUID().toString();
        System.out.println("[" + adresseLogique + "] Initie la diffusion restreinte du message: " + contenu + " pour le groupe " + groupeCible + " (ID: " + messageId + ")");
        for (RemoteRecouvrement recouvrement : recouvrements) {
            recouvrement.diffuserContenuArbreRestreint(messageId, adresseLogique, contenu, "", 0, adresseLogique, groupeCible);
        }
    }
}
