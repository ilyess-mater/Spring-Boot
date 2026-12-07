package tn.esprit.autoloc.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO utilisé par {@code creerReservationEtContratAssocie} :
 * regroupe les informations nécessaires à la création d'une réservation
 * et du contrat qui lui est associé (Atelier 7 - JPA Affectations).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReservationWithContratRequestDTO {

    @NotNull(message = "L'id du client est obligatoire")
    @Positive(message = "L'id du client doit être positif")
    private Long idClient;

    @NotNull(message = "L'id du véhicule est obligatoire")
    @Positive(message = "L'id du véhicule doit être positif")
    private Long idVehicule;

    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate dateFin;

    @NotNull(message = "La date de signature du contrat est obligatoire")
    private LocalDate dateSignature;

    @PositiveOrZero(message = "Le montant total doit être positif ou nul")
    @Digits(integer = 8, fraction = 2, message = "Le montant total doit être un montant valide (10 chiffres max, 2 décimales)")
    private BigDecimal montantTotal;

    @NotNull(message = "Le statut de validation du contrat est obligatoire (true ou false)")
    private Boolean valide;

    /** Contrôle de saisie croisé : la date de fin doit être postérieure à la date de début. */
    @AssertTrue(message = "La date de fin doit être postérieure à la date de début")
    public boolean isPeriodeValide() {
        if (dateFin == null || dateDebut == null) {
            return true;
        }
        return dateFin.isAfter(dateDebut);
    }
}
