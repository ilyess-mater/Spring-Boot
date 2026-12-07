package tn.esprit.autoloc.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Résultat JPQL : client avec son nombre de réservations (top 5). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TopClientResponse {

    private Long idClient;
    private String nom;
    private String prenom;
    private Long nombreReservations;
}
