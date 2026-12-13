import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { SubscriptionApi, UserApi, VehicleApi } from '../core/api';
import { NotificationService } from '../core/notification.service';
import { ParkingUser, SUBSCRIPTION_TYPES, SubscriptionRequest, Vehicle } from '../core/models';
import { LabelPipe } from '../shared/shared';

@Component({
  selector: 'app-subscription-form',
  imports: [FormsModule, RouterLink, LabelPipe],
  template: `
    <div class="page-head">
      <div><h1>Nouvel abonnement</h1></div>
    </div>
    <div class="card form-narrow">
      <form (ngSubmit)="submit()" #f="ngForm">
        <div class="field">
          <label>Utilisateur</label>
          <select class="select" name="userId" [(ngModel)]="req.userId" (ngModelChange)="req.vehicleId = null" required>
            <option [ngValue]="null" disabled>Choisir un utilisateur</option>
            @for (u of users(); track u.id) { <option [ngValue]="u.id">{{ u.nom }}</option> }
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
            <label>Type d'abonnement</label>
            <select class="select" name="type" [(ngModel)]="req.type" required>
              @for (t of types; track t) { <option [value]="t">{{ t | label }}</option> }
            </select>
          </div>
          <div class="field">
            <label>Date de début</label>
            <input type="date" class="input" name="dateDebut" [(ngModel)]="req.dateDebut" required/>
          </div>
        </div>
        <div class="form-actions">
          <button type="submit" class="btn primary" [disabled]="f.invalid || saving()">Créer l'abonnement</button>
          <a routerLink="/subscriptions" class="btn ghost">Annuler</a>
        </div>
      </form>
    </div>
  `
})
export class SubscriptionFormPage {
  private readonly api = inject(SubscriptionApi);
  private readonly router = inject(Router);
  private readonly notify = inject(NotificationService);

  readonly types = SUBSCRIPTION_TYPES;
  readonly users = signal<ParkingUser[]>([]);
  readonly vehicles = signal<Vehicle[]>([]);
  readonly saving = signal(false);
  req: SubscriptionRequest = { userId: null, vehicleId: null, type: 'MENSUEL', dateDebut: '' };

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
      next: () => { this.notify.success('Abonnement créé.'); this.router.navigate(['/subscriptions']); },
      error: () => this.saving.set(false)
    });
  }
}
