package cat.copernic.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import cat.copernic.demo.entities.Incidencia;
import cat.copernic.demo.entities.Vehicle;
import cat.copernic.demo.service.IncidenciaService;
import cat.copernic.demo.service.VehicleService;
import cat.copernic.demo.service.LocalitzacioService;
import java.io.IOException;

@Controller
@RequestMapping("/incidencies")
public class IncidenciaController {

    private final IncidenciaService incidenciaService;
    private final VehicleService vehicleService;
    private final LocalitzacioService localitzacioService;

    public IncidenciaController(IncidenciaService incidenciaService, 
                                VehicleService vehicleService, 
                                LocalitzacioService localitzacioService) {
        this.incidenciaService = incidenciaService;
        this.vehicleService = vehicleService;
        this.localitzacioService = localitzacioService;
    }

    @GetMapping("/gestio")
    public String mostrarGestioIncidencies(Model model, 
                                          @RequestParam(required = false) String localitzacioId,
                                          @RequestParam(required = false) String matricula) {
        model.addAttribute("vehicles", vehicleService.filtrarVehicles(localitzacioId, matricula, null, null, null));
        model.addAttribute("incidencies", incidenciaService.findAll());
        model.addAttribute("localitzacions", localitzacioService.llistarTotes());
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
