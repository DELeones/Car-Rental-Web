package cat.copernic.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import cat.copernic.demo.entities.Vehicle;
import java.util.List;

/**
 * Repositori per a l'entitat Vehicle.
 * Proporciona els mètodes per interactuar amb la base de dades, incloent-hi
 * cerques personalitzades i filtrat avançat.
 */
@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, String> {

    /**
     * Comprova si existeix un vehicle a la base de dades amb la matrícula especificada.
     * 
     * @param matricula la matrícula a comprovar
     * @return true si existeix, false altrament
     */
    boolean existsByMatricula(String matricula);

    /**
     * Cerca un vehicle per la seva matrícula.
     * 
     * @param matricula la matrícula del vehicle
     * @return el vehicle trobat o null
     */
    Vehicle findByMatricula(String matricula);

    /**
     * Realitza una cerca filtrada de vehicles segons diversos criteris opcionals.
     * 
     * @param locId    ID de la localització (codi postal)
     * @param mat      fragment de la matrícula per cercar
     * @param disp     estat de disponibilitat
     * @param tipus    tipus de vehicle
     * @param minPunts puntuació mínima requerida
     * @return una llista de vehicles que compleixen els criteris
     */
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
