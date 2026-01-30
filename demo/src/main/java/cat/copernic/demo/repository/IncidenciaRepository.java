package cat.copernic.demo.repository;

import cat.copernic.demo.entities.Incidencia;
import cat.copernic.demo.entities.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {
    
    // Buscar incidencies per vehicle
    List<Incidencia> findByVehicle(Vehicle vehicle);

    // Buscar incidencies per DNI de l'agent associat al vehicle
    @Query("SELECT i FROM Incidencia i WHERE i.vehicle.localitzacio.agent.dni = :dni")
    List<Incidencia> findByAgentDni(@Param("dni") String dni);
}