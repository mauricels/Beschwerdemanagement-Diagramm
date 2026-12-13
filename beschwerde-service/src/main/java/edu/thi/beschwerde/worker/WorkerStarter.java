// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.worker;

import java.util.List;

import org.cibseven.bpm.client.ExternalTaskClient;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

/**
 * Verbindet die Anwendung beim Start mit der CIB seven Engine (External-Task-Pattern):
 * Für jedes Topic aus dem BPMN wird ein Handler abonniert. Die Engine führt Service- und
 * Sende-Aufgaben nicht selbst aus, sondern stellt sie bereit; dieser Client holt sie ab.
 * Architektur: Kopplung Process Engine <-> Anwendung (lose gekoppelt über REST).
 */
@ApplicationScoped
public class WorkerStarter {

    private static final Logger LOG = Logger.getLogger(WorkerStarter.class);

    /** Topics aus dem BPMN, die (noch) nur der Platzhalter bearbeitet. */
    private static final List<String> PLATZHALTER_TOPICS = List.of(
            "fehlerspeicher-auslesen", "loesung-auslesen", "loesung-speichern",
            "kostenvoranschlag-senden", "ebike-uebergeben", "schaden-melden",
            "versicherung-nachfassen", "ersatzteil-versenden", "ersatzteil-bestellen");

    @ConfigProperty(name = "engine.rest-url")
    String engineUrl;

    @Inject
    BeschwerdeSpeichernHandler beschwerdeSpeichern;

    @Inject
    GarantieantragSendenHandler garantieantragSenden;

    @Inject
    PlatzhalterHandler platzhalter;

    private ExternalTaskClient client;

    void starten(@Observes StartupEvent event) {
        client = ExternalTaskClient.create()
                .baseUrl(engineUrl)
                .workerId("beschwerde-service")
                .asyncResponseTimeout(10_000) // Long Polling: bis zu 10 s auf neue Aufgaben warten
                .build();

        client.subscribe("beschwerde-speichern").handler(beschwerdeSpeichern).open();
        client.subscribe("garantieantrag-senden").handler(garantieantragSenden).open();
        PLATZHALTER_TOPICS.forEach(topic -> client.subscribe(topic).handler(platzhalter).open());
        LOG.infof("External-Task-Client verbunden mit %s", engineUrl);
    }

    void stoppen(@Observes ShutdownEvent event) {
        if (client != null) {
            client.stop();
        }
    }
}
