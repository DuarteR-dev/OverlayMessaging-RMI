package v3;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class ApplicationCible extends UnicastRemoteObject implements RemoteCible {
    private static final long serialVersionUID = 8501579734433908135L;
    private String adresseLogique;
    private List<RemoteRecouvrement> recouvrements;
    private List<String> messagesRecus;

    public ApplicationCible(String adresseLogique) throws RemoteException {
        super();
        this.adresseLogique = adresseLogique;
        this.recouvrements = new ArrayList<>();
        this.messagesRecus = new ArrayList<>();
        
        // Thread pour ecouter les messages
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

    @Override
    public String getAdresseLogique() throws RemoteException {
        return adresseLogique;
    }

    public void addRecouvrement(RemoteRecouvrement recouvrement) {
        recouvrements.add(recouvrement);
    }

    @Override
    public void recevoirContenu(String contenu, String recouvrementEmetteur) throws RemoteException {
        synchronized (messagesRecus) {
            messagesRecus.add(contenu + " (transmis par " + recouvrementEmetteur + ")");
        }
    }

    public void envoyerContenu(String contenu) throws RemoteException {
        System.out.println("[" + adresseLogique + "] Initie la diffusion du message: " + contenu);
        for (RemoteRecouvrement recouvrement : recouvrements) {
            recouvrement.diffuserContenuArbre(contenu, "");
        }
    }
}
