// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

/**
 * Nachricht "Garantieantrag" (kein DB-Objekt, nur Datenformat).
 * Architektur: Wird von der Sende-Aufgabe "Garantieantrag an Hersteller senden" als JSON
 * in die JMS-Queue "garantieantrag" gelegt und von Camel ggf. nach XML transformiert
 * (Wurzelelement &lt;garantieantrag&gt;).
 */
@JacksonXmlRootElement(localName = "garantieantrag")
public class Garantieantrag {

    private Long beschwerdeId;
    private String kundeName;
    private String produkt;
    private String kategorie;
    private String beschreibung;

    public Garantieantrag() {
    }

    public Garantieantrag(Beschwerde b) {
        this.beschwerdeId = b.getId();
        this.kundeName = b.getKundeName();
        this.produkt = b.getProdukt();
        this.kategorie = b.getKategorie();
        this.beschreibung = b.getBeschreibung();
    }

    public Long getBeschwerdeId() { return beschwerdeId; }
    public void setBeschwerdeId(Long beschwerdeId) { this.beschwerdeId = beschwerdeId; }
    public String getKundeName() { return kundeName; }
    public void setKundeName(String kundeName) { this.kundeName = kundeName; }
    public String getProdukt() { return produkt; }
    public void setProdukt(String produkt) { this.produkt = produkt; }
    public String getKategorie() { return kategorie; }
    public void setKategorie(String kategorie) { this.kategorie = kategorie; }
    public String getBeschreibung() { return beschreibung; }
    public void setBeschreibung(String beschreibung) { this.beschreibung = beschreibung; }
}
