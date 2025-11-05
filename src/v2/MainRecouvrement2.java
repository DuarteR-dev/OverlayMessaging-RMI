package v2;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class MainRecouvrement2 {
    public static void main(String[] args) {
        try {
            // MainRecouvrement pour REC2
            LocateRegistry.createRegistry(1099);
            ApplicationRecouvrement recouvrement = new ApplicationRecouvrement("REC2");
            recouvrement.addDescriptionLien(new DescriptionLien("REC1", "198.18.61.83", 1099, 1, "Liaison cuivre"));
            Naming.rebind("rmi://198.18.61.84:1099/REC2", recouvrement);
            System.out.println("Serveur REC2 lancé sur 198.18.61.84");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}