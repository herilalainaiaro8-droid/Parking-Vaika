import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { SessionApi, VehicleApi } from '../core/api';
import { AuthService } from '../core/auth.service';
import { NotificationService } from '../core/notification.service';
import { Page, Revenue, Session, Vehicle } from '../core/models';
import { ArPipe, Badge, Pager } from '../shared/shared';

@Component({
  selector: 'app-sessions',
  imports: [FormsModule, DatePipe, Badge, Pager, ArPipe],
  template: `
    <div class="page-head">
      <div>
        <h1>Entrées / Sorties</h1>
      </div>
    </div>

    @if (auth.hasAnyRole('ADMIN', 'MANAGER', 'OPERATOR')) {
      <div class="grid g2 mb">
        <div class="card">
          <h3>Enregistrer une entrée</h3>
          <form (ngSubmit)="enter()" #fe="ngForm">
            <div class="field">
              <label>Véhicule</label>
              <select class="select" name="v" [(ngModel)]="entryVehicle" required>
                <option [ngValue]="null" disabled>Choisir un véhicule</option>
                @for (v of vehicles(); track v.id) { <option [ngValue]="v.id">{{ v.immatriculation }} — {{ v.userNom }}</option> }
              </select>
            </div>
            <div class="field">
              <label>N° de réservation (optionnel)</label>
              <input type="number" min="1" class="input" name="r" [(ngModel)]="reservationId" placeholder="Laisser vide si entrée directe"/>
            </div>
            <button type="submit" class="btn success block" [disabled]="fe.invalid || busy()">Enregistrer l'entrée</button>
          </form>
        </div>
        <div class="card">
          <h3>Enregistrer une sortie</h3>
          <form (ngSubmit)="exit()" #fx="ngForm">
            <div class="field">
              <label>Véhicule</label>
              <select class="select" name="v" [(ngModel)]="exitVehicle" required>
                <option [ngValue]="null" disabled>Choisir un véhicule</option>
                @for (v of vehicles(); track v.id) { <option [ngValue]="v.id">{{ v.immatriculation }} — {{ v.userNom }}</option> }
              </select>
            </div>
            <button type="submit" class="btn warn block" [disabled]="fx.invalid || busy()">Enregistrer la sortie</button>
          </form>
        </div>
      </div>
    }

    @if (revenue(); as r) {
      <div class="grid g3 mb">
        <div class="stat"><div class="value">{{ r.montantTotal | ar }}</div><div class="label">Recettes (30 derniers jours)</div></div>
        <div class="stat green"><div class="value">{{ r.nombreSessions }}</div><div class="label">Nombre de sessions</div></div>
        <div class="stat amber"><div class="value">{{ r.montantMoyen | ar }}</div><div class="label">Montant moyen</div></div>
      </div>
    }

    <div class="section-title" style="margin-top:8px">Historique</div>
    <div class="table-wrap">
      <table class="table">
        <thead><tr><th>Véhicule</th><th>Place</th><th>Entrée</th><th>Sortie</th><th class="num">Montant</th><th>Statut</th></tr></thead>
        <tbody>
          @for (s of page()?.content ?? []; track s.id) {
            <tr>
              <td><span class="plate">{{ s.vehicleImmatriculation }}</span></td>
              <td class="strong">{{ s.spaceNumero }}</td>
              <td>{{ s.dateHeureEntree | date: 'dd/MM/yyyy HH:mm' }}</td>
              <td>{{ s.dateHeureSortie ? (s.dateHeureSortie | date: 'dd/MM/yyyy HH:mm') : '—' }}</td>
              <td class="num">{{ s.montant !== null ? (s.montant | ar) : '—' }}</td>
              <td><app-badge [value]="s.statut" /></td>
            </tr>
          } @empty {
            <tr><td colspan="6" class="empty">Aucun mouvement enregistré.</td></tr>
          }
        </tbody>
      </table>
    </div>
    <app-pager [page]="page()" (pageChange)="goTo($event)" />
  `
})
export class SessionsPage {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(SessionApi);
  private readonly notify = inject(NotificationService);

  readonly vehicles = signal<Vehicle[]>([]);
  readonly page = signal<Page<Session> | null>(null);
  readonly revenue = signal<Revenue | null>(null);
  readonly busy = signal(false);

  entryVehicle: number | null = null;
  exitVehicle: number | null = null;
  reservationId: number | null = null;
  private current = 0;

  constructor() {
    inject(VehicleApi).search('', 0, 100).subscribe(p => this.vehicles.set(p.content));
    this.load();
  }

  goTo(p: number): void { this.current = p; this.load(); }

  private load(): void {
    forkJoin({ h: this.api.history(this.current), r: this.api.revenue() }).subscribe(x => {
      this.page.set(x.h);
      this.revenue.set(x.r);
    });
  }

  enter(): void {
    if (this.entryVehicle === null) { return; }
    this.busy.set(true);
    this.api.enter(this.entryVehicle, this.reservationId || null).subscribe({
      next: s => {
        this.notify.success(`Entrée enregistrée : place ${s.spaceNumero}.`);
        this.entryVehicle = null; this.reservationId = null; this.busy.set(false); this.current = 0; this.load();
      },
      error: () => this.busy.set(false)
    });
  }

  exit(): void {
    if (this.exitVehicle === null) { return; }
    this.busy.set(true);
    this.api.exit(this.exitVehicle).subscribe({
      next: s => {
        this.notify.success(`Sortie enregistrée. Montant à facturer : ${Math.round(s.montant ?? 0).toLocaleString('fr-FR')} Ar.`);
        this.exitVehicle = null; this.busy.set(false); this.current = 0; this.load();
      },
      error: () => this.busy.set(false)
    });
  }
}
