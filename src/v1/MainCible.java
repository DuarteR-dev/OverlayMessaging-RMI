package v1;

import java.rmi.Naming;

public class MainCible {
    public static void main(String[] args) {
        try {
            ApplicationCible cible = new ApplicationCible("CIBLE1");
            
            RemoteRecouvrement recouvrement = (RemoteRecouvrement) Naming.lookup("rmi://localhost:1099/RecouvrementREC1");
            
            recouvrement.addCible(cible);
            cible.addRecouvrement(recouvrement);
            cible.envoyerContenu("Message de test pour le réseau de recouvrement");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
