package it.unicam.cs.ids.smarttraffic.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import it.unicam.cs.ids.smarttraffic.core.Avviso;
import it.unicam.cs.ids.smarttraffic.core.Chiusura;
import it.unicam.cs.ids.smarttraffic.core.StatoTratto;
import it.unicam.cs.ids.smarttraffic.core.TrattoStradale;

public class GestoreConsultazioneTest {

    private TrattoStradale tratto;
    private TrattoStradale altroTratto;
    private List<Chiusura> chiusure;
    private List<Avviso> avvisi;
    private Optional<String> datiMappa;
    private GestoreConsultazione gestore;

    private final ServizioCartografico cartografia = new ServizioCartografico() {
        @Override
        public Optional<String> richiediDatiMappa() {
            return datiMappa;
        }

        @Override
        public List<String> cercaLuogo(String nome) {
            return nome.equals("Via Roma") ? List.of(nome) : List.of();
        }
    };

    private Chiusura chiusuraInCorso(TrattoStradale tratto, String motivazione) {
        LocalDateTime adesso = LocalDateTime.now();
        return new Chiusura(tratto, motivazione, adesso.minusHours(1), adesso.plusHours(1));
    }

    @BeforeEach
    void preparaDati() {
        tratto = new TrattoStradale("Via Roma");
        altroTratto = new TrattoStradale("Via Verdi");
        chiusure = new ArrayList<>();
        avvisi = new ArrayList<>();
        datiMappa = Optional.of("mappa");
        gestore = new GestoreConsultazione(
                () -> List.of(tratto, altroTratto),
                () -> chiusure,
                () -> avvisi,
                cartografia);
    }

    @Test
    void mostraTrattiChiusureEAvvisiSullaMappa() {
        Chiusura chiusura = chiusuraInCorso(tratto, "Lavori");
        Avviso avviso = new Avviso(tratto, "Corsia ridotta");
        chiusure.add(chiusura);
        avvisi.add(avviso);

        Mappa mappa = gestore.consultaViabilita().get();

        assertEquals("mappa", mappa.dati());
        assertEquals(List.of(tratto, altroTratto), mappa.tratti());
        assertEquals(List.of(chiusura), mappa.chiusure());
        assertEquals(List.of(avviso), mappa.avvisi());
    }

    @Test
    void nellaMappaCompaionoSoloLeChiusureInCorso() {
        Chiusura inCorso = chiusuraInCorso(tratto, "Lavori");
        Chiusura terminata = chiusuraInCorso(altroTratto, "Incidente");
        terminata.termina();
        LocalDateTime adesso = LocalDateTime.now();
        Chiusura futura = new Chiusura(altroTratto, "Manutenzione", adesso.plusDays(1), adesso.plusDays(2));
        chiusure.add(inCorso);
        chiusure.add(terminata);
        chiusure.add(futura);

        Mappa mappa = gestore.consultaViabilita().get();

        assertEquals(List.of(inCorso), mappa.chiusure());
    }

    @Test
    void nessunaMappaSeIlServizioNonRisponde() {
        datiMappa = Optional.empty();

        assertTrue(gestore.consultaViabilita().isEmpty());
    }

    @Test
    void cercaUnTrattoPerNome() {
        assertEquals(List.of("Via Roma"), gestore.cercaTratto("Via Roma"));
    }

    @Test
    void nessunRisultatoSeIlTrattoNonEsiste() {
        assertTrue(gestore.cercaTratto("Via Inesistente").isEmpty());
    }

    @Test
    void mostraIDettagliDelTrattoSelezionato() {
        tratto.aggiornaStato(StatoTratto.CONGESTIONATO);
        Chiusura chiusura = chiusuraInCorso(tratto, "Lavori");
        Avviso avviso = new Avviso(tratto, "Corsia ridotta");
        chiusure.add(chiusura);
        chiusure.add(chiusuraInCorso(altroTratto, "Incidente"));
        avvisi.add(avviso);
        avvisi.add(new Avviso(altroTratto, "Ghiaccio"));

        DettagliTratto dettagli = gestore.selezionaTratto(tratto);

        assertEquals(StatoTratto.CONGESTIONATO, dettagli.stato());
        assertEquals(List.of(chiusura), dettagli.chiusure());
        assertEquals(List.of(avviso), dettagli.avvisi());
    }

    @Test
    void neiDettagliNonCompaionoChiusureTerminate() {
        Chiusura terminata = chiusuraInCorso(tratto, "Lavori");
        terminata.termina();
        chiusure.add(terminata);

        assertTrue(gestore.selezionaTratto(tratto).chiusure().isEmpty());
    }

    @Test
    void trattoSenzaAvvisiNeChiusure() {
        DettagliTratto dettagli = gestore.selezionaTratto(tratto);

        assertEquals(StatoTratto.REGOLARE, dettagli.stato());
        assertTrue(dettagli.chiusure().isEmpty());
        assertTrue(dettagli.avvisi().isEmpty());
    }

    @Test
    void rifiutaTrattoNullo() {
        assertThrows(NullPointerException.class, () -> gestore.selezionaTratto(null));
    }

    @Test
    void laMappaSenzaChiusureNeAvvisiLiMostraVuoti() {
        Mappa mappa = gestore.consultaViabilita().get();

        assertEquals(List.of(tratto, altroTratto), mappa.tratti());
        assertTrue(mappa.chiusure().isEmpty());
        assertTrue(mappa.avvisi().isEmpty());
    }

    @Test
    void nellaMappaCompaionoGliAvvisiDiTuttiITratti() {
        Avviso avvisoRoma = new Avviso(tratto, "Corsia ridotta");
        Avviso avvisoVerdi = new Avviso(altroTratto, "Ghiaccio");
        avvisi.add(avvisoRoma);
        avvisi.add(avvisoVerdi);

        Mappa mappa = gestore.consultaViabilita().get();

        assertEquals(List.of(avvisoRoma, avvisoVerdi), mappa.avvisi());
    }

    @Test
    void neiDettagliNonCompaionoChiusureFuture() {
        LocalDateTime adesso = LocalDateTime.now();
        chiusure.add(new Chiusura(tratto, "Manutenzione", adesso.plusDays(1), adesso.plusDays(2)));

        assertTrue(gestore.selezionaTratto(tratto).chiusure().isEmpty());
    }

    @Test
    void scenarioCompletoDiConsultazione() {
        tratto.aggiornaStato(StatoTratto.RALLENTATO);
        Chiusura chiusura = chiusuraInCorso(tratto, "Lavori");
        Avviso avviso = new Avviso(tratto, "Corsia ridotta");
        chiusure.add(chiusura);
        chiusure.add(chiusuraInCorso(altroTratto, "Incidente"));
        avvisi.add(avviso);
        avvisi.add(new Avviso(altroTratto, "Ghiaccio"));

        Mappa mappa = gestore.consultaViabilita().get();
        assertEquals(List.of(tratto, altroTratto), mappa.tratti());

        List<String> risultati = gestore.cercaTratto("Via Roma");
        assertEquals(List.of("Via Roma"), risultati);

        TrattoStradale scelto = mappa.tratti().stream()
                .filter(t -> t.getNome().equals(risultati.get(0)))
                .findFirst()
                .get();
        DettagliTratto dettagli = gestore.selezionaTratto(scelto);

        assertEquals(StatoTratto.RALLENTATO, dettagli.stato());
        assertEquals(List.of(chiusura), dettagli.chiusure());
        assertEquals(List.of(avviso), dettagli.avvisi());
    }
}