package v4;

import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.*;

public class ApplicationRecouvrement extends UnicastRemoteObject implements RemoteRecouvrement {
    private static final long serialVersionUID = 1007172825279711072L;
    
    private String adresseLogique;
    private List<DescriptionLien> descriptionsLien;
    private List<RemoteCible> cibles;
    private Map<String, RoutingEntry> routingTable;
    private Set<String> processedMessages;
    private ScheduledExecutorService scheduler;
    
    public ApplicationRecouvrement(String adresseLogique) throws RemoteException {
        super();
        this.adresseLogique = adresseLogique;
        this.descriptionsLien = new ArrayList<>();
        this.cibles = new ArrayList<>();
        this.routingTable = new ConcurrentHashMap<>();
        this.processedMessages = ConcurrentHashMap.newKeySet();
        routingTable.put(adresseLogique, new RoutingEntry(adresseLogique, null, 0, null));
        
        // Scheduler pour l'échange de routes
        scheduler = Executors.newScheduledThreadPool(2);
        scheduler.scheduleAtFixedRate(() -> {
            try {
                exchangeRoutingTables();
            } catch (Exception e) {
                System.out.println("[" + adresseLogique + "] Erreur lors de l'échange des tables de routage : " + e.getMessage());
            }
        }, 10, 30, TimeUnit.SECONDS); //délais 10 secondes, cycle 30 secondes
    }
    
    public void addDescriptionLien(DescriptionLien lien) {
        descriptionsLien.add(lien);
        String neighbor = lien.getAdresseLogiqueVoisine();
        routingTable.put(neighbor, new RoutingEntry(neighbor, neighbor, lien.getMetrique(), lien));
    }
    
    public List<DescriptionLien> getDescriptionsLien() {
        return descriptionsLien;
    }
    
    @Override
    public void addCible(RemoteCible cible) throws RemoteException {
        cibles.add(cible);
        System.out.println("[" + adresseLogique + "] Cible " + cible.getAdresseLogique() + " ajoutée.");
    }
    
    /**
     * Échange de routes de type RIP
     * Pour chaque voisin, on récupère sa table de routage et on met à jour la notre
     * si une route moins couteuse est trouvée. On applique une limite de 15 (16 = infini).
     */
    public void exchangeRoutingTables() {
        System.out.println("[" + adresseLogique + "] Échange des tables de routage...");
        for (DescriptionLien lien : descriptionsLien) {
            String neighbor = lien.getAdresseLogiqueVoisine();
            try {
                String url = "rmi://" + lien.getIp() + ":" + lien.getPort() + "/" + neighbor;
                RemoteRecouvrement recouvrementVoisin = (RemoteRecouvrement) Naming.lookup(url);
                Map<String, RoutingEntry> neighborTable = recouvrementVoisin.getRoutingTable();
                for (Map.Entry<String, RoutingEntry> entry : neighborTable.entrySet()) {
                    String destination = entry.getKey();
                    RoutingEntry neighborEntry = entry.getValue();
                    int newCost = lien.getMetrique() + neighborEntry.cost;
                    if(newCost > 15) {
                        newCost = 16; // 16 = l'infini
                    }
                    if (!routingTable.containsKey(destination) || newCost < routingTable.get(destination).cost) {
                        routingTable.put(destination, new RoutingEntry(destination, neighbor, newCost, lien));
                    }
                }
            } catch (Exception e) {
                System.out.println("[" + adresseLogique + "] Erreur lors de l'échange avec " + neighbor + " : " + e.getMessage());
            }
        }
        System.out.println("[" + adresseLogique + "] Table de routage mise à jour : " + routingTable);
    }
    
    /**
     * Diffusion classique d'un message
     * Le message suit le chemin le plus court et les messages dont le cout est 0
     * (d'origine) ne sont pas envoyés aux cibles
     */
    @Override
    public void diffuserContenuArbre(String messageId, String source, String contenu, String chemin, int cost, String sender) throws RemoteException {
        if (processedMessages.contains(messageId)) {
            return;
        }
        processedMessages.add(messageId);
        scheduler.schedule(() -> processedMessages.remove(messageId), 30, TimeUnit.SECONDS);
        
        String currentChemin = chemin.isEmpty() ? adresseLogique : chemin + "->" + adresseLogique;
        final String formattedMessage;
        if (cost > 0) {
            formattedMessage = contenu + " [" + currentChemin.replace("->", " -> ") + "]";
        } else {
            formattedMessage = contenu;
        }
        System.out.println(formattedMessage + " (source: " + source + ", cost: " + cost + ", chemin: " + currentChemin + ")");
        
        scheduler.schedule(() -> {
        	for (DescriptionLien lien : descriptionsLien) {
                if (!lien.getAdresseLogiqueVoisine().equals(sender)) {
                    try {
                        String url = "rmi://" + lien.getIp() + ":" + lien.getPort() + "/" + lien.getAdresseLogiqueVoisine();
                        RemoteRecouvrement recouvrementVoisin = (RemoteRecouvrement) Naming.lookup(url);
                        int nouveauCout = cost + lien.getMetrique();
                        recouvrementVoisin.diffuserContenuArbre(messageId, source, contenu, currentChemin, nouveauCout, adresseLogique);
                    } catch (Exception e) {
                        System.out.println("[" + adresseLogique + "] Erreur lors de la diffusion vers " + lien.getAdresseLogiqueVoisine() + " : " + e.getMessage());
                    }
                }
            }
            if (cost > 0) {
                for (RemoteCible cible : cibles) {
                    try {
                        cible.recevoirContenu(formattedMessage, adresseLogique);
                    } catch (Exception e) {
                        System.out.println("[" + adresseLogique + "] Erreur lors de la transmission aux cibles : " + e.getMessage());
                    }
                }
            }
        }, 10, TimeUnit.MILLISECONDS); // Délais de 10 ms
    }
    
    /**
     * Diffusion restreinte d'un message (filtré par groupe)
     * Le messageId utilisé pour la déduplication est complété par le groupe cible
     * Le message suit le chemin le plus court et
     * le message n'est envoyé qu'aux cibles appartenant au groupe cible
     */
    @Override
    public void diffuserContenuArbreRestreint(String messageId, String source, String contenu, String chemin, int cost, String sender, String groupeCible) throws RemoteException {
        final String messageIdRestricted = messageId + ":" + groupeCible;
        if (processedMessages.contains(messageIdRestricted)) {
            return;
        }
        processedMessages.add(messageIdRestricted);
        scheduler.schedule(() -> processedMessages.remove(messageIdRestricted), 30, TimeUnit.SECONDS);
        
        String currentChemin = chemin.isEmpty() ? adresseLogique : chemin + "->" + adresseLogique;
        String formattedMessage;
        if (cost > 0) {
            formattedMessage = contenu + " [" + currentChemin.replace("->", " -> ") + "]";
        } else {
            formattedMessage = contenu;
        }
        System.out.println(formattedMessage + " (source: " + source + ", cost: " + cost + ", chemin: " + currentChemin + ", groupe: " + groupeCible + ")");
        
        scheduler.schedule(() -> {
            for (DescriptionLien lien : descriptionsLien) {
                if (!lien.getAdresseLogiqueVoisine().equals(sender)) {
                    try {
                        String url = "rmi://" + lien.getIp() + ":" + lien.getPort() + "/" + lien.getAdresseLogiqueVoisine();
                        RemoteRecouvrement recouvrementVoisin = (RemoteRecouvrement) Naming.lookup(url);
                        int nouveauCout = cost + lien.getMetrique();
                        recouvrementVoisin.diffuserContenuArbreRestreint(messageId, source, contenu, currentChemin, nouveauCout, adresseLogique, groupeCible);
                    } catch (Exception e) {
                        System.out.println("[" + adresseLogique + "] Erreur lors de la diffusion restreinte vers " + lien.getAdresseLogiqueVoisine() + " : " + e.getMessage());
                    }
                }
            }
            if (cost > 0) {
                for (RemoteCible cible : cibles) {
                    try {
                        if (cible.getGroupes().contains(groupeCible)) {
                            cible.recevoirContenu(formattedMessage, adresseLogique);
                        }
                    } catch (Exception e) {
                        System.out.println("[" + adresseLogique + "] Erreur lors de la transmission restreinte aux cibles : " + e.getMessage());
                    }
                }
            }
        }, 10, TimeUnit.MILLISECONDS); // Délais de 10 ms
    }
    
    @Override
    public String getAdresseLogique() throws RemoteException {
        return adresseLogique;
    }
    
    @Override
    public Map<String, RoutingEntry> getRoutingTable() throws RemoteException {
        return routingTable;
    }
    
    /**
     * entrée table de routage
     */
    public static class RoutingEntry implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
        public String destination;
        public String nextHop;
        public int cost;
        public DescriptionLien lien;
        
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
