package it.unicam.cs.ids.smarttraffic.core;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
public class Chiusura {

    private final TrattoStradale tratto;
    private final String motivazione;
    private final LocalDateTime inizio;
    private LocalDateTime fine;

    public Chiusura(TrattoStradale tratto, String motivazione, LocalDateTime inizio, LocalDateTime fine) {
        this.tratto = Objects.requireNonNull(tratto, "Il tratto stradale è obbligatorio");
        if (motivazione == null || motivazione.isBlank()) {
            throw new IllegalArgumentException("La motivazione è obbligatoria");
        }
        this.motivazione = motivazione;
        this.inizio = Objects.requireNonNull(inizio, "La data di inizio è obbligatoria");
        this.fine = richiediFine(inizio, fine);
    }

    private static LocalDateTime richiediFine(LocalDateTime inizio, LocalDateTime fine) {
        Objects.requireNonNull(fine, "La data di fine è obbligatoria");
        if (!fine.isAfter(inizio)) {
            throw new IllegalArgumentException("La fine deve essere successiva all'inizio");
        }
        return fine;
    }

    public boolean isAttiva() {
        LocalDateTime adesso = LocalDateTime.now();
        return !adesso.isBefore(inizio) && adesso.isBefore(fine);
    }


    public void modificaFine(LocalDateTime nuovaFine) {
        if (!LocalDateTime.now().isBefore(fine)) {
            throw new IllegalStateException("Una chiusura conclusa non può essere modificata");
        }
        fine = richiediFine(inizio, nuovaFine);
    }


    public void termina() {
        if (!isAttiva()) {
            throw new IllegalStateException("Solo una chiusura in corso può essere terminata");
        }
        fine = LocalDateTime.now();
    }

    public boolean siSovrappone(LocalDateTime inizio, LocalDateTime fine) {
        return this.inizio.isBefore(fine) && inizio.isBefore(this.fine);
    }
}
