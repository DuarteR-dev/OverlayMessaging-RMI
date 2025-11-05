package v3;

import java.rmi.Naming;
import java.util.Scanner;

public class MainCible2 {
    public static void main(String[] args) {
        try {
            ApplicationCible cible = new ApplicationCible("CIBLE2");
            RemoteRecouvrement recouvrement = (RemoteRecouvrement) Naming.lookup("rmi://198.18.61.85:1099/REC2");
            recouvrement.addCible(cible);
            cible.addRecouvrement(recouvrement);
            System.out.println("CIBLE2 lancée et connectée à REC2.");

            Scanner scanner = new Scanner(System.in);
            while (true) {
                System.out.print("Entrez votre message (ou 'exit' pour quitter) : ");
                String message = scanner.nextLine();
                if (message.equalsIgnoreCase("exit")) {
                    System.out.println("Fermeture de CIBLE2.");
                    break;
                }
                cible.envoyerContenu(message);
            }
            scanner.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
