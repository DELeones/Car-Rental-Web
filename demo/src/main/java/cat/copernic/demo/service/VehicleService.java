package cat.copernic.demo.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import cat.copernic.demo.entities.Localitzacio;
import cat.copernic.demo.entities.Vehicle;
import cat.copernic.demo.repository.LocalitzacioRepository;
import cat.copernic.demo.repository.VehicleRepository;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final LocalitzacioRepository localitzacioRepository;

    public VehicleService(VehicleRepository vehicleRepository,
                          LocalitzacioRepository localitzacioRepository) {
        this.vehicleRepository = vehicleRepository;
        this.localitzacioRepository = localitzacioRepository;
    }

    // Unified list method
    public List<Vehicle> llistarVehicles() {
        return vehicleRepository.findAll();
    }

    public Vehicle getVehicleByMatricula(String matricula) {
        return vehicleRepository.findById(matricula).orElse(null);
    }

    // Matches the controller's delete call
    public void eliminarPerMatricula(String matricula) {
        vehicleRepository.deleteById(matricula);
    }

    // Dynamic toggle for availability (Better than just "Activar")
    public void actualitzarEstatDisponibilitat(String matricula, boolean estat) {
        Vehicle vehicle = vehicleRepository.findById(matricula).orElse(null);
        if (vehicle != null) {
            vehicle.setDisponible(estat);
            vehicleRepository.save(vehicle);
        }
    }

    // The main save method with the fix for your error!
    public void guardarVehicleFormulari(
            Vehicle vehicle,
            MultipartFile fotoFile,
            String localitzacioId
    ) throws Exception {

        // Check for duplicates
        if (vehicleRepository.existsById(vehicle.getMatricula())) {
            throw new Exception("Ja existeix un vehicle amb aquesta matrícula!");
        }

        // Handle the photo (using the setter from our polished Entity)
        if (fotoFile != null && !fotoFile.isEmpty()) {
            vehicle.setFotoVehicle(fotoFile.getBytes());
        }

        // Get the Location object
        Localitzacio localitzacio = localitzacioRepository.findById(localitzacioId)
                .orElseThrow(() -> new Exception("Localització no trobada"));

        // FIX: Use the correct setter name from the Entity
        vehicle.setLocalitzacio(localitzacio);

        // Save to DB
        vehicleRepository.save(vehicle);
    }
    public void actualitzarVehicleFormulari(
            Vehicle vehicle,
            MultipartFile fotoFile,
            String localitzacioId
    ) throws Exception {

        // 1. Find the car that's already in the garage
        Vehicle target = vehicleRepository.findById(vehicle.getMatricula())
                .orElseThrow(() -> new Exception("Vehicle no trobat"));

        // 2. Update ONLY the fields from the modal
        target.setModel(vehicle.getModel());
        target.setTipus(vehicle.getTipus());
        target.setDescripcio(vehicle.getDescripcio());
        target.setPreu(vehicle.getPreu());
        target.setPuntuacio(vehicle.getPuntuacio());
        
        // 3. Handle the photo (only if a new one was picked)
        if (fotoFile != null && !fotoFile.isEmpty()) {
            target.setFotoVehicle(fotoFile.getBytes());
        }

        // 4. Update the location (using the ID from the modal)
        Localitzacio loc = localitzacioRepository.findById(localitzacioId)
                .orElseThrow(() -> new Exception("Localització no trobada"));
        target.setLocalitzacio(loc);

        // 5. Save the updated original
        vehicleRepository.save(target);
    }
        public List<Vehicle> filtrarVehicles(String locId, String mat, Boolean disp, String tipus, Integer minPunts) {
        return vehicleRepository.filtrarVehicles(locId, mat, disp, tipus, minPunts);
    }


}
