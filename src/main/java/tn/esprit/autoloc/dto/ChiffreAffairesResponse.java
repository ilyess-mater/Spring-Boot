package tn.esprit.autoloc.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Résultat JPQL : chiffre d'affaires (somme des montants de contrats) par agence. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChiffreAffairesResponse {

    private String nomAgence;
    private BigDecimal chiffreAffaires;
}
