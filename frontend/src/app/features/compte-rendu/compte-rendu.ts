import { DatePipe, Location } from '@angular/common';
import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import { API_CONFIG } from '../../core/api/api.config';
import { ApiService, messageErreur } from '../../core/api/api.service';
import { CompteRendu, Demande, Patient, Resultat } from '../../core/models/models';
import { AuthService } from '../../core/services/auth.service';
import { PortailService } from '../../core/services/autres.service';
import { DemandeService } from '../../core/services/demande.service';
import { PatientService } from '../../core/services/patient.service';
import { ResultatService } from '../../core/services/resultat.service';
import { calculerAge } from '../../shared/libelles';
import { Badge } from '../../shared/ui';

/**
 * M8 – Compte rendu d'analyses (aperçu imprimable).
 * Contenu exigé par le dossier : en-tête du laboratoire, identité du patient,
 * tableau examen / résultat / valeurs de référence / indicateur, commentaires,
 * signature du biologiste.
 *
 * ➜ Back-end : le PDF officiel est produit par OpenPDF sur
 *   GET /api/demandes/{id}/rapport. Pour un PATIENT, ces routes doivent
 *   vérifier que la demande lui appartient et qu'elle est validée (RG7).
 */
@Component({
  selector: 'app-compte-rendu',
  imports: [DatePipe, Badge],
  templateUrl: './compte-rendu.html',
  styleUrl: './compte-rendu.scss',
})
export class CompteRenduPage {
  private readonly demandeService = inject(DemandeService);
  private readonly resultatService = inject(ResultatService);
  private readonly patientService = inject(PatientService);
  private readonly portail = inject(PortailService);
  private readonly auth = inject(AuthService);
  private readonly api = inject(ApiService);
  protected readonly location = inject(Location);

  readonly id = input.required<string>();

  protected readonly demande = signal<Demande | null>(null);
  protected readonly patient = signal<Patient | null>(null);
  protected readonly resultats = signal<Resultat[]>([]);
  protected readonly compteRendu = signal<CompteRendu | null>(null);
  protected readonly erreur = signal('');
  protected readonly age = calculerAge;

  /** Nombre de résultats hors normes : affiché dans le commentaire. */
  protected readonly horsNormes = computed(() => this.resultats().filter((r) => r.indicateur && r.indicateur !== 'NORMAL'));
  protected readonly codesHorsNormes = computed(() => this.horsNormes().map((r) => r.examenCode).join(', '));

  constructor() {
    effect(() => this.charger(Number(this.id())));
  }

  protected imprimer(): void {
    window.print();
  }

  /**
   * Télécharge le PDF généré par le back-end (en mode fictif : impression).
   * La requête passe par HttpClient pour que l'intercepteur ajoute le jeton JWT.
   */
  protected telecharger(): void {
    if (API_CONFIG.utiliserDonneesFictives) return this.imprimer();
    this.api.telecharger(`/demandes/${this.id()}/rapport`).subscribe({
      next: (pdf) => {
        const url = URL.createObjectURL(pdf);
        const lien = document.createElement('a');
        lien.href = url;
        lien.download = `compte-rendu-${this.demande()?.numero ?? this.id()}.pdf`;
        lien.click();
        setTimeout(() => URL.revokeObjectURL(url), 10000);
      },
      error: (e) => this.erreur.set(messageErreur(e)),
    });
  }

  private charger(id: number): void {
    // Le patient qui ouvre son compte rendu le fait passer à « REMISE » (T5).
    if (this.auth.aLeRole('PATIENT')) this.portail.ouvrirCompteRendu(id).subscribe();

    forkJoin({
      d: this.demandeService.obtenir(id),
      r: this.resultatService.deLaDemande(id),
      cr: this.demandeService.compteRendu(id),
    }).subscribe({
      next: (x) => {
        this.demande.set(x.d);
        this.resultats.set(x.r);
        this.compteRendu.set(x.cr);
        // Le patient lit son propre dossier via le portail ; le personnel via /patients/{id}.
        const dossier = this.auth.aLeRole('PATIENT')
          ? this.portail.monDossier()
          : this.patientService.obtenir(x.d.patientId);
        dossier.subscribe((p) => this.patient.set(p));
      },
      error: () => this.erreur.set("Le compte rendu n'est pas encore disponible : la demande doit être validée."),
    });
  }
}
