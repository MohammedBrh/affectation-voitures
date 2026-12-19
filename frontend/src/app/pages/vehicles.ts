import { ChangeDetectionStrategy, Component, ElementRef, OnInit, computed, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { Vehicle } from '../core/models';
import { ToastService } from '../core/toast.service';

const blank = (): Vehicle => ({ plate: '', brand: '', model: '', color: '', seats: 5, active: true, notes: '' });

@Component({
  selector: 'app-vehicles',
  imports: [FormsModule],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="page-head">
      <div><h1>Voitures</h1><p class="hint">{{ items().length }} voiture(s)</p></div>
      <button class="btn primary" type="button" (click)="open()">Ajouter une voiture</button>
    </div>
    <div class="toolbar">
      <input class="search" type="search" placeholder="Rechercher" aria-label="Rechercher" [value]="query()" (input)="query.set($any($event.target).value)" />
    </div>
    <div class="table-wrap panel">
      <table>
        <thead><tr><th>Immatriculation</th><th>Voiture</th><th>Places</th><th>État</th><th></th></tr></thead>
        <tbody>
          @for (v of visible(); track v.id) {
            <tr>
              <td><strong>{{ v.plate }}</strong></td>
              <td>{{ v.brand }} {{ v.model }} @if (v.color) { <span class="hint">· {{ v.color }}</span> }</td>
              <td>{{ v.seats ?? '-' }}</td>
              <td><span class="badge" [class.off]="!v.active">{{ v.active ? 'En service' : 'Hors service' }}</span></td>
              <td class="actions">
                <button class="btn small" type="button" (click)="open(v)">Modifier</button>
                <button class="btn small danger" type="button" (click)="remove(v)">Supprimer</button>
              </td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="empty">Aucune voiture. Ajoute la première avec le bouton en haut.</td></tr>
          }
        </tbody>
      </table>
    </div>

    <dialog #dlg class="sheet">
      <form (ngSubmit)="save()" #f="ngForm">
        <h2>{{ form.id ? 'Modifier la voiture' : 'Nouvelle voiture' }}</h2>
        <div class="row2">
          <label>Immatriculation <input name="plate" [(ngModel)]="form.plate" required maxlength="20" placeholder="12345-A-6" /></label>
          <label>Places <input type="number" min="1" name="seats" [(ngModel)]="form.seats" /></label>
        </div>
        <div class="row2">
          <label>Marque <input name="brand" [(ngModel)]="form.brand" maxlength="60" placeholder="Dacia" /></label>
          <label>Modèle <input name="model" [(ngModel)]="form.model" maxlength="60" placeholder="Logan" /></label>
        </div>
        <label>Couleur <input name="color" [(ngModel)]="form.color" maxlength="30" /></label>
        <label>Note <input name="notes" [(ngModel)]="form.notes" maxlength="500" /></label>
        <label class="check"><input type="checkbox" name="active" [(ngModel)]="form.active" /> En service</label>
        <div class="dlg-actions">
          <button class="btn" type="button" (click)="dlg.close()">Annuler</button>
          <button class="btn primary" type="submit" [disabled]="f.invalid">Enregistrer</button>
        </div>
      </form>
    </dialog>
  `,
})
export class VehiclesPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);
  protected readonly dlg = viewChild.required<ElementRef<HTMLDialogElement>>('dlg');
  protected readonly items = signal<Vehicle[]>([]);
  protected readonly query = signal('');
  protected form: Vehicle = blank();

  protected readonly visible = computed(() => {
    const q = this.query().trim().toLowerCase();
    return q ? this.items().filter((v) => [v.plate, v.brand, v.model, v.color].some((x) => (x ?? '').toLowerCase().includes(q))) : this.items();
  });

  ngOnInit(): void { this.load(); }

  private load(): void {
    this.api.vehicles().subscribe({ next: (l) => this.items.set(l), error: (e) => this.toast.error(e) });
  }

  protected open(v?: Vehicle): void {
    this.form = v ? { ...v } : blank();
    this.dlg().nativeElement.showModal();
  }

  protected save(): void {
    this.api.saveVehicle(this.form).subscribe({
      next: () => { this.dlg().nativeElement.close(); this.toast.ok('Voiture enregistrée.'); this.load(); },
      error: (e) => this.toast.error(e),
    });
  }

  protected remove(v: Vehicle): void {
    if (!confirm(`Supprimer la voiture ${v.plate} ?`)) return;
    this.api.deleteVehicle(v.id!).subscribe({
      next: () => { this.toast.ok('Voiture supprimée.'); this.load(); },
      error: (e) => this.toast.error(e),
    });
  }
}
