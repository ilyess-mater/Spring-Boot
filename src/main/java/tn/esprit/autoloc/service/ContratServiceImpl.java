package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.ContratRequest;
import tn.esprit.autoloc.dto.ContratResponse;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.repository.ClientRepository;
import tn.esprit.autoloc.repository.ContratRepository;
import tn.esprit.autoloc.repository.ReservationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final ContratRepository contratRepository;
    private final ClientRepository clientRepository;
    private final ReservationRepository reservationRepository;

    @Override
    public List<ContratResponse> retrieveAllContrats() {
        log.info("Récupération de tous les contrats");
        return contratRepository.findAll().stream()
                .map(ContratMapper::toResponse)
                .toList();
    }

    @Override
    public ContratResponse addContrat(ContratRequest c) {
        log.info("Ajout d'un nouveau contrat du {}", c.getDateSignature());
        Contrat contrat = ContratMapper.toEntity(c);
        if (c.getIdClient() != null) {
            contrat.setClient(clientRepository.findById(c.getIdClient())
                    .orElseThrow(() -> new ResourceNotFoundException("Client", c.getIdClient())));
        }
        if (c.getIdReservation() != null) {
            contrat.setReservation(reservationRepository.findById(c.getIdReservation())
                    .orElseThrow(() -> new ResourceNotFoundException("Réservation", c.getIdReservation())));
        }
        Contrat saved = contratRepository.save(contrat);
        log.info("Contrat créé avec l'id {}", saved.getIdContrat());
        return ContratMapper.toResponse(saved);
    }

    @Override
    public ContratResponse updateContrat(Long idContrat, ContratRequest c) {
        log.info("Mise à jour du contrat {}", idContrat);
        Contrat existing = retrieveContratEntity(idContrat);
        existing.setDateSignature(c.getDateSignature());
        existing.setMontantTotal(c.getMontantTotal());
        existing.setValide(c.getValide());
        if (c.getIdClient() != null) {
            existing.setClient(clientRepository.findById(c.getIdClient())
                    .orElseThrow(() -> new ResourceNotFoundException("Client", c.getIdClient())));
        }
        if (c.getIdReservation() != null) {
            existing.setReservation(reservationRepository.findById(c.getIdReservation())
                    .orElseThrow(() -> new ResourceNotFoundException("Réservation", c.getIdReservation())));
        }
        Contrat updated = contratRepository.save(existing);
        log.info("Contrat {} mis à jour", idContrat);
        return ContratMapper.toResponse(updated);
    }

    @Override
    public ContratResponse retrieveContrat(Long idContrat) {
        return ContratMapper.toResponse(retrieveContratEntity(idContrat));
    }

    @Override
    public void removeContrat(Long idContrat) {
        checkExistence(idContrat);
        contratRepository.deleteById(idContrat);
        log.info("Contrat {} supprimé", idContrat);
    }

    @Override
    public List<ContratResponse> addContrats(List<ContratRequest> contrats) {
        log.info("Ajout de {} contrats", contrats.size());
        return contratRepository.saveAll(contrats.stream().map(ContratMapper::toEntity).toList()).stream()
                .map(ContratMapper::toResponse)
                .toList();
    }

    @Override
    public List<ContratResponse> retrieveContratsByClient(String nom, String prenom) {
        log.info("Recherche des contrats du client {} {}", prenom, nom);
        return contratRepository.findByClientNomAndClientPrenom(nom, prenom).stream()
                .map(ContratMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ContratResponse affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        log.info("Affectation d'un contrat à la réservation du {} au {}", dateDebut, dateFin);
        Reservation reservation = reservationRepository.findFirstByDateDebutAndDateFin(dateDebut, dateFin)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Réservation introuvable pour la période " + dateDebut + " -> " + dateFin));

        Contrat contrat = reservation.getContrat() != null ? reservation.getContrat() : new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setValide(Boolean.TRUE);
        contrat.setClient(reservation.getClient());
        contrat.setReservation(reservation);
        if (reservation.getVehicule() != null) {
            contrat.setMontantTotal(calculerMontant(reservation));
        }

        Contrat saved = contratRepository.save(contrat);
        log.info("Contrat {} affecté à la réservation {}", saved.getIdContrat(), reservation.getIdReservation());
        return ContratMapper.toResponse(saved);
    }

    @Override
    public List<ContratResponse> retrieveContratsArrivantAecheance(int heures) {
        LocalDate aujourdhui = LocalDate.now();
        long jours = Math.max(1, (heures + 23) / 24);
        LocalDate limite = aujourdhui.plusDays(jours);
        log.info("Recherche des contrats arrivant à échéance sous {} heures (jusqu'au {})", heures, limite);
        return contratRepository.findContratsArrivantAecheance(aujourdhui, limite).stream()
                .map(ContratMapper::toResponse)
                .toList();
    }

    /** Montant = tarif journalier du véhicule x nombre de jours de la réservation (minimum 1 jour). */
    private BigDecimal calculerMontant(Reservation reservation) {
        long jours = Math.max(1, ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin()));
        return reservation.getVehicule().getTarifJournalier().multiply(BigDecimal.valueOf(jours));
    }

    private Contrat retrieveContratEntity(Long idContrat) {
        return contratRepository.findById(idContrat)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", idContrat));
    }

    private void checkExistence(Long idContrat) {
        if (!contratRepository.existsById(idContrat)) {
            throw new ResourceNotFoundException("Contrat", idContrat);
        }
    }
}
