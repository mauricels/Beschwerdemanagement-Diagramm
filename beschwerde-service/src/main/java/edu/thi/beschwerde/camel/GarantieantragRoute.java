// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.camel;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;

import edu.thi.beschwerde.model.Garantieantrag;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Camel-Route 1: Content-Based Routing (CBR) der Garantieanträge an die Herstellersysteme.
 * Architektur: Integrationsschicht. Liest die JMS-Queue "garantieantrag" (gefüllt von der
 * Sende-Aufgabe im Prozess) und verteilt nach dem Inhalt (Feld "kategorie"):
 *   AKKU      -> Transformation JSON -> XML -> Datei-Ordner daten/out/hersteller-akku
 *   MOTOR     -> DB-Tabelle garantieantrag_motor
 *   sonstige  -> JSON-Datei im Ordner daten/out/hersteller-allgemein
 */
@ApplicationScoped
public class GarantieantragRoute extends RouteBuilder {

    @Override
    public void configure() {
        from("activemq:queue:garantieantrag")
            .routeId("garantieantrag-cbr")
            .log("Garantieantrag aus Queue gelesen: ${body}")
            .unmarshal().json(JsonLibrary.Jackson, Garantieantrag.class)   // JSON -> Java-Objekt
            .choice()
                .when(simple("${body.kategorie} == 'AKKU'"))
                    .setHeader(Exchange.FILE_NAME, simple("garantieantrag-${body.beschwerdeId}.xml"))
                    .marshal().jacksonXml()                                 // Java-Objekt -> XML
                    .to("file:{{beschwerde.datenordner}}/out/hersteller-akku")
                    .log("-> Akkuhersteller (XML-Datei ${header.CamelFileName})")
                .when(simple("${body.kategorie} == 'MOTOR'"))
                    .to("sql:INSERT INTO garantieantrag_motor (beschwerde_id, produkt, beschreibung, eingang) "
                        + "VALUES (:#${body.beschwerdeId}, :#${body.produkt}, :#${body.beschreibung}, :#${date:now})")
                    .log("-> Motorhersteller (DB-Tabelle garantieantrag_motor)")
                .otherwise()
                    .setHeader(Exchange.FILE_NAME, simple("garantieantrag-${body.beschwerdeId}.json"))
                    .marshal().json(JsonLibrary.Jackson)                    // Java-Objekt -> JSON
                    .to("file:{{beschwerde.datenordner}}/out/hersteller-allgemein")
                    .log("-> allgemeiner Hersteller (JSON-Datei ${header.CamelFileName})")
            .end();
    }
}
