// 1. IncidenciaService.java (Netejat i sense mètodes duplicats)
package cat.copernic.demo.service;

import org.springframework.stereotype.Service;
import cat.copernic.demo.entities.DocumentacioIncidenciaNoSQL;
import cat.copernic.demo.entities.Incidencia;
import cat.copernic.demo.entities.Vehicle;
import cat.copernic.demo.repository.DocumentacioIncidenciaRepositoryNoSQL;
import cat.copernic.demo.repository.IncidenciaRepository;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class IncidenciaService {

    private final IncidenciaRepository incidenciaRepository;
    private final DocumentacioIncidenciaRepositoryNoSQL documentacioRepo;

    public IncidenciaService(IncidenciaRepository incidenciaRepository, DocumentacioIncidenciaRepositoryNoSQL documentacioRepo) {
        this.incidenciaRepository = incidenciaRepository;
        this.documentacioRepo = documentacioRepo;
    }

    public List<Incidencia> findAll() {
        return incidenciaRepository.findAll();
    }

    public Incidencia save(Incidencia incidencia) {
        return incidenciaRepository.save(incidencia);
    }

    public void registrarNovaIncidencia(Incidencia incidencia, Vehicle vehicle) {
        incidencia.setVehicle(vehicle);
        incidencia.setDataInici(LocalDateTime.now());
        incidencia.setEstat("OBERTA");
        incidenciaRepository.save(incidencia);
    }

    public void tancarIncidencia(Long id) {
        Incidencia i = incidenciaRepository.findById(id).orElse(null);
        if (i != null) {
            i.setEstat("TANCADA");
            i.setDataFi(LocalDateTime.now());
            incidenciaRepository.save(i);
        }
    }

    public Incidencia findById(Long id) {
        return incidenciaRepository.findById(id).orElse(null);
    }

    public void delete(Long id) {
        incidenciaRepository.deleteById(id);
    }

    public void archivarIncidencia(Long id) {
        Incidencia sqlInc = incidenciaRepository.findById(id).orElse(null);
        
        if (sqlInc != null) {
            DocumentacioIncidenciaNoSQL arxiu = new DocumentacioIncidenciaNoSQL();
            arxiu.setOriginalId(sqlInc.getId());
            arxiu.setMatricula(sqlInc.getVehicle().getMatricula());
            arxiu.setDescripcio(sqlInc.getDescripcio());
            arxiu.setCost(sqlInc.getCost());
            arxiu.setDataInici(sqlInc.getDataInici());
            arxiu.setDataFi(LocalDateTime.now());
            arxiu.setFotoDesperfecte(sqlInc.getFoto()); 

            documentacioRepo.save(arxiu);
            incidenciaRepository.delete(sqlInc);
        }
    }
}
