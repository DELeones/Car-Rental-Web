package cat.copernic.demo.repository;

import cat.copernic.demo.entities.Client;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface ClientRepository extends JpaRepository<Client, String> {

    //Client findByDni(String dni);
    Client findByEmail(String email);
    
    //Aquesta query retorna tots els usuaris que tenen el rol de CLIENT o cap rol assignat (usuaris pendents de validació)
    @Query("SELECT c FROM Client c where c.rol = 'CLIENT' or c.rol = '' or c.rol is null")
    List<Client> findTotsClients();

    Optional<Client> findByDni(String dni);

    boolean existsByDni(String dni);

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO clients (dni) VALUES (:dni)", nativeQuery = true)
    void promocionarUsuariAClient(@Param("dni") String dni);
}