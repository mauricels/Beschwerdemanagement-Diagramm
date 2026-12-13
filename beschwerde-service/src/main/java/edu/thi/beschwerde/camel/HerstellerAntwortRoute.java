// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.camel;

import java.util.Map;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;

import edu.thi.beschwerde.model.HerstellerAntwort;
import edu.thi.beschwerde.service.BeschwerdeService;
import edu.thi.beschwerde.service.ProzessService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Camel-Route 2: nimmt die Antwort des "Backend-Systems" (Hersteller) entgegen und leitet sie
 * an den Prozess weiter, der am Nachrichten-Zwischenereignis "Herstellerentscheidung erhalten" wartet.
 * Architektur: Integrationsschicht. Zwei Eingänge:
 *   a) XML-Datei in daten/in/hersteller-antwort -> Transformation XML -> JSON -> Queue "hersteller.antwort"
 *   b) Queue "hersteller.antwort" (auch direkt per Postman befüllbar) -> Korrelation mit dem Prozess
 */
@ApplicationScoped
public class HerstellerAntwortRoute extends RouteBuilder {

    @Inject
    ProzessService prozessService;

    @Inject
    BeschwerdeService beschwerdeService;

    @Override
    public void configure() {
        // a) Backend legt eine XML-Datei ab; verarbeitete Dateien wandern in den Unterordner .verarbeitet
        from("file:{{beschwerde.datenordner}}/in/hersteller-antwort?include=.*\\.xml&move=.verarbeitet")
            .routeId("hersteller-antwort-datei")
            .log("Herstellerantwort als XML-Datei erhalten: ${body}")
            .unmarshal().jacksonXml(HerstellerAntwort.class)               // XML -> Java-Objekt
            .marshal().json(JsonLibrary.Jackson)                            // Java-Objekt -> JSON
            .to("activemq:queue:hersteller.antwort");

        // b) Antwort aus der Queue an den wartenden Prozess melden
        from("activemq:queue:hersteller.antwort")
            .routeId("hersteller-antwort-korrelation")
            .log("Herstellerantwort aus Queue gelesen: ${body}")
            .unmarshal().json(JsonLibrary.Jackson, HerstellerAntwort.class) // JSON -> Java-Objekt
            .process(exchange -> {
                HerstellerAntwort antwort = exchange.getMessage().getBody(HerstellerAntwort.class);
                prozessService.korreliere("Herstellerentscheidung", antwort.getBeschwerdeId(), Map.of(
                        "garantieAnerkannt", antwort.isAnerkannt(),
                        "herstellerKommentar", antwort.getKommentar() == null ? "" : antwort.getKommentar()));
                beschwerdeService.statusSetzen(antwort.getBeschwerdeId(),
                        antwort.isAnerkannt() ? "GARANTIE_ANERKANNT" : "GARANTIE_ABGELEHNT");
            });
    }
}
