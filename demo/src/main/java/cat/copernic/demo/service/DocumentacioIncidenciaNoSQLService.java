package cat.copernic.demo.service;

import cat.copernic.demo.entities.DocumentacioIncidenciaNoSQL;
import cat.copernic.demo.repository.DocumentacioIncidenciaRepositoryNoSQL;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Servei que gestiona les operacions de l'arxiu d'incidències en la base de dades NoSQL.
 * Proporciona mètodes per llistar i desar els documents històrics a MongoDB.
 */
@Service
public class DocumentacioIncidenciaNoSQLService {

    /** Repositori de MongoDB per a la documentació NoSQL. */
    private final DocumentacioIncidenciaRepositoryNoSQL repository;

    /**
     * Constructor per a la injecció del repositori de MongoDB.
     * 
     * @param repository el repositori de documentació NoSQL
     */
    public DocumentacioIncidenciaNoSQLService(DocumentacioIncidenciaRepositoryNoSQL repository) {
        this.repository = repository;
    }

    /**
     * Obté una llista de tots els documents d'incidències arxivats.
     * 
     * @return llista de documents històrics
     */
    public List<DocumentacioIncidenciaNoSQL> llistarTots() {
        return repository.findAll();
    }
    
    /**
     * Desa un nou document d'incidència a l'arxiu històric.
     * 
     * @param doc el document d'incidència a persistir
     */
    public void guardar(DocumentacioIncidenciaNoSQL doc) {
        repository.save(doc);
    }
}
