import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import {
  Occupancy, Page, ParkingUser, ParkingUserRequest, Reservation, ReservationRequest, Revenue, Session, Space, SpaceRequest,
  Subscription, SubscriptionRequest, TarifConfig, Vehicle, VehicleRequest
} from './models';

/** Accepte le format Spring Data classique comme le format "VIA_DTO" ({ content, page: {...} }). */
function toPage<T>(raw: any): Page<T> {
  const meta = raw?.page ?? raw ?? {};
  return {
    content: raw?.content ?? [],
    number: meta.number ?? 0,
    size: meta.size ?? 0,
    totalElements: meta.totalElements ?? 0,
    totalPages: meta.totalPages ?? 0
  };
}

function pageParams(page: number, size: number, sort?: string): HttpParams {
  let params = new HttpParams().set('page', page).set('size', size);
  if (sort) { params = params.set('sort', sort); }
  return params;
}

@Injectable({ providedIn: 'root' })
export class SpaceApi {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/parking/spaces';

  all(): Observable<Space[]> { return this.http.get<Space[]>(`${this.base}/all`); }
  create(req: SpaceRequest): Observable<Space> { return this.http.post<Space>(this.base, req); }
  setHorsService(id: number, value: boolean): Observable<void> {
    return this.http.post<void>(`${this.base}/${id}/hors-service`, null, { params: new HttpParams().set('value', value) });
  }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/${id}`); }
  occupancy(): Observable<Occupancy> { return this.http.get<Occupancy>('/api/parking/occupancy'); }
}

@Injectable({ providedIn: 'root' })
export class SessionApi {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/parking';

  history(page: number, size = 10): Observable<Page<Session>> {
    return this.http.get<Page<Session>>(`${this.base}/sessions`, { params: pageParams(page, size, 'dateHeureEntree,desc') })
      .pipe(map(p => toPage<Session>(p)));
  }
  active(size = 50): Observable<Page<Session>> {
    return this.http.get<Page<Session>>(`${this.base}/sessions/active`, { params: pageParams(0, size) })
      .pipe(map(p => toPage<Session>(p)));
  }
  billing(from: string, to: string, page: number, size = 10): Observable<Page<Session>> {
    let params = pageParams(page, size, 'dateHeureSortie,desc');
    if (from) { params = params.set('from', from); }
    if (to) { params = params.set('to', to); }
    return this.http.get<Page<Session>>(`${this.base}/billing`, { params }).pipe(map(p => toPage<Session>(p)));
  }
  revenue(from = '', to = ''): Observable<Revenue> {
    let params = new HttpParams();
    if (from) { params = params.set('from', from); }
    if (to) { params = params.set('to', to); }
    return this.http.get<Revenue>(`${this.base}/revenue`, { params });
  }
  enter(vehicleId: number, reservationId: number | null): Observable<Session> {
    return this.http.post<Session>(`${this.base}/entries`, { vehicleId, reservationId });
  }
  exit(vehicleId: number): Observable<Session> { return this.http.post<Session>(`${this.base}/exits`, { vehicleId }); }
}

@Injectable({ providedIn: 'root' })
export class ReservationApi {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/reservations';

  search(statut: string, page: number, size = 10): Observable<Page<Reservation>> {
    let params = pageParams(page, size, 'id,desc');
    if (statut) { params = params.set('statut', statut); }
    return this.http.get<Page<Reservation>>(this.base, { params }).pipe(map(p => toPage<Reservation>(p)));
  }
  create(req: ReservationRequest): Observable<Reservation> { return this.http.post<Reservation>(this.base, req); }
  cancel(id: number): Observable<Reservation> { return this.http.post<Reservation>(`${this.base}/${id}/cancel`, {}); }
}

@Injectable({ providedIn: 'root' })
export class SubscriptionApi {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/subscriptions';

  search(statut: string, page: number, size = 10): Observable<Page<Subscription>> {
    let params = pageParams(page, size, 'id,desc');
    if (statut) { params = params.set('statut', statut); }
    return this.http.get<Page<Subscription>>(this.base, { params }).pipe(map(p => toPage<Subscription>(p)));
  }
  create(req: SubscriptionRequest): Observable<Subscription> { return this.http.post<Subscription>(this.base, req); }
  cancel(id: number): Observable<Subscription> { return this.http.post<Subscription>(`${this.base}/${id}/cancel`, {}); }
}

@Injectable({ providedIn: 'root' })
export class VehicleApi {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/vehicles';

  search(immatriculation: string, page: number, size = 10): Observable<Page<Vehicle>> {
    let params = pageParams(page, size);
    if (immatriculation) { params = params.set('immatriculation', immatriculation); }
    return this.http.get<Page<Vehicle>>(this.base, { params }).pipe(map(p => toPage<Vehicle>(p)));
  }
  get(id: number): Observable<Vehicle> { return this.http.get<Vehicle>(`${this.base}/${id}`); }
  create(req: VehicleRequest): Observable<Vehicle> { return this.http.post<Vehicle>(this.base, req); }
  update(id: number, req: VehicleRequest): Observable<Vehicle> { return this.http.put<Vehicle>(`${this.base}/${id}`, req); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/${id}`); }
}

@Injectable({ providedIn: 'root' })
export class UserApi {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/users';

  search(nom: string, page: number, size = 10): Observable<Page<ParkingUser>> {
    let params = pageParams(page, size);
    if (nom) { params = params.set('nom', nom); }
    return this.http.get<Page<ParkingUser>>(this.base, { params }).pipe(map(p => toPage<ParkingUser>(p)));
  }
  get(id: number): Observable<ParkingUser> { return this.http.get<ParkingUser>(`${this.base}/${id}`); }
  create(req: ParkingUserRequest): Observable<ParkingUser> { return this.http.post<ParkingUser>(this.base, req); }
  update(id: number, req: ParkingUserRequest): Observable<ParkingUser> { return this.http.put<ParkingUser>(`${this.base}/${id}`, req); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.base}/${id}`); }
}

@Injectable({ providedIn: 'root' })
export class TarifApi {
  private readonly http = inject(HttpClient);
  get(): Observable<TarifConfig> { return this.http.get<TarifConfig>('/api/parking/config'); }
  update(req: TarifConfig): Observable<TarifConfig> { return this.http.put<TarifConfig>('/api/parking/config', req); }
}
