# Ateliers 6 (Keyword), 7 (JPA Affectations / JPQL) et 8 (Scheduler)

Ce document décrit tout ce qui a été ajouté au projet `autoloc-api` pour couvrir les 4 devoirs Moodle :
**Atelier 6 – Keyword**, **Atelier 7 – Spring Data JPA Affectations**, **Atelier 7 – JPQL** et **Atelier 8 – Scheduler**.

---

## 0. Modèle de données (associations)

Les entités du diagramme de classes ont été reliées avec JPA :

| Relation | Type | Implémentation |
|---|---|---|
| Agence → Employe | 1..* | `Agence.employes` / `Employe.agence` (`@OneToMany` / `@ManyToOne`) |
| Agence → Vehicule | 1..* | `Agence.vehicules` / `Vehicule.agence` |
| Vehicule ↔ Equipement | *..* | `Vehicule.equipements` / `Equipement.vehicules` (`@ManyToMany` + table `vehicule_equipement`) |
| Vehicule → Maintenance | 1..* | `Vehicule.maintenances` / `Maintenance.vehicule` |
| Vehicule → Reservation | 1..* | `Vehicule.reservations` / `Reservation.vehicule` |
| Client → Reservation | 1..* | `Client.reservations` / `Reservation.client` |
| Client → Contrat | 1..* | `Client.contrats` / `Contrat.client` |
| Reservation ↔ Contrat | 1..1 | `Reservation.contrat` / `Contrat.reservation` |
| Reservation → Paiement | 1..* | `Reservation.paiements` / `Paiement.reservation` |

Les contrôleurs ne contiennent **aucune logique métier** : ils exposent uniquement les services, qui renvoient des DTO.

---

## 1. Atelier 6 – Keyword

| Besoin métier | Méthode repository | Endpoint |
|---|---|---|
| Contrats d'un client (nom + prénom) | `ContratRepository.findByClientNomAndClientPrenom` | `GET /contrats/client?nom=...&prenom=...` |
| Réservations d'un client pour un véhicule dont la **date de fin** est entre deux dates, triées par date de fin décroissante | `ReservationRepository.findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc` | `GET /reservations/recherche?idClient=...&idVehicule=...&dateDebut=...&dateFin=...` |
| Agences ayant un contrat d'un montant supérieur au paramètre | `AgenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan` | `GET /agences/contrat-montant-superieur?montant=...` |

Exemples cURL :

```bash
curl "http://localhost:8080/contrats/client?nom=Ben%20Ali&prenom=Ahmed"
curl "http://localhost:8080/reservations/recherche?idClient=3&idVehicule=3&dateDebut=2026-12-01&dateFin=2026-12-31"
curl "http://localhost:8080/agences/contrat-montant-superieur?montant=100"
```

---

## 2. Atelier 7 – Spring Data JPA Affectations

Les 5 services demandés (signatures respectées, réponses en DTO) :

```java
ReservationResponse affecterReservationAClient(Long idReservation, String nom, String prenom);
VehiculeResponse    affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);
VehiculeResponse    affecterMaintenanceAVehicule(String description, String immatriculation);
ContratResponse     affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);
ReservationResponse creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);
```

| Service | Endpoint |
|---|---|
| Affecter une réservation à un client | `PUT /reservations/{id}/client?nom=...&prenom=...` |
| Affecter un équipement à un véhicule | `PUT /vehicules/{id}/equipements/{idEquipement}` |
| Affecter une maintenance à un véhicule (par immatriculation) | `PUT /vehicules/maintenance?description=...&immatriculation=...` |
| Affecter un contrat à une réservation (recherchée par ses dates) | `POST /contrats/affecter?dateSignature=...&dateDebut=...&dateFin=...` |
| Créer une réservation + son contrat associé | `POST /reservations/avec-contrat` |

Exemple de corps pour `POST /reservations/avec-contrat` :

```json
{
  "idClient": 3,
  "idVehicule": 3,
  "dateDebut": "2027-01-05",
  "dateFin": "2027-01-08",
  "dateSignature": "2026-12-07",
  "montantTotal": 360.00,
  "valide": true
}
```

---

## 3. Atelier 7 – JPQL

| Requête JPQL | Méthode | Endpoint |
|---|---|---|
| Véhicules disponibles pour une ville, une catégorie et une période, en excluant les réservations chevauchantes | `VehiculeRepository.findVehiculesDisponibles` | `GET /vehicules/disponibles?ville=...&categorie=...&dateDebut=...&dateFin=...` |
| Chiffre d'affaires (somme des montants de contrats) par agence | `ContratRepository.chiffreAffairesParAgence` | `GET /agences/chiffre-affaires` |
| Contrats arrivant à échéance sous N heures | `ContratRepository.findContratsArrivantAecheance` | `GET /contrats/echeance?heures=48` |
| Top 5 des clients par nombre de réservations | `ClientRepository.findTopClientsParReservations` (`Pageable`) | `GET /clients/top5` |

Exemples cURL :

```bash
curl "http://localhost:8080/vehicules/disponibles?ville=Tunis&categorie=CITADINE&dateDebut=2027-01-10&dateFin=2027-01-12"
curl "http://localhost:8080/agences/chiffre-affaires"
curl "http://localhost:8080/contrats/echeance?heures=48"
curl "http://localhost:8080/clients/top5"
```

---

## 4. Atelier 8 – Scheduler

`@EnableScheduling` est activé sur `AutolocApiApplication`.

| Service planifié | Cron par défaut | Rôle |
|---|---|---|
| `ContratSchedulerService.identifierContratsArrivantAecheance()` | `0 0 7 * * *` (tous les jours à 07h00) | Identifie et journalise les contrats arrivant à échéance sous **48 h** |
| `VehiculeSchedulerService.cloturerLocationsTerminees()` | `0 0 1 * * *` (tous les jours à 01h00) | Passe les réservations échues en `TERMINEE` et remet leur véhicule en `DISPONIBLE` |

Les crons sont surchargeables sans modifier le code :

```properties
autoloc.scheduler.contrat.cron=0 0 7 * * *
autoloc.scheduler.vehicule.cron=0 0 1 * * *
```

Exemple de logs obtenus lors du test (crons temporairement accélérés) :

```
[Scheduler 07h00] Recherche des contrats arrivant à échéance sous 48 heures
[Scheduler 07h00] Contrat 2 (client 4, réservation 2) arrive à échéance
[Scheduler 07h00] 1 contrat(s) arrivent à échéance sous 48 heures
[Scheduler 01h00] Location 4 clôturée : véhicule TU-2026-02 remis à DISPONIBLE
[Scheduler 01h00] 1 location(s) clôturée(s)
```

---

## 5. Vérifications effectuées

- Compilation : `.\mvnw.cmd -DskipTests compile` → OK
- Tests : `.\mvnw.cmd test` → OK
- Exécution réelle sur `http://localhost:8080` avec MySQL :
  - les 3 requêtes Keyword renvoient les bons résultats ;
  - les 5 affectations fonctionnent (équipements, maintenance, client, contrat, réservation+contrat) ;
  - les 4 requêtes JPQL renvoient les bons résultats (dont l'exclusion des véhicules en chevauchement de réservation) ;
  - les 2 schedulers s'exécutent et mettent bien à jour la réservation (`TERMINEE`) et le véhicule (`DISPONIBLE`).

## 6. Pour les captures d'écran Moodle

1. Lancer l'application : `.\mvnw.cmd spring-boot:run`
2. Ouvrir Swagger : <http://localhost:8080/swagger-ui/index.html>
3. Capturer pour chaque atelier :
   - **Atelier 6** : les 3 endpoints Keyword avec leur réponse ;
   - **Atelier 7 Affectations** : les 5 endpoints avec leur réponse ;
   - **Atelier 7 JPQL** : les 4 endpoints avec leur réponse ;
   - **Atelier 8** : la console IntelliJ montrant les logs `[Scheduler 07h00]` et `[Scheduler 01h00]` (ou le code des 2 classes + `@EnableScheduling`).
4. Déposer le projet (ou le lien GitHub) + le PDF des captures sur Moodle.
