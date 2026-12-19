package ma.mohammed.affectation.notify;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.mohammed.affectation.domain.AppSettings;
import ma.mohammed.affectation.domain.NotificationChannel;
import ma.mohammed.affectation.domain.NotificationStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
import java.time.Duration;

/**
 * Envoi d'un SMS ou d'un message WhatsApp selon la configuration du back-office.
 * Par défaut (fournisseur LOG) rien ne part : le message est seulement écrit dans les logs.
 */
@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final RestTemplate http;
    private final ObjectMapper json;
    private final String twilioApiBase;
    private final String envTwilioToken;
    private final String envHttpAuthHeader;

    public NotificationService(RestTemplateBuilder builder, ObjectMapper json,
                               @Value("${app.notify.twilio-api-base:https://api.twilio.com}") String twilioApiBase,
                               @Value("${app.notify.twilio-auth-token:}") String envTwilioToken,
                               @Value("${app.notify.http-auth-header:}") String envHttpAuthHeader) {
        this.http = builder.setConnectTimeout(Duration.ofSeconds(5)).setReadTimeout(Duration.ofSeconds(15)).build();
        this.json = json;
        this.twilioApiBase = twilioApiBase;
        this.envTwilioToken = envTwilioToken;
        this.envHttpAuthHeader = envHttpAuthHeader;
    }

    public SendResult send(AppSettings s, String rawPhone, String message) {
        String to = PhoneNumbers.e164(rawPhone, s.getCountryCode());
        if (to == null) return new SendResult(NotificationStatus.ECHEC, "Numéro de téléphone manquant");
        NotificationChannel channel = s.getChannel() == null ? NotificationChannel.SMS : s.getChannel();
        try {
            switch (s.getProvider() == null ? ma.mohammed.affectation.domain.NotificationProvider.LOG : s.getProvider()) {
                case TWILIO:
                    return twilio(s, channel, to, message);
                case HTTP:
                    return httpGateway(s, channel, to, message);
                case LOG:
                default:
                    log.info("[SIMULATION {}] vers {} : {}", channel, to, message);
                    return new SendResult(NotificationStatus.SIMULEE, "Mode journal : message écrit dans les logs (" + channel + " vers " + to + ")");
            }
        } catch (HttpStatusCodeException e) {
            log.warn("Envoi {} vers {} refusé : {} {}", channel, to, e.getRawStatusCode(), e.getResponseBodyAsString());
            return new SendResult(NotificationStatus.ECHEC, "Refusé par le fournisseur (HTTP " + e.getRawStatusCode() + ") : " + e.getResponseBodyAsString());
        } catch (Exception e) {
            log.warn("Envoi {} vers {} impossible : {}", channel, to, e.toString());
            return new SendResult(NotificationStatus.ECHEC, "Envoi impossible : " + e.getMessage());
        }
    }

    private SendResult twilio(AppSettings s, NotificationChannel channel, String to, String message) {
        String sid = trim(s.getTwilioAccountSid());
        String token = notBlank(envTwilioToken) ? envTwilioToken : trim(s.getTwilioAuthToken());
        String from = trim(s.getTwilioFrom());
        if (!notBlank(sid) || !notBlank(token) || !notBlank(from)) {
            return new SendResult(NotificationStatus.ECHEC, "Twilio : SID, jeton ou expéditeur manquant dans le back-office");
        }
        boolean wa = channel == NotificationChannel.WHATSAPP;
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("To", wa ? "whatsapp:" + to : to);
        form.add("From", wa && !from.startsWith("whatsapp:") ? "whatsapp:" + from : from);
        form.add("Body", message);
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        h.setBasicAuth(sid, token);
        URI uri = URI.create(twilioApiBase + "/2010-04-01/Accounts/" + sid + "/Messages.json");
        ResponseEntity<String> r = http.exchange(uri, HttpMethod.POST, new HttpEntity<>(form, h), String.class);
        return new SendResult(NotificationStatus.ENVOYEE, "Twilio " + channel + " vers " + to + " (HTTP " + r.getStatusCodeValue() + ")");
    }

    private SendResult httpGateway(AppSettings s, NotificationChannel channel, String to, String message) throws Exception {
        String url = trim(s.getHttpUrl());
        if (!notBlank(url)) return new SendResult(NotificationStatus.ECHEC, "Passerelle HTTP : URL manquante dans le back-office");
        String toDigits = to.substring(1);
        String finalUrl = url.replace("{to}", enc(to)).replace("{to_digits}", enc(toDigits))
                             .replace("{message}", enc(message)).replace("{channel}", channel.name());
        HttpHeaders h = new HttpHeaders();
        String auth = notBlank(envHttpAuthHeader) ? envHttpAuthHeader : trim(s.getHttpAuthHeader());
        if (notBlank(auth)) h.set(HttpHeaders.AUTHORIZATION, auth);
        ResponseEntity<String> r;
        if ("GET".equalsIgnoreCase(s.getHttpMethod())) {
            r = http.exchange(URI.create(finalUrl), HttpMethod.GET, new HttpEntity<>(h), String.class);
        } else {
            String ct = notBlank(s.getHttpContentType()) ? s.getHttpContentType() : "application/json";
            boolean isJson = ct.toLowerCase().contains("json");
            String body = s.getHttpBody() == null ? "" : s.getHttpBody();
            body = body.replace("{to}", isJson ? jsonText(to) : enc(to))
                       .replace("{to_digits}", isJson ? jsonText(toDigits) : enc(toDigits))
                       .replace("{message}", isJson ? jsonText(message) : enc(message))
                       .replace("{channel}", channel.name());
            h.setContentType(MediaType.parseMediaType(ct));
            r = http.exchange(URI.create(finalUrl), HttpMethod.POST, new HttpEntity<>(body, h), String.class);
        }
        return new SendResult(NotificationStatus.ENVOYEE, "Passerelle HTTP " + channel + " vers " + to + " (HTTP " + r.getStatusCodeValue() + ")");
    }

    /** Texte échappé pour être placé entre guillemets dans un JSON. */
    private String jsonText(String s) throws Exception {
        String quoted = json.writeValueAsString(s);
        return quoted.substring(1, quoted.length() - 1);
    }

    private static String enc(String s) {
        try { return URLEncoder.encode(s, "UTF-8").replace("+", "%20"); }
        catch (UnsupportedEncodingException e) { throw new IllegalStateException(e); }
    }

    private static String trim(String s) { return s == null ? null : s.trim(); }
    private static boolean notBlank(String s) { return s != null && !s.trim().isEmpty(); }
}
