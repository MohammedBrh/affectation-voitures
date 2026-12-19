import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ToastService } from './core/toast.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="shell">
      <nav class="side">
        <a routerLink="/" class="brand">Affectations <small>Voitures et chauffeurs</small></a>
        @for (l of links; track l.path) {
          <a [routerLink]="l.path" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: l.exact }">{{ l.label }}</a>
        }
      </nav>
      <main><router-outlet /></main>
    </div>
    @if (toast.message(); as m) {
      <div class="toast" [class.err]="m.error" role="status">{{ m.text }}</div>
    }
  `,
})
export class App {
  protected readonly toast = inject(ToastService);
  protected readonly links = [
    { path: '/', label: 'Affectations', exact: true },
    { path: '/voitures', label: 'Voitures', exact: false },
    { path: '/chauffeurs', label: 'Chauffeurs', exact: false },
    { path: '/personnel', label: 'Personnel', exact: false },
    { path: '/back-office', label: 'Back-office', exact: false },
  ];
}
