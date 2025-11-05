package v4;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class MainRecouvrement2 {
    public static void main(String[] args) {
        try {
            // MainRecouvrement pour REC2
            LocateRegistry.createRegistry(1099);
            ApplicationRecouvrement recouvrement = new ApplicationRecouvrement("REC2");
            recouvrement.addDescriptionLien(new DescriptionLien("REC1", "198.18.61.84", 1099, 1, "Lien REC2-REC1"));
            recouvrement.addDescriptionLien(new DescriptionLien("REC3", "198.18.61.86", 1099, 1, "Lien REC2-REC3"));
            Naming.rebind("rmi://198.18.61.85:1099/REC2", recouvrement);
            System.out.println("REC2 lancé sur 198.18.61.85");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}