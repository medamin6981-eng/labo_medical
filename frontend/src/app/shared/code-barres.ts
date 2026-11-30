import { Component, computed, input } from '@angular/core';

/**
 * Affiche un code-barres Code 128 (jeu B) en SVG, à partir d'un texte.
 * Exemple : <app-code-barres valeur="ECH-2026-000123" />
 *
 * Le back-end génère aussi l'image avec ZXing pour le PDF ; ici on la dessine
 * directement dans le navigateur pour l'étiquette imprimable (M6).
 */

// Largeurs des barres/espaces pour chaque valeur 0 à 106 (norme Code 128).
const MOTIFS = (
  '212222 222122 222221 121223 121322 131222 122213 122312 132212 221213 221312 231212 112232 122132 ' +
  '122231 113222 123122 123221 223211 221132 221231 213212 223112 312131 311222 321122 321221 312212 ' +
  '322112 322211 212123 212321 232121 111323 131123 131321 112313 132113 132311 211313 231113 231311 ' +
  '112133 112331 132131 113123 113321 133121 313121 211331 231131 213113 213311 213131 311123 311321 ' +
  '331121 312113 312311 332111 314111 221411 431111 111224 111422 121124 121421 141122 141221 112214 ' +
  '112412 122114 122411 142112 142211 241211 221114 413111 241112 134111 111242 121142 121241 114212 ' +
  '124112 124211 411212 421112 421211 212141 214121 412121 111143 111341 131141 114113 114311 411113 ' +
  '411311 113141 114131 311141 411131 211412 211214 211232 2331112'
).split(' ');
const DEBUT_B = 104;
const STOP = 106;

@Component({
  selector: 'app-code-barres',
  template: `
    <svg [attr.viewBox]="'0 0 ' + largeur() + ' 60'" class="code-barres__svg"
         preserveAspectRatio="none" role="img" [attr.aria-label]="'Code-barres ' + valeur()">
      <rect [attr.width]="largeur()" height="60" fill="#fff" />
      @for (b of barres(); track $index) {
        <rect [attr.x]="b.x" y="0" [attr.width]="b.l" height="60" fill="#111" />
      }
    </svg>
    <div class="code-barres__texte">{{ valeur() }}</div>
  `,
  styles: `
    :host { display: flex; flex-direction: column; align-items: center; width: 100%; }
    .code-barres__svg { width: 100%; max-width: 300px; height: 70px; }
    .code-barres__texte { font-family: monospace; font-size: 13px; letter-spacing: 2px; }
  `,
})
export class CodeBarres {
  readonly valeur = input.required<string>();

  /** Suite de valeurs : départ B, caractères, somme de contrôle, stop. */
  private readonly codes = computed(() => {
    const car = [...this.valeur()].map((c) => c.charCodeAt(0) - 32);
    const controle = car.reduce((s, v, i) => s + v * (i + 1), DEBUT_B) % 103;
    return [DEBUT_B, ...car, controle, STOP];
  });

  /** Position (x) et largeur (l) de chaque barre noire, marge de 10 de chaque côté. */
  protected readonly barres = computed(() => {
    const res: { x: number; l: number }[] = [];
    let x = 10;
    for (const code of this.codes()) {
      [...MOTIFS[code]].forEach((w, i) => {
        const l = Number(w);
        if (i % 2 === 0) res.push({ x, l }); // indices pairs = barres
        x += l;
      });
    }
    return res;
  });

  protected readonly largeur = computed(() => {
    const total = this.codes().reduce((s, c) => s + [...MOTIFS[c]].reduce((a, w) => a + Number(w), 0), 0);
    return total + 20;
  });
}
