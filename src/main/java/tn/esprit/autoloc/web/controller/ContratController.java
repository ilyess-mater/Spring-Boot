package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.ContratRequest;
import tn.esprit.autoloc.dto.ContratResponse;
import tn.esprit.autoloc.service.IContratService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;

    @GetMapping
    public List<ContratResponse> retrieveAllContrats() {
        return contratService.retrieveAllContrats();
    }

    @PostMapping
    public ContratResponse addContrat(@Valid @RequestBody ContratRequest c) {
        return contratService.addContrat(c);
    }

    @PutMapping("/{id}")
    public ContratResponse updateContrat(@PathVariable @Positive Long id,
                                         @Valid @RequestBody ContratRequest c) {
        return contratService.updateContrat(id, c);
    }

    @GetMapping("/{id}")
    public ContratResponse retrieveContrat(@PathVariable @Positive Long id) {
        return contratService.retrieveContrat(id);
    }

    @DeleteMapping("/{id}")
    public void removeContrat(@PathVariable @Positive Long id) {
        contratService.removeContrat(id);
    }

    @Operation(summary = "Atelier 6 Keyword — Contrats d'un client",
            description = "Retourne la liste des contrats d'un client identifié par son nom et son prénom")
    @GetMapping("/client")
    public List<ContratResponse> retrieveContratsByClient(
            @RequestParam @NotBlank String nom,
            @RequestParam @NotBlank String prenom) {
        return contratService.retrieveContratsByClient(nom, prenom);
    }

    @Operation(summary = "Atelier 7 Affectations — Affecter un contrat à une réservation",
            description = "Crée (ou met à jour) le contrat de la réservation identifiée par ses dates de début et de fin")
    @PostMapping("/affecter")
    public ContratResponse affecterContratAReservation(
            @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @Operation(summary = "Atelier 7 JPQL — Contrats arrivant à échéance sous N heures",
            description = "Retourne les contrats dont la réservation se termine dans les N prochaines heures")
    @GetMapping("/echeance")
    public List<ContratResponse> retrieveContratsArrivantAecheance(
            @RequestParam(defaultValue = "48") @Positive int heures) {
        return contratService.retrieveContratsArrivantAecheance(heures);
    }
}
