package v2;

import java.rmi.Naming;

public class MainCible2 {
    public static void main(String[] args) {
        try {
            // CIBLE2
            ApplicationCible cible = new ApplicationCible("CIBLE2");
            RemoteRecouvrement recouvrement = (RemoteRecouvrement) Naming.lookup("rmi://198.18.61.84:1099/REC2");
            recouvrement.addCible(cible);
            cible.addRecouvrement(recouvrement);
            System.out.println("CIBLE2 lancée sur 198.18.61.82 et connectée à REC2");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}