import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { SpaceApi } from '../core/api';
import { NotificationService } from '../core/notification.service';
import { SPACE_TYPES, Space, SpaceRequest } from '../core/models';
import { Badge, LabelPipe } from '../shared/shared';

@Component({
  selector: 'app-spaces',
  imports: [FormsModule, Badge, LabelPipe],
  template: `
    <div class="page-head">
      <div><h1>Gestion des places</h1></div>
    </div>

    <div class="grid split">
      <div>
        @for (z of zones(); track z.name) {
          <div class="card zone mb">
            <h3>Zone {{ z.name }} <small>{{ z.spaces.length }} places</small></h3>
            <div class="plan">
              @for (p of z.spaces; track p.id) {
                <div class="slot" [class]="'slot ' + p.statut" [class.has-car]="p.statut === 'OCCUPEE'" [title]="p.numero + ' — ' + p.type">
                  @if (p.statut === 'OCCUPEE') {
                    <span class="slot-car" aria-hidden="true">
                      <svg viewBox="0 0 24 24"><path d="M4 16v-3l2-5h2l1-1h6l1 1h2l2 5v3"/><path d="M3 16h18"/><circle cx="7" cy="17.5" r="1.6"/><circle cx="17" cy="17.5" r="1.6"/></svg>
                    </span>
                  }
                  <b>{{ p.numero }}</b><small>{{ p.type }}</small>
                </div>
              }
            </div>
          </div>
        }

        <div class="section-title">Liste des places</div>
        <div class="table-wrap">
          <table class="table">
            <thead><tr><th>Numéro</th><th>Zone</th><th>Type</th><th>Statut</th><th></th></tr></thead>
            <tbody>
              @for (p of spaces(); track p.id) {
                <tr>
                  <td class="strong">{{ p.numero }}</td><td>{{ p.zone }}</td>
                  <td><app-badge [value]="p.type" /></td><td><app-badge [value]="p.statut" /></td>
                  <td class="actions">
                    @if (p.statut !== 'HORS_SERVICE') {
                      <button type="button" class="btn sm" (click)="setHs(p, true)">Mettre hors service</button>
                    } @else {
                      <button type="button" class="btn success sm" (click)="setHs(p, false)">Remettre en service</button>
                    }
                    <button type="button" class="btn danger sm" (click)="remove(p)">Supprimer</button>
                  </td>
                </tr>
              } @empty {
                <tr><td colspan="5" class="empty">Aucune place.</td></tr>
              }
            </tbody>
          </table>
        </div>
      </div>

      <div class="card">
        <h3>Nouvelle place</h3>
        <form (ngSubmit)="create()" #f="ngForm">
          <div class="field"><label>Numéro</label><input class="input" name="numero" [(ngModel)]="req.numero" required placeholder="A12"/></div>
          <div class="field"><label>Zone</label><input class="input" name="zone" [(ngModel)]="req.zone" required placeholder="A"/></div>
          <div class="field"><label>Type</label>
            <select class="select" name="type" [(ngModel)]="req.type" required>
              @for (t of types; track t) { <option [value]="t">{{ t | label }}</option> }
            </select></div>
          <button type="submit" class="btn success block" [disabled]="f.invalid">Créer la place</button>
        </form>
      </div>
    </div>
  `
})
export class SpacesPage {
  private readonly api = inject(SpaceApi);
  private readonly notify = inject(NotificationService);

  readonly types = SPACE_TYPES;
  readonly spaces = signal<Space[]>([]);
  req: SpaceRequest = { numero: '', zone: '', type: 'STANDARD' };

  readonly zones = computed(() => {
    const map = new Map<string, Space[]>();
    [...this.spaces()]
      .sort((a, b) => a.zone.localeCompare(b.zone) || a.numero.localeCompare(b.numero, undefined, { numeric: true }))
      .forEach(s => { if (!map.has(s.zone)) { map.set(s.zone, []); } map.get(s.zone)!.push(s); });
    return [...map.entries()].map(([name, spaces]) => ({ name, spaces }));
  });

  constructor() { this.load(); }

  private load(): void { this.api.all().subscribe(s => this.spaces.set(s)); }

  create(): void {
    this.api.create(this.req).subscribe(() => {
      this.notify.success(`Place ${this.req.numero} créée.`);
      this.req = { numero: '', zone: this.req.zone, type: 'STANDARD' };
      this.load();
    });
  }

  setHs(p: Space, value: boolean): void {
    this.api.setHorsService(p.id, value).subscribe(() => {
      this.notify.success(value ? `Place ${p.numero} mise hors service.` : `Place ${p.numero} remise en service.`);
      this.load();
    });
  }

  remove(p: Space): void {
    if (!confirm(`Supprimer la place ${p.numero} ?`)) { return; }
    this.api.delete(p.id).subscribe(() => { this.notify.success('Place supprimée.'); this.load(); });
  }
}
