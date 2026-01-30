package cat.copernic.demo.controller;

import cat.copernic.demo.entities.Agent;
import cat.copernic.demo.entities.Localitzacio;
import cat.copernic.demo.repository.AgentRepository;
import cat.copernic.demo.repository.LocalitzacioRepository;
import cat.copernic.demo.service.LocalitzacioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/localitzacions")
public class LocalitzacioController {

    private final LocalitzacioService localitzacioService;
    private final AgentRepository agentRepository;
    private final LocalitzacioRepository localitzacioRepository;

    public LocalitzacioController(LocalitzacioService localitzacioService, AgentRepository agentRepository, LocalitzacioRepository localitzacioRepository) {
        this.localitzacioService = localitzacioService;
        this.agentRepository = agentRepository;
        this.localitzacioRepository = localitzacioRepository;
    }

    @GetMapping("/nou")
    public String novaLocalitzacio(Model model) {
        model.addAttribute("localitzacio", new Localitzacio());
        model.addAttribute("agents", agentRepository.findAll());
        return "localitzacions/form";
    }

    @GetMapping("/gestio")
    public String gestioLocalitzacions(Model model) {
        model.addAttribute("localitzacions", localitzacioService.llistarTotes());
        return "localitzacions/gestio";
    }

    @GetMapping("/editar/{id}")
    public String editarLocalitzacio(@PathVariable String id, Model model) {
        model.addAttribute("localitzacio", localitzacioService.buscarPerId(id));
        model.addAttribute("agents", agentRepository.findAll());
        return "localitzacions/form";
    }

    @PostMapping("/guardar")
    public String guardarLocalitzacio(@ModelAttribute Localitzacio localitzacio, @RequestParam(required = false) String agentId) {
        // 1. Check if we are editing an existing record
        boolean isEdit = localitzacioRepository.existsById(localitzacio.getCodiPostal());

        // 2. Only check Postal Conflict if it's a BRAND NEW record
        if (!isEdit && localitzacioRepository.existsByCodiPostal(localitzacio.getCodiPostal())) {
            return "redirect:/localitzacions/nou?error=conflict";
        }

        // 3. Handle the Agent Assignment
        if (agentId != null && !agentId.isBlank()) {
            Agent selectedAgent = agentRepository.findById(agentId).orElse(null);
            
            // Check if this agent is already assigned to ANOTHER location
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

    @PostMapping("/eliminar/{codiPostal}")
    public String eliminarLocalitzacio(@PathVariable String codiPostal) {
        localitzacioService.eliminarPerCodiPostal(codiPostal);
        return "redirect:/localitzacions/gestio";
    }
}
