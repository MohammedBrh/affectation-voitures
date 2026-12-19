import { ChangeDetectionStrategy, Component, ElementRef, OnInit, computed, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { Person } from '../core/models';
import { ToastService } from '../core/toast.service';
import { telLink, toIntl, whatsappLink } from '../shared/contact';

const blank = (): Person => ({ name: '', phone: '', department: '', employeeNumber: '', external: false, notes: '' });
type Filter = 'all' | 'internal' | 'external';

@Component({
  selector: 'app-persons',
  imports: [FormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="page-head">
      <div><h1>Personnel</h1><p class="hint">{{ items().length }} personne(s), employés de la société et personnes externes.</p></div>
      <button class="btn primary" type="button" (click)="open()">Ajouter une personne</button>
    </div>
    <div class="toolbar">
      <div class="chips" role="group" aria-label="Catégorie">
        <button class="chip" type="button" [attr.aria-pressed]="filter() === 'all'" (click)="filter.set('all')">Tous</button>
        <button class="chip" type="button" [attr.aria-pressed]="filter() === 'internal'" (click)="filter.set('internal')">Société</button>
        <button class="chip" type="button" [attr.aria-pressed]="filter() === 'external'" (click)="filter.set('external')">Externes</button>
      </div>
      <input class="search" type="search" placeholder="Rechercher" aria-label="Rechercher" [value]="query()" (input)="query.set($any($event.target).value)" />
    </div>
    <div class="table-wrap panel">
      <table>
        <thead><tr><th>Nom</th><th>Téléphone</th><th>Service / organisme</th><th>Type</th><th></th></tr></thead>
        <tbody>
          @for (p of visible(); track p.id) {
            <tr>
              <td><strong>{{ p.name }}</strong> @if (p.employeeNumber) { <span class="hint">· {{ p.employeeNumber }}</span> }</td>
              <td>{{ p.phone || '-' }}</td>
              <td>{{ p.department || '-' }}</td>
              <td><span class="badge" [class.ext]="p.external">{{ p.external ? 'Externe' : 'Société' }}</span></td>
              <td class="actions">
                @if (p.phone) {
                  <a class="btn small wa" [href]="wa(p.phone)" target="_blank" rel="noopener">WhatsApp</a>
                  <a class="btn small" [href]="tel(p.phone)">Appeler</a>
                }
                <button class="btn small" type="button" (click)="open(p)">Modifier</button>
                <button class="btn small danger" type="button" (click)="remove(p)">Supprimer</button>
              </td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="empty">Aucune personne.</td></tr>
          }
        </tbody>
      </table>
    </div>

    <dialog #dlg class="sheet">
      <form (ngSubmit)="save()" #f="ngForm">
        <h2>{{ form.id ? 'Modifier la personne' : 'Nouvelle personne' }}</h2>
        <div class="seg" role="radiogroup">
          <label><input type="radio" name="external" [value]="false" [(ngModel)]="form.external" /> Employé de la société</label>
          <label><input type="radio" name="external" [value]="true" [(ngModel)]="form.external" /> Personne externe</label>
        </div>
        <label>Nom <input name="name" [(ngModel)]="form.name" required maxlength="100" /></label>
        <div class="row2">
          <label>Téléphone <input name="phone" [(ngModel)]="form.phone" maxlength="30" placeholder="06… ou +212…" inputmode="tel" /></label>
          <label>{{ form.external ? 'Organisme' : 'Service' }} <input name="department" [(ngModel)]="form.department" maxlength="100" /></label>
        </div>
        @if (!form.external) {
          <label>Matricule <input name="employeeNumber" [(ngModel)]="form.employeeNumber" maxlength="40" /></label>
        }
        <label>Note <input name="notes" [(ngModel)]="form.notes" maxlength="500" /></label>
        <div class="dlg-actions">
          <button class="btn" type="button" (click)="dlg.close()">Annuler</button>
          <button class="btn primary" type="submit" [disabled]="f.invalid">Enregistrer</button>
        </div>
      </form>
    </dialog>
  `,
})
export class PersonsPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);
  protected readonly dlg = viewChild.required<ElementRef<HTMLDialogElement>>('dlg');
  protected readonly items = signal<Person[]>([]);
  protected readonly query = signal('');
  protected readonly filter = signal<Filter>('all');
  protected form: Person = blank();

  protected readonly visible = computed(() => {
    const q = this.query().trim().toLowerCase();
    const f = this.filter();
    return this.items()
      .filter((p) => f === 'all' || (f === 'external') === p.external)
      .filter((p) => !q || [p.name, p.phone, p.department, p.employeeNumber].some((x) => (x ?? '').toLowerCase().includes(q)));
  });

  ngOnInit(): void { this.load(); }

  private load(): void {
    this.api.persons().subscribe({ next: (l) => this.items.set(l), error: (e) => this.toast.error(e) });
  }

  protected open(p?: Person): void {
    this.form = p ? { ...p } : blank();
    this.dlg().nativeElement.showModal();
  }

  protected save(): void {
    this.api.savePerson(this.form).subscribe({
      next: () => { this.dlg().nativeElement.close(); this.toast.ok('Personne enregistrée.'); this.load(); },
      error: (e) => this.toast.error(e),
    });
  }

  protected remove(p: Person): void {
    if (!confirm(`Supprimer ${p.name} ?`)) return;
    this.api.deletePerson(p.id!).subscribe({
      next: () => { this.toast.ok('Personne supprimée.'); this.load(); },
      error: (e) => this.toast.error(e),
    });
  }

  protected wa(phone: string): string | null { return whatsappLink(toIntl(phone), ''); }
  protected tel(phone: string): string | null { return telLink(toIntl(phone)); }
}
