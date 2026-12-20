package it.unicam.cs.ids.smarttraffic.application;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unicam.cs.ids.smarttraffic.core.*;

class GestoreChiusureTest {

    /** Notifiche finte: registra solo cosa riceve. */
    static class NotificheFinte implements ServizioNotifiche {
        final List<Notifica> ricevute = new ArrayList<>();
        @Override public boolean invia(Notifica n) { return ricevute.add(n); }
        @Override
        public List<Cittadino> individuaDestinatari(TrattoStradale tratto) {
            return List.of(new Cittadino("Mario Rossi"));
        }
    }

    private NotificheFinte notifiche;
    private GestoreInterventi gi;
    private GestoreChiusure gc;
    private TrattoStradale tratto;
    private final LocalDateTime adesso = LocalDateTime.now();

    @BeforeEach
    void setUp() {
        notifiche = new NotificheFinte();
        gi = new GestoreInterventi();
        gc = new GestoreChiusure(notifiche, gi);
        tratto = new TrattoStradale("Via Roma");
    }

    @Test
    void uc13_chiusuraProgrammataENotificata() {
        gc.programmaChiusura(tratto, "Lavori", adesso, adesso.plusHours(2));
        assertEquals(1, notifiche.ricevute.size());
    }

    @Test
    void uc13_dateNonValide() {
        assertThrows(IllegalArgumentException.class,
                () -> gc.programmaChiusura(tratto, "Lavori", adesso, adesso.minusHours(1)));
    }

    @Test
    void uc13_chiusuraSovrapposta() {
        gc.programmaChiusura(tratto, "Lavori", adesso, adesso.plusHours(2));
        assertThrows(IllegalStateException.class,
                () -> gc.programmaChiusura(tratto, "Altro", adesso.plusHours(1), adesso.plusHours(3)));
    }

    @Test
    void uc16_flussoCompletoDiRiapertura() {
        gc.programmaChiusura(tratto, "Incidente", adesso.minusMinutes(1), adesso.plusHours(2));
        assertTrue(gc.elencaTrattiRiapribili().isEmpty());

        Segnalazione s = new Segnalazione(new Cittadino("Mario Rossi"), tratto,
                Categoria.INCIDENTE, "Auto ferma");
        SquadraOperativa squadra = new SquadraOperativa("Squadra A");
        gi.registraSquadra(squadra);
        Intervento i = gi.apriIntervento(s, "Rimozione veicolo");
        gi.assegnaSquadra(i, squadra);
        gi.avanzaStato(i);
        gi.inserisciRapporto(i, "Veicolo rimosso", false, null);

        assertEquals(List.of(tratto), gc.elencaTrattiRiapribili());
        assertFalse(gc.getRapportoIntervento(tratto).haCriticita());

        gc.autorizzaRiapertura(tratto);
        assertTrue(gc.elencaTrattiRiapribili().isEmpty());
        assertEquals(2, notifiche.ricevute.size());
    }
}