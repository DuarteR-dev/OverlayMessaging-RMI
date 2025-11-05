package v0;

import java.util.ArrayList;
import java.util.List;

public class ApplicationCible {
    private String adresseLogique;
    private List<ApplicationRecouvrement> recouvrements;
    
    public ApplicationCible(String adresseLogique) {
        this.adresseLogique = adresseLogique;
        this.recouvrements = new ArrayList<>();
    }
    
    public String getAdresseLogique() {
        return adresseLogique;
    }
    
    // Ajoute un REC à la liste et informe ce REC que cette cible lui est connectée
    public void addRecouvrement(ApplicationRecouvrement recouvrement) {
        recouvrements.add(recouvrement);
        recouvrement.addCible(this);
    }
    
    // Méthode de réception notifiée par un REC : la cible affiche le message reçu et indique quel REC l'a transmis.
    public void recevoirContenu(String contenu, String recouvrementEmetteur) {
        System.out.println("[" + adresseLogique + "] reçoit : " + contenu + " (transmis par " + recouvrementEmetteur + ")");
    }
    
    // Ancienne méthode éventuellement conservée si besoin
    public void recevoirContenu(String contenu) {
        System.out.println("[" + adresseLogique + "] reçoit : " + contenu);
    }
    
    public void envoyerContenu(String contenu) {
        System.out.println("[" + adresseLogique + "] envoie : " + contenu);
        
        // Première boucle : affichage de l'envoi vers chaque REC associé
        for (ApplicationRecouvrement recouvrement : recouvrements) {
            System.out.println("   [" + adresseLogique + "] Envoi vers l'application de recouvrement " + recouvrement.getAdresseLogique());
        }
        
        // Deuxième boucle : déclenchement du transfert de contenu par chaque REC
        for (ApplicationRecouvrement recouvrement : recouvrements) {
            recouvrement.transfererContenu(contenu);
        }
    }
}
