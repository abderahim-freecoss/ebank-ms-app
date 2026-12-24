import { Component, inject, signal } from '@angular/core';
import { CreditApi } from '../services/credit-api';

@Component({
  selector: 'app-telegram',
  template: `
    <h1>Lier Telegram</h1>
    <p>Ouvrez <a href="https://t.me/ebankensetbot">@ebankensetbot</a> en conversation privée.</p>
    <button type="button" (click)="pair()">Générer un code</button>
    @if (code()) { <p>Envoyez <code>/link {{ code() }}</code> dans les dix minutes.</p> }
    @if (error()) { <p role="alert">{{ error() }}</p> }
    <p>Commandes : <code>/credit MONTANT MOIS</code>, <code>/confirmer_credit</code>,
       <code>/annuler_credit</code> et <code>/suivi REFERENCE</code>.</p>
  `,
})
export class Telegram {
  private readonly api = inject(CreditApi);
  readonly code = signal('');
  readonly error = signal('');

  pair(): void {
    this.code.set('');
    this.error.set('');
    this.api.createPairingCode().subscribe({
      next: result => this.code.set(result.code),
      error: () => this.error.set('Impossible de générer un code de liaison.'),
    });
  }
}
