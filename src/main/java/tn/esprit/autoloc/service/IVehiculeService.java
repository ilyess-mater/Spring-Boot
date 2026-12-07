package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.dto.VehiculeRequest;
import tn.esprit.autoloc.dto.VehiculeResponse;

import java.time.LocalDate;
import java.util.List;

public interface IVehiculeService {
    List<VehiculeResponse> retrieveAllVehicules();
    VehiculeResponse addVehicule(VehiculeRequest v);
    VehiculeResponse updateVehicule(Long idVehicule, VehiculeRequest v);
    VehiculeResponse retrieveVehicule(Long idVehicule);
    void removeVehicule(Long idVehicule);
    List<VehiculeResponse> addVehicules(List<VehiculeRequest> vehicules);

    // Atelier 7 - JPA Affectations
    VehiculeResponse affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);

    VehiculeResponse affecterMaintenanceAVehicule(String description, String immatriculation);

    // Atelier 7 - JPQL : véhicules disponibles pour une ville, une catégorie et une période
    List<VehiculeResponse> vehiculesDisponibles(String ville, CategorieVehicule categorie,
                                                LocalDate dateDebut, LocalDate dateFin);
}
