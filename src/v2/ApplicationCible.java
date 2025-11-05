package v2;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class ApplicationCible extends UnicastRemoteObject implements RemoteCible {
    private static final long serialVersionUID = 8501579734433908135L;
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

    public void addRecouvrement(RemoteRecouvrement recouvrement) {
        recouvrements.add(recouvrement);
    }

    @Override
    public void recevoirContenu(String contenu, String recouvrementEmetteur) throws RemoteException {
        System.out.println("[" + adresseLogique + "] reçoit (via arbre): " + contenu + " (transmis par " + recouvrementEmetteur + ")");
    }

    public void envoyerContenu(String contenu) throws RemoteException {
        System.out.println("[" + adresseLogique + "] initie diffusion arbre: " + contenu);
        for (RemoteRecouvrement recouvrement : recouvrements) {
            recouvrement.diffuserContenuArbre(contenu, "");
        }
    }
}
