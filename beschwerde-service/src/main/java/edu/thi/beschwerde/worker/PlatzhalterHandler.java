// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.worker;

import org.cibseven.bpm.client.task.ExternalTask;
import org.cibseven.bpm.client.task.ExternalTaskHandler;
import org.cibseven.bpm.client.task.ExternalTaskService;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Platzhalter für Service- und Sende-Aufgaben, die nicht zum Durchstich gehören
 * (z. B. "Fehlerspeicher auslesen", "Kostenvoranschlag senden").
 * Architektur: External-Task-Worker. Protokolliert die Aufgabe und schließt sie ab,
 * damit der Prozess weiterläuft. Wird nach dem Meilenstein durch echte Handler ersetzt.
 */
@ApplicationScoped
public class PlatzhalterHandler implements ExternalTaskHandler {

    private static final Logger LOG = Logger.getLogger(PlatzhalterHandler.class);

    @Override
    public void execute(ExternalTask task, ExternalTaskService service) {
        LOG.infof("[Platzhalter] '%s' (Topic %s) erledigt", task.getActivityId(), task.getTopicName());
        service.complete(task);
    }
}
