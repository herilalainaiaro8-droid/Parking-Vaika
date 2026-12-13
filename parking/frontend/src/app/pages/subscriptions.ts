import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { SubscriptionApi } from '../core/api';
import { AuthService } from '../core/auth.service';
import { NotificationService } from '../core/notification.service';
import { Page, SUBSCRIPTION_STATUSES, Subscription } from '../core/models';
import { Badge, LabelPipe, Pager } from '../shared/shared';

@Component({
  selector: 'app-subscriptions',
  imports: [RouterLink, FormsModule, DatePipe, Badge, LabelPipe, Pager],
  template: `
    <div class="page-head">
      <div><h1>Abonnements</h1></div>
      @if (auth.hasAnyRole('ADMIN', 'MANAGER')) { <a routerLink="/subscriptions/new" class="btn primary">+ Nouvel abonnement</a> }
    </div>

    <form class="toolbar" (ngSubmit)="apply()">
      <div class="field">
        <label>Statut</label>
        <select class="select" name="statut" [(ngModel)]="statut" (ngModelChange)="apply()">
          <option value="">Tous les statuts</option>
          @for (s of statuses; track s) { <option [value]="s">{{ s | label }}</option> }
        </select>
      </div>
    </form>

    <div class="table-wrap">
      <table class="table">
        <thead><tr><th>Utilisateur</th><th>Véhicule</th><th>Type</th><th>Début</th><th>Fin</th><th>Statut</th><th></th></tr></thead>
        <tbody>
          @for (s of page()?.content ?? []; track s.id) {
            <tr>
              <td class="strong">{{ s.userNom }}</td>
              <td><span class="plate">{{ s.vehicleImmatriculation }}</span></td>
              <td><app-badge [value]="s.type" /></td>
              <td>{{ s.dateDebut | date: 'dd/MM/yyyy' }}</td>
              <td>{{ s.dateFin | date: 'dd/MM/yyyy' }}</td>
              <td><app-badge [value]="s.statut" /></td>
              <td class="actions">
                @if (s.statut !== 'ANNULE' && auth.hasAnyRole('ADMIN', 'MANAGER')) {
                  <button type="button" class="btn danger sm" (click)="cancel(s)">Annuler</button>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="7" class="empty">Aucun abonnement.</td></tr>
          }
        </tbody>
      </table>
    </div>
    <app-pager [page]="page()" (pageChange)="goTo($event)" />
  `
})
export class SubscriptionsPage {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(SubscriptionApi);
  private readonly notify = inject(NotificationService);

  readonly statuses = SUBSCRIPTION_STATUSES;
  readonly page = signal<Page<Subscription> | null>(null);
  statut = '';
  private current = 0;

  constructor() { this.load(); }

  apply(): void { this.current = 0; this.load(); }
  goTo(p: number): void { this.current = p; this.load(); }
  private load(): void { this.api.search(this.statut, this.current).subscribe(p => this.page.set(p)); }

  cancel(s: Subscription): void {
    if (!confirm('Annuler cet abonnement ?')) { return; }
    this.api.cancel(s.id).subscribe(() => { this.notify.success('Abonnement annulé.'); this.load(); });
  }
}
