package v1;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class ApplicationRecouvrement extends UnicastRemoteObject implements RemoteRecouvrement {
    private static final long serialVersionUID = -6801430801734865767L;
	private String adresseLogique;
    private List<DescriptionLien> descriptionsLien;
    private List<RemoteCible> cibles;

    public ApplicationRecouvrement(String adresseLogique) throws RemoteException {
        super();
        this.adresseLogique = adresseLogique;
        this.descriptionsLien = new ArrayList<>();
        this.cibles = new ArrayList<>();
    }

    public void addDescriptionLien(DescriptionLien lien) {
        descriptionsLien.add(lien);
    }

    public List<DescriptionLien> getDescriptionsLien() {
        return descriptionsLien;
    }

    @Override
    public void addCible(RemoteCible cible) throws RemoteException {
        cibles.add(cible);
        System.out.println("[" + adresseLogique + "] Cible " + cible.getAdresseLogique() + " ajoutée.");
    }

    @Override
    public void transfererContenu(String contenu) throws RemoteException {
        System.out.println("[" + adresseLogique + "] transfère : " + contenu);
        // Affichage des transferts via les descriptions de lien
        for (DescriptionLien lien : descriptionsLien) {
            System.out.println("   [" + adresseLogique + "] Envoi vers " + lien.getAdresseLogiqueVoisine() +
                    " via " + lien.getIp() + ":" + lien.getPort() +
                    " (Métrique: " + lien.getMetrique() + ")");
        }
        // Notifier toutes les cibles enregistrées
        for (RemoteCible cible : cibles) {
            cible.recevoirContenu(contenu, adresseLogique);
        }
    }

    @Override
    public String getAdresseLogique() throws RemoteException {
        return adresseLogique;
    }
}
