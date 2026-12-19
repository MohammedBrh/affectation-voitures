/** Liens « cliquer pour contacter » : ils ouvrent WhatsApp, l'appli SMS ou le téléphone de l'appareil, sans API payante. */

export function whatsappLink(intl: string | null, text: string): string | null {
  return intl ? `https://wa.me/${intl}?text=${encodeURIComponent(text)}` : null;
}

/** « ?&body= » fonctionne à la fois sur Android et sur iPhone. */
export function smsLink(intl: string | null, text: string): string | null {
  return intl ? `sms:+${intl}?&body=${encodeURIComponent(text)}` : null;
}

export function telLink(intl: string | null): string | null {
  return intl ? `tel:+${intl}` : null;
}

/** Numéro local saisi (06..., +212..., 00212...) vers chiffres internationaux, pour les listes. */
export function toIntl(raw: string | null | undefined, countryCode = '212'): string | null {
  if (!raw) return null;
  let d = raw.replace(/[^0-9+]/g, '');
  if (!d) return null;
  if (d.startsWith('+')) return d.slice(1).replace(/\+/g, '');
  d = d.replace(/\+/g, '');
  if (d.startsWith('00')) return d.slice(2);
  if (d.startsWith('0')) return countryCode + d.slice(1);
  if (d.length <= 9) return countryCode + d;
  return d;
}

export function todayIso(): string {
  const d = new Date();
  return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
}

export function addDays(iso: string, days: number): string {
  const d = new Date(iso + 'T12:00:00');
  d.setDate(d.getDate() + days);
  return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
}
