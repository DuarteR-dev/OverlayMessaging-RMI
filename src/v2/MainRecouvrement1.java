package v2;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class MainRecouvrement1 {
    public static void main(String[] args) {
        try {
        	// MainRecouvrement pour REC1
            LocateRegistry.createRegistry(1099);
            ApplicationRecouvrement recouvrement = new ApplicationRecouvrement("REC1");
            recouvrement.addDescriptionLien(new DescriptionLien("REC2", "198.18.61.84", 1099, 1, "Liaison fibre"));
            Naming.rebind("rmi://198.18.61.83:1099/REC1", recouvrement);
            System.out.println("ServeurRecouvrement v2: REC1 est lancé et lié dans le registre RMI sur 198.18.61.83.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}