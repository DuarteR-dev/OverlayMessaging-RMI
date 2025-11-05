package v4;

import java.rmi.Naming;
import java.util.Scanner;

public class MainCible1 {
    public static void main(String[] args) {
        try {
            ApplicationCible cible = new ApplicationCible("CIBLE1");
            cible.getGroupes().clear();
            cible.getGroupes().add("g1");
            cible.getGroupes().add("g3");
            
            RemoteRecouvrement recouvrement = (RemoteRecouvrement) Naming.lookup("rmi://198.18.61.84:1099/REC1");
            recouvrement.addCible(cible);
            cible.addRecouvrement(recouvrement);
            System.out.println("CIBLE1 lancée et connectée à REC1.");
            
            Scanner scanner = new Scanner(System.in);
            while (true) {
            	//exemples de message : !g1 salut
            	//					  : salut
                System.out.print("Entrez votre message ('message', '!g(n°) message' ou 'exit') : ");
                String input = scanner.nextLine();
                if (input.equalsIgnoreCase("exit")) {
                    System.out.println("Fermeture de CIBLE1.");
                    break;
                }
                
                // Si le message commence par "!" -> diffusion restreinte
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
                    // Diffusion normale
                    cible.envoyerContenu(input);
                }
            }
            scanner.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
