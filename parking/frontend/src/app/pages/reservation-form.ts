import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ReservationApi, UserApi, VehicleApi } from '../core/api';
import { NotificationService } from '../core/notification.service';
import { ParkingUser, ReservationRequest, Vehicle } from '../core/models';
import { LabelPipe } from '../shared/shared';

@Component({
  selector: 'app-reservation-form',
  imports: [FormsModule, RouterLink, LabelPipe],
  template: `
    <div class="page-head">
      <div><h1>Nouvelle réservation</h1></div>
    </div>
    <div class="card form-narrow">
      <form (ngSubmit)="submit()" #f="ngForm">
        <div class="field">
          <label>Utilisateur</label>
          <select class="select" name="userId" [(ngModel)]="req.userId" (ngModelChange)="req.vehicleId = null" required>
            <option [ngValue]="null" disabled>Choisir un utilisateur</option>
            @for (u of users(); track u.id) { <option [ngValue]="u.id">{{ u.nom }} ({{ u.categorie | label }})</option> }
          </select>
        </div>
        <div class="field">
          <label>Véhicule</label>
          <select class="select" name="vehicleId" [(ngModel)]="req.vehicleId" required>
            <option [ngValue]="null" disabled>Choisir un véhicule</option>
            @for (v of shownVehicles(); track v.id) { <option [ngValue]="v.id">{{ v.immatriculation }} — {{ v.userNom }}</option> }
          </select>
        </div>
        <div class="grid g2">
          <div class="field">
            <label>Arrivée prévue</label>
            <input type="datetime-local" class="input" name="arr" [(ngModel)]="req.dateHeureArriveePrevue" required/>
          </div>
          <div class="field">
            <label>Départ prévu</label>
            <input type="datetime-local" class="input" name="dep" [(ngModel)]="req.dateHeureDepartPrevue" required/>
          </div>
        </div>
        <div class="form-actions">
          <button type="submit" class="btn primary" [disabled]="f.invalid || saving()">Réserver</button>
          <a routerLink="/reservations" class="btn ghost">Annuler</a>
        </div>
      </form>
    </div>
  `
})
export class ReservationFormPage {
  private readonly api = inject(ReservationApi);
  private readonly router = inject(Router);
  private readonly notify = inject(NotificationService);

  readonly users = signal<ParkingUser[]>([]);
  readonly vehicles = signal<Vehicle[]>([]);
  readonly saving = signal(false);
  req: ReservationRequest = { userId: null, vehicleId: null, dateHeureArriveePrevue: '', dateHeureDepartPrevue: '' };

  /** Les véhicules affichés dépendent de l'utilisateur choisi (la liste complète sinon). */
  shownVehicles(): Vehicle[] {
    return this.req.userId ? this.vehicles().filter(v => v.userId === this.req.userId) : this.vehicles();
  }

  constructor() {
    forkJoin({ u: inject(UserApi).search('', 0, 100), v: inject(VehicleApi).search('', 0, 100) }).subscribe(r => {
      this.users.set(r.u.content);
      this.vehicles.set(r.v.content);
    });
  }

  submit(): void {
    this.saving.set(true);
    this.api.create(this.req).subscribe({
      next: r => { this.notify.success(`Réservation confirmée : place ${r.spaceNumero}.`); this.router.navigate(['/reservations']); },
      error: () => this.saving.set(false)
    });
  }
}
