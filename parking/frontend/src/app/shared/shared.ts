import { Component, Pipe, PipeTransform, input, output } from '@angular/core';
import { Page } from '../core/models';

const LABELS: Record<string, string> = {
  LIBRE: 'Libre', RESERVEE: 'Réservée', OCCUPEE: 'Occupée', HORS_SERVICE: 'Hors service',
  STANDARD: 'Standard', PMR: 'PMR', VIP: 'VIP', ABONNE: 'Abonné',
  CONFIRMEE: 'Confirmée', EN_COURS: 'En cours', TERMINEE: 'Terminée', ANNULEE: 'Annulée',
  A_VENIR: 'À venir', ACTIF: 'Actif', EXPIRE: 'Expiré', ANNULE: 'Annulé',
  JOURNALIER: 'Journalier', HEBDOMADAIRE: 'Hebdomadaire', MENSUEL: 'Mensuel', ANNUEL: 'Annuel',
  VOITURE: 'Voiture', MOTO: 'Moto', UTILITAIRE: 'Utilitaire'
};

const TONES: Record<string, string> = {
  LIBRE: 'green', ACTIF: 'green', CONFIRMEE: 'green', TERMINEE: 'green',
  OCCUPEE: 'red', ANNULEE: 'red', ANNULE: 'red', EXPIRE: 'red',
  RESERVEE: 'amber', A_VENIR: 'amber', EN_COURS: 'amber',
  VIP: 'blue', PMR: 'blue', ABONNE: 'blue'
};

/** Libellé français d'une valeur d'enum du backend (A_VENIR → « À venir »). */
@Pipe({ name: 'label' })
export class LabelPipe implements PipeTransform {
  transform(value: string | null | undefined): string {
    return value ? (LABELS[value] ?? value) : '—';
  }
}

/** Montant en ariary : 1234567 → « 1 234 567 Ar ». */
@Pipe({ name: 'ar' })
export class ArPipe implements PipeTransform {
  transform(value: number | null | undefined): string {
    if (value === null || value === undefined) { return '—'; }
    return Math.round(value).toString().replace(/\B(?=(\d{3})+(?!\d))/g, '\u00A0') + '\u00A0Ar';
  }
}

@Component({
  selector: 'app-badge',
  imports: [LabelPipe],
  template: `<span class="badge" [class]="'badge ' + tone()">{{ value() | label }}</span>`
})
export class Badge {
  readonly value = input.required<string>();
  tone(): string { return TONES[this.value()] ?? ''; }
}

@Component({
  selector: 'app-pager',
  template: `
    @if (page(); as p) {
      @if (p.totalPages > 1) {
        <div class="pager">
          @for (i of pages(); track i) {
            <button type="button" [class.on]="i === p.number" (click)="pageChange.emit(i)">{{ i + 1 }}</button>
          }
        </div>
      }
    }`
})
export class Pager {
  readonly page = input.required<Page<unknown> | null>();
  readonly pageChange = output<number>();
  pages(): number[] {
    const p = this.page();
    return p ? Array.from({ length: p.totalPages }, (_, i) => i) : [];
  }
}
