/**
 * Petits composants et pipes réutilisés par tous les écrans.
 *   <app-badge [valeur]="demande.statut" />   → badge coloré « En analyse »
 *   <app-avatar [nom]="patient.nom + ' ' + patient.prenom" />
 *   {{ montant | fcfa }}                        → « 12 500 FCFA »
 */
import { Component, Pipe, PipeTransform, computed, input } from '@angular/core';
import { LIBELLES, initiales } from './libelles';

@Component({
  selector: 'app-badge',
  template: `<span class="badge badge--{{ info().couleur }}">{{ info().libelle }}</span>`,
})
export class Badge {
  /** Valeur d'énumération, ex. "EN_ANALYSE", "CONFORME", "ELEVE"… */
  readonly valeur = input.required<string>();
  protected readonly info = computed(
    () => LIBELLES[this.valeur()] ?? { libelle: this.valeur(), couleur: 'gris' },
  );
}

@Component({
  selector: 'app-avatar',
  template: `<span class="avatar" [class.avatar--petit]="petit()">{{ lettres() }}</span>`,
})
export class Avatar {
  readonly nom = input.required<string>();
  readonly petit = input(false);
  protected readonly lettres = computed(() => initiales(this.nom()));
}

@Pipe({ name: 'fcfa' })
export class FcfaPipe implements PipeTransform {
  transform(montant: number | null | undefined): string {
    if (montant === null || montant === undefined) return '—';
    return `${Math.round(montant).toLocaleString('fr-FR')} FCFA`;
  }
}

/** Libellé français d'une énumération sans badge : {{ 'DOMICILE' | libelle }} */
@Pipe({ name: 'libelle' })
export class LibellePipe implements PipeTransform {
  transform(valeur: string | null | undefined): string {
    return valeur ? (LIBELLES[valeur]?.libelle ?? valeur) : '—';
  }
}
