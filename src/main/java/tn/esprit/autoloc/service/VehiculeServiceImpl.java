package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.VehiculeRequest;
import tn.esprit.autoloc.dto.VehiculeResponse;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.EquipementRepository;
import tn.esprit.autoloc.repository.MaintenanceRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final VehiculeRepository vehiculeRepository;
    private final AgenceRepository agenceRepository;
    private final EquipementRepository equipementRepository;
    private final MaintenanceRepository maintenanceRepository;

    @Override
    public List<VehiculeResponse> retrieveAllVehicules() {
        log.info("Récupération de tous les véhicules");
        return vehiculeRepository.findAll().stream()
                .map(VehiculeMapper::toResponse)
                .toList();
    }

    @Override
    public VehiculeResponse addVehicule(VehiculeRequest v) {
        log.info("Ajout d'un nouveau véhicule : {} {}", v.getMarque(), v.getModele());
        Vehicule vehicule = VehiculeMapper.toEntity(v);
        affecterRelations(vehicule, v);
        Vehicule saved = vehiculeRepository.save(vehicule);
        log.info("Véhicule créé avec l'id {}", saved.getIdVehicule());
        return VehiculeMapper.toResponse(saved);
    }

    @Override
    public VehiculeResponse updateVehicule(Long idVehicule, VehiculeRequest v) {
        log.info("Mise à jour du véhicule {}", idVehicule);
        Vehicule existing = retrieveVehiculeEntity(idVehicule);
        existing.setImmatriculation(v.getImmatriculation());
        existing.setMarque(v.getMarque());
        existing.setModele(v.getModele());
        existing.setCategorie(v.getCategorie());
        existing.setTarifJournalier(v.getTarifJournalier());
        existing.setStatut(v.getStatut());
        affecterRelations(existing, v);
        Vehicule updated = vehiculeRepository.save(existing);
        log.info("Véhicule {} mis à jour", idVehicule);
        return VehiculeMapper.toResponse(updated);
    }

    @Override
    public VehiculeResponse retrieveVehicule(Long idVehicule) {
        return VehiculeMapper.toResponse(retrieveVehiculeEntity(idVehicule));
    }

    @Override
    public void removeVehicule(Long idVehicule) {
        checkExistence(idVehicule);
        vehiculeRepository.deleteById(idVehicule);
        log.info("Véhicule {} supprimé", idVehicule);
    }

    @Override
    public List<VehiculeResponse> addVehicules(List<VehiculeRequest> vehicules) {
        log.info("Ajout de {} véhicules", vehicules.size());
        List<Vehicule> entities = vehicules.stream()
                .map(v -> {
                    Vehicule entity = VehiculeMapper.toEntity(v);
                    affecterRelations(entity, v);
                    return entity;
                })
                .toList();
        return vehiculeRepository.saveAll(entities).stream()
                .map(VehiculeMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public VehiculeResponse affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        log.info("Affectation de l'équipement {} au véhicule {}", idEquipement, idVehicule);
        Vehicule vehicule = retrieveVehiculeEntity(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Équipement", idEquipement));
        if (!vehicule.getEquipements().contains(equipement)) {
            vehicule.getEquipements().add(equipement);
        }
        Vehicule saved = vehiculeRepository.save(vehicule);
        log.info("Équipement {} affecté au véhicule {}", idEquipement, idVehicule);
        return VehiculeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public VehiculeResponse affecterMaintenanceAVehicule(String description, String immatriculation) {
        log.info("Affectation d'une maintenance au véhicule d'immatriculation {}", immatriculation);
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Véhicule introuvable avec l'immatriculation : " + immatriculation));

        Maintenance maintenance = new Maintenance();
        maintenance.setDescription(description);
        maintenance.setDateDebut(LocalDate.now());
        maintenance.setVehicule(vehicule);
        maintenanceRepository.save(maintenance);

        vehicule.getMaintenances().add(maintenance);
        Vehicule saved = vehiculeRepository.save(vehicule);
        log.info("Maintenance {} affectée au véhicule {}", maintenance.getIdMaintenance(), vehicule.getIdVehicule());
        return VehiculeMapper.toResponse(saved);
    }

    @Override
    public List<VehiculeResponse> vehiculesDisponibles(String ville, CategorieVehicule categorie,
                                                       LocalDate dateDebut, LocalDate dateFin) {
        log.info("Recherche des véhicules disponibles à {} ({}) du {} au {}", ville, categorie, dateDebut, dateFin);
        return vehiculeRepository.findVehiculesDisponibles(
                        ville, categorie, dateDebut, dateFin,
                        StatutVehicule.DISPONIBLE, StatutReservation.ANNULEE).stream()
                .map(VehiculeMapper::toResponse)
                .toList();
    }

    private void affecterRelations(Vehicule vehicule, VehiculeRequest request) {
        if (request.getIdAgence() != null) {
            vehicule.setAgence(agenceRepository.findById(request.getIdAgence())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", request.getIdAgence())));
        }
        if (request.getEquipementIds() != null) {
            List<Equipement> equipements = request.getEquipementIds().stream()
                    .map(id -> equipementRepository.findById(id)
                            .orElseThrow(() -> new ResourceNotFoundException("Équipement", id)))
                    .toList();
            vehicule.getEquipements().clear();
            vehicule.getEquipements().addAll(equipements);
        }
    }

    private Vehicule retrieveVehiculeEntity(Long idVehicule) {
        return vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", idVehicule));
    }

    private void checkExistence(Long idVehicule) {
        if (!vehiculeRepository.existsById(idVehicule)) {
            throw new ResourceNotFoundException("Véhicule", idVehicule);
        }
    }
}
