import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { messageErreur } from '../../core/api/api.service';
import { Bilan, Examen, Patient } from '../../core/models/models';
import { CatalogueService } from '../../core/services/catalogue.service';
import { DemandeService } from '../../core/services/demande.service';
import { PatientService } from '../../core/services/patient.service';
import { calculerAge } from '../../shared/libelles';
import { Avatar, Badge, FcfaPipe } from '../../shared/ui';

/**
 * M4 – Saisie d'une nouvelle demande (réceptionniste).
 * 1. choisir le patient   2. saisir la prescription   3. cocher les examens.
 * Le récapitulatif montre une ESTIMATION des parts (RG11) ; le montant
 * définitif est calculé par le back-end à l'enregistrement.
 */
@Component({
  selector: 'app-demande-formulaire',
  imports: [FormsModule, RouterLink, Avatar, Badge, FcfaPipe],
  templateUrl: './demande-formulaire.html',
  styleUrl: './demande-formulaire.scss',
})
export class DemandeFormulaire implements OnInit {
  private readonly patientService = inject(PatientService);
  private readonly catalogue = inject(CatalogueService);
  private readonly demandeService = inject(DemandeService);
  private readonly router = inject(Router);

  /** ?patient=3 dans l'URL (bouton « Nouvelle demande » de la fiche patient). */
  readonly patientParam = input<string | undefined>(undefined, { alias: 'patient' });
  /** ?rendezVous=… : la demande vient d'un rendez-vous (il passera « Honoré »). */
  readonly rendezVousParam = input<string | undefined>(undefined, { alias: 'rendezVous' });

  protected readonly patients = signal<Patient[]>([]);
  protected readonly examens = signal<Examen[]>([]);
  protected readonly bilans = signal<Bilan[]>([]);
  protected readonly patient = signal<Patient | null>(null);
  protected readonly choisis = signal<Set<number>>(new Set());
  protected readonly recherchePatient = signal('');
  protected readonly erreur = signal('');
  protected readonly enCours = signal(false);
  protected readonly age = calculerAge;

  protected medecin = '';
  protected urgence = false;

  protected readonly patientsTrouves = computed(() => {
    const q = this.recherchePatient().trim().toLowerCase();
    if (q.length < 2) return [];
    return this.patients()
      .filter((p) => p.actif)
      .filter((p) => `${p.nom} ${p.prenom} ${p.numeroDossier} ${p.telephone}`.toLowerCase().includes(q))
      .slice(0, 6);
  });

  /** Examens actifs regroupés par famille. */
  protected readonly parFamille = computed(() => {
    const groupes = new Map<string, Examen[]>();
    for (const e of this.examens().filter((x) => x.actif)) {
      groupes.set(e.familleLibelle, [...(groupes.get(e.familleLibelle) ?? []), e]);
    }
    return [...groupes.entries()].map(([famille, liste]) => ({ famille, liste }));
  });

  protected readonly lignes = computed(() => this.examens().filter((e) => this.choisis().has(e.id)));
  protected readonly total = computed(() => this.lignes().reduce((s, e) => s + e.prix, 0));

  /** Estimation RG11 : part assurance = total × taux (le plafond est appliqué par le back-end). */
  protected readonly estimation = computed(() => {
    const taux = this.patient()?.affiliation?.tauxCouverture ?? 0;
    const assurance = Math.round(this.total() * taux);
    return { assurance, patient: this.total() - assurance };
  });

  ngOnInit(): void {
    forkJoin({ p: this.patientService.lister(), e: this.catalogue.examens(), b: this.catalogue.bilans() }).subscribe((r) => {
      this.patients.set(r.p);
      this.examens.set(r.e);
      this.bilans.set(r.b);
      const id = Number(this.patientParam());
      if (id) this.patient.set(r.p.find((p) => p.id === id) ?? null);
    });
  }

  protected basculer(id: number): void {
    this.choisis.update((s) => {
      const copie = new Set(s);
      if (copie.has(id)) copie.delete(id); else copie.add(id);
      return copie;
    });
  }

  /** Ajoute d'un clic tous les examens d'un bilan. */
  protected ajouterBilan(b: Bilan): void {
    this.choisis.update((s) => new Set([...s, ...b.examenIds]));
  }

  protected choisirPatient(p: Patient): void {
    this.patient.set(p);
    this.recherchePatient.set('');
  }

  protected enregistrer(): void {
    const p = this.patient();
    if (!p) return this.erreur.set('Choisissez un patient.');
    if (!this.medecin.trim()) return this.erreur.set('Indiquez le médecin prescripteur.');
    if (this.choisis().size === 0) return this.erreur.set('Cochez au moins un examen (RG2).');

    this.enCours.set(true);
    this.demandeService
      .creer({
        patientId: p.id,
        medecinPrescripteur: this.medecin,
        urgence: this.urgence,
        examenIds: [...this.choisis()],
        rendezVousId: Number(this.rendezVousParam()) || undefined,
      })
      .subscribe({
        next: (d) => this.router.navigate(['/demandes', d.id]),
        error: (e) => {
          this.erreur.set(messageErreur(e));
          this.enCours.set(false);
        },
      });
  }
}
