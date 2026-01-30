package cat.copernic.demo.repository;

import cat.copernic.demo.entities.Incidencia;
import cat.copernic.demo.entities.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {
    
    // Aquest mètode permetrà al cap de Nothingan Pri veure totes les incidències d'un cotxe concret
    List<Incidencia> findByVehicle(Vehicle vehicle);
    
}
