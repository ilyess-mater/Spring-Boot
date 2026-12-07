package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.dto.PaiementRequest;
import tn.esprit.autoloc.dto.PaiementResponse;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.PaiementMapper;
import tn.esprit.autoloc.repository.PaiementRepository;
import tn.esprit.autoloc.repository.ReservationRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaiementServiceImpl implements IPaiementService {

    private final PaiementRepository paiementRepository;
    private final ReservationRepository reservationRepository;

    @Override
    public List<PaiementResponse> retrieveAllPaiements() {
        log.info("Récupération de tous les paiements");
        return paiementRepository.findAll().stream()
                .map(PaiementMapper::toResponse)
                .toList();
    }

    @Override
    public PaiementResponse addPaiement(PaiementRequest p) {
        log.info("Ajout d'un nouveau paiement de {}", p.getMontant());
        Paiement paiement = PaiementMapper.toEntity(p);
        affecterReservation(paiement, p.getIdReservation());
        Paiement saved = paiementRepository.save(paiement);
        log.info("Paiement créé avec l'id {}", saved.getIdPaiement());
        return PaiementMapper.toResponse(saved);
    }

    @Override
    public PaiementResponse updatePaiement(Long idPaiement, PaiementRequest p) {
        log.info("Mise à jour du paiement {}", idPaiement);
        Paiement existing = retrievePaiementEntity(idPaiement);
        existing.setMontant(p.getMontant());
        existing.setDatePaiement(p.getDatePaiement());
        existing.setModePaiement(p.getModePaiement());
        affecterReservation(existing, p.getIdReservation());
        Paiement updated = paiementRepository.save(existing);
        log.info("Paiement {} mis à jour", idPaiement);
        return PaiementMapper.toResponse(updated);
    }

    @Override
    public PaiementResponse retrievePaiement(Long idPaiement) {
        return PaiementMapper.toResponse(retrievePaiementEntity(idPaiement));
    }

    @Override
    public void removePaiement(Long idPaiement) {
        checkExistence(idPaiement);
        paiementRepository.deleteById(idPaiement);
        log.info("Paiement {} supprimé", idPaiement);
    }

    @Override
    public List<PaiementResponse> addPaiements(List<PaiementRequest> paiements) {
        log.info("Ajout de {} paiements", paiements.size());
        List<Paiement> entities = paiements.stream()
                .map(p -> {
                    Paiement entity = PaiementMapper.toEntity(p);
                    affecterReservation(entity, p.getIdReservation());
                    return entity;
                })
                .toList();
        return paiementRepository.saveAll(entities).stream()
                .map(PaiementMapper::toResponse)
                .toList();
    }

    private void affecterReservation(Paiement paiement, Long idReservation) {
        if (idReservation != null) {
            paiement.setReservation(reservationRepository.findById(idReservation)
                    .orElseThrow(() -> new ResourceNotFoundException("Réservation", idReservation)));
        }
    }

    private Paiement retrievePaiementEntity(Long idPaiement) {
        return paiementRepository.findById(idPaiement)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", idPaiement));
    }

    private void checkExistence(Long idPaiement) {
        if (!paiementRepository.existsById(idPaiement)) {
            throw new ResourceNotFoundException("Paiement", idPaiement);
        }
    }
}
