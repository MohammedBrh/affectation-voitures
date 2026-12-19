package ma.mohammed.affectation.web;

import ma.mohammed.affectation.notify.NotificationService;
import ma.mohammed.affectation.notify.SendResult;
import ma.mohammed.affectation.service.SettingsService;
import ma.mohammed.affectation.web.dto.SettingsForm;
import ma.mohammed.affectation.web.dto.SettingsView;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/** Back-office : configuration des messages et de la notification automatique. */
@RestController
@RequestMapping("/api/settings")
public class SettingsController {
    private final SettingsService settings;
    private final NotificationService notifier;

    public SettingsController(SettingsService settings, NotificationService notifier) {
        this.settings = settings;
        this.notifier = notifier;
    }

    @GetMapping public SettingsView get() { return settings.view(); }

    @PutMapping public SettingsView update(@Valid @RequestBody SettingsForm form) { return settings.update(form); }

    /** Envoie un message de test au numéro saisi, avec le fournisseur configuré. */
    @PostMapping("/test")
    public SendResult test(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String message = body.getOrDefault("message", "Message de test de l'application d'affectation des voitures.");
        return notifier.send(settings.get(), phone, message);
    }
}
