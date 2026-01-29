package cat.copernic.demo.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import cat.copernic.demo.entities.Reserva;

/**
 * Interfície de repositori per a l'entitat Reserva.
 * Proporciona els mètodes estàndard de CRUD i consultes personalitzades per a la base de dades.
 */
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /**
     * Realitza una cerca filtrada de reserves basada en l'ID, l'email del client o la matrícula del vehicle.
     * La cerca és flexible (permet valors nuls) i no distingeix entre majúscules i minúscules per als textos.
     * 
     * @param idReserva Identificador numèric de la reserva.
     * @param emailClient Part de l'adreça de correu del client.
     * @param matriculaVehicle Part de la matrícula del vehicle.
     * @return Una llista de reserves que coincideixen amb els criteris proporcionats.
     */
    @Query("""
        SELECT r FROM Reserva r
        WHERE (:idReserva IS NULL OR r.id = :idReserva)
        AND (:emailClient IS NULL OR LOWER(r.client.email) LIKE LOWER(CONCAT('%', :emailClient, '%')))
        AND (:matriculaVehicle IS NULL OR LOWER(r.vehicle.matricula) LIKE LOWER(CONCAT('%', :matriculaVehicle, '%')))
    """)
    List<Reserva> filtrarReserves(
            @Param("idReserva") Long idReserva,
            @Param("emailClient") String emailClient,
            @Param("matriculaVehicle") String matriculaVehicle
    );
}