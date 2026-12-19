package ma.mohammed.affectation.web.dto;

import ma.mohammed.affectation.domain.NotificationChannel;
import ma.mohammed.affectation.domain.NotificationProvider;

import javax.validation.constraints.Size;

/** Formulaire du back-office. Les secrets vides ne remplacent pas ceux déjà enregistrés. */
public class SettingsForm {
    @Size(max = 100) private String companyName;
    @Size(max = 5) private String countryCode;
    @Size(max = 1000) private String driverTemplate;
    @Size(max = 1000) private String personTemplate;
    private boolean notifyDriverOnAssign;
    private boolean notifyDriverOnUpdate;
    private NotificationProvider provider;
    private NotificationChannel channel;
    @Size(max = 64) private String twilioAccountSid;
    @Size(max = 128) private String twilioAuthToken;
    private boolean clearTwilioAuthToken;
    @Size(max = 40) private String twilioFrom;
    @Size(max = 500) private String httpUrl;
    private String httpMethod;
    @Size(max = 100) private String httpContentType;
    @Size(max = 1000) private String httpBody;
    @Size(max = 300) private String httpAuthHeader;
    private boolean clearHttpAuthHeader;

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String v) { companyName = v; }
    public String getCountryCode() { return countryCode; }
    public void setCountryCode(String v) { countryCode = v; }
    public String getDriverTemplate() { return driverTemplate; }
    public void setDriverTemplate(String v) { driverTemplate = v; }
    public String getPersonTemplate() { return personTemplate; }
    public void setPersonTemplate(String v) { personTemplate = v; }
    public boolean isNotifyDriverOnAssign() { return notifyDriverOnAssign; }
    public void setNotifyDriverOnAssign(boolean v) { notifyDriverOnAssign = v; }
    public boolean isNotifyDriverOnUpdate() { return notifyDriverOnUpdate; }
    public void setNotifyDriverOnUpdate(boolean v) { notifyDriverOnUpdate = v; }
    public NotificationProvider getProvider() { return provider; }
    public void setProvider(NotificationProvider v) { provider = v; }
    public NotificationChannel getChannel() { return channel; }
    public void setChannel(NotificationChannel v) { channel = v; }
    public String getTwilioAccountSid() { return twilioAccountSid; }
    public void setTwilioAccountSid(String v) { twilioAccountSid = v; }
    public String getTwilioAuthToken() { return twilioAuthToken; }
    public void setTwilioAuthToken(String v) { twilioAuthToken = v; }
    public boolean isClearTwilioAuthToken() { return clearTwilioAuthToken; }
    public void setClearTwilioAuthToken(boolean v) { clearTwilioAuthToken = v; }
    public String getTwilioFrom() { return twilioFrom; }
    public void setTwilioFrom(String v) { twilioFrom = v; }
    public String getHttpUrl() { return httpUrl; }
    public void setHttpUrl(String v) { httpUrl = v; }
    public String getHttpMethod() { return httpMethod; }
    public void setHttpMethod(String v) { httpMethod = v; }
    public String getHttpContentType() { return httpContentType; }
    public void setHttpContentType(String v) { httpContentType = v; }
    public String getHttpBody() { return httpBody; }
    public void setHttpBody(String v) { httpBody = v; }
    public String getHttpAuthHeader() { return httpAuthHeader; }
    public void setHttpAuthHeader(String v) { httpAuthHeader = v; }
    public boolean isClearHttpAuthHeader() { return clearHttpAuthHeader; }
    public void setClearHttpAuthHeader(boolean v) { clearHttpAuthHeader = v; }
}
