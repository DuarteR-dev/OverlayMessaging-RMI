package v0;

public class Main {
    public static void main(String[] args) {
        // Création des applications de recouvrement avec leurs adresses logiques.
        ApplicationRecouvrement recouvrement1 = new ApplicationRecouvrement("REC1");
        ApplicationRecouvrement recouvrement2 = new ApplicationRecouvrement("REC2");
        ApplicationRecouvrement recouvrement3 = new ApplicationRecouvrement("REC3");
        
        // Configuration des liaisons statiques entre les applications de recouvrement.
        // REC1 -> REC2
        recouvrement1.addDescriptionLien(new DescriptionLien("REC2", "192.168.1.2", 8080, 1, "Liaison fibre"));
        // REC1 -> REC3
        recouvrement1.addDescriptionLien(new DescriptionLien("REC3", "192.168.1.3", 8080, 2, "Liaison cuivre"));
        
        // REC2 -> REC1
        recouvrement2.addDescriptionLien(new DescriptionLien("REC1", "192.168.1.1", 8080, 1, "Liaison fibre"));
        // REC2 -> REC3
        recouvrement2.addDescriptionLien(new DescriptionLien("REC3", "192.168.1.3", 8080, 1, "Liaison fibre"));
        
        // REC3 -> REC1
        recouvrement3.addDescriptionLien(new DescriptionLien("REC1", "192.168.1.1", 8080, 2, "Liaison cuivre"));
        // REC3 -> REC2
        recouvrement3.addDescriptionLien(new DescriptionLien("REC2", "192.168.1.2", 8080, 1, "Liaison fibre"));
        
        // Création des applications cibles et association à plusieurs applications de recouvrement.
        ApplicationCible cible1 = new ApplicationCible("CIBLE1");
        cible1.addRecouvrement(recouvrement1);
        cible1.addRecouvrement(recouvrement2);
        
        ApplicationCible cible2 = new ApplicationCible("CIBLE2");
        cible2.addRecouvrement(recouvrement2);
        cible2.addRecouvrement(recouvrement3);
        
        cible1.envoyerContenu("Message de test pour le réseau de recouvrement");
        

    }
}
