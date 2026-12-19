package ma.mohammed.affectation.notify;

/** Normalisation des numéros au format international (ex. 0612345678 → 212612345678). */
public final class PhoneNumbers {
    private PhoneNumbers() {}

    /** Chiffres seuls, avec indicatif pays, sans « + ». Renvoie null si vide. */
    public static String international(String raw, String countryCode) {
        if (raw == null) return null;
        String digits = raw.replaceAll("[^0-9+]", "");
        if (digits.isEmpty()) return null;
        String cc = countryCode == null ? "" : countryCode.replaceAll("[^0-9]", "");
        if (digits.startsWith("+")) return digits.substring(1).replace("+", "");
        digits = digits.replace("+", "");
        if (digits.startsWith("00")) return digits.substring(2);
        if (digits.startsWith("0") && !cc.isEmpty()) return cc + digits.substring(1);
        if (!cc.isEmpty() && digits.length() <= 9) return cc + digits;
        return digits;
    }

    /** Format E.164 avec « + », attendu par la plupart des fournisseurs. */
    public static String e164(String raw, String countryCode) {
        String n = international(raw, countryCode);
        return n == null ? null : "+" + n;
    }
}
