// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.esper;

/**
 * Ereignis "eine Beschwerde ist eingegangen" für die Esper-Engine.
 * Architektur: Eventing (Complex Event Processing). Wird vom Service-Task
 * "Beschwerde speichern" erzeugt und von der EPL-Regel im EsperService ausgewertet.
 */
public class BeschwerdeEvent {

    private final Long beschwerdeId;
    private final String produkt;

    public BeschwerdeEvent(Long beschwerdeId, String produkt) {
        this.beschwerdeId = beschwerdeId;
        this.produkt = produkt;
    }

    public Long getBeschwerdeId() { return beschwerdeId; }
    public String getProdukt() { return produkt; }
}
