package cat.copernic.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import cat.copernic.demo.entities.Vehicle;
import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, String> {

    boolean existsByMatricula(String matricula);
    Vehicle findByMatricula(String matricula);

    @Query("SELECT v FROM Vehicle v WHERE " +
           "(:locId IS NULL OR :locId = '' OR v.localitzacio.codiPostal = :locId) AND " +
           "(:mat IS NULL OR :mat = '' OR v.matricula LIKE %:mat%) AND " +
           "(:disp IS NULL OR v.disponible = :disp) AND " +
           "(:tipus IS NULL OR :tipus = '' OR v.tipus = :tipus) AND " +
           "(:minPunts IS NULL OR v.puntuacio >= :minPunts)")
    List<Vehicle> filtrarVehicles(@Param("locId") String locId, 
                                 @Param("mat") String mat, 
                                 @Param("disp") Boolean disp, 
                                 @Param("tipus") String tipus, 
                                 @Param("minPunts") Integer minPunts);
}
