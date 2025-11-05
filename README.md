# Diffusion de messages courts sur un réseau de recouvrement (Java RMI)

Projet académique STRI / M1 R&T. Application répartie de diffusion de messages courts reposant sur un réseau de recouvrement avec routage à vecteur de distance et diffusion en arbre, plus diffusion restreinte par groupes.

## Sommaire

* [Objectifs](#objectifs)
* [Fonctionnalités](#fonctionnalités)
* [Architecture et classes](#architecture-et-classes)
* [Topologie par défaut](#topologie-par-défaut)
* [Prérequis](#prérequis)
* [Compilation](#compilation)
* [Exécution](#exécution)
* [Utilisation](#utilisation)
* [Configuration](#configuration)
* [Journalisation](#journalisation)
* [Limites connues et pistes](#limites-connues-et-pistes)
* [Licence](#licence)
* [Crédits](#crédits)

## Objectifs

* Mettre en place un overlay d’applications de recouvrement interconnectées statiquement.
* Construire des arbres de diffusion pour propager un message avec une seule émission par branche.
* Permettre la réception côté cibles et l’émission côté cibles vers l’ensemble du réseau.
* Introduire une diffusion restreinte à un groupe logique de cibles.

## Fonctionnalités

* Routage type RIP:

  * Table de routage distribuée avec coût cumulatif et seuil d’infini = 16.
  * Échanges périodiques des tables (timer planifié) et mise à jour au meilleur coût.
* Diffusion en arbre:

  * Chaque message suit le chemin le plus court. Le chemin parcouru est annoté dans le message.
  * Anti-boucle via déduplication par `messageId` avec TTL interne.
* Diffusion restreinte par groupe:

  * Les cibles appartiennent à un ou plusieurs groupes.
  * Un message peut être filtré pour ne livrer qu’un groupe cible.
* RMI pur Java:

  * Aucun rmiregistry externe requis: le registre RMI est lancé en code.

## Architecture et classes

```
src/
  v4/
    ApplicationRecouvrement.java    // nœud de recouvrement, routage + diffusion
    ApplicationCible.java           // application cible, envoi/réception, groupes
    RemoteRecouvrement.java         // interface RMI recouvrement
    RemoteCible.java                // interface RMI cible
    DescriptionLien.java            // description statique des liaisons et métriques
    MainRecouvrement1.java          // bootstrap REC1 (IP/port/voisins)
    MainRecouvrement2.java          // bootstrap REC2
    MainRecouvrement3.java          // bootstrap REC3
    MainCible1.java                 // CIBLE1 connectée à REC1 (groupes)
    MainCible2.java                 // CIBLE2 connectée à REC2 (groupes)
    MainCible3.java                 // CIBLE3 connectée à REC3 (groupes)
```

### Points clés d’implémentation

* Échanges de routes planifiés et mise à jour de la table au meilleur coût.
* Propagation différée de 100 ms pour lisser la diffusion.
* Déduplication via `processedMessages` avec expiration programmée.
* Groupes gérés côté cibles, avec filtrage à la livraison.

## Topologie par défaut

```
             (g1,g3)              (g1,g2)              (g2,g3)
 CIBLE1  ──────▶ REC1 ◀─────────────▶ REC2 ◀─────────────▶ REC3 ◀───────  CIBLE3
              ▲   ▲                 ▲   ▲                 ▲   ▲
              │   └─── lien ────────┘   └─── lien ────────┘   │
              │                                               │
              └──────────────────── lien ─────────────────────┘
                             ▼
                          CIBLE2
```

* Adresses logiques: `REC1`, `REC2`, `REC3`.
* IP/port par défaut: `198.18.61.84:1099`, `198.18.61.85:1099`, `198.18.61.86:1099`.
* Cibles: `CIBLE1→REC1`, `CIBLE2→REC2`, `CIBLE3→REC3`.
* Groupes d’exemple: `CIBLE1: g1,g3` · `CIBLE2: g1,g2` · `CIBLE3: g2,g3`.

> Adaptez IP/ports selon votre environnement avant d’exécuter.

## Prérequis

* JDK 11+.
* Accès réseau entre hôtes et port TCP 1099 ouvert.
* Si hôte multi‑interfaces ou derrière NAT: définir `-Djava.rmi.server.hostname=<IP_publique>`.

## Compilation

Sous macOS/Linux :

```bash
# À la racine du projet
mkdir -p out
javac -d out $(find . -name "*.java")
```

## Exécution

Démarrer les nœuds de recouvrement (un processus par nœud, idéalement sur les hôtes/IP correspondants) :

```bash
java -cp out v4.MainRecouvrement1
java -cp out v4.MainRecouvrement2
java -cp out v4.MainRecouvrement3
```

Démarrer ensuite les cibles :

```bash
java -cp out v4.MainCible1
java -cp out v4.MainCible2
java -cp out v4.MainCible3
```

> Chaque `MainRecouvrement*` crée le registre RMI local sur `1099` et s’enregistre sous `rmi://<IP>:1099/<NomREC>`.

## Utilisation

Dans la console d’une cible :

* Diffusion globale : saisir le texte puis Entrée.
* Diffusion restreinte : préfixer par `!<groupe>` :

```text
!g1 Bonjour à g1 uniquement
```

### Exemple de trace côté recouvrement

```
Hello world [REC1 -> REC2 -> REC3] (source: CIBLE1, cost: 2, chemin: REC1->REC2->REC3)
```

## Configuration

* IP et voisins : modifier les appels `new DescriptionLien(...)` dans `MainRecouvrement{1,2,3}`.
* Enregistrement RMI : adapter les URL `Naming.rebind("rmi://<IP>:1099/REC*")`.
* Groupes : éditer les listes `cible.getGroupes()` dans `MainCible{1,2,3}`.
* Nouveaux nœuds : créer un `MainRecouvrementX`, définir son adresse logique, ses liens et son bind RMI, puis lancer.

## Journalisation

* Les cibles impriment les nouveaux messages reçus.
* Les recouvrements impriment le chemin et le coût du message, ainsi que les échanges de tables de routage.

## Limites connues et pistes

* Topologie statique. Pas de découverte automatique ni de tolérance aux pannes.
* Routage distance‑vector simplifié. Pas de split‑horizon, pas de poison reverse.
* TTL de déduplication fixe. Pas de numérotation globale ni ACK.
* Groupes sans authentification ni contrôle d’accès.

Idées d’amélioration : timers RIP complets, métriques dynamiques, détection de liens down, construction d’arbres dédiés par source, diffusion sélective à la PIM/IGMP, persistance des tables, supervision.

## Licence

Projet à usage pédagogique uniquement, reproduction ou diffusion interdite sans autorisation.

## Crédits

Sujet pédagogique MCPR. Implémentation Java RMI d’un réseau de recouvrement, routage DV, diffusion en arbre et filtrage par groupes.
