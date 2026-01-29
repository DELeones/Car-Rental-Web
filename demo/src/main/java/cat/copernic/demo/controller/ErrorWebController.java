package cat.copernic.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping; 

@Controller
public class ErrorWebController {

    @GetMapping("/error-403")
    public String accessDenied() {
        
        return "error/403"; // Retorna la vista per a l'error 403
    }
}