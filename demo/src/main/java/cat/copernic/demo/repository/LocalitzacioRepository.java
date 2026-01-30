package cat.copernic.demo.repository;

import cat.copernic.demo.entities.Agent;
import cat.copernic.demo.entities.Localitzacio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocalitzacioRepository extends JpaRepository<Localitzacio, String> {
    boolean existsByCodiPostal(String codiPostal);
    boolean existsByAgent(Agent agent); 
    Localitzacio findByAgent(Agent actual);
}