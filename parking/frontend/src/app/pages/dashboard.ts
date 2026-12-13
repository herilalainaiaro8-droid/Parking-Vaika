import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { SessionApi, SpaceApi } from '../core/api';
import { Occupancy, SPACE_TYPES, Session, Space, SpaceStatus } from '../core/models';
import { Badge, LabelPipe } from '../shared/shared';

const STATUSES: SpaceStatus[] = ['LIBRE', 'RESERVEE', 'OCCUPEE', 'HORS_SERVICE'];

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, DatePipe, Badge, LabelPipe],
  template: `
    <div class="page-head">
      <div><h1>Plan du parking</h1></div>
      <a routerLink="/sessions" class="btn primary">Entrées / Sorties</a>
    </div>

    @if (occupancy(); as o) {
      <div class="grid hero mb">
        <div class="card donut-card">
          <div class="donut" [style.--p]="o.tauxOccupationPourcent"><span>{{ o.tauxOccupationPourcent }}%</span></div>
          <div>
            <div style="font-weight:600">Taux d'occupation</div>
            <div style="color:var(--muted);font-size:13px">{{ o.totalPlaces }} places au total</div>
          </div>
        </div>
        <div class="stat green"><div class="value">{{ o.placesLibres }}</div><div class="label">Libres</div></div>
        <div class="stat red"><div class="value">{{ o.placesOccupees }}</div><div class="label">Occupées</div></div>
        <div class="stat amber"><div class="value">{{ o.placesReservees }}</div><div class="label">Réservées</div></div>
        <div class="stat gray"><div class="value">{{ o.placesHorsService }}</div><div class="label">Hors service</div></div>
      </div>
    }

    <div class="section-title" style="margin-top:8px">Places disponibles par type</div>
    <div class="grid g4 mb">
      @for (t of types; track t) {
        <div class="chip"><span>{{ t | label }}</span><b>{{ freeByType()[t] || 0 }} libre(s)</b></div>
      }
    </div>

    <div class="legend">
      @for (s of statuses; track s) { <span><i [class]="'dot-' + s"></i>{{ s | label }}</span> }
    </div>

    @for (z of zones(); track z.name) {
      <div class="card zone mb">
        <h3>Zone {{ z.name }} <small>{{ z.spaces.length }} places</small></h3>
        <div class="plan">
          @for (p of z.spaces; track p.id) {
            <button type="button" class="slot" [class]="'slot ' + p.statut" [class.has-car]="!!occupants()[p.numero]" (click)="selected.set(p)">
              @if (occupants()[p.numero]) {
                <span class="slot-car" aria-hidden="true">
                  <svg viewBox="0 0 24 24"><path d="M4 16v-3l2-5h2l1-1h6l1 1h2l2 5v3"/><path d="M3 16h18"/><circle cx="7" cy="17.5" r="1.6"/><circle cx="17" cy="17.5" r="1.6"/></svg>
                </span>
              }
              <b>{{ p.numero }}</b>
              @if (occupants()[p.numero]; as plate) {
                <small class="slot-plate">{{ plate }}</small>
              } @else {
                <small>{{ p.type }}</small>
              }
            </button>
          }
        </div>
      </div>
    } @empty {
      <div class="card empty">Aucune place configurée.</div>
    }

    <div class="section-title">Véhicules actuellement stationnés</div>
    <div class="table-wrap">
      <table class="table">
        <thead><tr><th>Véhicule</th><th>Place</th><th>Entrée</th><th>Statut</th></tr></thead>
        <tbody>
          @for (s of sessions(); track s.id) {
            <tr>
              <td><span class="plate">{{ s.vehicleImmatriculation }}</span></td>
              <td class="strong">{{ s.spaceNumero }}</td>
              <td>{{ s.dateHeureEntree | date: 'dd/MM/yyyy HH:mm' }}</td>
              <td><app-badge [value]="s.statut" /></td>
            </tr>
          } @empty {
            <tr><td colspan="4" class="empty">Aucun véhicule stationné actuellement.</td></tr>
          }
        </tbody>
      </table>
    </div>

    @if (selected(); as p) {
      <div class="backdrop" (click)="selected.set(null)">
        <div class="modal" (click)="$event.stopPropagation()">
          <div class="modal-head"><h3>Place {{ p.numero }}</h3><button type="button" (click)="selected.set(null)">×</button></div>
          <div class="kv">
            <div><small>Zone</small><b>{{ p.zone }}</b></div>
            <div><small>Type</small><b>{{ p.type | label }}</b></div>
            <div><small>Statut</small><b><app-badge [value]="p.statut" /></b></div>
            <div><small>Véhicule présent</small><b>{{ occupants()[p.numero] || '—' }}</b></div>
          </div>
          <a routerLink="/sessions" class="btn primary block">Enregistrer une entrée / sortie</a>
        </div>
      </div>
    }
  `
})
export class DashboardPage {
  private readonly spaceApi = inject(SpaceApi);
  private readonly sessionApi = inject(SessionApi);

  readonly types = SPACE_TYPES;
  readonly statuses = STATUSES;
  readonly occupancy = signal<Occupancy | null>(null);
  readonly spaces = signal<Space[]>([]);
  readonly sessions = signal<Session[]>([]);
  readonly selected = signal<Space | null>(null);

  readonly zones = computed(() => {
    const map = new Map<string, Space[]>();
    [...this.spaces()]
      .sort((a, b) => a.zone.localeCompare(b.zone) || a.numero.localeCompare(b.numero, undefined, { numeric: true }))
      .forEach(s => { if (!map.has(s.zone)) { map.set(s.zone, []); } map.get(s.zone)!.push(s); });
    return [...map.entries()].map(([name, spaces]) => ({ name, spaces }));
  });

  readonly freeByType = computed(() => {
    const r: Record<string, number> = {};
    this.spaces().filter(s => s.statut === 'LIBRE').forEach(s => r[s.type] = (r[s.type] ?? 0) + 1);
    return r;
  });

  readonly occupants = computed(() => {
    const r: Record<string, string> = {};
    this.sessions().forEach(s => r[s.spaceNumero] = s.vehicleImmatriculation);
    return r;
  });

  constructor() {
    forkJoin({ o: this.spaceApi.occupancy(), s: this.spaceApi.all(), a: this.sessionApi.active() }).subscribe(r => {
      this.occupancy.set(r.o);
      this.spaces.set(r.s);
      this.sessions.set(r.a.content);
    });
  }
}
