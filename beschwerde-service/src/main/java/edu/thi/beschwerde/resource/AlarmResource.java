// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.resource;

import java.util.List;

import edu.thi.beschwerde.esper.EsperService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * REST-Endpunkt GET /alarme: zeigt die von Esper ausgelösten Eskalations-Alarme.
 * Architektur: Service-Schnittstelle für die Demo (Eventing sichtbar machen).
 */
@Path("/alarme")
@Produces(MediaType.APPLICATION_JSON)
public class AlarmResource {

    @Inject
    EsperService esperService;

    @GET
    public List<String> alarme() {
        return esperService.alarme();
    }
}
