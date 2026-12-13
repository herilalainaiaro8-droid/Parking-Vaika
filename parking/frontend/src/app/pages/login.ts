import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  template: `
    <div class="login-page">
      <header class="login-masthead">
        <div class="brand">
          <div class="brand-logo">P</div>
          <span class="brand-text"><b>Parking-Vaika</b><small>Console d'exploitation</small></span>
        </div>
      </header>

      <div class="login-shell">
        <aside class="login-aside">
          <div class="login-aside-body">
            <span class="eyebrow">Gestion de parking</span>
            <h2>Chaque place,<br/><em>sous contrôle.</em></h2>
          </div>

          <div class="login-aside-foot">Parking-Vaika · Gestion de parking</div>
        </aside>

        <div class="login-card">
          <span class="eyebrow">Accès sécurisé</span>
          <h1>Connexion</h1>
          <p class="sub">Accédez à votre espace de gestion.</p>

          @if (error()) { <div class="err">{{ error() }}</div> }
          @if (loggedOut && !error()) { <div class="toast success">Vous avez été déconnecté.</div> }

          <form (ngSubmit)="submit()" #f="ngForm">
            <div class="field">
              <label for="username">Utilisateur</label>
              <input id="username" name="username" class="input" [(ngModel)]="username" required autofocus autocomplete="username"/>
            </div>
            <div class="field">
              <label for="password">Mot de passe</label>
              <input id="password" type="password" name="password" class="input" [(ngModel)]="password" required autocomplete="current-password"/>
            </div>
            <button type="submit" class="btn primary block" [disabled]="f.invalid || loading()">
              {{ loading() ? 'Connexion…' : 'Se connecter' }}
            </button>
          </form>
        </div>
      </div>

      <footer class="login-foot">
        <span>Parking-Vaika</span>
      </footer>
    </div>
  `
})
export class LoginPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  readonly loggedOut = inject(ActivatedRoute).snapshot.queryParamMap.has('logout');

  username = '';
  password = '';
  readonly loading = signal(false);
  readonly error = signal('');

  constructor() {
    if (this.auth.isLoggedIn()) { this.router.navigate(['/dashboard']); }
  }

  submit(): void {
    this.loading.set(true);
    this.error.set('');
    this.auth.login(this.username, this.password).subscribe({
      next: () => this.router.navigate(['/dashboard']),
      error: err => {
        this.loading.set(false);
        this.error.set(err.status === 401 ? 'Identifiants incorrects.' : 'Connexion impossible : serveur injoignable.');
      }
    });
  }
}
