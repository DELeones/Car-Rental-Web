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

/**
 * Servei que gestiona la lògica de negoci de les reserves.
 * Inclou validacions de dades, gestió de disponibilitat i processament d'anul·lacions.
 */
@Service
public class ReservaService {

    private final UsuariRepository usuariRepository;
    private final ReservaRepository reservaRepository;
    private final ClientRepository clientRepository;
    private final VehicleRepository vehicleRepository;
    
    /**
     * Constructor per injectar els repositoris de dades.
     */
    public ReservaService(ReservaRepository reservaRepository, ClientRepository clientRepository, VehicleRepository vehicleRepository) {
        this.reservaRepository = reservaRepository;
        this.clientRepository = clientRepository;
        this.vehicleRepository = vehicleRepository;
        this.usuariRepository = usuariRepository;
    }

    /**
     * Obté totes les reserves registrades al sistema.
     * @return Llista completa de reserves.
     */
    public List<Reserva> findAll() {
        return reservaRepository.findAll();
    }

    /**
     * Filtra les reserves aplicant validacions de format als paràmetres d'entrada.
     * 
     * @param idReservaInput ID en format String per ser validat.
     * @param emailClient Email del client a cercar.
     * @param matriculaVehicle Matrícula del vehicle a cercar.
     * @return Llista de reserves filtrades.
     * @throws IllegalArgumentException Si algun dels formats d'entrada no és vàlid.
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

        if (matriculaVehicle != null && !matriculaVehicle.isBlank() && !matriculaVehicle.matches("^[0-9A-Z\\-]{4,10}$")) {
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
     * Neteja el text d'entrada eliminant espais innecessaris i convertint-lo a majúscules.
     * 
     * @param valor El text original.
     * @return El text processat o null si estava buit.
     */
    private String netejarText(String valor) {
        if (valor == null) return null;
        valor = valor.trim();
        return valor.isEmpty() ? null : valor.toUpperCase();
    }

    /**
     * Crea una nova reserva verificant l'existència del client/vehicle i evitant solapaments de dates.
     * 
     * @param reserva L'objecte reserva a guardar.
     * @param emailClient Email de l'usuari que fa la reserva.
     * @throws RuntimeException Si hi ha errors de dades o el vehicle ja està ocupat.
     */
    public void crearReserva(Reserva reserva, String emailClient) {
        Client client = clientRepository.findByEmail(emailClient);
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

        Vehicle vehicle = vehicleRepository.findByMatricula(reserva.getVehicle().getMatricula());
        if (vehicle == null) throw new RuntimeException("Vehicle no trobat");

        boolean ocupado = reservaRepository.findAll().stream()
            .filter(r -> r.getVehicle().getMatricula().equals(vehicle.getMatricula()) && !r.isAnulada())
            .anyMatch(r -> (reserva.getDataInici().isBefore(r.getDataFi()) && reserva.getDataFi().isAfter(r.getDataInici())));

        if (ocupado) {
            throw new RuntimeException("El vehicle ja està ocupat en aquestes dates");
        }

        reserva.setClient(client);
        reserva.setVehicle(vehicle);
        reservaRepository.save(reserva);
    }

    /**
     * Actualitza la informació d'una reserva existent.
     * @param reserva Objecte amb les noves dades.
     */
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

    /**
     * Anul·la una reserva, allibera el vehicle i registra el motiu de la cancel·lació.
     * Aquest mètode s'executa dins d'una transacció.
     * 
     * @param idReserva ID de la reserva a cancel·lar.
     * @param motiu Explicació de la baixa.
     * @param percentatgeRetorn Percentatge econòmic que es torna al client.
     */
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
