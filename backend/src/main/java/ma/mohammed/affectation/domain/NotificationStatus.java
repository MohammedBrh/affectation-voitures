package ma.mohammed.affectation.domain;

/** Résultat de la notification automatique envoyée au chauffeur. */
public enum NotificationStatus {
    /** Notifications désactivées dans le back-office. */
    DESACTIVEE,
    /** Mode journal : message écrit dans les logs, rien n'est envoyé. */
    SIMULEE,
    ENVOYEE,
    ECHEC
}
