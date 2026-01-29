package cat.copernic.demo.repository;

import cat.copernic.demo.entities.Incidencia;
import cat.copernic.demo.entities.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repositori per a l'entitat Incidencia.
 * Proporciona els mètodes necessaris per a la persistència de dades de les 
 * incidències i avaries dels vehicles en la base de dades relacional.
 */
@Repository
public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {
    
    /**
     * Cerca totes les incidències associades a un vehicle específic.
     * Aquest mètode permetrà al cap d'oficina veure totes les incidències d'un cotxe concret.
     * 
     * @param vehicle el vehicle del qual es volen consultar les incidències
     * @return una llista d'incidències vinculades al vehicle
     */
    List<Incidencia> findByVehicle(Vehicle vehicle);

    // Buscar incidencies per DNI de l'agent associat al vehicle
    @Query("SELECT i FROM Incidencia i WHERE i.vehicle.localitzacio.agent.dni = :dni")
    List<Incidencia> findByAgentDni(@Param("dni") String dni);
}
