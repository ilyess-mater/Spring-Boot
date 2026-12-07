package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.dto.ReservationRequest;
import tn.esprit.autoloc.dto.ReservationResponse;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.repository.ClientRepository;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final ReservationRepository reservationRepository;
    private final ClientRepository clientRepository;
    private final VehiculeRepository vehiculeRepository;

    @Override
    public List<ReservationResponse> retrieveAllReservations() {
        log.info("Récupération de toutes les réservations");
        return reservationRepository.findAll().stream()
                .map(ReservationMapper::toResponse)
                .toList();
    }

    @Override
    public ReservationResponse addReservation(ReservationRequest r) {
        log.info("Ajout d'une nouvelle réservation du {} au {}", r.getDateDebut(), r.getDateFin());
        Reservation reservation = ReservationMapper.toEntity(r);
        reservation.setStatut(StatutReservation.EN_ATTENTE);
        affecterRelations(reservation, r.getIdClient(), r.getIdVehicule());
        Reservation saved = reservationRepository.save(reservation);
        log.info("Réservation créée avec l'id {}", saved.getIdReservation());
        return ReservationMapper.toResponse(saved);
    }

    @Override
    public ReservationResponse updateReservation(Long idReservation, ReservationRequest r) {
        log.info("Mise à jour de la réservation {}", idReservation);
        Reservation existing = retrieveReservationEntity(idReservation);
        existing.setDateDebut(r.getDateDebut());
        existing.setDateFin(r.getDateFin());
        affecterRelations(existing, r.getIdClient(), r.getIdVehicule());
        Reservation updated = reservationRepository.save(existing);
        log.info("Réservation {} mise à jour", idReservation);
        return ReservationMapper.toResponse(updated);
    }

    @Override
    public ReservationResponse retrieveReservation(Long idReservation) {
        return ReservationMapper.toResponse(retrieveReservationEntity(idReservation));
    }

    @Override
    public void removeReservation(Long idReservation) {
        checkExistence(idReservation);
        reservationRepository.deleteById(idReservation);
        log.info("Réservation {} supprimée", idReservation);
    }

    @Override
    public List<ReservationResponse> addReservations(List<ReservationRequest> reservations) {
        log.info("Ajout de {} réservations", reservations.size());
        List<Reservation> entities = reservations.stream()
                .map(r -> {
                    Reservation entity = ReservationMapper.toEntity(r);
                    entity.setStatut(StatutReservation.EN_ATTENTE);
                    affecterRelations(entity, r.getIdClient(), r.getIdVehicule());
                    return entity;
                })
                .toList();
        return reservationRepository.saveAll(entities).stream()
                .map(ReservationMapper::toResponse)
                .toList();
    }

    @Override
    public List<ReservationResponse> rechercherReservations(Long idClient, Long idVehicule,
                                                            LocalDate dateDebut, LocalDate dateFin) {
        log.info("Recherche des réservations du client {} pour le véhicule {} entre {} et {}",
                idClient, idVehicule, dateDebut, dateFin);
        return reservationRepository
                .findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        idClient, idVehicule, dateDebut, dateFin).stream()
                .map(ReservationMapper::toResponse)
                .toList();
    }

    private void affecterRelations(Reservation reservation, Long idClient, Long idVehicule) {
        if (idClient != null) {
            reservation.setClient(clientRepository.findById(idClient)
                    .orElseThrow(() -> new ResourceNotFoundException("Client", idClient)));
        }
        if (idVehicule != null) {
            reservation.setVehicule(vehiculeRepository.findById(idVehicule)
                    .orElseThrow(() -> new ResourceNotFoundException("Véhicule", idVehicule)));
        }
    }

    private Reservation retrieveReservationEntity(Long idReservation) {
        return reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", idReservation));
    }

    private void checkExistence(Long idReservation) {
        if (!reservationRepository.existsById(idReservation)) {
            throw new ResourceNotFoundException("Réservation", idReservation);
        }
    }
}
