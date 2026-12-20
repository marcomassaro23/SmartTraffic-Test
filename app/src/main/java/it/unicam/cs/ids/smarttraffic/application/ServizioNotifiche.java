package it.unicam.cs.ids.smarttraffic.application;

import it.unicam.cs.ids.smarttraffic.core.Cittadino;
import it.unicam.cs.ids.smarttraffic.core.Notifica;
import it.unicam.cs.ids.smarttraffic.core.TrattoStradale;

import java.util.List;

public interface ServizioNotifiche {
    boolean invia(Notifica notifica);

    /** Restituisce i cittadini interessati al tratto. */
    List<Cittadino> individuaDestinatari(TrattoStradale tratto);
}
