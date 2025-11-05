package v3;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class MainRecouvrement1 {
    public static void main(String[] args) {
        try {
        	// MainRecouvrement pour REC1
            LocateRegistry.createRegistry(1099);
            ApplicationRecouvrement recouvrement = new ApplicationRecouvrement("REC1");
            recouvrement.addDescriptionLien(new DescriptionLien("REC2", "198.18.61.85", 1099, 1, "Lien REC1-REC3\""));
            recouvrement.addDescriptionLien(new DescriptionLien("REC3", "198.18.61.86", 1099, 1, "Lien REC1-REC3"));
            Naming.rebind("rmi://198.18.61.84:1099/REC1", recouvrement);
            System.out.println("REC1 lancé sur 198.18.61.84.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}