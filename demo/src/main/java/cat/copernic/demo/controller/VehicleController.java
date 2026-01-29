package cat.copernic.demo.controller;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import cat.copernic.demo.entities.Agent;
import cat.copernic.demo.entities.Localitzacio;
import cat.copernic.demo.entities.Usuari;
import cat.copernic.demo.entities.Vehicle;
import cat.copernic.demo.repository.LocalitzacioRepository;
import cat.copernic.demo.service.UsuariService;
import cat.copernic.demo.service.VehicleService;

/**
 * Controlador encarregat de gestionar les operacions relacionades amb els vehicles.
 * Proporciona funcionalitats per llistar, filtrar, crear, editar i eliminar vehicles
 * del sistema.
 */
@Controller
public class VehicleController {

    /** Servei per a la lògica de negoci dels vehicles. */
    private final VehicleService vehicleService;
    
    /** Repositori per accedir a les dades de localització. */
    private final LocalitzacioRepository localitzacioRepository;

    /**
     * Constructor per a la injecció de dependències.
     * 
     * @param vehicleService         el servei de vehicles
     * @param localitzacioRepository el repositori de localitzacions
     */
    public VehicleController(VehicleService vehicleService,
                             LocalitzacioRepository localitzacioRepository) {
        this.vehicleService = vehicleService;
        this.localitzacioRepository = localitzacioRepository;
        this.usuariService = usuariService;
    }

    /**
     * Mostra el centre de gestió de vehicles. Permet filtrar la llista de vehicles
     * segons diversos criteris.
     * 
     * @param localitzacioId   ID de la ubicació per filtrar
     * @param matricula        Matrícula específica per cercar
     * @param disponible       Estat de disponibilitat per filtrar
     * @param tipusVehicle     Tipus de vehicle (cotxe, moto, etc.)
     * @param puntuacioMinima  Filtre per puntuació mínima
     * @param model            Model de la vista per afegir atributs
     * @return el nom de la plantilla de la vista de gestió
     */
    // Links per a la gestió de vehicles amb filtres
    @GetMapping("/gestioVehicles")
    public String gestioVehicles(
            @RequestParam(required = false) String localitzacioId,
            @RequestParam(required = false) String matricula,
            @RequestParam(required = false) Boolean disponible,
            @RequestParam(required = false) String tipusVehicle,
            @RequestParam(required = false) Integer puntuacioMinima,
            Model model) {

        Usuari actual = usuariService.getCurrentUser();
        List<Vehicle> vehicles;

        // Si l'usuari és un AGENT, només pot veure els vehicles de la seva localització assignada
        if (actual.getRol().name().equals("AGENT")) {
            
            // Obtenim la localització de l'agent actual
            Localitzacio loc = localitzacioRepository.findByAgent((Agent) actual);
            String laMevaLoc = (loc != null) ? loc.getCodiPostal() : "NO_LOC";

            // Filtrar vehicles només per la localització de l'agent
            vehicles = vehicleService.filtrarVehicles(
                laMevaLoc, matricula, disponible, tipusVehicle, puntuacioMinima
            );
            
            // Passar només la seva localització a la vista
            model.addAttribute("localitzacions", loc != null ? List.of(loc) : List.of());
        } 
        else {

            // Usuari ADMIN: pot veure tots els vehicles amb els filtres aplicats
            vehicles = vehicleService.filtrarVehicles(
                localitzacioId, matricula, disponible, tipusVehicle, puntuacioMinima
            );
            model.addAttribute("localitzacions", localitzacioRepository.findAll());
        }

        model.addAttribute("vehicles", vehicles);
        model.addAttribute("currentUser", actual);
        
        return "vehicles/gestio";
    }

    /**
     * Serveix la imatge d'un vehicle a partir de la seva matrícula.
     * 
     * @param matricula la matrícula del vehicle
     * @return un ResponseEntity que conté l'array de bytes de la imatge
     */
    // Serveix la foto del vehicle
    @GetMapping("/vehicles/foto/{matricula}")
    @ResponseBody
    public ResponseEntity<byte[]> getFoto(@PathVariable String matricula) {
        Vehicle v = vehicleService.getVehicleByMatricula(matricula);
        if (v != null && v.getFotoVehicle() != null) {
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_JPEG_VALUE)
                    .body(v.getFotoVehicle());
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Mostra el formulari per registrar un nou vehicle.
     * 
     * @param model el model per a la vista
     * @return el nom de la plantilla del formulari
     */
    // Formulari nou vehicle
    @GetMapping("/vehicles/nou")
    public String formulariVehicle(Model model) {
        model.addAttribute("vehicle", new Vehicle());
        model.addAttribute("localitzacions", localitzacioRepository.findAll());
        return "vehicles/form";
    }

    /**
     * Processa la creació d'un nou vehicle i el guarda al sistema.
     * 
     * @param vehicle        l'objecte vehicle amb les dades del formulari
     * @param fotoFile       el fitxer d'imatge del vehicle
     * @param localitzacioId l'ID de la localització assignada
     * @return redirecció a la gestió de vehicles o al formulari en cas d'error
     */
    // Guardar vehicle (Creació)
    @PostMapping("/vehicles/guardar")
    public String guardarVehicle(
            @ModelAttribute Vehicle vehicle,
            @RequestParam("fotoFile") MultipartFile fotoFile,
            @RequestParam("localitzacioId") String localitzacioId
    ) {
        try {
            vehicleService.guardarVehicleFormulari(vehicle, fotoFile, localitzacioId);
        } catch (Exception e) {
            return "redirect:/vehicles/nou?error";
        }
        return "redirect:/gestioVehicles";
    }

    /**
     * Processa l'actualització de la informació d'un vehicle existent.
     * 
     * @param vehicle        l'objecte vehicle amb les dades actualitzades
     * @param fotoFile       el nou fitxer d'imatge (opcional)
     * @param localitzacioId l'ID de la nova localització assignada
     * @return redirecció a la gestió de vehicles
     */
    // Editar vehicle (Actualització)
    @PostMapping("/vehicles/editar")
    public String editarVehicle(
            @ModelAttribute Vehicle vehicle,
            @RequestParam(value = "fotoFile", required = false) MultipartFile fotoFile,
            @RequestParam("localitzacioId") String localitzacioId
    ) {
        try {
            vehicleService.actualitzarVehicleFormulari(vehicle, fotoFile, localitzacioId);
        } catch (Exception e) {
            return "redirect:/gestioVehicles?error";
        }
        return "redirect:/gestioVehicles";
    }

    /**
     * Actualitza l'estat de disponibilitat d'un vehicle.
     * 
     * @param matricula  la matrícula del vehicle a modificar
     * @param disponible el nou estat de disponibilitat
     * @return redirecció a la gestió de vehicles
     */
    // Canviar disponibilitat
    @PostMapping("/vehicles/disponible")
    public String canviarDisponibilitat(
            @RequestParam String matricula,
            @RequestParam(required = false) Boolean disponible
    ) {
        vehicleService.actualitzarEstatDisponibilitat(matricula, disponible != null && disponible);
        return "redirect:/gestioVehicles";
    }

    /**
     * Elimina un vehicle del sistema a partir de la seva matrícula.
     * 
     * @param matricula la matrícula del vehicle a eliminar
     * @return redirecció a la gestió de vehicles
     */
    // Eliminar vehicle
    @PostMapping("/vehicles/eliminar")
    public String eliminarVehicle(@RequestParam String matricula) {
        vehicleService.eliminarPerMatricula(matricula);
        return "redirect:/gestioVehicles";
    }
}
