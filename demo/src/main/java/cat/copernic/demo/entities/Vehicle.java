package cat.copernic.demo.entities;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;

/**
 * Entitat que representa un vehicle dins del sistema de lloguer.
 * Conté tota la informació tècnica, l'estat de disponibilitat i les relacions
 * amb reserves i incidències.
 */
@Entity
@Table(name = "vehicles")
public class Vehicle {

    /** Matrícula del vehicle, actua com a identificador únic. format: 1234 ABC, matrícula Europea Standart */
    @Id
    @Pattern(regexp = "^[0-9]{4} [A-Z]{3}$", message = "La matrícula ha de tenir el format 1234 ABC")
    private String matricula;

    /** Indica si el vehicle està disponible per ser llogat. */
    @Column(nullable = false)
    private Boolean disponible = true;

    /** Preu del lloguer del vehicle. */
    @Column(nullable = false)
    private double preu;

    /** Puntuació del vehicle basada en valoracions. */
    @Column(nullable = false)
    private int puntuacio; 

    /** Model i marca del vehicle. */
    @Column(nullable = false)
    private String model;

    /** Quilometratge actual del vehicle. */
    @Column(nullable = false)
    private int kilometratge;

    /** Tipus de vehicle (per exemple: Turisme, SUV, Furgoneta). */
    @Column(nullable = false)
    private String tipus;

    /** Descripció detallada de les característiques del vehicle. */
    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcio;

    /** Imatge del vehicle emmagatzemada com a array de bytes. */
    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(nullable = true, columnDefinition = "LONGBLOB")
    private byte[] fotoVehicle;

    /** Llista de reserves associades a aquest vehicle. */
    // Relacions
    @JsonIgnore
    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL)
    private List<Reserva> reserves;

    /** Llista d'incidències registrades per aquest vehicle. */
    @JsonIgnore
    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL)
    private List<Incidencia> incidencies;

    /** Localització on es troba actualment el vehicle. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "localitzacio_id", nullable = false)
    private Localitzacio localitzacio;

    /** Constructor buit per defecte requerit per JPA. */
    // Constructors
    public Vehicle() {}

    /** @return la matrícula del vehicle */
    public String getMatricula() {
        return matricula;
    }

    /** @param matricula la nova matrícula a assignar */
    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    /** @return true si el vehicle està disponible*/
    public Boolean getDisponible() {
        return disponible;
    }

    /** @param disponible el nou estat de disponibilitat */
    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }

    /** @return el preu del vehicle */
    public double getPreu() {
        return preu;
    }

    /** @param preu el nou preu a assignar */
    public void setPreu(double preu) {
        this.preu = preu;
    }

    /** @return la puntuació del vehicle */
    public int getPuntuacio() {
        return puntuacio;
    }

    /** @param puntuacio la nova puntuació a assignar */
    public void setPuntuacio(int puntuacio) {
        this.puntuacio = puntuacio;
    }

    /** @return el model del vehicle */
    public String getModel() {
        return model;
    }

    /** @param model el nou model a assignar */
    public void setModel(String model) {
        this.model = model;
    }

    /** @return el kilometratge del vehicle */
    public int getKilometratge() {
        return kilometratge;
    }

    /** @param kilometratge el nou kilometratge a assignar */
    public void setKilometratge(int kilometratge) {
        this.kilometratge = kilometratge;
    }

    /** @return la descripció del vehicle */
    public String getDescripcio() {
        return descripcio;
    }

    /** @param descripcio la nova descripció a assignar */
    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio;
    }

    /** @return l'array de bytes de la foto */
    public byte[] getFotoVehicle() {
        return fotoVehicle;
    }

    /** @param fotoVehicle la nova imatge en bytes */
    public void setFotoVehicle(byte[] fotoVehicle) {
        this.fotoVehicle = fotoVehicle;
    }

    /** @return la localització del vehicle */
    public Localitzacio getLocalitzacio() {
        return localitzacio;
    }

    /** @param localitzacio la nova localització a assignar */
    public void setLocalitzacio(Localitzacio localitzacio) {
        this.localitzacio = localitzacio;
    }

    /** @return la llista de reserves */
    public List<Reserva> getReserves() {
        return reserves;
    }

    /** @param reserves la nova llista de reserves */
    public void setReserves(List<Reserva> reserves) {
        this.reserves = reserves;
    }

    /** @return la llista d'incidències */
    public List<Incidencia> getIncidencies() {
        return incidencies;
    }

    /** @param incidencies la nova llista d'incidències */
    public void setIncidencies(List<Incidencia> incidencies) {
        this.incidencies = incidencies;
    }

    /** @return el tipus de vehicle */
    public String getTipus() { return tipus; }

    /** @param tipus el nou tipus a assignar */
    public void setTipus(String tipus) { this.tipus = tipus; }
}
