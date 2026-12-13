import { Component, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { AuthService } from './core/auth.service';
import { NotificationService } from './core/notification.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    @if (auth.user(); as user) {
      <div class="shell">
        @if (open()) { <div class="scrim" (click)="open.set(false)"></div> }

        <aside class="sidebar" [class.open]="open()">
          <div class="brand">
            <div class="brand-logo">P</div>
            <span class="brand-text"><b>Parking-Vaika</b><small>Console d'exploitation</small></span>
          </div>

          <nav class="nav">
            <a routerLink="/dashboard" routerLinkActive="active">
              <span class="ico"><svg viewBox="0 0 24 24"><rect x="3" y="3" width="7" height="7" rx="1.6"/><rect x="14" y="3" width="7" height="7" rx="1.6"/><rect x="3" y="14" width="7" height="7" rx="1.6"/><rect x="14" y="14" width="7" height="7" rx="1.6"/></svg></span>
              Plan du parking
            </a>
            <a routerLink="/sessions" routerLinkActive="active">
              <span class="ico"><svg viewBox="0 0 24 24"><path d="M4 8h14l-3-3"/><path d="M20 16H6l3 3"/></svg></span>
              Entrées / Sorties
            </a>
            <a routerLink="/reservations" routerLinkActive="active">
              <span class="ico"><svg viewBox="0 0 24 24"><rect x="3" y="4.5" width="18" height="16" rx="2.5"/><path d="M8 3v3M16 3v3M3 9.5h18"/></svg></span>
              Réservations
            </a>
            <a routerLink="/subscriptions" routerLinkActive="active">
              <span class="ico"><svg viewBox="0 0 24 24"><path d="M3 8a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v2a2 2 0 0 0 0 4v2a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-2a2 2 0 0 0 0-4z"/><path d="M14 6v12" stroke-dasharray="2 3"/></svg></span>
              Abonnements
            </a>

            <div class="nav-label">Gestion</div>
            <a routerLink="/facturation" routerLinkActive="active">
              <span class="ico"><svg viewBox="0 0 24 24"><rect x="2.5" y="5" width="19" height="14" rx="2.5"/><path d="M2.5 10h19"/><path d="M6 15h4"/></svg></span>
              Facturation
            </a>
            <a routerLink="/statistiques" routerLinkActive="active">
              <span class="ico"><svg viewBox="0 0 24 24"><path d="M5 20v-6M10 20V8M15 20v-9M20 20V5"/><path d="M3 20h18"/></svg></span>
              Statistiques
            </a>

            @if (auth.hasAnyRole('ADMIN', 'MANAGER')) {
              <div class="nav-label">Administration</div>
              <a routerLink="/users" routerLinkActive="active">
                <span class="ico"><svg viewBox="0 0 24 24"><circle cx="9" cy="8" r="3.2"/><path d="M3.5 20a5.5 5.5 0 0 1 11 0"/><path d="M16 5.6a3.2 3.2 0 0 1 0 5.9"/><path d="M17 14.2a5.5 5.5 0 0 1 3.5 5"/></svg></span>
                Utilisateurs
              </a>
              <a routerLink="/vehicles" routerLinkActive="active">
                <span class="ico"><svg viewBox="0 0 24 24"><path d="M4 16v-3l2-5h12l2 5v3"/><path d="M2.5 16h19"/><circle cx="7" cy="18" r="1.6"/><circle cx="17" cy="18" r="1.6"/></svg></span>
                Véhicules
              </a>
            }
            @if (auth.hasAnyRole('ADMIN')) {
              <a routerLink="/spaces" routerLinkActive="active">
                <span class="ico"><svg viewBox="0 0 24 24"><rect x="3" y="3" width="18" height="18" rx="2.5"/><path d="M9 3v18M15 3v18"/></svg></span>
                Places
              </a>
            }
          </nav>

          <div class="side-user">
            <div class="avatar">{{ user.username.charAt(0) }}</div>
            <div class="who"><b>{{ user.username }}</b><span>{{ user.role }}</span></div>
            <button class="btn ghost sm" type="button" (click)="auth.logout()" title="Se déconnecter">Quitter</button>
          </div>
        </aside>

        <div class="main">
          <div class="topbar">
            <button type="button" (click)="open.set(true)" aria-label="Menu">
              <svg viewBox="0 0 24 24"><path d="M4 7h16M4 12h16M4 17h16"/></svg>
            </button>
            <span>Parking-Vaika</span>
          </div>
          <div class="page">
            @if (notify.flash(); as f) {
              <div class="toast" [class.success]="f.type === 'success'" [class.danger]="f.type === 'danger'" role="alert">
                <span>{{ f.text }}</span>
                <button type="button" aria-label="Fermer" (click)="notify.clear()">×</button>
              </div>
            }
            <router-outlet />
          </div>
        </div>
      </div>
    } @else {
      <router-outlet />
    }
  `
})
export class App {
  protected readonly auth = inject(AuthService);
  protected readonly notify = inject(NotificationService);
  protected readonly open = signal(false);

  constructor() {
    // Referme le menu mobile après chaque navigation.
    inject(Router).events.pipe(filter(e => e instanceof NavigationEnd)).subscribe(() => this.open.set(false));
  }
}
