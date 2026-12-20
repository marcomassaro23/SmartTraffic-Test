package it.unicam.cs.ids.smarttraffic.application;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unicam.cs.ids.smarttraffic.core.*;

class GestoreInterventiTest {

    private GestoreInterventi gestore;
    private Segnalazione segnalazione;
    private SquadraOperativa squadra;

    @BeforeEach
    void setUp() {
        gestore = new GestoreInterventi();
        TrattoStradale tratto = new TrattoStradale("Via Roma");
        segnalazione = new Segnalazione(new Cittadino("Mario Rossi"), tratto,
                Categoria.INCIDENTE, "Auto ferma");
        squadra = new SquadraOperativa("Squadra A");
        gestore.registraSquadra(squadra);
    }

    @Test
    void uc09_nonSiApronoDueInterventiPerLaStessaSegnalazione() {
        gestore.apriIntervento(segnalazione, "Rimozione veicolo");
        assertThrows(IllegalStateException.class,
                () -> gestore.apriIntervento(segnalazione, "Altro"));
    }

    @Test
    void uc14_dopoLAssegnazioneLaSquadraNonELibera() {
        Intervento i = gestore.apriIntervento(segnalazione, "Rimozione veicolo");
        assertEquals(1, gestore.elencaSquadreLibere().size());
        gestore.assegnaSquadra(i, squadra);
        assertTrue(gestore.elencaSquadreLibere().isEmpty());
        assertTrue(gestore.elencaInterventiProgrammati().isEmpty());
    }

    @Test
    void uc19_rapportoConCriticitaNonDescritteRifiutato() {
        Intervento i = gestore.apriIntervento(segnalazione, "Rimozione veicolo");
        gestore.assegnaSquadra(i, squadra);
        gestore.avanzaStato(i);
        assertThrows(IllegalArgumentException.class,
                () -> gestore.inserisciRapporto(i, "Fatto", true, ""));
        assertEquals(StatoIntervento.IN_CORSO, i.getStato());
    }

    @Test
    void flussoCompleto_uc09_uc14_uc18_uc19_uc16() {
        Intervento i = gestore.apriIntervento(segnalazione, "Rimozione veicolo");
        gestore.assegnaSquadra(i, squadra);
        assertEquals(1, gestore.elencaInterventiAssegnati(squadra).size());
        gestore.avanzaStato(i);
        gestore.inserisciRapporto(i, "Veicolo rimosso", false, null);
        assertEquals(StatoIntervento.COMPLETATO, i.getStato());
        assertTrue(gestore.elencaInterventiAttivi().isEmpty());
        assertSame(i, gestore.trovaInterventoCompletato(segnalazione.getTratto()));
        assertSame(i, gestore.cercaIntervento(i.getId()));
    }
}