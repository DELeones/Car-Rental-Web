package cat.copernic.demo.repository;

import cat.copernic.demo.entities.DocumentacioIncidenciaNoSQL;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Repositori per a l'entitat DocumentacioIncidenciaNoSQL.
 * Proporciona els mètodes per interactuar amb la col·lecció de MongoDB
 * on s'emmagatzema l'arxiu històric d'incidències dels vehicles.
 */
public interface DocumentacioIncidenciaRepositoryNoSQL extends MongoRepository<DocumentacioIncidenciaNoSQL, String> {
}
