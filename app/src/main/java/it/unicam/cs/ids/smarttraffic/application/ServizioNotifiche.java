package it.unicam.cs.ids.smarttraffic.application;

import it.unicam.cs.ids.smarttraffic.core.Cittadino;
import it.unicam.cs.ids.smarttraffic.core.Notifica;
import it.unicam.cs.ids.smarttraffic.core.TrattoStradale;

import java.util.List;

public interface ServizioNotifiche {
    boolean invia(Notifica notifica);

    /** Restituisce i cittadini interessati al tratto. */
    default List<Cittadino> individuaDestinatari(TrattoStradale tratto) {
        return List.of();
    }
}
