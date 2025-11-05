package v4;

import java.rmi.Naming;
import java.util.Scanner;

public class MainCible3 {
    public static void main(String[] args) {
        try {
            ApplicationCible cible = new ApplicationCible("CIBLE3");
            cible.getGroupes().clear();
            cible.getGroupes().add("g2");
            cible.getGroupes().add("g3");

            RemoteRecouvrement recouvrement = (RemoteRecouvrement) Naming.lookup("rmi://198.18.61.86:1099/REC3");
            recouvrement.addCible(cible);
            cible.addRecouvrement(recouvrement);
            System.out.println("CIBLE3 lancée et connectée à REC3.");
            
            Scanner scanner = new Scanner(System.in);
            while (true) {
            	System.out.print("Entrez votre message ('message', '!g(n°) message' ou 'exit') : ");
                String input = scanner.nextLine();
                if (input.equalsIgnoreCase("exit")) {
                    System.out.println("Fermeture de CIBLE3.");
                    break;
                }
                
                if (input.startsWith("!")) {
                    int firstSpace = input.indexOf(" ");
                    if (firstSpace > 1) {
                        String group = input.substring(1, firstSpace);
                        String message = input.substring(firstSpace + 1);
                        cible.envoyerContenuRestreint(message, group);
                    } else {
                        System.out.println("Format invalide pour diffusion restreinte. Utilisez !groupe message.");
                    }
                } else {
                    cible.envoyerContenu(input);
                }
            }
            scanner.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
