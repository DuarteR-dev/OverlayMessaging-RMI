package v1;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class ApplicationCible extends UnicastRemoteObject implements RemoteCible {
    private static final long serialVersionUID = 5359172776230388808L;
	private String adresseLogique;
    private List<RemoteRecouvrement> recouvrements;

    public ApplicationCible(String adresseLogique) throws RemoteException {
        super();
        this.adresseLogique = adresseLogique;
        this.recouvrements = new ArrayList<>();
    }

    @Override
    public String getAdresseLogique() throws RemoteException {
        return adresseLogique;
    }

    // Ajoute une référence distante de recouvrement à la cible
    public void addRecouvrement(RemoteRecouvrement recouvrement) {
        recouvrements.add(recouvrement);
    }

    @Override
    public void recevoirContenu(String contenu, String recouvrementEmetteur) throws RemoteException {
        System.out.println("[" + adresseLogique + "] reçoit : " + contenu + " (transmis par " + recouvrementEmetteur + ")");
    }

    // Méthode permettant d'envoyer un contenu via tous les recouvrements associés
    public void envoyerContenu(String contenu) throws RemoteException {
        System.out.println("[" + adresseLogique + "] envoie : " + contenu);
        for (RemoteRecouvrement recouvrement : recouvrements) {
            System.out.println("   [" + adresseLogique + "] Envoi vers le recouvrement " + recouvrement.getAdresseLogique());
            recouvrement.transfererContenu(contenu);
        }
    }
}
