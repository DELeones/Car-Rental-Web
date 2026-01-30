package cat.copernic.demo.controller;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import cat.copernic.demo.entities.Vehicle;
import cat.copernic.demo.repository.LocalitzacioRepository;
import cat.copernic.demo.service.VehicleService;

@Controller
/* Class-level RequestMapping removed to allow root-level access for teammates */
public class VehicleController {

    private final VehicleService vehicleService;
    private final LocalitzacioRepository localitzacioRepository;

    public VehicleController(VehicleService vehicleService,
                             LocalitzacioRepository localitzacioRepository) {
        this.vehicleService = vehicleService;
        this.localitzacioRepository = localitzacioRepository;
    }

    // THE MAIN HUB: Matches your teammates' links exactly
    @GetMapping("/gestioVehicles")
    public String gestioVehicles(
            @RequestParam(required = false) String localitzacioId,
            @RequestParam(required = false) String matricula,
            @RequestParam(required = false) Boolean disponible,
            @RequestParam(required = false) String tipusVehicle,
            @RequestParam(required = false) Integer puntuacioMinima,
            Model model) {

        // Si tots els filtres estan buits, llistem tot; si no, filtrem.
        List<Vehicle> vehicles = vehicleService.filtrarVehicles(
            localitzacioId, matricula, disponible, tipusVehicle, puntuacioMinima
        );

        model.addAttribute("vehicles", vehicles);
        model.addAttribute("localitzacions", localitzacioRepository.findAll());
        return "vehicles/gestio";
    }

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

    // Formulari nou vehicle
    @GetMapping("/vehicles/nou")
    public String formulariVehicle(Model model) {
        model.addAttribute("vehicle", new Vehicle());
        model.addAttribute("localitzacions", localitzacioRepository.findAll());
        return "vehicles/form";
    }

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

    // Canviar disponibilitat
    @PostMapping("/vehicles/disponible")
    public String canviarDisponibilitat(
            @RequestParam String matricula,
            @RequestParam(required = false) Boolean disponible
    ) {
        vehicleService.actualitzarEstatDisponibilitat(matricula, disponible != null && disponible);
        return "redirect:/gestioVehicles";
    }

    // Eliminar vehicle
    @PostMapping("/vehicles/eliminar")
    public String eliminarVehicle(@RequestParam String matricula) {
        vehicleService.eliminarPerMatricula(matricula);
        return "redirect:/gestioVehicles";
    }
}
