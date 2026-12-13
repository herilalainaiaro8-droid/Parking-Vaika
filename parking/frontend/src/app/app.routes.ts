import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/auth.guard';

const manager = roleGuard('ADMIN', 'MANAGER');
const admin = roleGuard('ADMIN');

export const routes: Routes = [
  { path: 'login', loadComponent: () => import('./pages/login').then(m => m.LoginPage) },

  { path: 'dashboard', canActivate: [authGuard], loadComponent: () => import('./pages/dashboard').then(m => m.DashboardPage) },

  { path: 'reservations', canActivate: [authGuard], loadComponent: () => import('./pages/reservations').then(m => m.ReservationsPage) },
  { path: 'reservations/new', canActivate: [manager], loadComponent: () => import('./pages/reservation-form').then(m => m.ReservationFormPage) },

  { path: 'subscriptions', canActivate: [authGuard], loadComponent: () => import('./pages/subscriptions').then(m => m.SubscriptionsPage) },
  { path: 'subscriptions/new', canActivate: [manager], loadComponent: () => import('./pages/subscription-form').then(m => m.SubscriptionFormPage) },

  { path: 'sessions', canActivate: [authGuard], loadComponent: () => import('./pages/sessions').then(m => m.SessionsPage) },
  { path: 'facturation', canActivate: [authGuard], loadComponent: () => import('./pages/facturation').then(m => m.FacturationPage) },
  { path: 'statistiques', canActivate: [authGuard], loadComponent: () => import('./pages/statistiques').then(m => m.StatistiquesPage) },

  { path: 'users', canActivate: [manager], loadComponent: () => import('./pages/users').then(m => m.UsersPage) },
  { path: 'users/new', canActivate: [manager], loadComponent: () => import('./pages/user-form').then(m => m.UserFormPage) },
  { path: 'users/:id/edit', canActivate: [manager], loadComponent: () => import('./pages/user-form').then(m => m.UserFormPage) },

  { path: 'vehicles', canActivate: [manager], loadComponent: () => import('./pages/vehicles').then(m => m.VehiclesPage) },
  { path: 'vehicles/new', canActivate: [manager], loadComponent: () => import('./pages/vehicle-form').then(m => m.VehicleFormPage) },
  { path: 'vehicles/:id/edit', canActivate: [manager], loadComponent: () => import('./pages/vehicle-form').then(m => m.VehicleFormPage) },

  { path: 'spaces', canActivate: [admin], loadComponent: () => import('./pages/spaces').then(m => m.SpacesPage) },

  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  { path: '**', redirectTo: 'dashboard' }
];
