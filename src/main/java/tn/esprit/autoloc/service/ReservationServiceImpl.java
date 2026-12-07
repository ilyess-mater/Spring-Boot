package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.ReservationRequest;
import tn.esprit.autoloc.dto.ReservationResponse;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.repository.ClientRepository;
import tn.esprit.autoloc.repository.ContratRepository;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final ReservationRepository reservationRepository;
    private final ClientRepository clientRepository;
    private final VehiculeRepository vehiculeRepository;
    private final ContratRepository contratRepository;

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

    @Override
    @Transactional
    public ReservationResponse affecterReservationAClient(Long idReservation, String nom, String prenom) {
        log.info("Affectation de la réservation {} au client {} {}", idReservation, prenom, nom);
        Reservation reservation = retrieveReservationEntity(idReservation);
        Client client = clientRepository.findFirstByNomAndPrenom(nom, prenom)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Client introuvable : " + prenom + " " + nom));
        reservation.setClient(client);
        Reservation saved = reservationRepository.save(reservation);
        log.info("Réservation {} affectée au client {}", idReservation, client.getIdClient());
        return ReservationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ReservationResponse creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        log.info("Création d'une réservation et de son contrat associé pour le client {} et le véhicule {}",
                requestDTO.getIdClient(), requestDTO.getIdVehicule());

        Client client = clientRepository.findById(requestDTO.getIdClient())
                .orElseThrow(() -> new ResourceNotFoundException("Client", requestDTO.getIdClient()));
        Vehicule vehicule = vehiculeRepository.findById(requestDTO.getIdVehicule())
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", requestDTO.getIdVehicule()));

        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.getDateDebut());
        reservation.setDateFin(requestDTO.getDateFin());
        reservation.setStatut(StatutReservation.EN_ATTENTE);
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        Reservation savedReservation = reservationRepository.save(reservation);

        Contrat contrat = new Contrat();
        contrat.setDateSignature(requestDTO.getDateSignature());
        contrat.setMontantTotal(requestDTO.getMontantTotal() != null
                ? requestDTO.getMontantTotal()
                : calculerMontant(vehicule, requestDTO.getDateDebut(), requestDTO.getDateFin()));
        contrat.setValide(requestDTO.getValide());
        contrat.setClient(client);
        contrat.setReservation(savedReservation);
        Contrat savedContrat = contratRepository.save(contrat);

        savedReservation.setContrat(savedContrat);
        log.info("Réservation {} et contrat {} créés", savedReservation.getIdReservation(), savedContrat.getIdContrat());
        return ReservationMapper.toResponse(savedReservation);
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

    private BigDecimal calculerMontant(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin) {
        long jours = Math.max(1, ChronoUnit.DAYS.between(dateDebut, dateFin));
        return vehicule.getTarifJournalier().multiply(BigDecimal.valueOf(jours));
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
