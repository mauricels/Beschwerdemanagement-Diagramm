// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

/**
 * Nachricht "Herstellerantwort" des Backend-Systems (Hersteller).
 * Architektur: Kommt als XML-Datei oder als JSON in der Queue "hersteller.antwort" an.
 * Die Camel-Route HerstellerAntwortRoute leitet sie an den Prozess weiter, der am
 * Nachrichten-Zwischenereignis "Herstellerentscheidung erhalten" wartet.
 */
@JacksonXmlRootElement(localName = "herstellerAntwort")
public class HerstellerAntwort {

    private Long beschwerdeId;
    private boolean anerkannt;
    private String kommentar;

    public Long getBeschwerdeId() { return beschwerdeId; }
    public void setBeschwerdeId(Long beschwerdeId) { this.beschwerdeId = beschwerdeId; }
    public boolean isAnerkannt() { return anerkannt; }
    public void setAnerkannt(boolean anerkannt) { this.anerkannt = anerkannt; }
    public String getKommentar() { return kommentar; }
    public void setKommentar(String kommentar) { this.kommentar = kommentar; }
}
