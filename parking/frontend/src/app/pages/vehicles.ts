import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { VehicleApi } from '../core/api';
import { AuthService } from '../core/auth.service';
import { NotificationService } from '../core/notification.service';
import { Page, Vehicle } from '../core/models';
import { LabelPipe, Pager } from '../shared/shared';

@Component({
  selector: 'app-vehicles',
  imports: [RouterLink, FormsModule, LabelPipe, Pager],
  template: `
    <div class="page-head">
      <div><h1>Véhicules</h1></div>
      <a routerLink="/vehicles/new" class="btn primary">+ Nouveau véhicule</a>
    </div>

    <form class="toolbar" (ngSubmit)="search()">
      <div class="field"><label>Recherche</label><input class="input" name="im" [(ngModel)]="immatriculation" placeholder="Immatriculation"/></div>
      <button type="submit" class="btn primary">Rechercher</button>
    </form>

    <div class="table-wrap">
      <table class="table">
        <thead><tr><th>Immatriculation</th><th>Marque</th><th>Modèle</th><th>Type</th><th>Propriétaire</th><th></th></tr></thead>
        <tbody>
          @for (v of page()?.content ?? []; track v.id) {
            <tr>
              <td><span class="plate">{{ v.immatriculation }}</span></td>
              <td>{{ v.marque || '—' }}</td><td>{{ v.modele || '—' }}</td><td>{{ v.typeVehicule | label }}</td><td class="strong">{{ v.userNom }}</td>
              <td class="actions">
                <a [routerLink]="['/vehicles', v.id, 'edit']" class="btn sm">Modifier</a>
                @if (auth.hasAnyRole('ADMIN')) { <button type="button" class="btn danger sm" (click)="remove(v)">Supprimer</button> }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="6" class="empty">Aucun véhicule.</td></tr>
          }
        </tbody>
      </table>
    </div>
    <app-pager [page]="page()" (pageChange)="goTo($event)" />
  `
})
export class VehiclesPage {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(VehicleApi);
  private readonly notify = inject(NotificationService);

  readonly page = signal<Page<Vehicle> | null>(null);
  immatriculation = '';
  private current = 0;

  constructor() { this.load(); }

  search(): void { this.current = 0; this.load(); }
  goTo(p: number): void { this.current = p; this.load(); }
  private load(): void { this.api.search(this.immatriculation, this.current).subscribe(p => this.page.set(p)); }

  remove(v: Vehicle): void {
    if (!confirm(`Supprimer le véhicule ${v.immatriculation} ?`)) { return; }
    this.api.delete(v.id).subscribe(() => { this.notify.success('Véhicule supprimé.'); this.load(); });
  }
}
