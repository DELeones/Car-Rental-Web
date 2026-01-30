package cat.copernic.demo.service;

import cat.copernic.demo.entities.Client;
import cat.copernic.demo.entities.Reserva;
import cat.copernic.demo.entities.Usuari;
import cat.copernic.demo.entities.Vehicle;
import cat.copernic.demo.repository.ClientRepository;
import cat.copernic.demo.repository.ReservaRepository;
import cat.copernic.demo.repository.UsuariRepository;
import cat.copernic.demo.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final VehicleRepository vehicleRepository;
    private final ReservaRepository reservaRepository;
    private final UsuariRepository usuariRepository;
    private final PasswordEncoder passwordEncoder;

    public ClientService(ClientRepository clientRepository,
                         VehicleRepository vehicleRepository,
                         ReservaRepository reservaRepository,
                        UsuariRepository usuariRepository,
                    PasswordEncoder passwordEncoder) {
        this.clientRepository = clientRepository;
        this.vehicleRepository = vehicleRepository;
        this.reservaRepository = reservaRepository;
        this.usuariRepository = usuariRepository;
        this.passwordEncoder =  passwordEncoder;
    }
    //Obtenir tots els clients, tan si estan valdiats com si no
    public List<Client> obtenirTotsElsClients() {
        return clientRepository.findTotsClients();
    }

    // Veure catàleg de vehicles
    public List<Vehicle> veureCataleg() {
        return vehicleRepository.findAll();
    }

    // Crear una reserva per a un client
    // !! reserva.setUsuari(client); encara no esta implementat en el service de reserva
    public Reserva crearReserva(String dniClient, Reserva reserva) {
        Optional<Client> client = clientRepository.findByDni(dniClient);
        if (client != null) {
            //reserva.setUsuari(client);
            return reservaRepository.save(reserva);
        }
        return null;
    }

    // Cancel·lar reserva
    /* Els metodes cridats del repositori del client encara no estan implementats
    public void anularReserva(String dniClient, Long reservaId) {
        Reserva reserva = reservaRepository.findById(reservaId).orElse(null);
        if (reserva != null && reserva.getUsuari().getDni().equals(dniClient)) {
            reserva.setAnulada(true);
            reservaRepository.save(reserva);
        }
    }
        */

    // Obtenir totes les reserves d'un client
    /* dona error de que getReserves no tolera Client optional
    public Set<Reserva> getReserves(String dniClient) {
        Optional<Client> client = clientRepository.findByDni(dniClient);
        return client != null ? client.getReserves() : null;
    }*/

    public Optional<String> saveClient(Client client) {

        if (client.getFoto() == null) {
            client.setFoto(new byte[0]);
        }

        if (usuariRepository.existsByDni(client.getDni())) {
            return Optional.of("Ja existeix un usuari amb aquest DNI");
        }

        if (usuariRepository.existsByEmail(client.getEmail())) {
            return Optional.of("Ja existeix un usuari amb aquest email");
        }

        if (usuariRepository.existsByTelefon(client.getTelefon())) {
            return Optional.of("Ja existeix un usuari amb aquest telèfon");
        }

        if(usuariRepository.existsByNumeroTargetaCredit(client.getNumeroTargetaCredit())) {
            return Optional.of("Ja existeix un usuari amb aquest número de targeta de crèdit");
        }
        client.setPassword(passwordEncoder.encode(client.getPassword()));
        clientRepository.save(client);
        return Optional.empty();
    }

    public void deleteClientByDni(String dni) {
        clientRepository.findByDni(dni)
                       .ifPresent(clientRepository::delete);
    }

   public void updateClient(String dni, Client clientData) throws Exception {

    Optional<Usuari> userConEmail = usuariRepository.findByEmail(clientData.getEmail());
    if (userConEmail.isPresent() && !userConEmail.get().getDni().equals(dni)) {
        throw new Exception("L'email ja està registrat per un altre usuari.");
    }

    // 2. Verificar si el teléfono ja el te un altre usuari
    Optional<Usuari> userConTel = usuariRepository.findByTelefon(clientData.getTelefon());
    if (userConTel.isPresent() && !userConTel.get().getDni().equals(dni)) {
        throw new Exception("El telèfon ja està registrat per un altre usuari.");
    }

    clientRepository.findByDni(dni).ifPresent(client -> {
        client.setNom(clientData.getNom());
        client.setEmail(clientData.getEmail());
        client.setTelefon(clientData.getTelefon());
        client.setAdrecaDomicili(clientData.getAdrecaDomicili());

        // Actualiza la contraseña solo si no está vacía
        if (clientData.getPassword() != null && !clientData.getPassword().isBlank()) {
            client.setPassword(clientData.getPassword());
        }

        // Evitamos errores de SQL si estos campos son NOT NULL en BD
        /*if (client.getNom() == null) client.setNom("");
        if (client.getFoto() == null) client.setFoto(new byte[0]);*/

        clientRepository.save(client);
    });
    }

    //Aquesta funcio es cridada en el moment de validar un client des de l'AgentController
    public void validarClient(String dni) {
        usuariRepository.findByDni(dni).ifPresent(usuari -> {
            // 1. Assignem rol de CLIENT ja registrat
            usuari.setRol(Usuari.Rol.CLIENT);
            usuariRepository.save(usuari);
            
            // 3. Guardamos
            Client client = new Client();
            client.setDni(usuari.getDni());
            saveClient(client);
        });
}

    public void eliminarClient(String dni) {
        // Buscamos si existe antes de borrar
        if (usuariRepository.existsById(dni)) {
            usuariRepository.deleteById(dni);
            System.out.println("LOG: Client amb DNI " + dni + " eliminat.");
        }
    }

    public Client getClientByEmail(String email) {
        Client client = clientRepository.findByEmail(email);
        if (client == null) {
            throw new IllegalArgumentException("No s'ha trobat el client amb email: " + email);
        }
        return client;
    }
}