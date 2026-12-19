package ma.mohammed.affectation.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private JsonNode call(MockHttpServletRequestBuilder req, int expected) throws Exception {
        String body = mvc.perform(req.with(httpBasic("admin", "secret")).with(csrf()).contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().is(expected)).andReturn().getResponse().getContentAsString();
        return body.isEmpty() ? null : json.readTree(body);
    }

    @Test
    void requiresLogin() throws Exception {
        mvc.perform(get("/api/vehicles")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/vehicles").with(httpBasic("admin", "wrong"))).andExpect(status().isUnauthorized());
    }

    @Test
    void fullFlow() throws Exception {
        long car = call(post("/api/vehicles").content("{\"plate\":\"12345-a-6\",\"brand\":\"Dacia\",\"model\":\"Logan\",\"seats\":5}"), 201).get("id").asLong();
        call(post("/api/vehicles").content("{\"plate\":\"12345-A-6\"}"), 409);
        long driver = call(post("/api/drivers").content("{\"name\":\"Youssef\",\"phone\":\"0612345678\"}"), 201).get("id").asLong();
        long person = call(post("/api/persons").content("{\"name\":\"Salma\",\"phone\":\"0711223344\",\"department\":\"RH\"}"), 201).get("id").asLong();

        // Notifications activées en mode journal (aucun envoi réel).
        JsonNode s = call(get("/api/settings"), 200);
        assertFalse(s.get("notifyDriverOnAssign").asBoolean());
        call(put("/api/settings").content("{\"notifyDriverOnAssign\":true,\"provider\":\"LOG\",\"channel\":\"WHATSAPP\",\"countryCode\":\"212\","
            + "\"twilioAuthToken\":\"supersecret\"}"), 200);
        JsonNode s2 = call(get("/api/settings"), 200);
        assertTrue(s2.get("twilioAuthTokenSet").asBoolean());
        assertFalse(s2.toString().contains("supersecret"), "le secret ne doit jamais être renvoyé");

        String today = LocalDate.now().toString();
        JsonNode a = call(post("/api/assignments").content("{\"personId\":" + person + ",\"driverId\":" + driver + ",\"vehicleId\":" + car
            + ",\"date\":\"" + today + "\",\"time\":\"08:30\",\"pickup\":\"Siège\",\"destination\":\"Aéroport\"}"), 201);
        assertEquals("SIMULEE", a.get("notificationStatus").asText());
        assertEquals("212612345678", a.get("driverPhoneIntl").asText());
        assertEquals("212711223344", a.get("personPhoneIntl").asText());
        assertTrue(a.get("driverMessage").asText().contains("Salma"));
        assertTrue(a.get("personMessage").asText().contains("Youssef"));
        assertTrue(a.get("personMessage").asText().contains("08h30"));

        // Personne externe saisie librement, même chauffeur le même jour -> avertissement.
        JsonNode g = call(post("/api/assignments").content("{\"guestName\":\"M. Alami (client)\",\"guestPhone\":\"0600000000\",\"driverId\":" + driver
            + ",\"vehicleId\":" + car + ",\"date\":\"" + today + "\",\"time\":\"14:00\"}"), 201);
        assertTrue(g.get("guest").asBoolean());
        assertTrue(g.get("personExternal").asBoolean());
        assertEquals(2, g.get("warnings").size());

        // Personne externe enregistrée dans la liste.
        JsonNode saved = call(post("/api/assignments").content("{\"guestName\":\"Mme Bennani\",\"guestOrganisation\":\"Banque X\",\"saveGuest\":true,\"driverId\":" + driver
            + ",\"vehicleId\":" + car + ",\"date\":\"" + today + "\"}"), 201);
        assertFalse(saved.get("guest").asBoolean());
        assertTrue(saved.get("personExternal").asBoolean());

        call(post("/api/assignments").content("{\"driverId\":" + driver + ",\"vehicleId\":" + car + ",\"date\":\"" + today + "\"}"), 400);

        assertEquals(3, call(get("/api/assignments"), 200).size());
        assertEquals(3, call(get("/api/persons"), 200).size() + 1);

        call(patch("/api/assignments/" + a.get("id").asLong() + "/status").content("{\"status\":\"TERMINEE\"}"), 200);
        call(delete("/api/drivers/" + driver), 409);
        call(delete("/api/assignments/" + g.get("id").asLong()), 204);
        assertEquals(2, call(get("/api/assignments"), 200).size());

        // Notifications désactivées -> statut DESACTIVEE.
        call(put("/api/settings").content("{\"notifyDriverOnAssign\":false}"), 200);
        JsonNode off = call(post("/api/assignments").content("{\"personId\":" + person + ",\"driverId\":" + driver + ",\"vehicleId\":" + car
            + ",\"date\":\"" + today + "\"}"), 201);
        assertEquals("DESACTIVEE", off.get("notificationStatus").asText());
        // Le secret enregistré est conservé quand le champ est laissé vide.
        assertTrue(call(get("/api/settings"), 200).get("twilioAuthTokenSet").asBoolean());
    }

    @Test
    void csrfIsRequiredForWrites() throws Exception {
        mvc.perform(post("/api/drivers").with(httpBasic("admin", "secret")).contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"X\",\"phone\":\"0600000000\"}")).andExpect(status().isForbidden());
    }
}
