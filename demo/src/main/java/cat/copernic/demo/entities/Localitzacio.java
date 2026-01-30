package cat.copernic.demo.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.List;

@Entity
@Table(name = "localitzacions")
public class Localitzacio {

    @Id
    @NotBlank(message = "El codi postal no pot estar buit")
    @Pattern(regexp = "^[0-9]{5}$", message = "El codi postal ha de tenir exactament 5 números")
    @Column(name = "codi_postal", nullable = false, unique = true)
    private String codiPostal;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "adreca", nullable = false)
    private String adreca;

    @Column(name = "latitud")
    private Double latitud;

    @Column(name = "longitud")
    private Double longitud;

    @OneToMany(mappedBy = "localitzacio", fetch = FetchType.LAZY)
    private List<Vehicle> vehicles;

    @OneToOne(optional = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = true)
    private Agent agent;

    @Column(nullable = false)
    private Boolean disponible = true;

    public Localitzacio() {}

    public Localitzacio(String codiPostal, String nom, String adreca, Double latitud, Double longitud) {
        this.codiPostal = codiPostal;
        this.nom = nom;
        this.adreca = adreca;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public String getCodiPostal() { return codiPostal; }
    public void setCodiPostal(String codiPostal) { this.codiPostal = codiPostal; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getAdreca() { return adreca; }
    public void setAdreca(String adreca) { this.adreca = adreca; }

    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }

    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }

    public List<Vehicle> getVehicles() { return vehicles; }
    public void setVehicles(List<Vehicle> vehicles) { this.vehicles = vehicles; }

    public Agent getAgent() { return agent; }
    public void setAgent(Agent agent) { this.agent = agent; }

    public Boolean getDisponible() { return disponible; }
    public void setDisponible(Boolean disponible) { this.disponible = disponible; }
}
