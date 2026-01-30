package cat.copernic.demo.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Base64;

@Entity
@Table(name = "incidencies")
public class Incidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_incidencia")
    private Long id;

    @Column(name = "descripcio", nullable = false, length = 500)
    private String descripcio;

    @Column(name = "data_inici", nullable = false)
    private LocalDateTime dataInici;

    @Column(name = "data_fi")
    private LocalDateTime dataFi;

    @Column(name = "cost", columnDefinition = "DECIMAL(10,2)")
    private Double cost;

    @Column(name = "estat", nullable = false, length = 20)
    private String estat; 

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(name = "foto_desperfecte", columnDefinition = "LONGBLOB")
    private byte[] foto;

    public Incidencia() {}
    
    // Esto convierte los bytes de la foto en un String que el navegador entiende
    public String getBase64Foto() {
        if (this.foto == null || this.foto.length == 0) return null;
        return Base64.getEncoder().encodeToString(this.foto);
    }

    // Getters y Setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDescripcio() { return descripcio; }
    public void setDescripcio(String descripcio) { this.descripcio = descripcio; }

    public LocalDateTime getDataInici() { return dataInici; }
    public void setDataInici(LocalDateTime dataInici) { this.dataInici = dataInici; }

    public LocalDateTime getDataFi() { return dataFi; }
    public void setDataFi(LocalDateTime dataFi) { this.dataFi = dataFi; }

    public Double getCost() { return cost; }
    public void setCost(Double cost) { this.cost = cost; }

    public String getEstat() { return estat; }
    public void setEstat(String estat) { this.estat = estat; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    public byte[] getFoto() { return foto; }
    public void setFoto(byte[] foto) { this.foto = foto; }
}
