// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Tabelle "garantieantrag_motor": simuliert das Eingangssystem des Motorherstellers.
 * Architektur: Zielsystem (DB-Tabelle) des Content-Based Routings in der Camel-Route
 * GarantieantragRoute. Camel schreibt per SQL-Komponente hinein; diese Klasse sorgt nur
 * dafür, dass Hibernate die Tabelle anlegt und man sie per REST lesen kann.
 */
@Entity
@Table(name = "garantieantrag_motor")
public class GarantieantragMotor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "beschwerde_id")
    private Long beschwerdeId;
    private String produkt;
    private String beschreibung;
    private LocalDateTime eingang;

    public Long getId() { return id; }
    public Long getBeschwerdeId() { return beschwerdeId; }
    public String getProdukt() { return produkt; }
    public String getBeschreibung() { return beschreibung; }
    public LocalDateTime getEingang() { return eingang; }
}
