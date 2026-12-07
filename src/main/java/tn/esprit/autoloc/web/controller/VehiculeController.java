package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.dto.VehiculeRequest;
import tn.esprit.autoloc.dto.VehiculeResponse;
import tn.esprit.autoloc.service.IVehiculeService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Tag(name = "Vehicule", description = "CRUD des véhicules de la flotte")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @Operation(summary = "Lister tous les véhicules", description = "Retourne la liste complète des véhicules de la flotte")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    })
    @GetMapping
    public List<VehiculeResponse> retrieveAllVehicules() {
        return vehiculeService.retrieveAllVehicules();
    }

    @Operation(summary = "Ajouter un véhicule", description = "Crée un nouveau véhicule à partir du JSON envoyé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Véhicule créé"),
            @ApiResponse(responseCode = "400", description = "Corps de requête invalide")
    })
    @PostMapping
    public VehiculeResponse addVehicule(@Valid @RequestBody VehiculeRequest v) {
        return vehiculeService.addVehicule(v);
    }

    @Operation(summary = "Mettre à jour un véhicule", description = "Met à jour le véhicule dont l'id est passé dans le chemin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Véhicule mis à jour"),
            @ApiResponse(responseCode = "400", description = "Corps de requête invalide"),
            @ApiResponse(responseCode = "404", description = "Véhicule non trouvé")
    })
    @PutMapping("/{id}")
    public VehiculeResponse updateVehicule(@PathVariable @Positive Long id,
                                           @Valid @RequestBody VehiculeRequest v) {
        return vehiculeService.updateVehicule(id, v);
    }

    @Operation(summary = "Consulter un véhicule", description = "Retourne le véhicule correspondant à l'id envoyé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
            @ApiResponse(responseCode = "404", description = "Véhicule non trouvé")
    })
    @GetMapping("/{id}")
    public VehiculeResponse retrieveVehicule(@PathVariable @Positive Long id) {
        return vehiculeService.retrieveVehicule(id);
    }

    @Operation(summary = "Supprimer un véhicule", description = "Supprime le véhicule correspondant à l'id envoyé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Véhicule supprimé"),
            @ApiResponse(responseCode = "404", description = "Véhicule non trouvé")
    })
    @DeleteMapping("/{id}")
    public void removeVehicule(@PathVariable @Positive Long id) {
        vehiculeService.removeVehicule(id);
    }

    @Operation(summary = "Atelier 7 JPQL — Véhicules disponibles",
            description = "Véhicules disponibles pour une ville, une catégorie et une période, en excluant ceux ayant une réservation chevauchante")
    @GetMapping("/disponibles")
    public List<VehiculeResponse> vehiculesDisponibles(
            @RequestParam @NotBlank String ville,
            @RequestParam @NotNull CategorieVehicule categorie,
            @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return vehiculeService.vehiculesDisponibles(ville, categorie, dateDebut, dateFin);
    }

    @Operation(summary = "Atelier 7 Affectations — Affecter un véhicule à un équipement",
            description = "Ajoute l'équipement au véhicule (relation ManyToMany)")
    @PutMapping("/{id}/equipements/{idEquipement}")
    public VehiculeResponse affecterVehiculeAEquipement(
            @PathVariable @Positive Long id,
            @PathVariable @Positive Long idEquipement) {
        return vehiculeService.affecterVehiculeAEquipement(id, idEquipement);
    }

    @Operation(summary = "Atelier 7 Affectations — Affecter une maintenance à un véhicule",
            description = "Crée une maintenance (description) et l'affecte au véhicule identifié par son immatriculation")
    @PutMapping("/maintenance")
    public VehiculeResponse affecterMaintenanceAVehicule(
            @RequestParam @NotBlank String description,
            @RequestParam @NotBlank String immatriculation) {
        return vehiculeService.affecterMaintenanceAVehicule(description, immatriculation);
    }
}
