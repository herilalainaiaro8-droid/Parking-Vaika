import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { UserApi } from '../core/api';
import { AuthService } from '../core/auth.service';
import { NotificationService } from '../core/notification.service';
import { Page, ParkingUser } from '../core/models';
import { Badge, Pager } from '../shared/shared';

@Component({
  selector: 'app-users',
  imports: [RouterLink, FormsModule, Badge, Pager],
  template: `
    <div class="page-head">
      <div><h1>Utilisateurs</h1></div>
      <a routerLink="/users/new" class="btn primary">+ Nouvel utilisateur</a>
    </div>

    <form class="toolbar" (ngSubmit)="search()">
      <div class="field"><label>Recherche</label><input class="input" name="nom" [(ngModel)]="nom" placeholder="Nom de l'utilisateur"/></div>
      <button type="submit" class="btn primary">Rechercher</button>
    </form>

    <div class="table-wrap">
      <table class="table">
        <thead><tr><th>Nom</th><th>Email</th><th>Téléphone</th><th>Catégorie</th><th class="num">Véhicules</th><th></th></tr></thead>
        <tbody>
          @for (u of page()?.content ?? []; track u.id) {
            <tr>
              <td class="strong">{{ u.nom }}</td><td>{{ u.email }}</td><td>{{ u.telephone || '—' }}</td>
              <td><app-badge [value]="u.categorie" /></td><td class="num">{{ u.nombreVehicules }}</td>
              <td class="actions">
                <a [routerLink]="['/users', u.id, 'edit']" class="btn sm">Modifier</a>
                @if (auth.hasAnyRole('ADMIN')) { <button type="button" class="btn danger sm" (click)="remove(u)">Supprimer</button> }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="6" class="empty">Aucun utilisateur.</td></tr>
          }
        </tbody>
      </table>
    </div>
    <app-pager [page]="page()" (pageChange)="goTo($event)" />
  `
})
export class UsersPage {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(UserApi);
  private readonly notify = inject(NotificationService);

  readonly page = signal<Page<ParkingUser> | null>(null);
  nom = '';
  private current = 0;

  constructor() { this.load(); }

  search(): void { this.current = 0; this.load(); }
  goTo(p: number): void { this.current = p; this.load(); }
  private load(): void { this.api.search(this.nom, this.current).subscribe(p => this.page.set(p)); }

  remove(u: ParkingUser): void {
    if (!confirm(`Supprimer l'utilisateur « ${u.nom} » ?`)) { return; }
    this.api.delete(u.id).subscribe(() => { this.notify.success('Utilisateur supprimé.'); this.load(); });
  }
}
