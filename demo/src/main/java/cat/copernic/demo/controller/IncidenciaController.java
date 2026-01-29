package cat.copernic.demo.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import cat.copernic.demo.entities.Incidencia;
import cat.copernic.demo.entities.Usuari;
import cat.copernic.demo.entities.Vehicle;
import cat.copernic.demo.repository.IncidenciaRepository;
import cat.copernic.demo.service.IncidenciaService;
import cat.copernic.demo.service.UsuariService;
import cat.copernic.demo.service.VehicleService;
import cat.copernic.demo.service.LocalitzacioService;
import java.io.IOException;

/**
 * Controlador per gestionar les incidències dels vehicles.
 * Permet visualitzar el llistat d'incidències, crear-ne de noves, 
 * editar les existents, resoldre-les i gestionar l'estat de manteniment dels vehicles.
 */
@Controller
@RequestMapping("/incidencies")
public class IncidenciaController {

    private final IncidenciaRepository incidenciaRepository;
    private final UsuariService usuariService;
    private final IncidenciaService incidenciaService;
    private final VehicleService vehicleService;
    private final LocalitzacioService localitzacioService;

    /**
     * Constructor per a les dependències dels serveis necessaris.
     * 
     * @param incidenciaService   servei d'incidències
     * @param vehicleService      servei de vehicles
     * @param localitzacioService servei de localitzacions
     */
    public IncidenciaController(IncidenciaService incidenciaService, 
                                VehicleService vehicleService, 
                                LocalitzacioService localitzacioService) {
        this.incidenciaService = incidenciaService;
        this.vehicleService = vehicleService;
        this.localitzacioService = localitzacioService;
    }

    /**
     * Mostra la pantalla de gestió d'incidències amb opcions de filtrat per vehicle i localització.
     * 
     * @param model          model per a la vista
     * @param localitzacioId identificador opcional de localització per filtrar
     * @param matricula      matrícula opcional per filtrar
     * @return el nom de la plantilla de la vista de gestió
     */
    @GetMapping("/gestio")
    public String mostrarGestioIncidencies(Model model, 
                                        @RequestParam(required = false) String localitzacioId,
                                        @RequestParam(required = false) String matricula) {
        
        Usuari actual = usuariService.getCurrentUser();
        model.addAttribute("currentUser", actual);

        // Filtrat segons rol
        if (actual.getRol().name().equals("AGENT")) {
            
            // L'AGENT només pot veure les seves pròpies incidències
            String dniAgent = actual.getDni();
            model.addAttribute("incidencies", incidenciaRepository.findByAgentDni(dniAgent));
            
            // L'AGENT només pot veure els vehicles assignats a ell
            model.addAttribute("vehicles", vehicleService.filtrarVehicles(null, null, null, null, null)
                .stream().filter(v -> v.getLocalitzacio().getAgent() != null && 
                                    v.getLocalitzacio().getAgent().getDni().equals(dniAgent))
                .toList());
                
            // L'AGENT no necessita veure les localitzacions
            model.addAttribute("localitzacions", List.of()); 
        } 
        else {
            // L'ADMIN pot veure totes les incidències i vehicles
            model.addAttribute("vehicles", vehicleService.filtrarVehicles(localitzacioId, matricula, null, null, null));
            model.addAttribute("incidencies", incidenciaService.findAll());
            model.addAttribute("localitzacions", localitzacioService.llistarTotes());
        }
        
        return "Incidencies/gestioIncidencies"; 
    }
    
    /**
     * Crea una nova incidència associada a un vehicle i la desa al sistema.
     * 
     * @param matricula  matrícula del vehicle que té la incidència
     * @param descripcio detall del problema
     * @param cost       cost estimat de la reparació
     * @param file       fitxer d'imatge del desperfecte
     * @return redirecció a la vista de gestió d'incidències
     * @throws IOException si hi ha un error en processar el fitxer d'imatge
     */
    @PostMapping("/crear")
    public String crearIncidencia(@RequestParam String matricula, @RequestParam String descripcio,
                                @RequestParam(required = false) Double cost,
                                @RequestParam("fotoFile") MultipartFile file) throws IOException {
        Incidencia novaIncidencia = new Incidencia();
        novaIncidencia.setDescripcio(descripcio);
        novaIncidencia.setCost(cost);
        novaIncidencia.setDataInici(java.time.LocalDateTime.now());
        novaIncidencia.setEstat("OBERTA");
        if (!file.isEmpty()) novaIncidencia.setFoto(file.getBytes());
        Vehicle v = vehicleService.getVehicleByMatricula(matricula);
        novaIncidencia.setVehicle(v);
        incidenciaService.save(novaIncidencia);
        return "redirect:/incidencies/gestio";
    }

    /**
     * Actualitza la informació d'una incidència existent.
     * 
     * @param id         identificador de la incidència
     * @param descripcio nova descripció
     * @param cost       nou cost
     * @param file       nou fitxer d'imatge (opcional)
     * @return redirecció a la vista de gestió d'incidències
     * @throws IOException si hi ha un error en processar el fitxer d'imatge
     */
    @PostMapping("/editar")
    public String editarIncidencia(@RequestParam Long id, @RequestParam String descripcio, 
                                @RequestParam Double cost, @RequestParam("fotoFile") MultipartFile file) throws IOException {
        Incidencia inc = incidenciaService.findById(id);
        if (inc != null) {
            inc.setDescripcio(descripcio);
            inc.setCost(cost);
            if (!file.isEmpty()) inc.setFoto(file.getBytes());
            incidenciaService.save(inc);
        }
        return "redirect:/incidencies/gestio";
    }

    /**
     * Marca una incidència com a resolta (tancada).
     * 
     * @param id identificador de la incidència a resoldre
     * @return redirecció a la vista de gestió d'incidències
     */
    @PostMapping("/resoldre")
    public String resoldreIncidencia(@RequestParam Long id) {
        incidenciaService.tancarIncidencia(id);
        return "redirect:/incidencies/gestio";
    }

    /**
     * Elimina una incidència del sistema.
     * 
     * @param id identificador de la incidència a eliminar
     * @return redirecció a la vista de gestió d'incidències
     */
    @PostMapping("/eliminar")
    public String eliminarIncidencia(@RequestParam Long id) {
        incidenciaService.delete(id);
        return "redirect:/incidencies/gestio";
    }

    /**
     * Canvia l'estat de disponibilitat d'un vehicle per motius de manteniment.
     * 
     * @param matricula      matrícula del vehicle
     * @param enManteniment estat actual de manteniment (opcional)
     * @return redirecció a la vista de gestió d'incidències
     */
    @PostMapping("/manteniment")
    public String toggleManteniment(@RequestParam String matricula, 
                                    @RequestParam(required = false) Boolean enManteniment) {
        boolean estadoFinal = (enManteniment == null) ? true : !enManteniment;

        vehicleService.actualitzarEstatDisponibilitat(matricula, estadoFinal);
        
        return "redirect:/incidencies/gestio";
    }
}
