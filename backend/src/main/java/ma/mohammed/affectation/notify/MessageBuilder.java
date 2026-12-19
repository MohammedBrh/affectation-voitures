package ma.mohammed.affectation.notify;

import ma.mohammed.affectation.domain.Assignment;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Remplit un modèle de message avec les données d'une affectation.
 * Variables : {personne} {telephone_personne} {chauffeur} {telephone_chauffeur}
 * {vehicule} {immatriculation} {date} {heure} {depart} {destination} {note} {societe}
 */
public final class MessageBuilder {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH'h'mm");

    private MessageBuilder() {}

    public static Map<String, String> variables(Assignment a, String companyName) {
        Map<String, String> v = new LinkedHashMap<>();
        v.put("personne", nz(a.personName()));
        v.put("telephone_personne", nz(a.personPhone()));
        v.put("chauffeur", a.getDriver() == null ? "" : nz(a.getDriver().getName()));
        v.put("telephone_chauffeur", a.getDriver() == null ? "" : nz(a.getDriver().getPhone()));
        v.put("vehicule", a.getVehicle() == null ? "" : a.getVehicle().label());
        v.put("immatriculation", a.getVehicle() == null ? "" : nz(a.getVehicle().getPlate()));
        v.put("date", a.getDate() == null ? "" : a.getDate().format(DATE));
        v.put("heure", a.getTime() == null ? "-" : a.getTime().format(TIME));
        v.put("depart", dash(a.getPickup()));
        v.put("destination", dash(a.getDestination()));
        v.put("note", a.getNotes() == null || a.getNotes().trim().isEmpty() ? "" : "Note : " + a.getNotes().trim());
        v.put("societe", nz(companyName));
        return v;
    }

    public static String render(String template, Map<String, String> vars) {
        String out = template == null ? "" : template;
        for (Map.Entry<String, String> e : vars.entrySet()) {
            out = out.replace("{" + e.getKey() + "}", e.getValue());
        }
        return out.replaceAll("[ \\t]{2,}", " ").trim();
    }

    private static String nz(String s) { return s == null ? "" : s.trim(); }
    private static String dash(String s) { return s == null || s.trim().isEmpty() ? "-" : s.trim(); }
}
