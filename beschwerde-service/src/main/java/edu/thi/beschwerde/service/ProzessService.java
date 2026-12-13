// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Spricht über die REST-API der CIB seven Engine (/engine-rest/message) mit den Prozessen:
 * startet den Hauptprozess per Nachricht und korreliert Nachrichten an wartende Prozesse.
 * Architektur: Service-Schicht, Brücke zwischen Anwendung (REST, Camel) und Process Engine.
 */
@ApplicationScoped
public class ProzessService {

    private static final Logger LOG = Logger.getLogger(ProzessService.class);

    @ConfigProperty(name = "engine.rest-url")
    String engineUrl;

    @Inject
    ObjectMapper objectMapper;

    private final HttpClient http = HttpClient.newHttpClient();

    /**
     * Löst das Nachrichten-Startereignis "BeschwerdeEingegangen" des Hauptprozesses aus.
     * @return ID der neuen Prozessinstanz
     */
    public String starteBeschwerdeProzess(Map<String, Object> variablen) {
        Map<String, Object> body = new HashMap<>();
        body.put("messageName", "BeschwerdeEingegangen");
        body.put("processVariables", alsEngineVariablen(variablen));
        body.put("resultEnabled", true);
        JsonNode antwort = sende(body);
        String id = antwort.get(0).get("processInstance").get("id").asText();
        LOG.infof("Prozessinstanz %s gestartet", id);
        return id;
    }

    /**
     * Schickt eine Nachricht an die Prozessinstanz, die zur Beschwerde gehört und gerade
     * auf diese Nachricht wartet (Korrelation über die Prozessvariable "beschwerdeId").
     */
    public void korreliere(String nachricht, Long beschwerdeId, Map<String, Object> variablen) {
        Map<String, Object> body = new HashMap<>();
        body.put("messageName", nachricht);
        body.put("correlationKeys", alsEngineVariablen(Map.of("beschwerdeId", beschwerdeId)));
        body.put("processVariables", alsEngineVariablen(variablen));
        sende(body);
        LOG.infof("Nachricht '%s' an Beschwerde %d korreliert", nachricht, beschwerdeId);
    }

    /** Wandelt {name: wert} in das Engine-Format {name: {value: wert, type: Typ}} um. */
    private Map<String, Object> alsEngineVariablen(Map<String, Object> variablen) {
        Map<String, Object> ergebnis = new HashMap<>();
        variablen.forEach((name, wert) -> ergebnis.put(name,
                Map.of("value", wert, "type", wert.getClass().getSimpleName())));
        return ergebnis;
    }

    private JsonNode sende(Map<String, Object> body) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(engineUrl + "/message"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                throw new IllegalStateException("Engine-Fehler " + response.statusCode() + ": " + response.body());
            }
            String text = response.body();
            return text.isBlank() ? objectMapper.valueToTree(List.of()) : objectMapper.readTree(text);
        } catch (Exception e) {
            throw new IllegalStateException("Aufruf der Engine fehlgeschlagen: " + e.getMessage(), e);
        }
    }
}
