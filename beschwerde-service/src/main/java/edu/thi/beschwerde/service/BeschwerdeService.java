// Generiert mit Claude (KI)
// Verantwortlich: <Name>
package edu.thi.beschwerde.service;

import java.time.LocalDateTime;
import java.util.List;

import edu.thi.beschwerde.model.Beschwerde;
import edu.thi.beschwerde.model.GarantieantragMotor;
import edu.thi.beschwerde.repository.BeschwerdeRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

/**
 * Geschäftslogik rund um Beschwerden (Speichern, Status setzen, Lesen).
 * Architektur: Service-Schicht zwischen REST/Workern/Camel und der Persistenz.
 */
@ApplicationScoped
public class BeschwerdeService {

    @Inject
    BeschwerdeRepository repository;

    @Inject
    EntityManager entityManager;

    @Transactional
    public Beschwerde speichern(Beschwerde beschwerde) {
        beschwerde.setEingangAm(LocalDateTime.now());
        beschwerde.setStatus("EINGEGANGEN");
        repository.persist(beschwerde);
        return beschwerde;
    }

    @Transactional
    public void statusSetzen(Long id, String status) {
        Beschwerde b = repository.findById(id);
        if (b != null) {
            b.setStatus(status); // Änderung wird beim Transaktionsende automatisch gespeichert
        }
    }

    public Beschwerde finden(Long id) {
        return repository.findById(id);
    }

    public List<Beschwerde> alle() {
        return repository.listAll();
    }

    /** Liest die Tabelle, in die Camel Motor-Garantieanträge schreibt (nur zur Anzeige in der Demo). */
    public List<GarantieantragMotor> motorAntraege() {
        return entityManager.createQuery("from GarantieantragMotor", GarantieantragMotor.class).getResultList();
    }
}
