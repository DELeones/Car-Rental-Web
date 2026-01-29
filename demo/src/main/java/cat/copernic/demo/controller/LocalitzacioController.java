package cat.copernic.demo.controller;

import cat.copernic.demo.entities.Agent;
import cat.copernic.demo.entities.Localitzacio;
import cat.copernic.demo.entities.Usuari;
import cat.copernic.demo.repository.AgentRepository;
import cat.copernic.demo.repository.LocalitzacioRepository;
import cat.copernic.demo.service.LocalitzacioService;
import cat.copernic.demo.service.UsuariService;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador per a la gestió de les localitzacions (oficines o punts de recollida).
 * S'encarrega de les rutes per crear, llistar, editar i eliminar punts de servei.
 */
@Controller
@RequestMapping("/localitzacions")
public class LocalitzacioController {

    /** Servei per a la lògica de dades de localització. */
    private final LocalitzacioService localitzacioService;
    
    /** Repositori per gestionar els agents comercials. */
    private final AgentRepository agentRepository;
    
    /** Repositori per a operacions directes amb localitzacions. */
    private final LocalitzacioRepository localitzacioRepository;

    /**
     * Constructor amb dependències.
     * 
     * @param localitzacioService    servei de localitzacions
     * @param agentRepository        repositori d'agents
     * @param localitzacioRepository repositori de localitzacions
     */
    public LocalitzacioController(LocalitzacioService localitzacioService, AgentRepository agentRepository, LocalitzacioRepository localitzacioRepository) {
        this.localitzacioService = localitzacioService;
        this.usuariService = usuariService;
        this.agentRepository = agentRepository;
        this.localitzacioRepository = localitzacioRepository;
    }

    /**
     * Prepara el formulari per registrar una nova localització.
     * 
     * @param model model de la vista
     * @return el nom de la plantilla del formulari
     */
    @GetMapping("/nou")
    public String novaLocalitzacio(Model model) {
        model.addAttribute("localitzacio", new Localitzacio());
        model.addAttribute("agents", agentRepository.findAll());
        return "localitzacions/form";
    }

    /**
     * Llista totes les localitzacions existents al sistema.
     * 
     * @param model model de la vista
     * @return la plantilla de la llista de gestió
     */
    @GetMapping("/gestio")
    public String gestioLocalitzacions(Model model) {
        model.addAttribute("localitzacions", localitzacioService.llistarTotes());
        return "localitzacions/gestio";
    }

    /**
     * Carrega les dades d'una localització específica per a la seva edició.
     * 
     * @param id    codi postal de la localització
     * @param model model de la vista
     * @return la plantilla del formulari amb les dades carregades
     */
    @GetMapping("/editar/{id}")
    public String editarLocalitzacio(@PathVariable String id, Model model) {
        model.addAttribute("localitzacio", localitzacioService.buscarPerId(id));
        model.addAttribute("agents", agentRepository.findAll());
        return "localitzacions/form";
    }

    /**
     * Guarda una localització al sistema, ja sigui nova o una actualització.
     * Gestiona la validació de codis postals i l'assignació única d'agents.
     * 
     * @param localitzacio l'objecte localització a guardar
     * @param agentId      ID de l'agent a assignar (opcional)
     * @return redirecció a la gestió o al formulari en cas d'error
     */
    @PostMapping("/guardar")
    public String guardarLocalitzacio(@ModelAttribute Localitzacio localitzacio, @RequestParam(required = false) String agentId) {
        // 1. Comprova si estem editant un registre existent
        boolean isEdit = localitzacioRepository.existsById(localitzacio.getCodiPostal());

        // 2. Només comprova conflictes de codi postal si és un registre NOU
        if (!isEdit && localitzacioRepository.existsByCodiPostal(localitzacio.getCodiPostal())) {
            return "redirect:/localitzacions/nou?error=conflict";
        }

        // 3. Gestiona l'assignació de l'agent
        if (agentId != null && !agentId.isBlank()) {
            Agent selectedAgent = agentRepository.findById(agentId).orElse(null);
            
            // Comprova si aquest agent ja està assignat a una ALTRA localització
            Localitzacio currentOwner = localitzacioRepository.findByAgent(selectedAgent);
            if (currentOwner != null && !currentOwner.getCodiPostal().equals(localitzacio.getCodiPostal())) {
                return "redirect:/localitzacions/nou?error=conflict";
            }
            
            localitzacio.setAgent(selectedAgent);
        } else {
            localitzacio.setAgent(null);
        }

        localitzacioRepository.save(localitzacio);
        return "redirect:/localitzacions/gestio";
    }

    /**
     * Elimina una localització a partir del seu codi postal.
     * 
     * @param codiPostal identificador de la localització
     * @return redirecció a la gestió de localitzacions
     */
    @PostMapping("/eliminar/{codiPostal}")
    public String eliminarLocalitzacio(@PathVariable String codiPostal) {
        localitzacioService.eliminarPerCodiPostal(codiPostal);
        return "redirect:/localitzacions/gestio";
    }

    //----------------------------------- MOSTRA GESTIÓ LOCALITZACIONS -----------------------------------
    @GetMapping("/gestioLocalitzacions")
    public String mostrarLocalitzacions(Model model) {
        Usuari actual = usuariService.getCurrentUser();
        model.addAttribute("currentUser", actual);
        
        // Filtrar localitzacions segons el rol de l'usuari
        List<Localitzacio> filtrades;
        
        if (actual.getRol().name().equals("ADMIN")) {
            filtrades = localitzacioService.llistarTotes(); // Mostrem totes les localitzacions per a l'ADMIN
        } 
        else {
            // Busquem la localització associada a l'agent actual
            Localitzacio loc = localitzacioRepository.findByAgent((Agent) actual);
            filtrades = (loc != null) ? List.of(loc) : List.of();
        }
        
        model.addAttribute("localitzacions", filtrades);
        return "Localitzacio/GestioLocalitzacions";
    }
}
