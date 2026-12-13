import { Component, inject, signal } from '@angular/core';
import { KeyValuePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { SessionApi, SpaceApi, TarifApi } from '../core/api';
import { AuthService } from '../core/auth.service';
import { NotificationService } from '../core/notification.service';
import { Occupancy, Revenue, TarifConfig } from '../core/models';
import { ArPipe, LabelPipe } from '../shared/shared';

const keepOrder = () => 0;

@Component({
  selector: 'app-statistiques',
  imports: [FormsModule, KeyValuePipe, ArPipe, LabelPipe],
  template: `
    <div class="page-head">
      <div><h1>Statistiques</h1></div>
    </div>

    @if (occupancy(); as o) {
      <div class="grid g4 mb">
        <div class="stat"><div class="value">{{ o.tauxOccupationPourcent }} %</div><div class="label">Taux d'occupation</div>
          <div class="bar" style="margin-top:10px"><i [style.width.%]="o.tauxOccupationPourcent"></i></div></div>
        <div class="stat red"><div class="value">{{ o.placesOccupees }}</div><div class="label">Places occupées</div></div>
        <div class="stat green"><div class="value">{{ revenue()?.montantTotal | ar }}</div><div class="label">Recettes (30 j)</div></div>
        <div class="stat amber"><div class="value">{{ revenue()?.nombreSessions ?? 0 }}</div><div class="label">Sessions (30 j)</div></div>
      </div>

      <div class="grid g2 mb">
        <div class="card">
          <h3>Répartition par type de place</h3>
          @for (e of o.parType | keyvalue: keepOrder; track e.key) {
            <div style="margin-bottom:12px">
              <div style="display:flex;justify-content:space-between"><span>{{ e.key | label }}</span><b>{{ e.value }}</b></div>
              <div class="bar"><i [style.width.%]="share(e.value, o.totalPlaces)"></i></div>
            </div>
          }
        </div>
        <div class="card">
          <h3>Répartition par zone</h3>
          @for (e of o.parZone | keyvalue: keepOrder; track e.key) {
            <div style="margin-bottom:12px">
              <div style="display:flex;justify-content:space-between"><span>Zone {{ e.key }}</span><b>{{ e.value }}</b></div>
              <div class="bar"><i [style.width.%]="share(e.value, o.totalPlaces)"></i></div>
            </div>
          }
        </div>
      </div>
    }

    @if (auth.hasAnyRole('ADMIN') && tarif) {
      <div class="card form-narrow">
        <h3>Grille tarifaire</h3>
        <form (ngSubmit)="saveTarif()" #f="ngForm">
          <div class="field"><label>Tarif horaire de base (Ar)</label>
            <input type="number" step="0.01" min="0.01" class="input" name="t1" [(ngModel)]="tarif.tarifHoraireBase" required/></div>
          <div class="grid g2">
            <div class="field"><label>Majoration VIP (%)</label>
              <input type="number" step="0.01" min="0" class="input" name="t2" [(ngModel)]="tarif.majorationVipPourcent" required/></div>
            <div class="field"><label>Réduction abonné (%)</label>
              <input type="number" step="0.01" min="0" class="input" name="t3" [(ngModel)]="tarif.reductionAbonnePourcent" required/></div>
          </div>
          <div class="grid g2">
            <div class="field"><label>Forfait journalier (Ar)</label>
              <input type="number" step="0.01" min="0.01" class="input" name="t4" [(ngModel)]="tarif.forfaitJournalierMontant" required/></div>
            <div class="field"><label>Majoration de dépassement (%)</label>
              <input type="number" step="0.01" min="0" class="input" name="t5" [(ngModel)]="tarif.majorationDepassementPourcent" required/></div>
          </div>
          <button type="submit" class="btn success" [disabled]="f.invalid || saving()">Mettre à jour la grille tarifaire</button>
        </form>
      </div>
    }
  `
})
export class StatistiquesPage {
  protected readonly auth = inject(AuthService);
  private readonly tarifApi = inject(TarifApi);
  private readonly notify = inject(NotificationService);
  protected readonly keepOrder = keepOrder;

  readonly occupancy = signal<Occupancy | null>(null);
  readonly revenue = signal<Revenue | null>(null);
  readonly saving = signal(false);
  tarif: TarifConfig | null = null;

  constructor() {
    forkJoin({ o: inject(SpaceApi).occupancy(), r: inject(SessionApi).revenue() }).subscribe(x => {
      this.occupancy.set(x.o);
      this.revenue.set(x.r);
    });
    if (this.auth.hasAnyRole('ADMIN')) { this.tarifApi.get().subscribe(t => this.tarif = t); }
  }

  share(value: number, total: number): number { return total > 0 ? (value * 100) / total : 0; }

  saveTarif(): void {
    if (!this.tarif) { return; }
    this.saving.set(true);
    this.tarifApi.update(this.tarif).subscribe({
      next: () => { this.notify.success('Grille tarifaire mise à jour.'); this.saving.set(false); },
      error: () => this.saving.set(false)
    });
  }
}
