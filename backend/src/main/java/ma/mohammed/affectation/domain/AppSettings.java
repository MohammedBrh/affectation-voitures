package ma.mohammed.affectation.domain;

import javax.persistence.*;

/** Configuration du back-office (une seule ligne, id = 1). */
@Entity
@Table(name = "app_settings")
public class AppSettings {
    public static final long SINGLETON_ID = 1L;

    public static final String DEFAULT_DRIVER_TEMPLATE =
        "Bonjour {chauffeur}, nouvelle affectation le {date} à {heure} : {personne} ({telephone_personne}). "
        + "Voiture : {vehicule}. Départ : {depart}. Destination : {destination}. {note}";
    public static final String DEFAULT_PERSON_TEMPLATE =
        "Bonjour {personne}, votre voiture du {date} à {heure} : {vehicule}, chauffeur {chauffeur} ({telephone_chauffeur}). "
        + "Départ : {depart}. Destination : {destination}. {note}";

    @Id
    private Long id = SINGLETON_ID;

    @Column(length = 100) private String companyName;

    /** Indicatif pays ajouté aux numéros locaux (06..., 07...). */
    @Column(length = 5) private String countryCode = "212";

    @Column(length = 1000) private String driverTemplate = DEFAULT_DRIVER_TEMPLATE;
    @Column(length = 1000) private String personTemplate = DEFAULT_PERSON_TEMPLATE;

    // --- notification automatique du chauffeur ---
    @Column(nullable = false) private boolean notifyDriverOnAssign = false;
    /** Notifier aussi le chauffeur quand une affectation est modifiée. */
    @Column(nullable = false) private boolean notifyDriverOnUpdate = false;

    @Enumerated(EnumType.STRING) @Column(length = 10)
    private NotificationProvider provider = NotificationProvider.LOG;
    @Enumerated(EnumType.STRING) @Column(length = 10)
    private NotificationChannel channel = NotificationChannel.SMS;

    // Twilio
    @Column(length = 64) private String twilioAccountSid;
    @Column(length = 128) private String twilioAuthToken;
    @Column(length = 40) private String twilioFrom;

    // Passerelle HTTP générique
    @Column(length = 500) private String httpUrl;
    @Column(length = 6) private String httpMethod = "POST";
    @Column(length = 100) private String httpContentType = "application/json";
    @Column(length = 1000) private String httpBody = "{\"to\":\"{to}\",\"message\":\"{message}\"}";
    @Column(length = 300) private String httpAuthHeader;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getCountryCode() { return countryCode; }
    public void setCountryCode(String countryCode) { this.countryCode = countryCode; }
    public String getDriverTemplate() { return driverTemplate; }
    public void setDriverTemplate(String driverTemplate) { this.driverTemplate = driverTemplate; }
    public String getPersonTemplate() { return personTemplate; }
    public void setPersonTemplate(String personTemplate) { this.personTemplate = personTemplate; }
    public boolean isNotifyDriverOnAssign() { return notifyDriverOnAssign; }
    public void setNotifyDriverOnAssign(boolean v) { this.notifyDriverOnAssign = v; }
    public boolean isNotifyDriverOnUpdate() { return notifyDriverOnUpdate; }
    public void setNotifyDriverOnUpdate(boolean v) { this.notifyDriverOnUpdate = v; }
    public NotificationProvider getProvider() { return provider; }
    public void setProvider(NotificationProvider provider) { this.provider = provider; }
    public NotificationChannel getChannel() { return channel; }
    public void setChannel(NotificationChannel channel) { this.channel = channel; }
    public String getTwilioAccountSid() { return twilioAccountSid; }
    public void setTwilioAccountSid(String v) { this.twilioAccountSid = v; }
    public String getTwilioAuthToken() { return twilioAuthToken; }
    public void setTwilioAuthToken(String v) { this.twilioAuthToken = v; }
    public String getTwilioFrom() { return twilioFrom; }
    public void setTwilioFrom(String v) { this.twilioFrom = v; }
    public String getHttpUrl() { return httpUrl; }
    public void setHttpUrl(String v) { this.httpUrl = v; }
    public String getHttpMethod() { return httpMethod; }
    public void setHttpMethod(String v) { this.httpMethod = v; }
    public String getHttpContentType() { return httpContentType; }
    public void setHttpContentType(String v) { this.httpContentType = v; }
    public String getHttpBody() { return httpBody; }
    public void setHttpBody(String v) { this.httpBody = v; }
    public String getHttpAuthHeader() { return httpAuthHeader; }
    public void setHttpAuthHeader(String v) { this.httpAuthHeader = v; }
}
