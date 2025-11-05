package v0;

import java.util.ArrayList;
import java.util.List;

public class ApplicationRecouvrement {
    private String adresseLogique;
    private List<DescriptionLien> descriptionsLien;
    // Nouvelle liste pour enregistrer les cibles connectées à ce REC
    private List<ApplicationCible> cibles;
    
    public ApplicationRecouvrement(String adresseLogique) {
        this.adresseLogique = adresseLogique;
        this.descriptionsLien = new ArrayList<>();
        this.cibles = new ArrayList<>();
    }
    
    public String getAdresseLogique() {
        return adresseLogique;
    }
    
    public void addDescriptionLien(DescriptionLien lien) {
        descriptionsLien.add(lien);
    }
    
    public List<DescriptionLien> getDescriptionsLien() {
        return descriptionsLien;
    }
    
    // Permet d'ajouter une cible connectée à ce REC
    public void addCible(ApplicationCible cible) {
        cibles.add(cible);
    }
    
    // Simule le transfert du contenu via chacune des liaisons statiques configurées.
    // Après affichage, notifie toutes les cibles associées en indiquant que le message a été transmis par ce REC.
    public void transfererContenu(String contenu) {
        System.out.println("[" + adresseLogique + "] transfère : " + contenu);
        
        for (DescriptionLien lien : descriptionsLien) {
            System.out.println("   [" + adresseLogique + "] Envoi vers l'application "+ lien.getAdresseLogiqueVoisine() +
                    " via " + lien.getIp() + ":" + lien.getPort() +
                    " (Métrique: " + lien.getMetrique() + ")");
        }
        // Notifier toutes les cibles connectées à ce REC
        for (ApplicationCible cible : cibles) {
            cible.recevoirContenu(contenu, adresseLogique);
        }
    }
}
