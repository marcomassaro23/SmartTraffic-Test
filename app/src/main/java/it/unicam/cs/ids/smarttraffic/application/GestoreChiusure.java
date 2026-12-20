package it.unicam.cs.ids.smarttraffic.application;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import it.unicam.cs.ids.smarttraffic.core.*;

public class GestoreChiusure {

    private final List<Chiusura> chiusure = new ArrayList<>();
    private final ServizioNotifiche notifiche;
    private final GestoreInterventi gestoreInterventi;

    public GestoreChiusure(ServizioNotifiche notifiche, GestoreInterventi gestoreInterventi) {
        this.notifiche = Objects.requireNonNull(notifiche);
        this.gestoreInterventi = Objects.requireNonNull(gestoreInterventi);
    }

    private void notificaInteressati(TrattoStradale tratto, String messaggio) {
        for (Cittadino destinatario : notifiche.individuaDestinatari(tratto)) {
            notifiche.invia(new Notifica(destinatario, messaggio, LocalDateTime.now()));
        }
    }

    // ---------- UC13 Programmare una chiusura ----------
    public Chiusura programmaChiusura(TrattoStradale tratto, String motivazione,
                                      LocalDateTime inizio, LocalDateTime fine) {
        if (tratto == null || motivazione == null || motivazione.isBlank()
                || inizio == null || fine == null) {
            throw new IllegalArgumentException("Dati obbligatori mancanti");
        }
        if (!fine.isAfter(inizio)) {
            throw new IllegalArgumentException("La fine deve essere successiva all'inizio");
        }
        boolean sovrapposta = chiusure.stream().anyMatch(c ->
                c.getTratto() == tratto && c.siSovrappone(inizio, fine));
        if (sovrapposta) {
            throw new IllegalStateException("Il tratto ha già una chiusura in quel periodo");
        }
        Chiusura c = new Chiusura(tratto, motivazione, inizio, fine);
        chiusure.add(c);
        if (c.isAttiva() && tratto.getStato() != StatoTratto.CHIUSO) {
            tratto.aggiornaStato(StatoTratto.CHIUSO);
        }
        notificaInteressati(tratto, "Chiusura programmata su " + tratto.getNome() + ": " + motivazione);
        return c;
    }

    // ---------- UC16 Autorizzare la riapertura ----------
    public List<TrattoStradale> elencaTrattiRiapribili() {
        List<TrattoStradale> riapribili = new ArrayList<>();
        for (Chiusura c : chiusure) {
            if (c.isAttiva()
                    && gestoreInterventi.trovaInterventoCompletato(c.getTratto()) != null
                    && !riapribili.contains(c.getTratto())) {
                riapribili.add(c.getTratto());
            }
        }
        return riapribili;
    }

    public Rapporto getRapportoIntervento(TrattoStradale tratto) {
        Intervento i = gestoreInterventi.trovaInterventoCompletato(tratto);
        if (i == null) {
            throw new IllegalArgumentException("Nessun intervento completato su questo tratto");
        }
        return i.getRapporto();
    }

    public void autorizzaRiapertura(TrattoStradale tratto) {
        Chiusura c = chiusure.stream()
                .filter(x -> x.getTratto() == tratto && x.isAttiva())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Il tratto non è chiuso"));
        tratto.aggiornaStato(StatoTratto.REGOLARE);
        c.termina();
        notificaInteressati(tratto, "Il tratto " + tratto.getNome() + " è stato riaperto");
    }
}