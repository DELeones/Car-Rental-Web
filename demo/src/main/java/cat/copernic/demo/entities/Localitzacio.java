package cat.copernic.demo.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.List;

/**
 * Entitat que representa una localització física de l'empresa.
 * Cada localització té un codi postal únic, una adreça i pot tenir
 * un agent responsable i diversos vehicles associats.
 */
@Entity
@Table(name = "localitzacions")
public class Localitzacio {

    /** Codi postal de la localització, actua com a clau primària. */
    @Id
    @NotBlank(message = "El codi postal no pot estar buit")
    @Pattern(regexp = "^[0-9]{5}$", message = "El codi postal ha de tenir exactament 5 números")
    @Column(name = "codi_postal", nullable = false, unique = true)
    private String codiPostal;

    /** Nom descriptiu de la localització (ex. Oficina Centre). */
    @Column(name = "nom", nullable = false)
    private String nom;

    /** Adreça física completa. */
    @Column(name = "adreca", nullable = false)
    private String adreca;

    /** Coordenada de latitud per al mapa. */
    @Column(name = "latitud")
    private Double latitud;

    /** Coordenada de longitud per al mapa. */
    @Column(name = "longitud")
    private Double longitud;

    /** Llista de vehicles que es troben en aquesta localització. */
    @OneToMany(mappedBy = "localitzacio", fetch = FetchType.LAZY)
    private List<Vehicle> vehicles;

    /** Agent responsable d'aquesta oficina (relació un a un). */
    @OneToOne(optional = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = true)
    private Agent agent;

    /** Indica si la localització està operativa. */
    @Column(nullable = false)
    private Boolean disponible = true;

    /** Constructor buit per defecte. */
    public Localitzacio() {}

    /**
     * Constructor amb els camps principals.
     * 
     * @param codiPostal identificador postal
     * @param nom        nom de l'oficina
     * @param adreca     adreça física
     * @param latitud    coordenada Y
     * @param longitud   coordenada X
     */
    public Localitzacio(String codiPostal, String nom, String adreca, Double latitud, Double longitud) {
        this.codiPostal = codiPostal;
        this.nom = nom;
        this.adreca = adreca;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    /** @return el codi postal */
    public String getCodiPostal() { return codiPostal; }
    /** @param codiPostal el nou codi postal */
    public void setCodiPostal(String codiPostal) { this.codiPostal = codiPostal; }

    /** @return el nom de la localització */
    public String getNom() { return nom; }
    /** @param nom el nou nom */
    public void setNom(String nom) { this.nom = nom; }

    /** @return l'adreça */
    public String getAdreca() { return adreca; }
    /** @param adreca la nova adreça */
    public void setAdreca(String adreca) { this.adreca = adreca; }

    /** @return la latitud */
    public Double getLatitud() { return latitud; }
    /** @param latitud la nova latitud */
    public void setLatitud(Double latitud) { this.latitud = latitud; }

    /** @return la longitud */
    public Double getLongitud() { return longitud; }
    /** @param longitud la nova longitud */
    public void setLongitud(Double longitud) { this.longitud = longitud; }

    /** @return la llista de vehicles */
    public List<Vehicle> getVehicles() { return vehicles; }
    /** @param vehicles la nova llista de vehicles */
    public void setVehicles(List<Vehicle> vehicles) { this.vehicles = vehicles; }

    /** @return l'agent responsable */
    public Agent getAgent() { return agent; }
    /** @param agent el nou agent responsable */
    public void setAgent(Agent agent) { this.agent = agent; }

    /** @return true si està disponible */
    public Boolean getDisponible() { return disponible; }
    /** @param disponible el nou estat de disponibilitat */
    public void setDisponible(Boolean disponible) { this.disponible = disponible; }
}
