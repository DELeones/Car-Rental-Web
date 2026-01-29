package cat.copernic.demo.controller;

import cat.copernic.demo.entities.Agent;
import cat.copernic.demo.entities.Client;
import cat.copernic.demo.entities.Usuari;
import cat.copernic.demo.service.AgentService;
import cat.copernic.demo.service.ClientService;
import cat.copernic.demo.service.UsuariService;
import cat.copernic.demo.service.LocalitzacioService;

import jakarta.validation.constraints.Pattern;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Validated
@Controller
public class AgentController {

    // ------------------------ SERVICE ------------------------
    private final AgentService agentService;
    private final ClientService clientService;
    private final LocalitzacioService localitzacioService;
    private final UsuariService usuariService;

    public AgentController(UsuariService usuariService, AgentService agentService, 
                           ClientService clientService, LocalitzacioService localitzacioService) {

        this.agentService = agentService;
        this.clientService = clientService;
        this.localitzacioService = localitzacioService;
        this.usuariService = usuariService;
    }

    /** 
     * ========================================================================================
     * --------------------------------     MÈTODES AGENTS      -------------------------------
     * ========================================================================================
    */
    // ------------------------ MOSTRAR PÀGINA PRINCIPAL DE L'AGENT ------------------------


    // ------------------------ MOSTRAR LLISTAT D'AGENTS I FORMULARI D'AFEGIR AGENT ------------------------
    @GetMapping("/gestioAgents")
    public String showGestioAgentsAdmin(@RequestParam(required = false) String dni, Model model) {
        Usuari user = usuariService.getCurrentUser();
        model.addAttribute("currentUser", user);

        List<Agent> agents;
        if (dni == null || dni.isBlank()) {
            agents = agentService.findAllAgents();
        } else {
            agents = agentService.findAgentsByDni(dni);
        }

        // Aplico el filtre de seguretat abans d'enviar a la vista
        model.addAttribute("agents", usuariService.filtrarAgentsPerRol(agents));
        
        model.addAttribute("localitzacions", localitzacioService.llistarTotes());
        model.addAttribute("agent", new Agent());

        return "Agent/GestioAgentsAdmin";
    }


    // ------------------------ AFEGIR UN AGENT NOU ------------------------
    @PostMapping("/agents/afegir")
    public String afegirAgent(@ModelAttribute("agent") Agent agent,
                              @RequestParam(value = "localitzacio", required = false) String codiPostal,
                              Model model) {

        Optional<String> error = agentService.saveAgent(agent, codiPostal);

        if (error.isPresent()) {
            model.addAttribute("error", error.get());
            model.addAttribute("agents", agentService.findAllAgents());
            model.addAttribute("agent", agent);

            model.addAttribute("localitzacions", localitzacioService.llistarTotes());
            model.addAttribute("formulariObert", true); //  Mantenir formulari obert

            return "Agent/GestioAgentsAdmin";
        }

        return "redirect:/gestioAgents";
    }


    // ------------------------ GUARDAR EDICIÓ D'UN AGENT ------------------------
    @PostMapping("/agents/guardarEdicio")
    public String guardarEdicioAgent(@ModelAttribute Agent agent, 
                                    @RequestParam(value = "localitzacio", required = false) String codiPostal,
                                    RedirectAttributes flash) {
        try {
            // Crido al meu service d'agents
            agentService.updateAgent(agent.getDni(), agent, codiPostal);
            flash.addFlashAttribute("success", "Agent actualitzat correctament.");
        } 
        catch (Exception e) {
            // Capturo l'error de duplicat o qualsevol altre
            flash.addFlashAttribute("error", "Error en actualitzar l'agent: " + e.getMessage());
        }
        return "redirect:/gestioAgents";
    }


    // ------------------------ ELIMINAR UN AGENT ------------------------
    // Modifico l'eliminar per evitar suïcidis de compte
    @PostMapping("/agents/eliminar")
    public String eliminarAgent(@RequestParam String dni, RedirectAttributes flash) {
        Usuari actual = usuariService.getCurrentUser();
        
        if (actual.getDni().equals(dni)) {
            flash.addFlashAttribute("error", "No et pots eliminar a tu mateix!");
            return "redirect:/gestioAgents";
        }
        
        agentService.deleteAgentByDni(dni);
        return "redirect:/gestioAgents";
    }




    /** 
     * ========================================================================================
     * -------------------------------     MÈTODES CLIENTS      -------------------------------
     * ========================================================================================
    */

    // ------------------------ MOSTRAR LLISTAT DE CLIENTS PER VALIDAR ------------------------
    @GetMapping("/validarClients")
    public String showValidarClients(@RequestParam(required = false) String nom, 
                                    @RequestParam(required = false) String email,
                                    @RequestParam(required = false) String telefon,
                                    Model model) {
        try {
            Usuari user = usuariService.getCurrentUser();
            model.addAttribute("currentUser", user);

            List<Usuari> clients = new ArrayList<>();
            
            // Lógica de filtrado por rol
            if (user.getRol() == Usuari.Rol.ADMIN || user.getRol() == Usuari.Rol.AGENT) {
                // Ve todos según los filtros de búsqueda

                clients = usuariService.buscarUsuarisFiltres(nom, email, telefon);
            } else if (user.getRol() == Usuari.Rol.CLIENT) {
                // Solo se ve a sí mismo
                clients.add(user);
            }

            model.addAttribute("clients", clients);
            model.addAttribute("clientNou", new Usuari());
        } 
        catch (IllegalArgumentException e) {
            model.addAttribute("clients", new ArrayList<>());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("clientNou", new Usuari());
        }
        return "Agent/ValidarClientsAgent"; 
    }

    

    // ------------------------ AFEGIR UN CLIENT NOU ------------------------
    @PostMapping("/agent/clients/afegir")
    public String afegirClient(@ModelAttribute("clientNou") Client client, Model model) {
        Optional<String> error = clientService.saveClient(client);

        if (error.isPresent()) {
            model.addAttribute("error", error.get());
            model.addAttribute("clientNou", client);
            // Recarregar la llista de clients per mostrar-la novament
            model.addAttribute("clients",usuariService.findAllClients());
            return "Agent/ValidarClientsAgent";
        }   

        return "redirect:/validarClients";
    }


    // ------------------------ EDITAR UN CLIENT EXISTENT ------------------------
    @PostMapping("/agent/clients/editarClient")
    public String editarClient(@ModelAttribute("client") Client client, RedirectAttributes flash) {
        Usuari actual = usuariService.getCurrentUser();
        
        // Si es CLIENT, solo puede editarse a sí mismo
        if (actual.getRol() == Usuari.Rol.CLIENT && !actual.getDni().equals(client.getDni())) {
            flash.addFlashAttribute("error", "No tens permís per editar altres usuaris.");
            return "redirect:/validarClients";
        }

        try {
            clientService.updateClient(client.getDni(), client);
            flash.addFlashAttribute("success", "Dades actualitzades.");
        } 
        catch (Exception e) {
            flash.addFlashAttribute("error", "Error: " + e.getMessage());
        }

        return "redirect:/validarClients";
    }


    // ------------------------ VALIDAR UN CLIENT ------------------------
    @PostMapping("/agent/clients/validar")
    public String validarCliente(@RequestParam("dni") String dni) {
        clientService.validarClient(dni); 
        return "redirect:/validarClients";
    }


    // ------------------------ ELIMINAR UN CLIENT ------------------------
    @PostMapping("/agent/clients/eliminar") 
    public String eliminarClient(@RequestParam("dni") String dni) {
        clientService.eliminarClient(dni);
        return "redirect:/validarClients";
    }


    // ------------------------ BUSCAR CLIENTS AMB FILTRES ------------------------
    @GetMapping("/agent/clients/buscar")
    public List<Usuari> buscar(@RequestParam(required = false) String cognom,
                               @RequestParam(required = false) String email,
                               @RequestParam(required = false) 
                               @Pattern(regexp = "^(\\+34)?[0-9]{9}$", message = "Format de telefon incorrecte")
                               String telefon) {
        return usuariService.buscarUsuarisFiltres(cognom, email, telefon);
    }


    // ------------------------ MOSTRAR PÀGINA DE GESTIÓ D'INCIDÈNCIES ------------------------
    @GetMapping("/gestioIncidencies")
    public String showGestioIncidencies() {
        return "GestioIncidenciesAdmin"; 
    }

    /*
    // ------------------------ RESERVES API (COMENTAT) ------------------------
    @GetMapping("/reserves")
    public List<Reserva> getAllReserves() {
        return agentService.getAllReserves();
    }

    @PostMapping("/reserves")
    public Reserva crearReserva(@RequestBody Reserva reserva) {
        return agentService.crearReserva(reserva);
    }

    @PutMapping("/reserves/{dni}/validar")
    public Reserva validarReserva(@PathVariable Long dni) {
        return agentService.validarReserva(dni);
    }

    @DeleteMapping("/reserves/{dni}")
    public void eliminarReserva(@PathVariable Long dni) {
        agentService.eliminarReserva(dni);
    }
    */
}