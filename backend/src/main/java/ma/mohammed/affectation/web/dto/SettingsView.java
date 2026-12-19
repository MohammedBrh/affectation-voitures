package ma.mohammed.affectation.web.dto;

import ma.mohammed.affectation.domain.AppSettings;
import ma.mohammed.affectation.domain.NotificationChannel;
import ma.mohammed.affectation.domain.NotificationProvider;

/** Configuration renvoyée au navigateur : les secrets ne sont jamais renvoyés, seulement « défini / non défini ». */
public class SettingsView {
    public String companyName;
    public String countryCode;
    public String driverTemplate;
    public String personTemplate;
    public boolean notifyDriverOnAssign;
    public boolean notifyDriverOnUpdate;
    public NotificationProvider provider;
    public NotificationChannel channel;
    public String twilioAccountSid;
    public boolean twilioAuthTokenSet;
    public String twilioFrom;
    public String httpUrl;
    public String httpMethod;
    public String httpContentType;
    public String httpBody;
    public boolean httpAuthHeaderSet;

    public static SettingsView of(AppSettings s) {
        SettingsView v = new SettingsView();
        v.companyName = s.getCompanyName();
        v.countryCode = s.getCountryCode();
        v.driverTemplate = s.getDriverTemplate();
        v.personTemplate = s.getPersonTemplate();
        v.notifyDriverOnAssign = s.isNotifyDriverOnAssign();
        v.notifyDriverOnUpdate = s.isNotifyDriverOnUpdate();
        v.provider = s.getProvider();
        v.channel = s.getChannel();
        v.twilioAccountSid = s.getTwilioAccountSid();
        v.twilioAuthTokenSet = s.getTwilioAuthToken() != null && !s.getTwilioAuthToken().isEmpty();
        v.twilioFrom = s.getTwilioFrom();
        v.httpUrl = s.getHttpUrl();
        v.httpMethod = s.getHttpMethod();
        v.httpContentType = s.getHttpContentType();
        v.httpBody = s.getHttpBody();
        v.httpAuthHeaderSet = s.getHttpAuthHeader() != null && !s.getHttpAuthHeader().isEmpty();
        return v;
    }
}
