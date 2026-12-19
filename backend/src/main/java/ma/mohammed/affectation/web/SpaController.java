package ma.mohammed.affectation.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Renvoie index.html pour les routes Angular (rechargement de page sur /chauffeurs, etc.). */
@Controller
public class SpaController {
    @GetMapping({"/voitures", "/chauffeurs", "/personnel", "/back-office", "/affectations/**"})
    public String forward() { return "forward:/index.html"; }
}
