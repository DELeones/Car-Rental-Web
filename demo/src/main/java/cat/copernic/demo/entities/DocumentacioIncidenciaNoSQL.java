package cat.copernic.demo.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.Base64;

/**
 * Entitat que representa un document d'incidència dins de la col·lecció de MongoDB.
 * S'utilitza per a l'emmagatzematge històric de dades que ja no necessiten estar
 * a la base de dades relacional principal.
 */
@Document(collection = "arxiu_incidencies")
public class DocumentacioIncidenciaNoSQL {

    /** Identificador únic del document a MongoDB. */
    @Id
    private String id;
    
    /** Identificador original que tenia la incidència a la base de dades SQL. */
    private Long originalId;
    
    /** Matrícula del vehicle associat a la incidència. */
    private String matricula;
    
    /** Descripció del problema o desperfecte. */
    private String descripcio;
    
    /** Cost final de la incidència. */
    private Double cost;
    
    /** Data en què es va obrir la incidència originalment. */
    private LocalDateTime dataInici;
    
    /** Data en què es va tancar o arxivar la incidència. */
    private LocalDateTime dataFi;
    
    /** Imatge del desperfecte guardada en format binari. */
    private byte[] fotoDesperfecte;

    /** Constructor buit per defecte. */
    public DocumentacioIncidenciaNoSQL() {}

    /**
     * Mètode auxiliar per a Thymeleaf que converteix l'array de bytes de la foto
     * en una cadena Base64 per poder-la mostrar al navegador.
     * 
     * @return la cadena d'imatge en Base64 o null si no n'hi ha
     */
    public String getBase64Foto() {
        if (this.fotoDesperfecte == null || this.fotoDesperfecte.length == 0) return null;
        return Base64.getEncoder().encodeToString(this.fotoDesperfecte);
    }

    /** @return l'ID de MongoDB */
    public String getId() { return id; }
    /** @param id el nou ID de MongoDB */
    public void setId(String id) { this.id = id; }

    /** @return l'ID original de SQL */
    public Long getOriginalId() { return originalId; }
    /** @param originalId el nou ID original */
    public void setOriginalId(Long originalId) { this.originalId = originalId; }

    /** @return la matrícula del vehicle */
    public String getMatricula() { return matricula; }
    /** @param matricula la nova matrícula */
    public void setMatricula(String matricula) { this.matricula = matricula; }

    /** @return la descripció */
    public String getDescripcio() { return descripcio; }
    /** @param descripcio la nova descripció */
    public void setDescripcio(String descripcio) { this.descripcio = descripcio; }

    /** @return el cost */
    public Double getCost() { return cost; }
    /** @param cost el nou cost */
    public void setCost(Double cost) { this.cost = cost; }

    /** @return la data d'inici */
    public LocalDateTime getDataInici() { return dataInici; }
    /** @param dataInici la nova data d'inici */
    public void setDataInici(LocalDateTime dataInici) { this.dataInici = dataInici; }

    /** @return la data de finalització */
    public LocalDateTime getDataFi() { return dataFi; }
    /** @param dataFi la nova data de finalització */
    public void setDataFi(LocalDateTime dataFi) { this.dataFi = dataFi; }

    /** @return els bytes de la foto */
    public byte[] getFotoDesperfecte() { return fotoDesperfecte; }
    /** @param fotoDesperfecte els nous bytes de la foto */
    public void setFotoDesperfecte(byte[] fotoDesperfecte) { this.fotoDesperfecte = fotoDesperfecte; }
}
