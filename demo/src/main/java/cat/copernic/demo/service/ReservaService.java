package cat.copernic.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cat.copernic.demo.entities.Client;
import cat.copernic.demo.entities.Reserva;
import cat.copernic.demo.entities.Usuari;
import cat.copernic.demo.entities.Vehicle;
import cat.copernic.demo.repository.ClientRepository;
import cat.copernic.demo.repository.ReservaRepository;
import cat.copernic.demo.repository.UsuariRepository;
import cat.copernic.demo.repository.VehicleRepository;

@Service
public class ReservaService {

    private final UsuariRepository usuariRepository;
    private final ReservaRepository reservaRepository;
    private final ClientRepository clientRepository;
    private final VehicleRepository vehicleRepository;
    

    public ReservaService(ReservaRepository reservaRepository, ClientRepository clientRepository, VehicleRepository vehicleRepository, UsuariRepository usuariRepository) {
        this.reservaRepository = reservaRepository;
        this.clientRepository = clientRepository;
        this.vehicleRepository = vehicleRepository;
        this.usuariRepository = usuariRepository;
    }

    public List<Reserva> findAll() {
        return reservaRepository.findAll();
    }

    /**
     * Filtra les reserves segons els paràmetres proporcionats
     * @param idReserva
     * @param emailClient
     * @param matriculaVehicle
     * @return
     */
    public List<Reserva> filtrarReserves(
            String idReservaInput,
            String emailClient,
            String matriculaVehicle) {

        Long idReserva = null;

        // Netejar entrades
        emailClient = netejarText(emailClient);
        matriculaVehicle = netejarText(matriculaVehicle);

         if (idReservaInput != null && !idReservaInput.isBlank() && !idReservaInput.matches("\\d+")) {
            throw new IllegalArgumentException("El codi de reserva ha de ser numèric");
        }

        if (emailClient != null && !emailClient.isBlank() && !emailClient.matches("^[\\w._%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Email del client no és vàlid");
        }

        if (matriculaVehicle != null && !matriculaVehicle.isBlank() &&!matriculaVehicle.matches("^[0-9A-Z\\-]{4,10}$")) {
            throw new IllegalArgumentException("La matrícula del vehicle no és correcta");
        }

        
        if (idReservaInput != null && !idReservaInput.isBlank()) {
            idReserva = Long.parseLong(idReservaInput);
        }
        if (emailClient != null && emailClient.isBlank()) emailClient = null;
        if (matriculaVehicle != null && matriculaVehicle.isBlank()) matriculaVehicle = null;

        return reservaRepository.filtrarReserves(
                idReserva,
                emailClient,
                matriculaVehicle
        );
    }

    /**
     * Funcio auxiliar per netejar el text d'entrada eliminar espais i convertir a majuscules
     * @param valor
     * @return
     */
    private String netejarText(String valor) {
        if (valor == null) return null;
        valor = valor.trim();
        return valor.isEmpty() ? null : valor.toUpperCase();
    }

    /**
     * Crear una nova reserva 
     * @param reserva
     * @return
     */
    public void crearReserva(Reserva reserva, String identificadorUsuario) {
        Client client = clientRepository.findByEmail(identificadorUsuario); 
        
        if (client == null) {
            // 1. Busco el objeto Usuari para obtener el DNI y los datos base
            // (Asumo que tienes un usuariRepository o similar)
            Usuari usuari = usuariRepository.findByEmail(identificadorUsuario).orElse(null);

            if (usuari == null) {
                throw new RuntimeException("Error: Usuari no trobat a la base de dades");
            }


            // 2. Creo el cliente asignando el ID (DNI) manualmente
            client = new Client();
            client.setDni(usuari.getDni()); // Aquí le pasas el ID que falta
            client.setEmail(usuari.getEmail());
            client.setNom(usuari.getNom());
            
            clientRepository.save(client); 
        }

        // 3. Busco el vehículo
        Vehicle vehicle = vehicleRepository.findByMatricula(reserva.getVehicle().getMatricula());
        if (vehicle == null) throw new RuntimeException("Vehicle no trobat");

        // 4. Asigno y guardo
        reserva.setClient(client);
        reserva.setVehicle(vehicle);
        reservaRepository.save(reserva);
    }

    public void editarReserva(Reserva reserva) {
        Reserva existing = reservaRepository.findById(reserva.getId())
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
        
        existing.setDataInici(reserva.getDataInici());
        existing.setDataFi(reserva.getDataFi());
        existing.setImportPagat(reserva.getImportPagat());
        existing.setFiança(reserva.getFiança());
        existing.setAnulada(reserva.isAnulada());
        
        reservaRepository.save(existing);
    }


   @Transactional
    public void anularReserva(Long idReserva, String motiu, double percentatgeRetorn) {
        Reserva reserva = reservaRepository.findById(idReserva)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no trobada"));

        // Marcar reserva como anulada
        reserva.setAnulada(true);

        // Afegir raó i percentatge de retorn a la descripció
        String descActual = reserva.getDescripcioReserva() != null ? reserva.getDescripcioReserva() : "";
        reserva.setDescripcioReserva(descActual + "\n[ANULADA] Motiu: " + motiu + ", Retorn: " + percentatgeRetorn + "%");

        // Lliberar vehicle
        Vehicle vehicle = reserva.getVehicle();
        if (vehicle != null) {
            vehicle.setDisponible(true);
            
            vehicleRepository.save(vehicle);
        }

        reservaRepository.save(reserva);

        
    }

}