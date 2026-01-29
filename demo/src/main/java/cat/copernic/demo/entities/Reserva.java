package cat.copernic.demo.entities;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entitat que representa una reserva de vehicle dins el sistema.
 * Conté la informació sobre les dates, el cost, el client i el vehicle associat.
 */
@Entity
@Table(name = "reserves")
public class Reserva {

    /** Identificador únic de la reserva a la base de dades. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Data d'inici del període de lloguer. */
    @Column(nullable = false)
    private LocalDate dataInici;

    /** Data de finalització del període de lloguer. */
    @Column(nullable = false)
    private LocalDate dataFi;

    /** Import total que el client ha pagat per la reserva. */
    @Column(nullable = false)
    private double importPagat;

    /** Quantitat dipositada en concepte de fiança. */
    @Column(nullable = false)
    private double fiança;

    /** Indica si la reserva ha estat cancel·lada. */
    @Column
    private boolean anulada = false;

    /** Comentaris o detalls addicionals sobre la reserva. */
    @Column 
    private String descripcioReserva;
    
    /* ==== RELACIONS ====*/

    /** Vehicle que ha estat reservat. */
    @ManyToOne(optional = true)
    @JoinColumn(name = "matricula", nullable = false)
    private Vehicle vehicle;

    /** Client que ha realitzat la reserva. */
    @ManyToOne(optional = true)
    @JoinColumn(name = "dni", nullable = false)
    private Client client;

    /**
     * Constructor buit necessari per a JPA.
     */
    public Reserva() {}

    /**
     * Constructor amb tots els paràmetres per crear una instància completa de Reserva.
     * 
     * @param ClientReservant El client que fa la reserva.
     * @param vehicleReservat El vehicle seleccionat.
     * @param dataInici Data de recollida.
     * @param dataFi Data de devolució.
     * @param importPagat Preu total del lloguer.
     * @param fiança Import de la garantia.
     * @param anulada Estat de la reserva.
     * @param descripcioReserva Notes addicionals.
     */
    public Reserva(Client ClientReservant, Vehicle vehicleReservat, LocalDate dataInici, 
        LocalDate dataFi, double importPagat, double fiança, boolean anulada, String descripcioReserva) {
        this.client = ClientReservant;
        this.vehicle = vehicleReservat;
        this.dataInici = dataInici;
        this.dataFi = dataFi;
        this.importPagat = importPagat;
        this.fiança = fiança;
        this.anulada = anulada;
        this.descripcioReserva = descripcioReserva;
    }

    // Getters i Setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Client getClient() { return client; }
    public void setClient(Client ClientReservant) { this.client = ClientReservant; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicleReservat) { this.vehicle = vehicleReservat; }

    public LocalDate getDataInici() { return dataInici; }
    public void setDataInici(LocalDate dataInici) { this.dataInici = dataInici; }

    public LocalDate getDataFi() { return dataFi; }
    public void setDataFi(LocalDate dataFi) { this.dataFi = dataFi; }

    public double getImportPagat() { return importPagat; }
    public void setImportPagat(double importPagat) { this.importPagat = importPagat; }

    public double getFiança() { return fiança; }
    public void setFiança(double fiança) { this.fiança = fiança; }

    public boolean isAnulada() { return anulada; }
    public void setAnulada(boolean anulada) { this.anulada = anulada; }

    public String getDescripcioReserva() { return descripcioReserva; }
    public void setDescripcioReserva(String descripcioReserva) { this.descripcioReserva = descripcioReserva; }

}