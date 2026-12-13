import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ReservationApi } from '../core/api';
import { AuthService } from '../core/auth.service';
import { NotificationService } from '../core/notification.service';
import { Page, RESERVATION_STATUSES, Reservation } from '../core/models';
import { Badge, LabelPipe, Pager } from '../shared/shared';

@Component({
  selector: 'app-reservations',
  imports: [RouterLink, FormsModule, DatePipe, Badge, LabelPipe, Pager],
  template: `
    <div class="page-head">
      <div><h1>Réservations</h1></div>
      @if (auth.hasAnyRole('ADMIN', 'MANAGER')) { <a routerLink="/reservations/new" class="btn primary">+ Nouvelle réservation</a> }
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
        <thead><tr><th>Utilisateur</th><th>Véhicule</th><th>Place</th><th>Arrivée prévue</th><th>Départ prévu</th><th>Statut</th><th></th></tr></thead>
        <tbody>
          @for (r of page()?.content ?? []; track r.id) {
            <tr>
              <td class="strong">{{ r.userNom }}</td>
              <td><span class="plate">{{ r.vehicleImmatriculation }}</span></td>
              <td>{{ r.spaceNumero }}</td>
              <td>{{ r.dateHeureArriveePrevue | date: 'dd/MM/yyyy HH:mm' }}</td>
              <td>{{ r.dateHeureDepartPrevue | date: 'dd/MM/yyyy HH:mm' }}</td>
              <td><app-badge [value]="r.statut" /></td>
              <td class="actions">
                @if (r.statut === 'CONFIRMEE' && auth.hasAnyRole('ADMIN', 'MANAGER')) {
                  <button type="button" class="btn danger sm" (click)="cancel(r)">Annuler</button>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="7" class="empty">Aucune réservation.</td></tr>
          }
        </tbody>
      </table>
    </div>
    <app-pager [page]="page()" (pageChange)="goTo($event)" />
  `
})
export class ReservationsPage {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(ReservationApi);
  private readonly notify = inject(NotificationService);

  readonly statuses = RESERVATION_STATUSES;
  readonly page = signal<Page<Reservation> | null>(null);
  statut = '';
  private current = 0;

  constructor() { this.load(); }

  apply(): void { this.current = 0; this.load(); }
  goTo(p: number): void { this.current = p; this.load(); }
  private load(): void { this.api.search(this.statut, this.current).subscribe(p => this.page.set(p)); }

  cancel(r: Reservation): void {
    if (!confirm('Annuler cette réservation ?')) { return; }
    this.api.cancel(r.id).subscribe(() => { this.notify.success('Réservation annulée.'); this.load(); });
  }
}
