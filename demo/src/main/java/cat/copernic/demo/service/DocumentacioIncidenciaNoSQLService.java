package cat.copernic.demo.service;

import cat.copernic.demo.entities.DocumentacioIncidenciaNoSQL;
import cat.copernic.demo.repository.DocumentacioIncidenciaRepositoryNoSQL;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DocumentacioIncidenciaNoSQLService {

    private final DocumentacioIncidenciaRepositoryNoSQL repository;

    public DocumentacioIncidenciaNoSQLService(DocumentacioIncidenciaRepositoryNoSQL repository) {
        this.repository = repository;
    }

    public List<DocumentacioIncidenciaNoSQL> llistarTots() {
        return repository.findAll();
    }
    
    public void guardar(DocumentacioIncidenciaNoSQL doc) {
        repository.save(doc);
    }
}
