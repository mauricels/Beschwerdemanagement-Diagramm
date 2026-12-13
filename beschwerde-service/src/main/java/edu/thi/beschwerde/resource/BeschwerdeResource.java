// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.resource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import edu.thi.beschwerde.model.Beschwerde;
import edu.thi.beschwerde.model.GarantieantragMotor;
import edu.thi.beschwerde.service.BeschwerdeService;
import edu.thi.beschwerde.service.ProzessService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * REST-Schnittstelle des Beschwerdemanagements (http://localhost:8088/beschwerden).
 * Architektur: Präsentations-/Service-Schnittstelle. POST startet den Prozess
 * (Startereignis "Beschwerde per E-Mail oder Telefon eingegangen"); gespeichert wird die
 * Beschwerde danach im Prozess durch den Service-Task "Beschwerde speichern".
 */
@Path("/beschwerden")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BeschwerdeResource {

    @Inject
    ProzessService prozessService;

    @Inject
    BeschwerdeService beschwerdeService;

    /** Beschwerde einreichen: JSON wird zu Prozessvariablen, der Prozess startet. */
    @POST
    public Response einreichen(Beschwerde beschwerde) {
        Map<String, Object> variablen = new HashMap<>();
        variablen.put("kundeName", nichtNull(beschwerde.getKundeName()));
        variablen.put("kundeEmail", nichtNull(beschwerde.getKundeEmail()));
        variablen.put("produkt", nichtNull(beschwerde.getProdukt()));
        variablen.put("kategorie", nichtNull(beschwerde.getKategorie()).toUpperCase());
        variablen.put("beschreibung", nichtNull(beschwerde.getBeschreibung()));
        variablen.put("kanal", beschwerde.getKanal() == null ? "EMAIL" : beschwerde.getKanal().toUpperCase());

        String prozessInstanzId = prozessService.starteBeschwerdeProzess(variablen);
        return Response.accepted(Map.of("prozessInstanzId", prozessInstanzId)).build();
    }

    @GET
    public List<Beschwerde> alle() {
        return beschwerdeService.alle();
    }

    @GET
    @Path("/{id}")
    public Response eine(@PathParam("id") Long id) {
        Beschwerde b = beschwerdeService.finden(id);
        return b == null ? Response.status(Response.Status.NOT_FOUND).build() : Response.ok(b).build();
    }

    /** Zeigt die DB-Tabelle, in die Camel die Garantieanträge der Kategorie MOTOR routet. */
    @GET
    @Path("/garantieantraege-motor")
    public List<GarantieantragMotor> motorAntraege() {
        return beschwerdeService.motorAntraege();
    }

    private static String nichtNull(String s) {
        return s == null ? "" : s;
    }
}
