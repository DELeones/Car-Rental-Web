package cat.copernic.demo.service;

import cat.copernic.demo.entities.Agent;
import cat.copernic.demo.entities.Localitzacio;
import cat.copernic.demo.entities.Usuari;
import cat.copernic.demo.repository.AgentRepository;
import cat.copernic.demo.repository.LocalitzacioRepository;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Servei per gestionar la lògica de les localitzacions del sistema de lloguer.
 * Inclou el control de conflictes d'assignació d'agents i la gestió de l'estat.
 */
@Service
public class LocalitzacioService {

    private final LocalitzacioRepository localitzacioRepository;
    private final AgentRepository agentRepository;

    /**
     * Constructor per a la injecció de dependències.
     * 
     * @param localitzacioRepository repositori de localitzacions
     * @param agentRepository        repositori d'agents
     */
    public LocalitzacioService(LocalitzacioRepository localitzacioRepository, AgentRepository agentRepository) {
        this.localitzacioRepository = localitzacioRepository;
        this.agentRepository = agentRepository;
    }

    /**
     * Obté una llista amb totes les localitzacions.
     * 
     * @return llista de localitzacions
     */
    public List<Localitzacio> llistarTotes() {
        return localitzacioRepository.findAll();
    }

    /**
     * Cerca una localització pel seu identificador (codi postal).
     * 
     * @param id codi postal de la localització
     * @return la localització trobada o null
     */
    public Localitzacio buscarPerId(String id) {
        return localitzacioRepository.findById(id).orElse(null);
    }

    /**
     * Desa una localització al sistema realitzant validacions de seguretat
     * per evitar duplicitats de codis postals o d'agents assignats.
     * 
     * @param localitzacio l'entitat a guardar
     * @param agentId      identificador de l'agent responsable
     * @throws RuntimeException si hi ha un conflicte de codi postal o d'agent
     */
    public void guardar(Localitzacio localitzacio, String agentId) {
        boolean agentConflict = false;

        if (agentId != null && !agentId.isBlank()) {
            // Corregit: S'ha afegit l'assignació a agentConflict!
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
            localitzacio.setAgent(null); // assignació pendent
        }

        localitzacioRepository.save(localitzacio);
    }

    /**
     * Elimina una localització del sistema.
     * 
     * @param codiPostal identificador de la localització a esborrar
     */
    public void eliminarPerCodiPostal(String codiPostal) {
        localitzacioRepository.deleteById(codiPostal);
    }

    /**
     * Actualitza l'estat de disponibilitat d'una localització.
     * 
     * @param id    codi postal
     * @param estat nou estat (true per disponible)
     */
    public void actualitzarEstat(String id, boolean estat) {
        Localitzacio loc = localitzacioRepository.findById(id).orElse(null);
        if (loc != null) {
            loc.setDisponible(estat);
            localitzacioRepository.save(loc);
        }
    }

    //----------------------------------- FILTRAR LOCALITZACIONS SEGONS USUARI ACTUAL -----------------------------------
    public List<Localitzacio> filtrarPerUsuari(Usuari actual) {
        // Si sóc ADMIN, veig totes les localitzacions
        if (actual.getRol() == Usuari.Rol.ADMIN) {
            return llistarTotes();
        }

        // Si sóc AGENT, busco la meva pròpia localització
        Agent agent = agentRepository.findById(actual.getDni()).orElse(null);
        if (agent != null && agent.getLocalitzacio() != null) {
            return List.of(agent.getLocalitzacio());
        }
        
        // Si no sóc ni ADMIN ni AGENT, no veig res
        return List.of();
    }
}