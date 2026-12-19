import { ChangeDetectionStrategy, Component, ElementRef, OnInit, computed, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { Driver } from '../core/models';
import { ToastService } from '../core/toast.service';
import { telLink, toIntl, whatsappLink } from '../shared/contact';

const blank = (): Driver => ({ name: '', phone: '', licenseNumber: '', active: true, notes: '' });

@Component({
  selector: 'app-drivers',
  imports: [FormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="page-head">
      <div><h1>Chauffeurs</h1><p class="hint">{{ items().length }} chauffeur(s). Leur numéro reçoit la notification automatique.</p></div>
      <button class="btn primary" type="button" (click)="open()">Ajouter un chauffeur</button>
    </div>
    <div class="toolbar">
      <input class="search" type="search" placeholder="Rechercher" aria-label="Rechercher" [value]="query()" (input)="query.set($any($event.target).value)" />
    </div>
    <div class="table-wrap panel">
      <table>
        <thead><tr><th>Nom</th><th>Téléphone</th><th>Permis</th><th>État</th><th></th></tr></thead>
        <tbody>
          @for (d of visible(); track d.id) {
            <tr>
              <td><strong>{{ d.name }}</strong></td>
              <td>{{ d.phone }}</td>
              <td>{{ d.licenseNumber || '-' }}</td>
              <td><span class="badge" [class.off]="!d.active">{{ d.active ? 'Actif' : 'Inactif' }}</span></td>
              <td class="actions">
                <a class="btn small wa" [href]="wa(d.phone)" target="_blank" rel="noopener">WhatsApp</a>
                <a class="btn small" [href]="tel(d.phone)">Appeler</a>
                <button class="btn small" type="button" (click)="open(d)">Modifier</button>
                <button class="btn small danger" type="button" (click)="remove(d)">Supprimer</button>
              </td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="empty">Aucun chauffeur.</td></tr>
          }
        </tbody>
      </table>
    </div>

    <dialog #dlg class="sheet">
      <form (ngSubmit)="save()" #f="ngForm">
        <h2>{{ form.id ? 'Modifier le chauffeur' : 'Nouveau chauffeur' }}</h2>
        <label>Nom <input name="name" [(ngModel)]="form.name" required maxlength="100" /></label>
        <div class="row2">
          <label>Téléphone <input name="phone" [(ngModel)]="form.phone" required maxlength="30" placeholder="06… ou +212…" inputmode="tel" /></label>
          <label>N° de permis <input name="licenseNumber" [(ngModel)]="form.licenseNumber" maxlength="40" /></label>
        </div>
        <label>Note <input name="notes" [(ngModel)]="form.notes" maxlength="500" /></label>
        <label class="check"><input type="checkbox" name="active" [(ngModel)]="form.active" /> Actif</label>
        <div class="dlg-actions">
          <button class="btn" type="button" (click)="dlg.close()">Annuler</button>
          <button class="btn primary" type="submit" [disabled]="f.invalid">Enregistrer</button>
        </div>
      </form>
    </dialog>
  `,
})
export class DriversPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);
  protected readonly dlg = viewChild.required<ElementRef<HTMLDialogElement>>('dlg');
  protected readonly items = signal<Driver[]>([]);
  protected readonly query = signal('');
  protected form: Driver = blank();

  protected readonly visible = computed(() => {
    const q = this.query().trim().toLowerCase();
    return q ? this.items().filter((d) => [d.name, d.phone, d.licenseNumber].some((x) => (x ?? '').toLowerCase().includes(q))) : this.items();
  });

  ngOnInit(): void { this.load(); }

  private load(): void {
    this.api.drivers().subscribe({ next: (l) => this.items.set(l), error: (e) => this.toast.error(e) });
  }

  protected open(d?: Driver): void {
    this.form = d ? { ...d } : blank();
    this.dlg().nativeElement.showModal();
  }

  protected save(): void {
    this.api.saveDriver(this.form).subscribe({
      next: () => { this.dlg().nativeElement.close(); this.toast.ok('Chauffeur enregistré.'); this.load(); },
      error: (e) => this.toast.error(e),
    });
  }

  protected remove(d: Driver): void {
    if (!confirm(`Supprimer ${d.name} ?`)) return;
    this.api.deleteDriver(d.id!).subscribe({
      next: () => { this.toast.ok('Chauffeur supprimé.'); this.load(); },
      error: (e) => this.toast.error(e),
    });
  }

  protected wa(phone: string): string | null { return whatsappLink(toIntl(phone), ''); }
  protected tel(phone: string): string | null { return telLink(toIntl(phone)); }
}
