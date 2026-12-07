package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.ReservationRequest;
import tn.esprit.autoloc.dto.ReservationResponse;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.service.IReservationService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IReservationService reservationService;

    @GetMapping
    public List<ReservationResponse> retrieveAllReservations() {
        return reservationService.retrieveAllReservations();
    }

    @PostMapping
    public ReservationResponse addReservation(@Valid @RequestBody ReservationRequest r) {
        return reservationService.addReservation(r);
    }

    @PutMapping("/{id}")
    public ReservationResponse updateReservation(@PathVariable @Positive Long id,
                                                 @Valid @RequestBody ReservationRequest r) {
        return reservationService.updateReservation(id, r);
    }

    @GetMapping("/{id}")
    public ReservationResponse retrieveReservation(@PathVariable @Positive Long id) {
        return reservationService.retrieveReservation(id);
    }

    @DeleteMapping("/{id}")
    public void removeReservation(@PathVariable @Positive Long id) {
        reservationService.removeReservation(id);
    }

    @Operation(summary = "Atelier 6 Keyword — Réservations d'un client pour un véhicule entre deux dates",
            description = "Réservations d'un client donné pour un véhicule donné dont la date de début est entre les deux dates, triées par date décroissante")
    @GetMapping("/recherche")
    public List<ReservationResponse> rechercherReservations(
            @RequestParam @Positive Long idClient,
            @RequestParam @Positive Long idVehicule,
            @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return reservationService.rechercherReservations(idClient, idVehicule, dateDebut, dateFin);
    }

    @Operation(summary = "Atelier 7 Affectations — Affecter une réservation à un client",
            description = "Affecte la réservation à un client recherché par nom et prénom")
    @PutMapping("/{id}/client")
    public ReservationResponse affecterReservationAClient(
            @PathVariable @Positive Long id,
            @RequestParam @NotBlank String nom,
            @RequestParam @NotBlank String prenom) {
        return reservationService.affecterReservationAClient(id, nom, prenom);
    }

    @Operation(summary = "Atelier 7 Affectations — Créer une réservation et son contrat associé",
            description = "Crée une réservation et le contrat qui lui est associé à partir du JSON envoyé")
    @PostMapping("/avec-contrat")
    public ReservationResponse creerReservationEtContratAssocie(
            @Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return reservationService.creerReservationEtContratAssocie(requestDTO);
    }
}
