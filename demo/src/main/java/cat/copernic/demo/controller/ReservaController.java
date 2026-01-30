package cat.copernic.demo.controller;

import java.security.Principal;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import cat.copernic.demo.entities.Client;
import cat.copernic.demo.entities.Reserva;

import cat.copernic.demo.entities.Vehicle;
import cat.copernic.demo.repository.ClientRepository;
import cat.copernic.demo.repository.ReservaRepository;
import cat.copernic.demo.repository.VehicleRepository;
import cat.copernic.demo.service.ClientService;
import cat.copernic.demo.service.ReservaService;
import cat.copernic.demo.service.VehicleService;

@Controller
public class ReservaController {

    private final ReservaRepository reservaRepository;
    private final VehicleRepository vehicleRepository;
    private final ClientRepository clientRepository;
    private final ReservaService reservaService;
    private final ClientService clientService;
    private final VehicleService vehicleService;

    public ReservaController(ReservaService reservaService, ClientService clientService, VehicleService vehicleService, ClientRepository clientRepository, VehicleRepository vehicleRepository, ReservaRepository reservaRepository) {
                           
        this.reservaService = reservaService;
        this.clientService = clientService;
        this.vehicleService = vehicleService;
        this.clientRepository = clientRepository;
        this.vehicleRepository = vehicleRepository;
        this.reservaRepository = reservaRepository;
    }

    /**
     * Mostra la pàgina de gestió de reserves
     * @param model
     * @return la vista de gestió de reserves
     */
    @GetMapping("/gestioReserves")
    public String mostrarReserves(Model model) {
        
        model.addAttribute("reserves", reservaService.findAll());
        model.addAttribute("clients", clientService.obtenirTotsElsClients());
        model.addAttribute("vehicles", vehicleService.llistarVehicles());
        return "Reserves/GestioReservesAdmin";  // nombre del template sin .html
    }
    /**
     * Correspon a la barra de cerca, filtra les reserves segons els paràmetres proporcionats
     * @param idReserva
     * @param emailClient
     * @param matriculaVehicle
     * @param model
     * @return
     */
    @GetMapping("/gestioReserves/buscarReserves")
    public String mostrarReserves(
            @RequestParam(required = false) String idReserva,
            @RequestParam(required = false) String emailClient,
            @RequestParam(required = false) String matriculaVehicle,
            Model model) {
                   
         try {
             List<Reserva> reservesFiltrades = reservaService.filtrarReserves(idReserva, emailClient, matriculaVehicle);
            model.addAttribute("reserves", reservesFiltrades);
            model.addAttribute("novaReserva", new Reserva());
        }
        catch (IllegalArgumentException e) {
            model.addAttribute("reserves", new ArrayList<>());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("novaReserva",new Reserva());
        }

        return "Reserves/GestioReservesAdmin";
    }

    /**
     * 
     * @param reserva
     * @param principal permet accedir a l'usuari autenticat
     * @param model
     * @return
     */
    public void crearReserva(Reserva reserva, String identificadorUsuario) {
        // Busco mi cliente en la base de datos usando el Principal
        Client client = clientRepository.findByEmail(identificadorUsuario); 
        if (client == null) throw new RuntimeException("Usuari no identificat");

        // Busco mi vehículo por la matrícula
        Vehicle vehicle = vehicleRepository.findByMatricula(reserva.getVehicle().getMatricula());
        if (vehicle == null) throw new RuntimeException("Vehicle no trobat");

        // Valido que la fecha de inicio no sea anterior a hoy
        if (reserva.getDataInici().isBefore(java.time.LocalDate.now())) {
            throw new RuntimeException("No pots reservar en dates passades");
        }

        // Lógica de disponibilidad: no debe haber reservas activas que se solapen
        boolean ocupado = reservaRepository.findAll().stream()
            .filter(r -> r.getVehicle().getMatricula().equals(vehicle.getMatricula()) && !r.isAnulada())
            .anyMatch(r -> (reserva.getDataInici().isBefore(r.getDataFi()) && reserva.getDataFi().isAfter(r.getDataInici())));

        if (ocupado) {
            throw new RuntimeException("El vehicle ja està reservat en aquestes dates");
        }

        // Guardo los datos finales
        reserva.setClient(client);
        reserva.setVehicle(vehicle);
        reservaRepository.save(reserva);
    }

    @PostMapping("/reserves/confirmar")
    public String confirmarReserva(@ModelAttribute Reserva reserva, 
                                @RequestParam("matricula") String matricula, 
                                Principal principal) {
        // Jo verifico que l'usuari realment existeixi abans de continuar
        if (principal == null) {
            return "redirect:/login";
        }

        cat.copernic.demo.entities.Vehicle v = new cat.copernic.demo.entities.Vehicle();
        v.setMatricula(matricula);
        reserva.setVehicle(v);

        reservaService.crearReserva(reserva, principal.getName());
        
        return "redirect:/gestioReserves";
    }

    @PostMapping("/reserves/editar")
    public String editarReserva(@ModelAttribute Reserva reserva) {
        reservaService.editarReserva(reserva);
        return "redirect:/gestioReserves"; // volver al listado
    }

    @PostMapping("/reserves/anular")
    public String anularReserva(
            @RequestParam Long idReserva,
            @RequestParam String motiu,
            @RequestParam double percentatgeRetorn,
            RedirectAttributes redirectAttributes) {

        try {
            reservaService.anularReserva(idReserva, motiu, percentatgeRetorn);
            redirectAttributes.addFlashAttribute("success", "Reserva anul·lada correctament!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al anul·lar la reserva: " + e.getMessage());
        }

        return "redirect:/gestioReserves";
    }
}