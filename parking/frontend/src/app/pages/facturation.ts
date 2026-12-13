import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { SessionApi } from '../core/api';
import { Page, Revenue, Session } from '../core/models';
import { ArPipe, Pager } from '../shared/shared';

@Component({
  selector: 'app-facturation',
  imports: [FormsModule, DatePipe, ArPipe, Pager],
  template: `
    <div class="page-head">
      <div><h1>Facturation</h1></div>
    </div>

    <form class="toolbar" (ngSubmit)="apply()">
      <div class="field"><label>Du</label><input type="date" class="input" name="from" [(ngModel)]="from"/></div>
      <div class="field"><label>Au</label><input type="date" class="input" name="to" [(ngModel)]="to"/></div>
      <button type="submit" class="btn primary">Filtrer</button>
      <button type="button" class="btn ghost" (click)="reset()">Réinitialiser</button>
    </form>

    @if (revenue(); as r) {
      <div class="grid g3 mb">
        <div class="stat"><div class="value">{{ r.montantTotal | ar }}</div><div class="label">Total encaissé</div></div>
        <div class="stat green"><div class="value">{{ r.nombreSessions }}</div><div class="label">Sessions facturées</div></div>
        <div class="stat amber"><div class="value">{{ r.montantMoyen | ar }}</div><div class="label">Ticket moyen</div></div>
      </div>
    }

    <div class="section-title" style="margin-top:8px">Détail des sessions facturées</div>
    <div class="table-wrap">
      <table class="table">
        <thead><tr><th>N°</th><th>Véhicule</th><th>Place</th><th>Entrée</th><th>Sortie</th><th class="num">Montant</th></tr></thead>
        <tbody>
          @for (s of page()?.content ?? []; track s.id) {
            <tr>
              <td>#{{ s.id }}</td>
              <td><span class="plate">{{ s.vehicleImmatriculation }}</span></td>
              <td class="strong">{{ s.spaceNumero }}</td>
              <td>{{ s.dateHeureEntree | date: 'dd/MM/yyyy HH:mm' }}</td>
              <td>{{ s.dateHeureSortie | date: 'dd/MM/yyyy HH:mm' }}</td>
              <td class="num strong">{{ s.montant | ar }}</td>
            </tr>
          } @empty {
            <tr><td colspan="6" class="empty">Aucune session facturée sur cette période.</td></tr>
          }
        </tbody>
      </table>
    </div>
    <app-pager [page]="page()" (pageChange)="goTo($event)" />
  `
})
export class FacturationPage {
  private readonly api = inject(SessionApi);

  readonly page = signal<Page<Session> | null>(null);
  readonly revenue = signal<Revenue | null>(null);
  from = '';
  to = '';
  private current = 0;

  constructor() { this.load(); }

  apply(): void { this.current = 0; this.load(); }
  reset(): void { this.from = ''; this.to = ''; this.apply(); }
  goTo(p: number): void { this.current = p; this.load(); }

  private load(): void {
    forkJoin({ b: this.api.billing(this.from, this.to, this.current), r: this.api.revenue(this.from, this.to) })
      .subscribe(x => { this.page.set(x.b); this.revenue.set(x.r); });
  }
}
