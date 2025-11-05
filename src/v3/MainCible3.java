package v3;

import java.rmi.Naming;
import java.util.Scanner;

public class MainCible3 {
    public static void main(String[] args) {
        try {
            ApplicationCible cible = new ApplicationCible("CIBLE3");
            RemoteRecouvrement recouvrement = (RemoteRecouvrement) Naming.lookup("rmi://198.18.61.86:1099/REC3");
            recouvrement.addCible(cible);
            cible.addRecouvrement(recouvrement);
            System.out.println("CIBLE3 lancée et connectée à REC3.");

            Scanner scanner = new Scanner(System.in);
            while (true) {
                System.out.print("Entrez votre message (ou 'exit' pour quitter) : ");
                String message = scanner.nextLine();
                if (message.equalsIgnoreCase("exit")) {
                    System.out.println("Fermeture de CIBLE3.");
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
