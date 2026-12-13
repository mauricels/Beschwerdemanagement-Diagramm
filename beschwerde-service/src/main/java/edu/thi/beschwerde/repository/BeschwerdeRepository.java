// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.repository;

import edu.thi.beschwerde.model.Beschwerde;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * CRUD-Zugriff auf die Tabelle "beschwerde" (Panache-Repository wie im Vorlesungsbeispiel).
 * Architektur: Persistenzschicht, wird nur vom BeschwerdeService benutzt.
 */
@ApplicationScoped
public class BeschwerdeRepository implements PanacheRepository<Beschwerde> {
}
