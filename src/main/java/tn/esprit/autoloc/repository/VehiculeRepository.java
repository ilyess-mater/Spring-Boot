package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    // ---------------------------------------------------------------------
    // Atelier 7 - JPQL : véhicules disponibles pour une ville, une catégorie
    // et une période données, en excluant ceux ayant une réservation chevauchante
    // ---------------------------------------------------------------------
    @Query("""
            select v from Vehicule v
            where v.agence.ville = :ville
              and v.categorie = :categorie
              and v.statut = :statutDisponible
              and not exists (
                  select r from Reservation r
                  where r.vehicule = v
                    and r.statut <> :statutAnnulee
                    and r.dateDebut <= :dateFin
                    and r.dateFin >= :dateDebut
              )
            """)
    List<Vehicule> findVehiculesDisponibles(@Param("ville") String ville,
                                            @Param("categorie") CategorieVehicule categorie,
                                            @Param("dateDebut") LocalDate dateDebut,
                                            @Param("dateFin") LocalDate dateFin,
                                            @Param("statutDisponible") StatutVehicule statutDisponible,
                                            @Param("statutAnnulee") StatutReservation statutAnnulee);
}
