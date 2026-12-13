export type Role = 'ADMIN' | 'MANAGER' | 'OPERATOR' | 'USER';
export type SpaceStatus = 'LIBRE' | 'RESERVEE' | 'OCCUPEE' | 'HORS_SERVICE';
export type SpaceType = 'STANDARD' | 'PMR' | 'VIP' | 'ABONNE';
export type VehicleType = 'VOITURE' | 'MOTO' | 'UTILITAIRE';
export type UserCategory = 'STANDARD' | 'VIP' | 'PMR';
export type ReservationStatus = 'CONFIRMEE' | 'EN_COURS' | 'TERMINEE' | 'ANNULEE';
export type SessionStatus = 'EN_COURS' | 'TERMINEE';
export type SubscriptionType = 'JOURNALIER' | 'HEBDOMADAIRE' | 'MENSUEL' | 'ANNUEL';
export type SubscriptionStatus = 'A_VENIR' | 'ACTIF' | 'EXPIRE' | 'ANNULE';

export const SPACE_TYPES: SpaceType[] = ['STANDARD', 'VIP', 'PMR', 'ABONNE'];
export const VEHICLE_TYPES: VehicleType[] = ['VOITURE', 'MOTO', 'UTILITAIRE'];
export const USER_CATEGORIES: UserCategory[] = ['STANDARD', 'VIP', 'PMR'];
export const RESERVATION_STATUSES: ReservationStatus[] = ['CONFIRMEE', 'EN_COURS', 'TERMINEE', 'ANNULEE'];
export const SUBSCRIPTION_STATUSES: SubscriptionStatus[] = ['A_VENIR', 'ACTIF', 'EXPIRE', 'ANNULE'];
export const SUBSCRIPTION_TYPES: SubscriptionType[] = ['JOURNALIER', 'HEBDOMADAIRE', 'MENSUEL', 'ANNUEL'];

export interface CurrentUser { username: string; role: Role; }

export interface Page<T> { content: T[]; number: number; size: number; totalElements: number; totalPages: number; }

export interface Space { id: number; numero: string; zone: string; type: SpaceType; statut: SpaceStatus; }
export interface SpaceRequest { numero: string; zone: string; type: SpaceType; }

export interface Occupancy {
  totalPlaces: number; placesLibres: number; placesOccupees: number; placesReservees: number; placesHorsService: number;
  tauxOccupationPourcent: number; parType: Record<string, number>; parZone: Record<string, number>;
}

export interface Session {
  id: number; vehicleImmatriculation: string; spaceNumero: string; reservationId: number | null;
  dateHeureEntree: string; dateHeureSortie: string | null; montant: number | null; statut: SessionStatus;
}
export interface Revenue { nombreSessions: number; montantTotal: number; montantMoyen: number; }

export interface Reservation {
  id: number; userNom: string; vehicleImmatriculation: string; spaceNumero: string;
  dateHeureArriveePrevue: string; dateHeureDepartPrevue: string; statut: ReservationStatus;
}
export interface ReservationRequest {
  userId: number | null; vehicleId: number | null; dateHeureArriveePrevue: string; dateHeureDepartPrevue: string;
}

export interface Subscription {
  id: number; userNom: string; vehicleImmatriculation: string; type: SubscriptionType;
  dateDebut: string; dateFin: string; statut: SubscriptionStatus;
}
export interface SubscriptionRequest { userId: number | null; vehicleId: number | null; type: SubscriptionType; dateDebut: string; }

export interface Vehicle {
  id: number; immatriculation: string; marque: string | null; modele: string | null;
  typeVehicule: VehicleType; userId: number; userNom: string;
}
export interface VehicleRequest {
  immatriculation: string; marque: string; modele: string; typeVehicule: VehicleType; userId: number | null;
}

export interface ParkingUser {
  id: number; nom: string; email: string; telephone: string | null; categorie: UserCategory; nombreVehicules: number;
}
export interface ParkingUserRequest { nom: string; email: string; telephone: string; categorie: UserCategory; }

export interface TarifConfig {
  tarifHoraireBase: number | null; majorationVipPourcent: number | null; reductionAbonnePourcent: number | null;
  forfaitJournalierMontant: number | null; majorationDepassementPourcent: number | null;
}
