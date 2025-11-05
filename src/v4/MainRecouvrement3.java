package v4;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class MainRecouvrement3 {
    public static void main(String[] args) {
        try {
        	// MainRecouvrement pour REC3
            LocateRegistry.createRegistry(1099);
            ApplicationRecouvrement recouvrement = new ApplicationRecouvrement("REC3");
            recouvrement.addDescriptionLien(new DescriptionLien("REC1", "198.18.61.84", 1099, 1, "Lien REC3-REC1"));
            recouvrement.addDescriptionLien(new DescriptionLien("REC2", "198.18.61.85", 1099, 1, "Lien REC3-REC2"));
            Naming.rebind("rmi://198.18.61.86:1099/REC3", recouvrement);
            System.out.println("REC3 lancé sur 198.18.61.86");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
