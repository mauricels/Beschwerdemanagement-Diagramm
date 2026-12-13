// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA-Entity einer Kundenbeschwerde (Tabelle "beschwerde").
 * Architektur: Persistenzschicht. Wird vom Service-Task "Beschwerde speichern"
 * angelegt und von späteren Schritten (Garantieantrag, Herstellerantwort) aktualisiert.
 */
@Entity
@Table(name = "beschwerde")
public class Beschwerde {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String kundeName;
    private String kundeEmail;
    private String produkt;
    /** AKKU, MOTOR, RAHMEN oder SONSTIGES – steuert das Content-Based Routing. */
    private String kategorie;
    private String beschreibung;
    /** Eingangskanal: EMAIL oder TELEFON (siehe Startereignis im BPMN). */
    private String kanal;
    private String status;
    private LocalDateTime eingangAm;

    // Getter und Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getKundeName() { return kundeName; }
    public void setKundeName(String kundeName) { this.kundeName = kundeName; }
    public String getKundeEmail() { return kundeEmail; }
    public void setKundeEmail(String kundeEmail) { this.kundeEmail = kundeEmail; }
    public String getProdukt() { return produkt; }
    public void setProdukt(String produkt) { this.produkt = produkt; }
    public String getKategorie() { return kategorie; }
    public void setKategorie(String kategorie) { this.kategorie = kategorie; }
    public String getBeschreibung() { return beschreibung; }
    public void setBeschreibung(String beschreibung) { this.beschreibung = beschreibung; }
    public String getKanal() { return kanal; }
    public void setKanal(String kanal) { this.kanal = kanal; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getEingangAm() { return eingangAm; }
    public void setEingangAm(LocalDateTime eingangAm) { this.eingangAm = eingangAm; }
}
