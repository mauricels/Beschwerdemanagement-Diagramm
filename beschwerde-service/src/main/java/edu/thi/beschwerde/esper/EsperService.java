// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.esper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.jboss.logging.Logger;

import com.espertech.esper.common.client.EPCompiled;
import com.espertech.esper.common.client.configuration.Configuration;
import com.espertech.esper.compiler.client.CompilerArguments;
import com.espertech.esper.compiler.client.EPCompilerProvider;
import com.espertech.esper.runtime.client.EPDeployment;
import com.espertech.esper.runtime.client.EPRuntime;
import com.espertech.esper.runtime.client.EPRuntimeProvider;

import io.quarkus.runtime.Startup;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Esper-Engine mit einer Regel: Gehen zum selben Produkt innerhalb von 24 Stunden
 * 3 oder mehr Beschwerden ein, wird ein Eskalations-Alarm ausgelöst (Log + Liste für REST).
 * Architektur: Eventing (Complex Event Processing), wird vom Service-Task
 * "Beschwerde speichern" mit Ereignissen gefüttert.
 */
@Startup
@ApplicationScoped
public class EsperService {

    private static final Logger LOG = Logger.getLogger(EsperService.class);

    /** EPL-Regel: gleitendes 24-Stunden-Fenster, gruppiert nach Produkt. */
    static final String REGEL =
            "@name('beschwerdeHaeufung') "
            + "select produkt, count(*) as anzahl "
            + "from BeschwerdeEvent#time(24 hours) "
            + "group by produkt "
            + "having count(*) >= 3";

    private EPRuntime runtime;
    private final List<String> alarme = new CopyOnWriteArrayList<>();

    @PostConstruct
    void starten() {
        try {
            Configuration config = new Configuration();
            config.getCommon().addEventType(BeschwerdeEvent.class);

            EPCompiled kompiliert = EPCompilerProvider.getCompiler().compile(REGEL, new CompilerArguments(config));
            runtime = EPRuntimeProvider.getRuntime("beschwerde-esper", config);
            EPDeployment deployment = runtime.getDeploymentService().deploy(kompiliert);

            // Listener: wird bei jedem Treffer der Regel aufgerufen
            deployment.getStatements()[0].addListener((neu, alt, statement, rt) -> {
                for (var treffer : neu) {
                    String alarm = String.format("%s ESKALATION: %s Beschwerden zum Produkt '%s' in 24h",
                            LocalDateTime.now().withNano(0), treffer.get("anzahl"), treffer.get("produkt"));
                    LOG.warn(alarm);
                    alarme.add(alarm);
                }
            });
            LOG.info("Esper-Regel aktiv: " + REGEL);
        } catch (Exception e) {
            throw new IllegalStateException("Esper konnte nicht gestartet werden", e);
        }
    }

    /** Neues Ereignis an Esper senden. */
    public void beschwerdeMelden(Long beschwerdeId, String produkt) {
        runtime.getEventService().sendEventBean(new BeschwerdeEvent(beschwerdeId, produkt), "BeschwerdeEvent");
    }

    public List<String> alarme() {
        return alarme;
    }

    @PreDestroy
    void stoppen() {
        if (runtime != null) {
            runtime.destroy();
        }
    }
}
