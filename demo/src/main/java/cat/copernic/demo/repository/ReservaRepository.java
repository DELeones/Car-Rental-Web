package cat.copernic.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cat.copernic.demo.entities.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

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