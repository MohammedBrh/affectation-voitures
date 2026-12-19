package ma.mohammed.affectation.service;

import ma.mohammed.affectation.domain.AppSettings;
import ma.mohammed.affectation.domain.AppSettingsRepository;
import ma.mohammed.affectation.web.dto.SettingsForm;
import ma.mohammed.affectation.web.dto.SettingsView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SettingsService {
    private final AppSettingsRepository repo;

    public SettingsService(AppSettingsRepository repo) { this.repo = repo; }

    @Transactional
    public AppSettings get() {
        return repo.findById(AppSettings.SINGLETON_ID).orElseGet(() -> repo.save(new AppSettings()));
    }

    @Transactional(readOnly = true)
    public SettingsView view() { return SettingsView.of(get()); }

    @Transactional
    public SettingsView update(SettingsForm f) {
        AppSettings s = get();
        s.setCompanyName(blankToNull(f.getCompanyName()));
        s.setCountryCode(f.getCountryCode() == null || f.getCountryCode().replaceAll("[^0-9]", "").isEmpty()
            ? "212" : f.getCountryCode().replaceAll("[^0-9]", ""));
        s.setDriverTemplate(isBlank(f.getDriverTemplate()) ? AppSettings.DEFAULT_DRIVER_TEMPLATE : f.getDriverTemplate());
        s.setPersonTemplate(isBlank(f.getPersonTemplate()) ? AppSettings.DEFAULT_PERSON_TEMPLATE : f.getPersonTemplate());
        s.setNotifyDriverOnAssign(f.isNotifyDriverOnAssign());
        s.setNotifyDriverOnUpdate(f.isNotifyDriverOnUpdate());
        if (f.getProvider() != null) s.setProvider(f.getProvider());
        if (f.getChannel() != null) s.setChannel(f.getChannel());
        s.setTwilioAccountSid(blankToNull(f.getTwilioAccountSid()));
        s.setTwilioFrom(blankToNull(f.getTwilioFrom()));
        s.setHttpUrl(blankToNull(f.getHttpUrl()));
        s.setHttpMethod("GET".equalsIgnoreCase(f.getHttpMethod()) ? "GET" : "POST");
        s.setHttpContentType(blankToNull(f.getHttpContentType()));
        s.setHttpBody(f.getHttpBody());
        // Secrets : un champ vide garde la valeur enregistrée ; « clear » l'efface.
        if (f.isClearTwilioAuthToken()) s.setTwilioAuthToken(null);
        else if (!isBlank(f.getTwilioAuthToken())) s.setTwilioAuthToken(f.getTwilioAuthToken().trim());
        if (f.isClearHttpAuthHeader()) s.setHttpAuthHeader(null);
        else if (!isBlank(f.getHttpAuthHeader())) s.setHttpAuthHeader(f.getHttpAuthHeader().trim());
        return SettingsView.of(repo.save(s));
    }

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private static String blankToNull(String s) { return isBlank(s) ? null : s.trim(); }
}
