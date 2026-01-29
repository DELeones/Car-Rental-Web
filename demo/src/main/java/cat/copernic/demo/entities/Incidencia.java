package cat.copernic.demo.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Base64;

/**
 * Entitat que representa una incidència o avaria d'un vehicle.
 * Emmagatzema informació sobre la descripció del problema, el cost de la reparació,
 * les dates d'inici i fi, i l'estat actual de la incidència.
 */
@Entity
@Table(name = "incidencies")
public class Incidencia {

    /** Identificador únic de la incidència. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_incidencia")
    private Long id;

    /** Descripció detallada del desperfecte o problema. */
    @Column(name = "descripcio", nullable = false, length = 500)
    private String descripcio;

    /** Data i hora en què es va registrar la incidència. */
    @Column(name = "data_inici", nullable = false)
    private LocalDateTime dataInici;

    /** Data i hora en què es va resoldre la incidència. */
    @Column(name = "data_fi")
    private LocalDateTime dataFi;

    /** Cost econòmic de la reparació o gestió de la incidència. */
    @Column(name = "cost", columnDefinition = "DECIMAL(10,2)")
    private Double cost;

    /** Estat de la incidència (ex: OBERTA, TANCADA). */
    @Column(name = "estat", nullable = false, length = 20)
    private String estat; 

    /** Vehicle associat a aquesta incidència. */
    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    /** Imatge que documenta el desperfecte en format array de bytes. */
    @Column(name = "foto_desperfecte", columnDefinition = "LONGBLOB")
    private byte[] foto;

    /** Constructor per defecte. */
    public Incidencia() {}
    
    /**
     * Converteix els bytes de la foto en una cadena Base64 que el navegador pot interpretar.
     * 
     * @return la cadena Base64 de la imatge o null si no hi ha foto
     */
    public String getBase64Foto() {
        if (this.foto == null || this.foto.length == 0) return null;
        return Base64.getEncoder().encodeToString(this.foto);
    }

    /** @return l'identificador de la incidència */
    public Long getId() { return id; }
    /** @param id el nou identificador */
    public void setId(Long id) { this.id = id; }

    /** @return la descripció */
    public String getDescripcio() { return descripcio; }
    /** @param descripcio la nova descripció */
    public void setDescripcio(String descripcio) { this.descripcio = descripcio; }

    /** @return la data d'inici */
    public LocalDateTime getDataInici() { return dataInici; }
    /** @param dataInici la nova data d'inici */
    public void setDataInici(LocalDateTime dataInici) { this.dataInici = dataInici; }

    /** @return la data de finalització */
    public LocalDateTime getDataFi() { return dataFi; }
    /** @param dataFi la nova data de finalització */
    public void setDataFi(LocalDateTime dataFi) { this.dataFi = dataFi; }

    /** @return el cost */
    public Double getCost() { return cost; }
    /** @param cost el nou cost */
    public void setCost(Double cost) { this.cost = cost; }

    /** @return l'estat actual */
    public String getEstat() { return estat; }
    /** @param estat el nou estat */
    public void setEstat(String estat) { this.estat = estat; }

    /** @return el vehicle afectat */
    public Vehicle getVehicle() { return vehicle; }
    /** @param vehicle el nou vehicle afectat */
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    /** @return els bytes de la foto */
    public byte[] getFoto() { return foto; }
    /** @param foto els nous bytes de la foto */
    public void setFoto(byte[] foto) { this.foto = foto; }
}
