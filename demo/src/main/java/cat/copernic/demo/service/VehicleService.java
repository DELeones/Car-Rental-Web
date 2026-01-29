package cat.copernic.demo.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import cat.copernic.demo.entities.Localitzacio;
import cat.copernic.demo.entities.Vehicle;
import cat.copernic.demo.repository.LocalitzacioRepository;
import cat.copernic.demo.repository.VehicleRepository;

/**
 * Servei que gestiona la lògica de negoci per als vehicles.
 * Inclou operacions de llistat, filtrat, creació, actualització i eliminació.
 */
@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final LocalitzacioRepository localitzacioRepository;

    /**
     * Constructor per a la injecció de dependències.
     * 
     * @param vehicleRepository      repositori de vehicles
     * @param localitzacioRepository repositori de localitzacions
     */
    public VehicleService(VehicleRepository vehicleRepository,
                          LocalitzacioRepository localitzacioRepository) {
        this.vehicleRepository = vehicleRepository;
        this.localitzacioRepository = localitzacioRepository;
    }

    /**
     * Retorna una llista amb tots els vehicles registrats.
     * 
     * @return llista de tots els vehicles
     */
    // Mètode de llistat unificat
    public List<Vehicle> llistarVehicles() {
        return vehicleRepository.findAll();
    }

    /**
     * Obté un vehicle a partir de la seva matrícula.
     * 
     * @param matricula la matrícula del vehicle
     * @return el vehicle trobat o null si no existeix
     */
    public Vehicle getVehicleByMatricula(String matricula) {
        return vehicleRepository.findById(matricula).orElse(null);
    }

    /**
     * Elimina un vehicle de la base de dades.
     * 
     * @param matricula la matrícula del vehicle a eliminar
     */
    // Coincideix amb la crida d'eliminació del controlador
    public void eliminarPerMatricula(String matricula) {
        vehicleRepository.deleteById(matricula);
    }

    /**
     * Actualitza l'estat de disponibilitat d'un vehicle.
     * 
     * @param matricula la matrícula del vehicle
     * @param estat     el nou estat de disponibilitat (true/false)
     */
    public void actualitzarEstatDisponibilitat(String matricula, boolean estat) {
        Vehicle vehicle = vehicleRepository.findById(matricula).orElse(null);
        if (vehicle != null) {
            vehicle.setDisponible(estat);
            vehicleRepository.save(vehicle);
        }
    }

    /**
     * Guarda un nou vehicle al sistema processant la imatge i la localització.
     * 
     * @param vehicle        l'entitat vehicle a guardar
     * @param fotoFile       el fitxer d'imatge pujat
     * @param localitzacioId l'ID de la localització a assignar
     * @throws Exception si la matrícula ja existeix o la localització no es troba
     */
    // El mètode principal de guardat
    public void guardarVehicleFormulari(
            Vehicle vehicle,
            MultipartFile fotoFile,
            String localitzacioId
    ) throws Exception {

        // Comprova si hi ha duplicats
        if (vehicleRepository.existsById(vehicle.getMatricula())) {
            throw new Exception("Ja existeix un vehicle amb aquesta matrícula!");
        }

        // Gestiona la foto
        if (fotoFile != null && !fotoFile.isEmpty()) {
            vehicle.setFotoVehicle(fotoFile.getBytes());
        }

        // Obté l'objecte Localització
        Localitzacio localitzacio = localitzacioRepository.findById(localitzacioId)
                .orElseThrow(() -> new Exception("Localització no trobada"));

        // Assigna la localització al vehicle
        vehicle.setLocalitzacio(localitzacio);

        // Guarda a la BD
        vehicleRepository.save(vehicle);
    }

    /**
     * Actualitza un vehicle existent a la base de dades.
     * 
     * @param vehicle        dades del vehicle provinents del formulari
     * @param fotoFile       nou fitxer d'imatge (opcional)
     * @param localitzacioId ID de la nova localització
     * @throws Exception si el vehicle o la localització no existeixen
     */
    public void actualitzarVehicleFormulari(
            Vehicle vehicle,
            MultipartFile fotoFile,
            String localitzacioId
    ) throws Exception {

        // 1. Cerca el cotxe que ja està al garatge
        Vehicle target = vehicleRepository.findById(vehicle.getMatricula())
                .orElseThrow(() -> new Exception("Vehicle no trobat"));

        // 2. Actualitza NOMÉS els camps del formulari
        target.setModel(vehicle.getModel());
        target.setTipus(vehicle.getTipus());
        target.setDescripcio(vehicle.getDescripcio());
        target.setPreu(vehicle.getPreu());
        target.setPuntuacio(vehicle.getPuntuacio());
        
        // 3. Gestiona la foto (només si se n'ha triat una de nova)
        if (fotoFile != null && !fotoFile.isEmpty()) {
            target.setFotoVehicle(fotoFile.getBytes());
        }

        // 4. Actualitza la localització
        Localitzacio loc = localitzacioRepository.findById(localitzacioId)
                .orElseThrow(() -> new Exception("Localització no trobada"));
        target.setLocalitzacio(loc);

        // 5. Guarda l'original actualitzat
        vehicleRepository.save(target);
    }

    /**
     * Crida al repositori per filtrar vehicles segons els paràmetres.
     * 
     * @param locId    ID de localització
     * @param mat      fragment de matrícula
     * @param disp     disponibilitat
     * @param tipus    tipus de vehicle
     * @param minPunts puntuació mínima
     * @return llista de vehicles filtrats
     */
    public List<Vehicle> filtrarVehicles(String locId, String mat, Boolean disp, String tipus, Integer minPunts) {
        return vehicleRepository.filtrarVehicles(locId, mat, disp, tipus, minPunts);
    }
}
