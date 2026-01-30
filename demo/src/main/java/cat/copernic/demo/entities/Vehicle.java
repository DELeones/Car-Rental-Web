package cat.copernic.demo.entities;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @Pattern(regexp = "^[0-9]{4} [A-Z]{3}$", message = "La matrícula ha de tenir el format 1234 ABC")
    private String matricula;

    @Column(nullable = false)
    private Boolean disponible = true;

    @Column(nullable = false)
    private double preu;

    @Column(nullable = false)
    private int puntuacio; 

    @Column(nullable = false)
    private String model;

    @Column(nullable = false)
    private int kilometratge;

    @Column(nullable = false)
    private String tipus;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcio;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    /* We upgraded this to LONGBLOB so your 5MB photos actually fit! */
    @Column(nullable = true, columnDefinition = "LONGBLOB")
    private byte[] fotoVehicle;

    // Relacions
    @JsonIgnore
    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL)
    private List<Reserva> reserves;

    @JsonIgnore
    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL)
    private List<Incidencia> incidencies;

    @ManyToOne(optional = false)
    @JoinColumn(name = "localitzacio_id", nullable = false)
    private Localitzacio localitzacio;

    // Constructors
    public Vehicle() {}

    // Getters & Setters
    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public Boolean getDisponible() {
        return disponible;
    }

    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }

    public double getPreu() {
        return preu;
    }

    public void setPreu(double preu) {
        this.preu = preu;
    }

    public int getPuntuacio() {
        return puntuacio;
    }

    public void setPuntuacio(int puntuacio) {
        this.puntuacio = puntuacio;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getKilometratge() {
        return kilometratge;
    }

    public void setKilometratge(int kilometratge) {
        this.kilometratge = kilometratge;
    }

    public String getDescripcio() {
        return descripcio;
    }

    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio;
    }

    public byte[] getFotoVehicle() {
        return fotoVehicle;
    }

    public void setFotoVehicle(byte[] fotoVehicle) {
        this.fotoVehicle = fotoVehicle;
    }

    public Localitzacio getLocalitzacio() {
        return localitzacio;
    }

    public void setLocalitzacio(Localitzacio localitzacio) {
        this.localitzacio = localitzacio;
    }

    public List<Reserva> getReserves() {
        return reserves;
    }

    public void setReserves(List<Reserva> reserves) {
        this.reserves = reserves;
    }

    public List<Incidencia> getIncidencies() {
        return incidencies;
    }

    public void setIncidencies(List<Incidencia> incidencies) {
        this.incidencies = incidencies;
    }
    public String getTipus() { return tipus; }
    public void setTipus(String tipus) { this.tipus = tipus; }
}
