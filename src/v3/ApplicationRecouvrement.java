package v3;

import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class ApplicationRecouvrement extends UnicastRemoteObject implements RemoteRecouvrement {
    private static final long serialVersionUID = 1007172825279711072L;
    private String adresseLogique;
    private List<DescriptionLien> descriptionsLien;
    private List<RemoteCible> cibles;
    
    // Table de routage : clé = adresse destination, valeur = RoutingEntry
    private Map<String, RoutingEntry> routingTable;

    public ApplicationRecouvrement(String adresseLogique) throws RemoteException {
        super();
        this.adresseLogique = adresseLogique;
        this.descriptionsLien = new ArrayList<>();
        this.cibles = new ArrayList<>();
        this.routingTable = new HashMap<>();
        routingTable.put(adresseLogique, new RoutingEntry(adresseLogique, null, 0, null));
        
        // Démarrage d'un thread pour échanger périodiquement la table de routage (comme RIP)
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(30000); // échange toutes les 30 secondes
                    exchangeRoutingTables();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
    
    public void addDescriptionLien(DescriptionLien lien) {
        descriptionsLien.add(lien);
        String neighbor = lien.getAdresseLogiqueVoisine();
        if (!routingTable.containsKey(neighbor) || lien.getMetrique() < routingTable.get(neighbor).cost) {
            routingTable.put(neighbor, new RoutingEntry(neighbor, neighbor, lien.getMetrique(), lien));
        }
    }
    
    public List<DescriptionLien> getDescriptionsLien() {
        return descriptionsLien;
    }
    
    @Override
    public void addCible(RemoteCible cible) throws RemoteException {
        cibles.add(cible);
        System.out.println("[" + adresseLogique + "] Cible " + cible.getAdresseLogique() + " ajoutée.");
    }
    
    public void exchangeRoutingTables() {
        for (DescriptionLien lien : descriptionsLien) {
            String neighbor = lien.getAdresseLogiqueVoisine();
            try {
                String url = "rmi://" + lien.getIp() + ":" + lien.getPort() + "/" + neighbor;
                RemoteRecouvrement recouvrementVoisin = (RemoteRecouvrement) Naming.lookup(url);
                Map<String, RoutingEntry> neighborTable = recouvrementVoisin.getRoutingTable();
                // Parcours de la table de routage du voisin
                for (Map.Entry<String, RoutingEntry> entry : neighborTable.entrySet()) {
                    String destination = entry.getKey();
                    RoutingEntry neighborEntry = entry.getValue();
                    // Mise en œuvre du split horizon : si le voisin utilise notre adresse comme "nextHop", ignorer cette route
                    if (neighborEntry.nextHop != null && neighborEntry.nextHop.equals(this.adresseLogique)) {
                        continue;
                    }
                    int newCost = lien.getMetrique() + neighborEntry.cost;
                    if (!routingTable.containsKey(destination) || newCost < routingTable.get(destination).cost) {
                        routingTable.put(destination, new RoutingEntry(destination, neighbor, newCost, lien));
                    }
                }
            } catch (Exception e) {
                System.out.println("[" + adresseLogique + "] Erreur lors de l'échange avec " + neighbor + " : " + e.getMessage());
            }
        }
        // Affichage de la table de routage mise à jour pour vérification
        System.out.println("[" + adresseLogique + "] Table de routage mise à jour : " + routingTable);
    }
    
    @Override
    public void diffuserContenuArbre(String contenu, String chemin) throws RemoteException {
        String nouveauChemin = chemin.isEmpty() ? adresseLogique : chemin + "->" + adresseLogique;
        System.out.println("[" + adresseLogique + "] reçoit (diffusion arbre) : " + contenu + " (chemin: " + nouveauChemin + ")");
        
        for (RoutingEntry entry : routingTable.values()) {
            // éviter les boucles
            if (entry.nextHop != null && !nouveauChemin.contains(entry.destination)) {
                try {
                    DescriptionLien lien = entry.lien;
                    if (lien != null) {
                        String url = "rmi://" + lien.getIp() + ":" + lien.getPort() + "/" + lien.getAdresseLogiqueVoisine();
                        RemoteRecouvrement recouvrementVoisin = (RemoteRecouvrement) Naming.lookup(url);
                        recouvrementVoisin.diffuserContenuArbre(contenu, nouveauChemin);
                    }
                } catch (Exception e) {
                    System.out.println("[" + adresseLogique + "] Erreur lors de la diffusion vers " + entry.destination + " : " + e.getMessage());
                }
            }
        }
        
        for (RemoteCible cible : cibles) {
            cible.recevoirContenu(contenu, adresseLogique);
        }
    }
    
    @Override
    public String getAdresseLogique() throws RemoteException {
        return adresseLogique;
    }
    
    @Override
    public Map<String, RoutingEntry> getRoutingTable() throws RemoteException {
        return routingTable;
    }
    
    public static class RoutingEntry implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
        public String destination; // Adresse logique de la destination
        public String nextHop;     // Voisin immédiat pour atteindre la destination
        public int cost;           // Coût total pour atteindre la destination
        public DescriptionLien lien; // Lien utilisé pour atteindre cette destination
        
        public RoutingEntry(String destination, String nextHop, int cost, DescriptionLien lien) {
            this.destination = destination;
            this.nextHop = nextHop;
            this.cost = cost;
            this.lien = lien;
        }
        
        @Override
        public String toString() {
            return "RoutingEntry{" +
                   "dest='" + destination + '\'' +
                   ", nextHop='" + nextHop + '\'' +
                   ", cost=" + cost +
                   '}';
        }
    }
}
