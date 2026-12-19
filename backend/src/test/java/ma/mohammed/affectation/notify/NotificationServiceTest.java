package ma.mohammed.affectation.notify;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import ma.mohammed.affectation.domain.AppSettings;
import ma.mohammed.affectation.domain.NotificationChannel;
import ma.mohammed.affectation.domain.NotificationProvider;
import ma.mohammed.affectation.domain.NotificationStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Teste les fournisseurs contre un faux serveur local : aucun vrai message n'est envoyé. */
class NotificationServiceTest {
    private HttpServer server;
    private final List<String> requests = new ArrayList<>();
    private int status = 201;

    @BeforeEach
    void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", ex -> {
            String body = read(ex.getRequestBody());
            requests.add(ex.getRequestMethod() + " " + ex.getRequestURI() + " | " + ex.getRequestHeaders().getFirst("Authorization") + " | " + body);
            byte[] out = "{\"ok\":true}".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(status, out.length);
            ex.getResponseBody().write(out);
            ex.close();
        });
        server.start();
    }

    @AfterEach
    void stop() { server.stop(0); }

    private String base() { return "http://127.0.0.1:" + server.getAddress().getPort(); }

    private NotificationService service() {
        return new NotificationService(new RestTemplateBuilder(), new ObjectMapper(), base(), "", "");
    }

    @Test
    void logModeSendsNothing() {
        AppSettings s = new AppSettings();
        SendResult r = service().send(s, "0612345678", "Bonjour");
        assertEquals(NotificationStatus.SIMULEE, r.getStatus());
        assertTrue(requests.isEmpty());
    }

    @Test
    void twilioWhatsappUsesPrefixedNumbers() throws Exception {
        AppSettings s = new AppSettings();
        s.setProvider(NotificationProvider.TWILIO);
        s.setChannel(NotificationChannel.WHATSAPP);
        s.setTwilioAccountSid("AC123");
        s.setTwilioAuthToken("tok");
        s.setTwilioFrom("+14155238886");
        SendResult r = service().send(s, "06 12 34 56 78", "Bonjour é");
        assertEquals(NotificationStatus.ENVOYEE, r.getStatus(), r.getInfo());
        String req = URLDecoder.decode(requests.get(0), "UTF-8");
        assertTrue(req.startsWith("POST /2010-04-01/Accounts/AC123/Messages.json"), req);
        assertTrue(req.contains("To=whatsapp:+212612345678"), req);
        assertTrue(req.contains("From=whatsapp:+14155238886"), req);
        assertTrue(req.contains("Basic "), req);
    }

    @Test
    void httpGatewayPostsJson() {
        AppSettings s = new AppSettings();
        s.setProvider(NotificationProvider.HTTP);
        s.setHttpUrl(base() + "/send");
        s.setHttpAuthHeader("Bearer abc");
        SendResult r = service().send(s, "0612345678", "Ligne \"1\"");
        assertEquals(NotificationStatus.ENVOYEE, r.getStatus(), r.getInfo());
        assertEquals("POST /send | Bearer abc | {\"to\":\"+212612345678\",\"message\":\"Ligne \\\"1\\\"\"}", requests.get(0));
    }

    @Test
    void httpGatewayGetFillsUrl() {
        AppSettings s = new AppSettings();
        s.setProvider(NotificationProvider.HTTP);
        s.setHttpMethod("GET");
        s.setHttpUrl(base() + "/sms?num={to_digits}&txt={message}");
        SendResult r = service().send(s, "0612345678", "Salut à toi");
        assertEquals(NotificationStatus.ENVOYEE, r.getStatus(), r.getInfo());
        assertTrue(requests.get(0).startsWith("GET /sms?num=212612345678&txt=Salut%20%C3%A0%20toi"), requests.get(0));
    }

    @Test
    void providerErrorIsReportedNotThrown() {
        status = 401;
        AppSettings s = new AppSettings();
        s.setProvider(NotificationProvider.HTTP);
        s.setHttpUrl(base() + "/send");
        SendResult r = service().send(s, "0612345678", "x");
        assertEquals(NotificationStatus.ECHEC, r.getStatus());
        assertTrue(r.getInfo().contains("401"), r.getInfo());
    }

    @Test
    void missingTwilioConfigFails() {
        AppSettings s = new AppSettings();
        s.setProvider(NotificationProvider.TWILIO);
        assertEquals(NotificationStatus.ECHEC, service().send(s, "0612345678", "x").getStatus());
    }

    private static String read(InputStream in) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
