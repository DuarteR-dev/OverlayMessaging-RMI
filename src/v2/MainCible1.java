package v2;

import java.rmi.Naming;

public class MainCible1 {
    public static void main(String[] args) {
        try {
            // CIBLE1
            ApplicationCible cible = new ApplicationCible("CIBLE1");
            RemoteRecouvrement recouvrement = (RemoteRecouvrement) Naming.lookup("rmi://198.18.61.83:1099/REC1");
            recouvrement.addCible(cible);
            cible.addRecouvrement(recouvrement);
            cible.envoyerContenu("Message de test depuis CIBLE1");
            System.out.println("CIBLE1 lancée sur 198.18.61.81 et connectée à REC1");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}