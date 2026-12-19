import { ChangeDetectionStrategy, Component, ElementRef, OnInit, computed, inject, signal, viewChild } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { ApiService } from '../core/api.service';
import { Assignment, AssignmentRequest, AssignmentStatus, Driver, Person, Vehicle } from '../core/models';
import { ToastService } from '../core/toast.service';
import { addDays, smsLink, telLink, todayIso, whatsappLink } from '../shared/contact';

type Period = 'today' | 'upcoming' | 'week' | 'all';

const STATUS_LABELS: Record<AssignmentStatus, string> = {
  PLANIFIEE: 'Planifiée', EN_COURS: 'En cours', TERMINEE: 'Terminée', ANNULEE: 'Annulée',
};
const NOTIF_LABELS: Record<string, string> = {
  DESACTIVEE: 'Notification auto désactivée', SIMULEE: 'Notification simulée (journal)',
  ENVOYEE: 'Chauffeur notifié', ECHEC: 'Échec de la notification',
};

@Component({
  selector: 'app-assignments',
  imports: [FormsModule, DatePipe],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="page-head">
      <div>
        <h1>Affectations</h1>
        <p class="hint">{{ visible().length }} affectation(s) affichée(s)</p>
      </div>
      <button class="btn primary" type="button" (click)="openNew()">Nouvelle affectation</button>
    </div>

    <div class="toolbar">
      <div class="chips" role="group" aria-label="Période">
        @for (p of periods; track p.value) {
          <button class="chip" type="button" [attr.aria-pressed]="period() === p.value" (click)="setPeriod(p.value)">{{ p.label }}</button>
        }
      </div>
      <input class="search" type="search" placeholder="Rechercher (personne, chauffeur, voiture, lieu)" aria-label="Rechercher"
             [value]="query()" (input)="query.set($any($event.target).value)" />
      <label class="check"><input type="checkbox" [checked]="hideClosed()" (change)="hideClosed.set($any($event.target).checked)" /> Masquer terminées et annulées</label>
    </div>

    @if (loading()) {
      <p class="empty">Chargement…</p>
    } @else {
      <div class="list">
        @for (a of visible(); track a.id) {
          <article class="assign" [class.muted]="a.status === 'ANNULEE' || a.status === 'TERMINEE'">
            <header>
              <div class="when">
                <strong>{{ a.date | date: 'EEE d MMM y' }}</strong>
                @if (a.time) { <span> · {{ a.time.slice(0, 5) }}</span> }
              </div>
              <select class="status" [ngModel]="a.status" (ngModelChange)="changeStatus(a, $event)" aria-label="Statut">
                @for (s of statuses; track s) { <option [value]="s">{{ statusLabel(s) }}</option> }
              </select>
            </header>

            <div class="grid-info">
              <div>
                <div class="label">Personne</div>
                <div class="val">
                  {{ a.personName }}
                  <span class="badge" [class.ext]="a.personExternal">{{ a.personExternal ? 'Externe' : 'Société' }}</span>
                </div>
                <div class="sub">{{ a.personOrganisation || '' }} {{ a.personPhone || 'pas de téléphone' }}</div>
              </div>
              <div>
                <div class="label">Chauffeur</div>
                <div class="val">{{ a.driverName }}</div>
                <div class="sub">{{ a.driverPhone }}</div>
              </div>
              <div>
                <div class="label">Voiture</div>
                <div class="val">{{ a.vehicleLabel }}</div>
              </div>
              <div>
                <div class="label">Trajet</div>
                <div class="val">{{ a.pickup || '-' }} → {{ a.destination || '-' }}</div>
                @if (a.notes) { <div class="sub">{{ a.notes }}</div> }
              </div>
            </div>

            @for (w of a.warnings; track $index) { <p class="warn">{{ w }}</p> }

            <div class="contact">
              <div class="group">
                <span class="label">Envoyer à la personne</span>
                @if (a.personPhoneIntl) {
                  <a class="btn small wa" [href]="wa(a.personPhoneIntl, a.personMessage)" target="_blank" rel="noopener">WhatsApp</a>
                  <a class="btn small" [href]="sms(a.personPhoneIntl, a.personMessage)">SMS</a>
                  <a class="btn small" [href]="tel(a.personPhoneIntl)">Appeler</a>
                } @else {
                  <span class="hint">pas de numéro</span>
                }
                <button class="btn small ghost" type="button" (click)="copy(a.personMessage)">Copier</button>
              </div>
              <div class="group">
                <span class="label">Au chauffeur</span>
                @if (a.driverPhoneIntl) {
                  <a class="btn small wa" [href]="wa(a.driverPhoneIntl, a.driverMessage)" target="_blank" rel="noopener">WhatsApp</a>
                  <a class="btn small" [href]="sms(a.driverPhoneIntl, a.driverMessage)">SMS</a>
                  <a class="btn small" [href]="tel(a.driverPhoneIntl)">Appeler</a>
                }
                <button class="btn small ghost" type="button" (click)="copy(a.driverMessage)">Copier</button>
              </div>
            </div>

            <footer>
              <span class="notif" [class]="'notif ' + (a.notificationStatus || '').toLowerCase()" [title]="a.notificationInfo || ''">
                {{ notifLabel(a) }}
              </span>
              <div class="actions">
                <button class="btn small ghost" type="button" (click)="renotify(a)" title="Envoie le message au chauffeur avec le fournisseur du back-office">Notifier le chauffeur</button>
                <button class="btn small" type="button" (click)="openEdit(a)">Modifier</button>
                <button class="btn small danger" type="button" (click)="remove(a)">Supprimer</button>
              </div>
            </footer>
          </article>
        } @empty {
          <div class="empty panel">
            <strong>Aucune affectation pour cette période.</strong>
            @if (!drivers().length || !vehicles().length) {
              <p>Commence par ajouter au moins une voiture et un chauffeur, puis crée une affectation.</p>
            }
          </div>
        }
      </div>
    }

    <dialog #dlg class="sheet" (close)="editingId.set(null)">
      <form (ngSubmit)="save()" #f="ngForm">
        <h2>{{ editingId() ? "Modifier l'affectation" : 'Nouvelle affectation' }}</h2>

        <fieldset>
          <legend>Personne transportée</legend>
          <div class="seg" role="radiogroup">
            <label><input type="radio" name="mode" value="list" [(ngModel)]="mode" /> Personnel enregistré</label>
            <label><input type="radio" name="mode" value="guest" [(ngModel)]="mode" /> Personne hors société</label>
          </div>
          @if (mode === 'list') {
            <label>Personne
              <select name="personId" [(ngModel)]="form.personId" required>
                <option [ngValue]="null" disabled>Choisir…</option>
                <optgroup label="Société">
                  @for (p of internalPersons(); track p.id) { <option [ngValue]="p.id">{{ p.name }}{{ p.department ? ' (' + p.department + ')' : '' }}</option> }
                </optgroup>
                <optgroup label="Externes">
                  @for (p of externalPersons(); track p.id) { <option [ngValue]="p.id">{{ p.name }}{{ p.department ? ' (' + p.department + ')' : '' }}</option> }
                </optgroup>
              </select>
            </label>
            @if (!persons().length) { <p class="hint">Aucune personne enregistrée : choisis « Personne hors société » ou ajoute du personnel.</p> }
          } @else {
            <div class="row2">
              <label>Nom <input name="guestName" [(ngModel)]="form.guestName" required maxlength="100" placeholder="Ex. M. Alami" /></label>
              <label>Téléphone <input name="guestPhone" [(ngModel)]="form.guestPhone" maxlength="30" placeholder="06…" inputmode="tel" /></label>
            </div>
            <label>Organisme <input name="guestOrganisation" [(ngModel)]="form.guestOrganisation" maxlength="100" placeholder="Société, client, visiteur…" /></label>
            <label class="check"><input type="checkbox" name="saveGuest" [(ngModel)]="form.saveGuest" /> L'ajouter à la liste du personnel (comme externe)</label>
          }
        </fieldset>

        <div class="row2">
          <label>Chauffeur
            <select name="driverId" [(ngModel)]="form.driverId" required>
              <option [ngValue]="null" disabled>Choisir…</option>
              @for (d of driverChoices(); track d.id) { <option [ngValue]="d.id">{{ d.name }}{{ d.active ? '' : ' (inactif)' }}</option> }
            </select>
          </label>
          <label>Voiture
            <select name="vehicleId" [(ngModel)]="form.vehicleId" required>
              <option [ngValue]="null" disabled>Choisir…</option>
              @for (v of vehicleChoices(); track v.id) {
                <option [ngValue]="v.id">{{ v.plate }}{{ v.brand ? ' · ' + v.brand : '' }}{{ v.model ? ' ' + v.model : '' }}{{ v.active ? '' : ' (hors service)' }}</option>
              }
            </select>
          </label>
        </div>
        <div class="row2">
          <label>Date <input type="date" name="date" [(ngModel)]="form.date" required /></label>
          <label>Heure <input type="time" name="time" [(ngModel)]="form.time" /></label>
        </div>
        <div class="row2">
          <label>Départ <input name="pickup" [(ngModel)]="form.pickup" maxlength="200" placeholder="Ex. Siège, Hay Riad" /></label>
          <label>Destination <input name="destination" [(ngModel)]="form.destination" maxlength="200" placeholder="Ex. Aéroport Rabat-Salé" /></label>
        </div>
        <label>Note <input name="notes" [(ngModel)]="form.notes" maxlength="500" /></label>
        @if (editingId()) {
          <label>Statut
            <select name="status" [(ngModel)]="form.status">
              @for (s of statuses; track s) { <option [value]="s">{{ statusLabel(s) }}</option> }
            </select>
          </label>
        }

        <div class="dlg-actions">
          <button class="btn" type="button" (click)="dlg.close()">Annuler</button>
          <button class="btn primary" type="submit" [disabled]="f.invalid || saving()">{{ saving() ? 'Enregistrement…' : 'Enregistrer' }}</button>
        </div>
      </form>
    </dialog>
  `,
})
export class AssignmentsPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);
  protected readonly dlg = viewChild.required<ElementRef<HTMLDialogElement>>('dlg');

  protected readonly periods: { value: Period; label: string }[] = [
    { value: 'today', label: "Aujourd'hui" },
    { value: 'upcoming', label: 'À venir' },
    { value: 'week', label: '7 prochains jours' },
    { value: 'all', label: 'Toutes' },
  ];
  protected readonly statuses: AssignmentStatus[] = ['PLANIFIEE', 'EN_COURS', 'TERMINEE', 'ANNULEE'];

  protected readonly period = signal<Period>('upcoming');
  protected readonly query = signal('');
  protected readonly hideClosed = signal(false);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly items = signal<Assignment[]>([]);
  protected readonly persons = signal<Person[]>([]);
  protected readonly drivers = signal<Driver[]>([]);
  protected readonly vehicles = signal<Vehicle[]>([]);
  protected readonly editingId = signal<number | null>(null);

  protected mode: 'list' | 'guest' = 'list';
  protected form: AssignmentRequest = this.blank();

  protected readonly internalPersons = computed(() => this.persons().filter((p) => !p.external));
  protected readonly externalPersons = computed(() => this.persons().filter((p) => p.external));
  /** Les éléments inactifs restent proposés s'ils sont déjà sur l'affectation modifiée. */
  protected driverChoices(): Driver[] { return this.drivers().filter((d) => d.active || d.id === this.form.driverId); }
  protected vehicleChoices(): Vehicle[] { return this.vehicles().filter((v) => v.active || v.id === this.form.vehicleId); }

  protected readonly visible = computed(() => {
    const q = this.query().trim().toLowerCase();
    let list = this.items();
    if (this.hideClosed()) list = list.filter((a) => a.status !== 'ANNULEE' && a.status !== 'TERMINEE');
    if (q) {
      list = list.filter((a) =>
        [a.personName, a.personOrganisation, a.driverName, a.vehicleLabel, a.pickup, a.destination, a.notes]
          .some((x) => (x ?? '').toLowerCase().includes(q)));
    }
    // À venir : ordre chronologique ; sinon les plus récentes d'abord (ordre du serveur).
    if (this.period() !== 'all') {
      list = [...list].sort((x, y) => (x.date + (x.time ?? '')).localeCompare(y.date + (y.time ?? '')));
    }
    return list;
  });

  ngOnInit(): void {
    forkJoin({ p: this.api.persons(), d: this.api.drivers(), v: this.api.vehicles() }).subscribe({
      next: ({ p, d, v }) => { this.persons.set(p); this.drivers.set(d); this.vehicles.set(v); },
      error: (e) => this.toast.error(e),
    });
    this.load();
  }

  protected setPeriod(p: Period): void {
    this.period.set(p);
    this.load();
  }

  private load(): void {
    const today = todayIso();
    const range: Record<Period, [string?, string?]> = {
      today: [today, today], upcoming: [today, undefined], week: [today, addDays(today, 7)], all: [undefined, undefined],
    };
    const [from, to] = range[this.period()];
    this.loading.set(true);
    this.api.assignments(from, to).subscribe({
      next: (list) => { this.items.set(list); this.loading.set(false); },
      error: (e) => { this.loading.set(false); this.toast.error(e); },
    });
  }

  private blank(): AssignmentRequest {
    return {
      personId: null, guestName: '', guestPhone: '', guestOrganisation: '', saveGuest: false,
      driverId: null, vehicleId: null, date: todayIso(), time: '', pickup: '', destination: '', notes: '',
    };
  }

  protected openNew(): void {
    this.form = this.blank();
    this.mode = this.persons().length ? 'list' : 'guest';
    this.editingId.set(null);
    this.dlg().nativeElement.showModal();
  }

  protected openEdit(a: Assignment): void {
    this.form = {
      personId: a.personId, guestName: a.guest ? a.personName : '', guestPhone: a.guest ? a.personPhone : '',
      guestOrganisation: a.guest ? a.personOrganisation : '', saveGuest: false,
      driverId: a.driverId, vehicleId: a.vehicleId, date: a.date, time: a.time ? a.time.slice(0, 5) : '',
      pickup: a.pickup, destination: a.destination, notes: a.notes, status: a.status,
    };
    this.mode = a.guest ? 'guest' : 'list';
    this.editingId.set(a.id);
    this.dlg().nativeElement.showModal();
  }

  protected save(): void {
    const r: AssignmentRequest = { ...this.form, time: this.form.time || null };
    if (this.mode === 'list') { r.guestName = null; r.guestPhone = null; r.guestOrganisation = null; r.saveGuest = false; }
    else { r.personId = null; }
    this.saving.set(true);
    this.api.saveAssignment(r, this.editingId() ?? undefined).subscribe({
      next: (a) => {
        this.saving.set(false);
        this.dlg().nativeElement.close();
        const parts = ['Affectation enregistrée.'];
        if (a.notificationStatus === 'ENVOYEE') parts.push('Chauffeur notifié.');
        if (a.notificationStatus === 'SIMULEE') parts.push('Notification simulée (mode journal).');
        if (a.notificationStatus === 'ECHEC') parts.push('La notification au chauffeur a échoué.');
        if (a.warnings.length) parts.push(a.warnings.join(' '));
        if (a.warnings.length || a.notificationStatus === 'ECHEC') this.toast.error(parts.join(' '));
        else this.toast.ok(parts.join(' '));
        if (r.saveGuest) this.api.persons().subscribe((p) => this.persons.set(p));
        this.load();
      },
      error: (e) => { this.saving.set(false); this.toast.error(e); },
    });
  }

  protected changeStatus(a: Assignment, status: AssignmentStatus): void {
    this.api.setStatus(a.id, status).subscribe({
      next: (u) => this.items.update((l) => l.map((x) => (x.id === u.id ? { ...u, warnings: x.warnings } : x))),
      error: (e) => this.toast.error(e),
    });
  }

  protected renotify(a: Assignment): void {
    this.api.notifyDriver(a.id).subscribe({
      next: (u) => {
        this.items.update((l) => l.map((x) => (x.id === u.id ? { ...u, warnings: x.warnings } : x)));
        if (u.notificationStatus === 'ECHEC') this.toast.error(u.notificationInfo ?? 'Échec');
        else this.toast.ok(u.notificationInfo ?? 'Fait.');
      },
      error: (e) => this.toast.error(e),
    });
  }

  protected remove(a: Assignment): void {
    if (!confirm(`Supprimer l'affectation de ${a.personName} du ${a.date} ?`)) return;
    this.api.deleteAssignment(a.id).subscribe({
      next: () => { this.toast.ok('Affectation supprimée.'); this.load(); },
      error: (e) => this.toast.error(e),
    });
  }

  protected copy(text: string): void {
    navigator.clipboard?.writeText(text).then(
      () => this.toast.ok('Message copié.'),
      () => this.toast.error('Copie impossible dans ce navigateur.'),
    );
  }

  protected statusLabel(s: AssignmentStatus): string { return STATUS_LABELS[s]; }
  protected notifLabel(a: Assignment): string { return a.notificationStatus ? NOTIF_LABELS[a.notificationStatus] : ''; }
  protected wa(intl: string | null, text: string): string | null { return whatsappLink(intl, text); }
  protected sms(intl: string | null, text: string): string | null { return smsLink(intl, text); }
  protected tel(intl: string | null): string | null { return telLink(intl); }
}
