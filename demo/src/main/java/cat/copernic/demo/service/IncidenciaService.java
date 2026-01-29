package cat.copernic.demo.service;

import org.springframework.stereotype.Service;
import cat.copernic.demo.entities.DocumentacioIncidenciaNoSQL;
import cat.copernic.demo.entities.Incidencia;
import cat.copernic.demo.entities.Vehicle;
import cat.copernic.demo.repository.DocumentacioIncidenciaRepositoryNoSQL;
import cat.copernic.demo.repository.IncidenciaRepository;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servei que gestiona la lògica de negoci de les incidències.
 * Inclou funcions per registrar noves avaries, tancar-les quan es resolen
 * i arxivar-les en un sistema històric NoSQL (MongoDB).
 */
@Service
public class IncidenciaService {

    /** Repositori de la base de dades SQL per a incidències actives. */
    private final IncidenciaRepository incidenciaRepository;
    
    /** Repositori de la base de dades NoSQL per a l'arxiu històric. */
    private final DocumentacioIncidenciaRepositoryNoSQL documentacioRepo;

    /**
     * Constructor per a la injecció de dependències.
     * 
     * @param incidenciaRepository repositori SQL
     * @param documentacioRepo     repositori NoSQL
     */
    public IncidenciaService(IncidenciaRepository incidenciaRepository, DocumentacioIncidenciaRepositoryNoSQL documentacioRepo) {
        this.incidenciaRepository = incidenciaRepository;
        this.documentacioRepo = documentacioRepo;
    }

    /**
     * Obté totes les incidències registrades al sistema SQL.
     * 
     * @return llista de totes les incidències
     */
    public List<Incidencia> findAll() {
        return incidenciaRepository.findAll();
    }

    /**
     * Desa o actualitza una incidència a la base de dades.
     * 
     * @param incidencia l'entitat a guardar
     * @return la incidència guardada
     */
    public Incidencia save(Incidencia incidencia) {
        return incidenciaRepository.save(incidencia);
    }

    /**
     * Registra una nova incidència configurant els valors inicials per defecte
     * com la data d'inici i l'estat OBERTA.
     * 
     * @param incidencia la incidència a registrar
     * @param vehicle    el vehicle que ha patit l'avaria
     */
    public void registrarNovaIncidencia(Incidencia incidencia, Vehicle vehicle) {
        incidencia.setVehicle(vehicle);
        incidencia.setDataInici(LocalDateTime.now());
        incidencia.setEstat("OBERTA");
        incidenciaRepository.save(incidencia);
    }

    /**
     * Tanca una incidència existent, canviant el seu estat a TANCADA
     * i assignant-li la data de finalització actual.
     * 
     * @param id identificador de la incidència a tancar
     */
    public void tancarIncidencia(Long id) {
        Incidencia i = incidenciaRepository.findById(id).orElse(null);
        if (i != null) {
            i.setEstat("TANCADA");
            i.setDataFi(LocalDateTime.now());
            incidenciaRepository.save(i);
        }
    }

    /**
     * Cerca una incidència específica pel seu ID.
     * 
     * @param id identificador únic
     * @return la incidència trobada o null
     */
    public Incidencia findById(Long id) {
        return incidenciaRepository.findById(id).orElse(null);
    }

    /**
     * Elimina una incidència de la base de dades SQL.
     * 
     * @param id identificador de la incidència a esborrar
     */
    public void delete(Long id) {
        incidenciaRepository.deleteById(id);
    }

    /**
     * Mou una incidència de la base de dades SQL a la base de dades NoSQL
     * per al seu emmagatzematge històric a llarg termini.
     * 
     * @param id identificador de la incidència a arxivar
     */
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
