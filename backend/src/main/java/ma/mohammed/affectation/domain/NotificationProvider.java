package ma.mohammed.affectation.domain;

public enum NotificationProvider {
    /** Aucun envoi : le message est écrit dans les logs (par défaut). */
    LOG,
    /** API Twilio (SMS ou WhatsApp). */
    TWILIO,
    /** Passerelle SMS/WhatsApp générique appelée par une URL HTTP (opérateur local, etc.). */
    HTTP
}
