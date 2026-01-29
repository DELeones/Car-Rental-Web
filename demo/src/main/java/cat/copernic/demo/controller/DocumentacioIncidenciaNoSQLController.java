package cat.copernic.demo.controller;

import cat.copernic.demo.repository.DocumentacioIncidenciaRepositoryNoSQL;
import cat.copernic.demo.service.IncidenciaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Controlador per gestionar l'arxiu històric d'incidències en la base de dades NoSQL (MongoDB).
 * Permet realitzar el procés d'arxivament i la visualització dels registres històrics.
 */
@Controller
@RequestMapping("/arxiu")
public class DocumentacioIncidenciaNoSQLController {

    private final DocumentacioIncidenciaRepositoryNoSQL documentacioRepo;
    private final IncidenciaService incidenciaService;

    /**
     * Constructor per a la injecció dels repositoris i serveis de l'arxiu.
     * 
     * @param documentacioRepo  repositori NoSQL per a l'arxiu
     * @param incidenciaService servei per gestionar la lògica de les incidències
     */
    public DocumentacioIncidenciaNoSQLController(DocumentacioIncidenciaRepositoryNoSQL documentacioRepo, 
                                               IncidenciaService incidenciaService) {
        this.documentacioRepo = documentacioRepo;
        this.incidenciaService = incidenciaService;
    }

    /**
     * Processa la petició per moure una incidència de la base de dades activa (SQL)
     * a l'arxiu històric (NoSQL).
     * 
     * @param id identificador de la incidència SQL que es vol arxivar
     * @return redirecció a la llista de l'arxiu
     */
    @PostMapping("/archivar")
    public String archivar(@RequestParam Long id) {
        incidenciaService.archivarIncidencia(id); 
        return "redirect:/arxiu/llistar";
    }

    /**
     * Recupera totes les incidències arxivades a MongoDB i les mostra a la vista.
     * 
     * @param model model de la vista per passar la llista d'arxius
     * @return el nom de la plantilla de la vista de l'arxiu
     */
    @GetMapping("/llistar")
    public String llistarArxius(Model model) {
        try {
            model.addAttribute("arxius", documentacioRepo.findAll());
        } catch (Exception e) {
            model.addAttribute("arxius", List.of());
        }
        return "Incidencies/arxius";
    }
}
