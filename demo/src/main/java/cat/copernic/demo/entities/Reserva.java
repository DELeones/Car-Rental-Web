package cat.copernic.demo.entities;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "reserves")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate dataInici;

    @Column(nullable = false)
    private LocalDate dataFi;

    @Column(nullable = false)
    private double importPagat;

    @Column(nullable = false)
    private double fiança;

    @Column
    private boolean anulada = false;  // canviat

    @Column 
    private String descripcioReserva;
    

    /* ==== RELACIONS ====*/

    @ManyToOne(optional = true)
    @JoinColumn(name = "matricula",nullable = false)
    private Vehicle vehicle;

    @ManyToOne(optional = true)
    @JoinColumn(name = "dni", nullable = false)
    private Client client;



    /* ==== CONSTRUCTORS, GETTERS, SETTERS ==== */
    public Reserva() {}
    public Reserva(Client ClientReservant, Vehicle vehicleReservat, LocalDate dataInici, 
        LocalDate dataFi, double importPagat, double fiança, boolean anulada,String descripcioReserva) {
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