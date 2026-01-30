package cat.copernic.demo.repository;

import cat.copernic.demo.entities.DocumentacioIncidenciaNoSQL;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DocumentacioIncidenciaRepositoryNoSQL extends MongoRepository<DocumentacioIncidenciaNoSQL, String> {
}
