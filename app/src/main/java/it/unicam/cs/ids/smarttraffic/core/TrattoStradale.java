package it.unicam.cs.ids.smarttraffic.core;

import lombok.Getter;

import java.util.Objects;

@Getter
public class TrattoStradale {
    private final String nome;
    private StatoTratto stato = StatoTratto.REGOLARE;

    public TrattoStradale(String nome) {
        this.nome = nome;
    }


    public void aggiornaStato(StatoTratto nuovoStato) {
        Objects.requireNonNull(nuovoStato, "Il nuovo stato del tratto è obbligatorio");
        if (nuovoStato == stato) {
            throw new IllegalArgumentException("Il tratto si trova già nello stato " + nuovoStato);
        }
        this.stato = nuovoStato;
    }
}
