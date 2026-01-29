package cat.copernic.demo.repository;

import cat.copernic.demo.entities.Agent;
import cat.copernic.demo.entities.Localitzacio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositori per a l'entitat Localitzacio.
 * Gestiona l'accés a dades de les oficines i punts de recollida,
 * incloent comprovacions de conflictes per codi postal i agents.
 */
@Repository
public interface LocalitzacioRepository extends JpaRepository<Localitzacio, String> {

    /**
     * Comprova si ja existeix una localització amb el codi postal indicat.
     * 
     * @param codiPostal el codi postal a cercar
     * @return true si existeix, false altrament
     */
    boolean existsByCodiPostal(String codiPostal);

    /**
     * Comprova si un agent ja està assignat a alguna localització.
     * 
     * @param agent l'agent a consultar
     * @return true si l'agent ja té una oficina assignada
     */
    boolean existsByAgent(Agent agent); 

    /**
     * Cerca la localització que té assignat un agent específic.
     * 
     * @param agent l'agent responsable
     * @return la localització trobada o null
     */
    Localitzacio findByAgent(Agent agent);
}