import { Component, OnInit, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { UserApi, VehicleApi } from '../core/api';
import { NotificationService } from '../core/notification.service';
import { ParkingUser, VEHICLE_TYPES, VehicleRequest } from '../core/models';
import { LabelPipe } from '../shared/shared';

@Component({
  selector: 'app-vehicle-form',
  imports: [FormsModule, RouterLink, LabelPipe],
  template: `
    <div class="page-head"><div><h1>{{ id() ? 'Modifier le véhicule' : 'Nouveau véhicule' }}</h1></div></div>
    <div class="card form-narrow">
      <form (ngSubmit)="submit()" #f="ngForm">
        <div class="field"><label>Immatriculation</label>
          <input class="input" name="im" [(ngModel)]="vehicle.immatriculation" required placeholder="1234 TBA"/></div>
        <div class="grid g2">
          <div class="field"><label>Marque</label><input class="input" name="marque" [(ngModel)]="vehicle.marque"/></div>
          <div class="field"><label>Modèle</label><input class="input" name="modele" [(ngModel)]="vehicle.modele"/></div>
        </div>
        <div class="grid g2">
          <div class="field"><label>Type de véhicule</label>
            <select class="select" name="type" [(ngModel)]="vehicle.typeVehicule" required>
              @for (t of types; track t) { <option [value]="t">{{ t | label }}</option> }
            </select></div>
          <div class="field"><label>Propriétaire</label>
            <select class="select" name="owner" [(ngModel)]="vehicle.userId" required>
              <option [ngValue]="null" disabled>Choisir un propriétaire</option>
              @for (u of users(); track u.id) { <option [ngValue]="u.id">{{ u.nom }}</option> }
            </select></div>
        </div>
        <div class="form-actions">
          <button type="submit" class="btn primary" [disabled]="f.invalid || saving()">Enregistrer</button>
          <a routerLink="/vehicles" class="btn ghost">Annuler</a>
        </div>
      </form>
    </div>
  `
})
export class VehicleFormPage implements OnInit {
  readonly id = input<string>();
  private readonly api = inject(VehicleApi);
  private readonly router = inject(Router);
  private readonly notify = inject(NotificationService);

  readonly types = VEHICLE_TYPES;
  readonly users = signal<ParkingUser[]>([]);
  readonly saving = signal(false);
  vehicle: VehicleRequest = { immatriculation: '', marque: '', modele: '', typeVehicule: 'VOITURE', userId: null };

  constructor() { inject(UserApi).search('', 0, 100).subscribe(p => this.users.set(p.content)); }

  ngOnInit(): void {
    const id = this.id();
    if (id) {
      this.api.get(Number(id)).subscribe(v => {
        this.vehicle = { immatriculation: v.immatriculation, marque: v.marque ?? '', modele: v.modele ?? '', typeVehicule: v.typeVehicule, userId: v.userId };
      });
    }
  }

  submit(): void {
    this.saving.set(true);
    const id = this.id();
    const call = id ? this.api.update(Number(id), this.vehicle) : this.api.create(this.vehicle);
    call.subscribe({
      next: () => { this.notify.success(id ? 'Véhicule modifié.' : 'Véhicule créé.'); this.router.navigate(['/vehicles']); },
      error: () => this.saving.set(false)
    });
  }
}
