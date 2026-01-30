package cat.copernic.demo.controller;

import cat.copernic.demo.repository.DocumentacioIncidenciaRepositoryNoSQL;
import cat.copernic.demo.service.IncidenciaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/arxiu")
public class DocumentacioIncidenciaNoSQLController {

    private final DocumentacioIncidenciaRepositoryNoSQL documentacioRepo;
    private final IncidenciaService incidenciaService;

    public DocumentacioIncidenciaNoSQLController(DocumentacioIncidenciaRepositoryNoSQL documentacioRepo, 
                                               IncidenciaService incidenciaService) {
        this.documentacioRepo = documentacioRepo;
        this.incidenciaService = incidenciaService;
    }

    @PostMapping("/archivar")
    public String archivar(@RequestParam Long id) {
        incidenciaService.archivarIncidencia(id); 
        return "redirect:/arxiu/llistar";
    }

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
