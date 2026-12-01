import { DatePipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { Echantillon } from '../../core/models/models';
import { CodeBarres } from '../../shared/code-barres';
import { LibellePipe } from '../../shared/ui';

/**
 * M6 – Étiquette imprimable d'un échantillon (identifiant + code-barres Code 128).
 * Le bouton « Imprimer » lance l'impression du navigateur ; le reste de la page
 * est masqué grâce à la classe « pas-imprimer ».
 */
@Component({
  selector: 'app-etiquette',
  imports: [DatePipe, CodeBarres, LibellePipe],
  template: `
    <div class="modale-fond" (click)="ferme.emit()">
      <div class="modale" (click)="$event.stopPropagation()">
        <h2 class="pas-imprimer">Étiquette de l'échantillon</h2>

        <div class="etiquette">
          <div class="etiquette__haut">
            <strong>LaboSanté</strong>
            <span>{{ echantillon().typeEchantillon | libelle }}</span>
          </div>
          <app-code-barres [valeur]="echantillon().codeBarres" />
          <div class="etiquette__bas">
            <div><strong>{{ echantillon().patientNom }}</strong></div>
            <div>{{ echantillon().demandeNumero }} · {{ echantillon().datePrelevement | date: 'dd/MM/yyyy HH:mm' }}</div>
          </div>
        </div>

        <p class="doux petit pas-imprimer">Identifiant unique et non modifiable, généré par le système (RG3).</p>
        <div class="modale__pied pas-imprimer">
          <button class="btn" (click)="ferme.emit()">Fermer</button>
          <button class="btn btn--primaire" (click)="imprimer()"><span class="icone">print</span>Imprimer</button>
        </div>
      </div>
    </div>
  `,
  styles: `
    .etiquette { border: 2px dashed var(--bordure); border-radius: 12px; padding: 14px; display: grid; gap: 8px;
      justify-items: center; background: #fff; max-width: 360px; margin: 0 auto; }
    .etiquette__haut { width: 100%; display: flex; justify-content: space-between; font-size: 13px; }
    .etiquette__bas { text-align: center; font-size: 12px; }
    @media print {
      .modale-fond { position: static; background: none; padding: 0; }
      .modale { box-shadow: none; padding: 0; }
    }
  `,
})
export class EtiquetteEchantillon {
  readonly echantillon = input.required<Echantillon>();
  readonly ferme = output<void>();

  protected imprimer(): void {
    window.print();
  }
}
