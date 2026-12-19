import { HttpErrorResponse } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ToastService {
  readonly message = signal<{ text: string; error: boolean } | null>(null);
  private timer?: ReturnType<typeof setTimeout>;

  ok(text: string): void { this.show(text, false); }

  error(err: unknown): void {
    let text = 'Une erreur est survenue.';
    if (err instanceof HttpErrorResponse) {
      text = err.error?.message ?? (err.status === 0 ? 'Serveur injoignable.' : `Erreur ${err.status}.`);
    } else if (typeof err === 'string') {
      text = err;
    }
    this.show(text, true);
  }

  private show(text: string, error: boolean): void {
    clearTimeout(this.timer);
    this.message.set({ text, error });
    this.timer = setTimeout(() => this.message.set(null), error ? 6000 : 3000);
  }
}
