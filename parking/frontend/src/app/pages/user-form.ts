import { Component, OnInit, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { UserApi } from '../core/api';
import { NotificationService } from '../core/notification.service';
import { ParkingUserRequest, USER_CATEGORIES } from '../core/models';
import { LabelPipe } from '../shared/shared';

@Component({
  selector: 'app-user-form',
  imports: [FormsModule, RouterLink, LabelPipe],
  template: `
    <div class="page-head"><div><h1>{{ id() ? "Modifier l'utilisateur" : 'Nouvel utilisateur' }}</h1></div></div>
    <div class="card form-narrow">
      <form (ngSubmit)="submit()" #f="ngForm">
        <div class="field"><label>Nom</label>
          <input class="input" name="nom" [(ngModel)]="user.nom" required minlength="2" maxlength="100"/></div>
        <div class="field"><label>Email</label>
          <input type="email" class="input" name="email" [(ngModel)]="user.email" required email/></div>
        <div class="grid g2">
          <div class="field"><label>Téléphone</label><input class="input" name="tel" [(ngModel)]="user.telephone"/></div>
          <div class="field"><label>Catégorie</label>
            <select class="select" name="cat" [(ngModel)]="user.categorie" required>
              @for (c of categories; track c) { <option [value]="c">{{ c | label }}</option> }
            </select></div>
        </div>
        <div class="form-actions">
          <button type="submit" class="btn primary" [disabled]="f.invalid || saving()">Enregistrer</button>
          <a routerLink="/users" class="btn ghost">Annuler</a>
        </div>
      </form>
    </div>
  `
})
export class UserFormPage implements OnInit {
  readonly id = input<string>();
  private readonly api = inject(UserApi);
  private readonly router = inject(Router);
  private readonly notify = inject(NotificationService);

  readonly categories = USER_CATEGORIES;
  readonly saving = signal(false);
  user: ParkingUserRequest = { nom: '', email: '', telephone: '', categorie: 'STANDARD' };

  ngOnInit(): void {
    const id = this.id();
    if (id) {
      this.api.get(Number(id)).subscribe(u => {
        this.user = { nom: u.nom, email: u.email, telephone: u.telephone ?? '', categorie: u.categorie };
      });
    }
  }

  submit(): void {
    this.saving.set(true);
    const id = this.id();
    const call = id ? this.api.update(Number(id), this.user) : this.api.create(this.user);
    call.subscribe({
      next: () => { this.notify.success(id ? 'Utilisateur modifié.' : 'Utilisateur créé.'); this.router.navigate(['/users']); },
      error: () => this.saving.set(false)
    });
  }
}
