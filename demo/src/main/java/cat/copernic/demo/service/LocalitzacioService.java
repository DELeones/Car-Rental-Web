package cat.copernic.demo.service;

import cat.copernic.demo.entities.Agent;
import cat.copernic.demo.entities.Localitzacio;
import cat.copernic.demo.repository.AgentRepository;
import cat.copernic.demo.repository.LocalitzacioRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LocalitzacioService {

    private final LocalitzacioRepository localitzacioRepository;
    private final AgentRepository agentRepository;

    public LocalitzacioService(LocalitzacioRepository localitzacioRepository, AgentRepository agentRepository) {
        this.localitzacioRepository = localitzacioRepository;
        this.agentRepository = agentRepository;
    }

    public List<Localitzacio> llistarTotes() {
        return localitzacioRepository.findAll();
    }

    public Localitzacio buscarPerId(String id) {
        return localitzacioRepository.findById(id).orElse(null);
    }
    public void guardar(Localitzacio localitzacio, String agentId) {
        boolean agentConflict = false;

        if (agentId != null && !agentId.isBlank()) {
            // Fixed: Added the assignment to agentConflict!
            agentConflict = localitzacioRepository.existsByAgent(agentRepository.findById(agentId).orElse(null));
        }

        boolean postalConflict = localitzacioRepository.existsByCodiPostal(localitzacio.getCodiPostal());

        if (postalConflict || agentConflict) {
            throw new RuntimeException("conflict");
        }

        if (agentId != null && !agentId.isBlank()) {
            Agent agent = agentRepository.findById(agentId).orElse(null);
            localitzacio.setAgent(agent);
        } else {
            localitzacio.setAgent(null); // pending assignment
        }

        localitzacioRepository.save(localitzacio);
    }
    public void eliminarPerCodiPostal(String codiPostal) {
        localitzacioRepository.deleteById(codiPostal);
    }
    public void actualitzarEstat(String id, boolean estat) {
        Localitzacio loc = localitzacioRepository.findById(id).orElse(null);
        if (loc != null) {
            loc.setDisponible(estat);
            localitzacioRepository.save(loc);
        }
    }
}
