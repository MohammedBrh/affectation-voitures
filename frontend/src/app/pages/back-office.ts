import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { SendResult, Settings, SettingsForm } from '../core/models';
import { ToastService } from '../core/toast.service';

const VARIABLES = '{personne} {telephone_personne} {chauffeur} {telephone_chauffeur} {vehicule} {immatriculation} {date} {heure} {depart} {destination} {note} {societe}';

@Component({
  selector: 'app-back-office',
  imports: [FormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="page-head">
      <div><h1>Back-office</h1><p class="hint">Messages et notification automatique du chauffeur.</p></div>
    </div>

    @if (form(); as f) {
      <form (ngSubmit)="save()" class="bo">
        <section class="panel">
          <h2>Général</h2>
          <div class="row2">
            <label>Nom de la société <input name="companyName" [(ngModel)]="f.companyName" maxlength="100" /></label>
            <label>Indicatif pays par défaut <input name="countryCode" [(ngModel)]="f.countryCode" maxlength="5" placeholder="212" /></label>
          </div>
          <p class="hint">Les numéros saisis en local (06…, 07…) sont convertis avec cet indicatif pour WhatsApp, SMS et appels.</p>
        </section>

        <section class="panel">
          <h2>Notification automatique du chauffeur</h2>
          <label class="check"><input type="checkbox" name="notifyDriverOnAssign" [(ngModel)]="f.notifyDriverOnAssign" />
            Envoyer un message au chauffeur quand une personne lui est affectée</label>
          <label class="check"><input type="checkbox" name="notifyDriverOnUpdate" [(ngModel)]="f.notifyDriverOnUpdate" />
            Le prévenir aussi quand l'affectation est modifiée</label>

          <div class="row2">
            <label>Canal
              <select name="channel" [(ngModel)]="f.channel">
                <option value="SMS">SMS</option>
                <option value="WHATSAPP">WhatsApp</option>
              </select>
            </label>
            <label>Fournisseur
              <select name="provider" [(ngModel)]="f.provider">
                <option value="LOG">Journal seulement (aucun envoi, pour tester)</option>
                <option value="TWILIO">Twilio (SMS ou WhatsApp)</option>
                <option value="HTTP">Passerelle HTTP (opérateur SMS, autre API)</option>
              </select>
            </label>
          </div>

          @switch (f.provider) {
            @case ('LOG') {
              <p class="hint">Mode journal : le message est écrit dans les logs du serveur et rien n'est envoyé. Choisis Twilio ou une passerelle HTTP pour envoyer de vrais messages.</p>
            }
            @case ('TWILIO') {
              <div class="row2">
                <label>Account SID <input name="twilioAccountSid" [(ngModel)]="f.twilioAccountSid" maxlength="64" autocomplete="off" /></label>
                <label>Auth token
                  <input name="twilioAuthToken" type="password" [(ngModel)]="f.twilioAuthToken" maxlength="128" autocomplete="new-password"
                         [placeholder]="current()?.twilioAuthTokenSet ? 'Déjà enregistré (laisser vide pour le garder)' : ''" />
                </label>
              </div>
              <label>Expéditeur (numéro Twilio{{ f.channel === 'WHATSAPP' ? ' WhatsApp' : '' }})
                <input name="twilioFrom" [(ngModel)]="f.twilioFrom" maxlength="40" placeholder="+1…" />
              </label>
              @if (current()?.twilioAuthTokenSet) {
                <label class="check"><input type="checkbox" name="clearTwilioAuthToken" [(ngModel)]="f.clearTwilioAuthToken" /> Effacer le jeton enregistré</label>
              }
              @if (f.channel === 'WHATSAPP') {
                <p class="hint">WhatsApp Business n'accepte un message libre que si le chauffeur a écrit au numéro dans les dernières 24 h ; sinon il faut un modèle approuvé chez Twilio.</p>
              }
            }
            @case ('HTTP') {
              <div class="row2">
                <label>Méthode
                  <select name="httpMethod" [(ngModel)]="f.httpMethod">
                    <option value="POST">POST</option>
                    <option value="GET">GET</option>
                  </select>
                </label>
                @if (f.httpMethod === 'POST') {
                  <label>Content-Type <input name="httpContentType" [(ngModel)]="f.httpContentType" maxlength="100" /></label>
                }
              </div>
              <label>URL <input name="httpUrl" [(ngModel)]="f.httpUrl" maxlength="500" placeholder="https://passerelle.exemple/api/send?to={to_digits}&text={message}" /></label>
              @if (f.httpMethod === 'POST') {
                <label>Corps de la requête <textarea name="httpBody" rows="3" [(ngModel)]="f.httpBody" maxlength="1000"></textarea></label>
              }
              <label>En-tête Authorization (optionnel)
                <input name="httpAuthHeader" type="password" [(ngModel)]="f.httpAuthHeader" maxlength="300" autocomplete="new-password"
                       [placeholder]="current()?.httpAuthHeaderSet ? 'Déjà enregistré (laisser vide pour le garder)' : 'Bearer …'" />
              </label>
              @if (current()?.httpAuthHeaderSet) {
                <label class="check"><input type="checkbox" name="clearHttpAuthHeader" [(ngModel)]="f.clearHttpAuthHeader" /> Effacer l'en-tête enregistré</label>
              }
              <p class="hint">Variables : <code>{{ '{to}' }}</code> (+212…), <code>{{ '{to_digits}' }}</code> (212…), <code>{{ '{message}' }}</code>, <code>{{ '{channel}' }}</code>.</p>
            }
          }
        </section>

        <section class="panel">
          <h2>Modèles de message</h2>
          <label>Message au chauffeur <textarea name="driverTemplate" rows="3" [(ngModel)]="f.driverTemplate" maxlength="1000"></textarea></label>
          <label>Message à la personne <textarea name="personTemplate" rows="3" [(ngModel)]="f.personTemplate" maxlength="1000"></textarea></label>
          <p class="hint">Variables disponibles : {{ variables }}</p>
        </section>

        <div class="dlg-actions sticky">
          <button class="btn primary" type="submit" [disabled]="saving()">{{ saving() ? 'Enregistrement…' : 'Enregistrer la configuration' }}</button>
        </div>
      </form>

      <section class="panel">
        <h2>Tester l'envoi</h2>
        <p class="hint">Envoie un message avec la configuration enregistrée (enregistre d'abord tes changements).</p>
        <div class="row2">
          <label>Numéro <input [(ngModel)]="testPhone" name="testPhone" placeholder="06…" inputmode="tel" /></label>
          <label>Message <input [(ngModel)]="testMessage" name="testMessage" /></label>
        </div>
        <button class="btn" type="button" (click)="test()" [disabled]="!testPhone">Envoyer le test</button>
        @if (testResult(); as r) {
          <p [class]="r.status === 'ECHEC' ? 'error' : 'ok'">{{ r.info }}</p>
        }
      </section>
    } @else {
      <p class="empty">Chargement…</p>
    }
  `,
})
export class BackOfficePage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);
  protected readonly variables = VARIABLES;
  protected readonly current = signal<Settings | null>(null);
  protected readonly form = signal<SettingsForm | null>(null);
  protected readonly saving = signal(false);
  protected readonly testResult = signal<SendResult | null>(null);
  protected testPhone = '';
  protected testMessage = "Message de test de l'application d'affectation des voitures.";

  ngOnInit(): void {
    this.api.settings().subscribe({ next: (s) => this.reset(s), error: (e) => this.toast.error(e) });
  }

  private reset(s: Settings): void {
    this.current.set(s);
    const { twilioAuthTokenSet, httpAuthHeaderSet, ...rest } = s;
    this.form.set({ ...rest, twilioAuthToken: '', clearTwilioAuthToken: false, httpAuthHeader: '', clearHttpAuthHeader: false });
  }

  protected save(): void {
    const f = this.form();
    if (!f) return;
    this.saving.set(true);
    this.api.saveSettings(f).subscribe({
      next: (s) => { this.saving.set(false); this.reset(s); this.toast.ok('Configuration enregistrée.'); },
      error: (e) => { this.saving.set(false); this.toast.error(e); },
    });
  }

  protected test(): void {
    this.testResult.set(null);
    this.api.testSend(this.testPhone, this.testMessage).subscribe({
      next: (r) => this.testResult.set(r),
      error: (e) => this.toast.error(e),
    });
  }
}
