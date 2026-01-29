package cat.copernic.demo.service;

import cat.copernic.demo.entities.Agent;
import cat.copernic.demo.entities.Usuari;
import cat.copernic.demo.entities.Usuari.Rol;
import cat.copernic.demo.repository.UsuariRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UsuariService {

    private final UsuariRepository usuariRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor
    public UsuariService(UsuariRepository usuariRepository, PasswordEncoder passwordEncoder) {
        this.usuariRepository = usuariRepository;
        this.passwordEncoder = passwordEncoder;
    }

    //----------------------------------- MÈTODES PRIVATS -----------------------------------
    /**
     * Codifica la contrasenya de l'usuari amb BCrypt si no està codificada.
     * @param usuari Usuari a processar
     */
    private void encodePassword(Usuari usuari) {
        if (usuari.getPassword() != null && !usuari.getPassword().startsWith("$2a$")) {
            usuari.setPassword(passwordEncoder.encode(usuari.getPassword()));
        }
    }


    //----------------------------------- SEGURETAT: OBTENIR USUARI ACTUAL -----------------------------------
    public Usuari getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // Busco per email ja que és el que Spring Security posa al 'name' del Principal
        return usuariRepository.findByEmail(auth.getName()).orElse(null);
    }

    // --- SEGURETAT: FILTRAR LLISTA D'AGENTS ---
    public List<Agent> filtrarAgentsPerRol(List<Agent> totsElsAgents) {
        Usuari actual = getCurrentUser();
        if (actual == null) return List.of();

        // Si soc ADMIN, ho veig tot
        if (actual.getRol() == Rol.ADMIN) {
            return totsElsAgents;
        }
        
        // Si soc AGENT, només em veig a mi mateix
        return totsElsAgents.stream()
                .filter(a -> a.getDni().equals(actual.getDni()))
                .toList();
    }

    

    //----------------------------------- REGISTRE / GUARDAR -----------------------------------
    /**
     * Registra un nou usuari amb comprovació de duplicats.
     * @param usuari Usuari a registrar
     * @return Usuari registrat
     * @throws Exception Si DNI, email o targeta ja existeixen
     */
    public Usuari registrarUsuari(Usuari usuari) throws Exception {

        //------ VALIDACIÓ DE DUPLICATS ------
        if (existsById(usuari.getDni())) {
            throw new Exception("Aquest DNI ja està registrat");
        }
        if (existsByEmail(usuari.getEmail())) {
            throw new Exception("Aquest email ja està registrat");
        }
        if (usuari.getNumeroTargetaCredit() != null && existsByNumeroTargetaCredit(usuari.getNumeroTargetaCredit())) {
            throw new Exception("Aquest número de targeta ja està en ús");
        }
        if (usuari.getTelefon() != null && existsByTelefon(usuari.getTelefon())) {
            throw new Exception("Aquest telèfon ja està en ús");
        }

        //------ CODIFICACIÓ DE LA CONTRASENYA ------
        encodePassword(usuari);

        //------ ASSIGNACIÓ DEL ROL PER DEFECTE ------
        if (usuari.getRol() == null) {
            usuari.setRol(Rol.NO_REGISTRAT);
        }

        //------ GUARDAR A LA BASE DE DADES ------
        return usuariRepository.save(usuari);
    }

    /**
     * Guardar o actualitzar un usuari (sense comprovació de duplicats).
     */
    public Usuari save(Usuari usuari) {
        encodePassword(usuari);
        return usuariRepository.save(usuari);
    }


    //----------------------------------- CERCA PER CAMP -----------------------------------
    public Optional<Usuari> findById(String dni) {
        return usuariRepository.findByDni(dni);
    }

    public Optional<Usuari> findByEmail(String email) {
        return usuariRepository.findByEmail(email);
    }

    public Optional<Usuari> findByNumeroTargetaCredit(String numeroTargetaCredit) {
        return usuariRepository.findByNumeroTargetaCredit(numeroTargetaCredit);
    }

    public Optional<Usuari> findByTelefon(String telefon) {
        return usuariRepository.findByTelefon(telefon);
    }


    //----------------------------------- EXISTEIX PER CAMP -----------------------------------
    public boolean existsById(String dni) {
        return usuariRepository.existsByDni(dni);
    }

    public boolean existsByEmail(String email) {
        return usuariRepository.existsByEmail(email);
    }

    public boolean existsByNumeroTargetaCredit(String numeroTargetaCredit) {
        return usuariRepository.findByNumeroTargetaCredit(numeroTargetaCredit).isPresent();
    }

    public boolean existsByTelefon(String telefon) {
        return usuariRepository.findByTelefon(telefon).isPresent();
    }


    //----------------------------------- CLIENTS / FILTRES -----------------------------------
    /**
     * Retorna tots els usuaris amb rol NO_REGISTRAT o CLIENT.
     */
    public List<Usuari> findAllClients() {
        return usuariRepository.findByRolIn(Arrays.asList(Rol.NO_REGISTRAT, Rol.CLIENT));
    }

    /**
     * Cerca usuaris amb filtres opcionals: nom, email, telèfon.
     * Els valors buits o invàlids es consideren null.
     */
    public List<Usuari> buscarUsuarisFiltres(String nom, String email, String telefon) {

        // Validació de format
        if (nom != null && !nom.isBlank() && !nom.matches("^[A-Za-zÀ-ÿ\\s'-]{2,50}$")) {
            throw new IllegalArgumentException("Format de nom incorrecte");
        }
        if (email != null && !email.isBlank() && !email.matches("^[a-zA-Z0-9._%+-]*@[a-zA-Z0-9.-]*\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Format email incorrecte");
        }
        if (telefon != null && !telefon.isBlank() && !telefon.matches("^[0-9]{9}$")) {
            throw new IllegalArgumentException("Format telèfon incorrecte");
        }

        // Convertir strings buits a null per a la query
        if (nom != null && nom.isBlank()) nom = null;
        if (email != null && email.isBlank()) email = null;
        if (telefon != null && telefon.isBlank()) telefon = null;

        return usuariRepository.buscarClientsFiltres(nom, email, telefon);
    }

    
    //----------------------------------- ALTRES MÈTODES -----------------------------------
    public List<Usuari> findAll() {
        return usuariRepository.findAll();
    }

    public void delete(String dni) {
        usuariRepository.deleteById(dni);
    }
}