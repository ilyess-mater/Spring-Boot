package tn.esprit.autoloc.mapper;

import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.EquipementResponse;
import tn.esprit.autoloc.dto.VehiculeRequest;
import tn.esprit.autoloc.dto.VehiculeResponse;

import java.util.List;

/** Mapper entre l'entité {@link Vehicule} et ses DTO. */
public final class VehiculeMapper {

    private VehiculeMapper() {
    }

    public static Vehicule toEntity(VehiculeRequest request) {
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation(request.getImmatriculation());
        vehicule.setMarque(request.getMarque());
        vehicule.setModele(request.getModele());
        vehicule.setCategorie(request.getCategorie());
        vehicule.setTarifJournalier(request.getTarifJournalier());
        vehicule.setStatut(request.getStatut());
        return vehicule;
    }

    public static VehiculeResponse toResponse(Vehicule vehicule) {
        List<EquipementResponse> equipements = vehicule.getEquipements() == null
                ? List.of()
                : vehicule.getEquipements().stream().map(EquipementMapper::toResponse).toList();

        return VehiculeResponse.builder()
                .idVehicule(vehicule.getIdVehicule())
                .immatriculation(vehicule.getImmatriculation())
                .marque(vehicule.getMarque())
                .modele(vehicule.getModele())
                .categorie(vehicule.getCategorie())
                .tarifJournalier(vehicule.getTarifJournalier())
                .statut(vehicule.getStatut())
                .idAgence(vehicule.getAgence() != null ? vehicule.getAgence().getIdAgence() : null)
                .equipements(equipements)
                .build();
    }
}
