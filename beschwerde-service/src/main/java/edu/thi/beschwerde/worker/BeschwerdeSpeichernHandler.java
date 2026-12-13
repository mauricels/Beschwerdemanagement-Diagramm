// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.worker;

import java.util.Map;

import org.cibseven.bpm.client.task.ExternalTask;
import org.cibseven.bpm.client.task.ExternalTaskHandler;
import org.cibseven.bpm.client.task.ExternalTaskService;
import org.jboss.logging.Logger;

import edu.thi.beschwerde.esper.EsperService;
import edu.thi.beschwerde.model.Beschwerde;
import edu.thi.beschwerde.service.BeschwerdeService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;

/**
 * Implementiert den Service-Task "Beschwerde speichern" (Topic "beschwerde-speichern").
 * Architektur: External-Task-Worker. Liest die Prozessvariablen, speichert die Beschwerde
 * in der DB, meldet sie an Esper und gibt die neue "beschwerdeId" an den Prozess zurück.
 */
@ApplicationScoped
public class BeschwerdeSpeichernHandler implements ExternalTaskHandler {

    private static final Logger LOG = Logger.getLogger(BeschwerdeSpeichernHandler.class);

    @Inject
    BeschwerdeService beschwerdeService;

    @Inject
    EsperService esperService;

    @Override
    @ActivateRequestContext // Worker-Thread ist kein HTTP-Request: Kontext für DB-Zugriffe aktivieren
    public void execute(ExternalTask task, ExternalTaskService service) {
        Beschwerde b = new Beschwerde();
        b.setKundeName(task.getVariable("kundeName"));
        b.setKundeEmail(task.getVariable("kundeEmail"));
        b.setProdukt(task.getVariable("produkt"));
        b.setKategorie(task.getVariable("kategorie"));
        b.setBeschreibung(task.getVariable("beschreibung"));
        b.setKanal(task.getVariable("kanal"));
        beschwerdeService.speichern(b);
        LOG.infof("Beschwerde %d gespeichert (Produkt %s, Kategorie %s)", b.getId(), b.getProdukt(), b.getKategorie());

        esperService.beschwerdeMelden(b.getId(), b.getProdukt());

        service.complete(task, Map.of("beschwerdeId", b.getId()));
    }
}
