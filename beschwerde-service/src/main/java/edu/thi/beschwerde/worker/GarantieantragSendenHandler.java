// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.worker;

import org.apache.camel.ProducerTemplate;
import org.cibseven.bpm.client.task.ExternalTask;
import org.cibseven.bpm.client.task.ExternalTaskHandler;
import org.cibseven.bpm.client.task.ExternalTaskService;
import org.jboss.logging.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;

import edu.thi.beschwerde.model.Beschwerde;
import edu.thi.beschwerde.model.Garantieantrag;
import edu.thi.beschwerde.service.BeschwerdeService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;

/**
 * Implementiert die Sende-Aufgabe "Garantieantrag an Hersteller senden" (Topic "garantieantrag-senden").
 * Architektur: External-Task-Worker. Legt den Antrag als JSON asynchron in die JMS-Queue
 * "garantieantrag" (ActiveMQ). Der Prozess wartet danach am Ereignis-Gateway auf die
 * Herstellerentscheidung; das Weiterleiten übernimmt die Camel-Route GarantieantragRoute.
 */
@ApplicationScoped
public class GarantieantragSendenHandler implements ExternalTaskHandler {

    private static final Logger LOG = Logger.getLogger(GarantieantragSendenHandler.class);

    @Inject
    BeschwerdeService beschwerdeService;

    @Inject
    ProducerTemplate producerTemplate;

    @Inject
    ObjectMapper objectMapper;

    @Override
    @ActivateRequestContext // Worker-Thread ist kein HTTP-Request: Kontext für DB-Zugriffe aktivieren
    public void execute(ExternalTask task, ExternalTaskService service) {
        Long beschwerdeId = task.getVariable("beschwerdeId");
        Beschwerde b = beschwerdeService.finden(beschwerdeId);
        try {
            String json = objectMapper.writeValueAsString(new Garantieantrag(b));
            producerTemplate.sendBody("activemq:queue:garantieantrag", json); // asynchron, "fire and forget"
            LOG.infof("Garantieantrag für Beschwerde %d in Queue 'garantieantrag' gelegt: %s", beschwerdeId, json);
        } catch (Exception e) {
            service.handleFailure(task, "Senden fehlgeschlagen", e.getMessage(), 0, 0);
            return;
        }
        beschwerdeService.statusSetzen(beschwerdeId, "GARANTIEANTRAG_GESENDET");
        service.complete(task);
    }
}
