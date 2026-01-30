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

@Controller
@RequestMapping("/incidencies")
public class IncidenciaController {

    private final IncidenciaRepository incidenciaRepository;
    private final UsuariService usuariService;
    private final IncidenciaService incidenciaService;
    private final VehicleService vehicleService;
    private final LocalitzacioService localitzacioService;

    public IncidenciaController(IncidenciaRepository incidenciaRepository, UsuariService usuariService, IncidenciaService incidenciaService, 
                                VehicleService vehicleService, LocalitzacioService localitzacioService) {

         this.incidenciaRepository = incidenciaRepository;
         this.usuariService = usuariService;
         this.incidenciaService = incidenciaService;
         this.vehicleService = vehicleService;
         this.localitzacioService = localitzacioService;
    }

    //--------------------------- GESTIÓ INCIDÈNCIES ---------------------------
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

    @PostMapping("/resoldre")
    public String resoldreIncidencia(@RequestParam Long id) {
        incidenciaService.tancarIncidencia(id);
        return "redirect:/incidencies/gestio";
    }

    @PostMapping("/eliminar")
    public String eliminarIncidencia(@RequestParam Long id) {
        incidenciaService.delete(id);
        return "redirect:/incidencies/gestio";
    }
    @PostMapping("/manteniment")
    public String toggleManteniment(@RequestParam String matricula, 
                                    @RequestParam(required = false) Boolean enManteniment) {
        boolean estadoFinal = (enManteniment == null) ? true : !enManteniment;

        vehicleService.actualitzarEstatDisponibilitat(matricula, estadoFinal);
        
        return "redirect:/incidencies/gestio";
    }
}
