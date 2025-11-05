package v1;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class MainRecouvrement {
    public static void main(String[] args) {
        try {
            // Démarrer le registre RMI sur le port 1099
            LocateRegistry.createRegistry(1099);
            // Créer une instance de recouvrement
            ApplicationRecouvrement recouvrement = new ApplicationRecouvrement("REC1");
            
            // Ajouter quelques descriptions de lien (configurations statiques)
            recouvrement.addDescriptionLien(new DescriptionLien("REC2", "192.168.1.2", 8080, 1, "Liaison fibre"));
            recouvrement.addDescriptionLien(new DescriptionLien("REC3", "192.168.1.3", 8080, 2, "Liaison cuivre"));

            // Binder l'objet distant dans le registre RMI
            Naming.rebind("rmi://localhost:1099/RecouvrementREC1", recouvrement);
            System.out.println("ServeurRecouvrement: REC1 est lancé et lié dans le registre RMI.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
