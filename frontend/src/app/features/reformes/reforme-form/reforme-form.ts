import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatButtonModule } from '@angular/material/button';
import { MatSliderModule } from '@angular/material/slider';
import { ReformeService } from '../reforme.service';
import { ReferentielService } from '../../referentiels/referentiel.service';
import { UserService } from '../../users/user.service';
import { AuthService } from '../../../core/auth/auth.service';
import { ALL_STATUTS_REFORME, STATUT_REFORME_LABELS } from '../../../core/models/reforme.model';
import { Pole, AxeStrategique, StructurePorteuse } from '../../../core/models/referentiel.model';
import { UserResponse } from '../../../core/models/user.model';

function toIsoDate(date: Date | string | null): string | null {
  if (!date) return null;
  if (typeof date === 'string') return date;
  return date.toISOString().substring(0, 10);
}

@Component({
  selector: 'app-reforme-form',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatDatepickerModule,
    MatButtonModule,
    MatSliderModule,
  ],
  templateUrl: './reforme-form.html',
  styleUrl: './reforme-form.scss',
})
export class ReformeForm implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly reformeService = inject(ReformeService);
  private readonly referentielService = inject(ReferentielService);
  private readonly userService = inject(UserService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  readonly authService = inject(AuthService);

  readonly statutLabels = STATUT_REFORME_LABELS;
  readonly allStatuts = ALL_STATUTS_REFORME;

  readonly poles = signal<Pole[]>([]);
  readonly axes = signal<AxeStrategique[]>([]);
  readonly structures = signal<StructurePorteuse[]>([]);
  readonly users = signal<UserResponse[]>([]);

  readonly reformeId = signal<number | null>(null);
  readonly saving = signal(false);
  readonly isChefPole = this.authService.hasAnyRole(['CHEF_POLE']);

  readonly form = this.fb.group({
    intitule: ['', [Validators.required, Validators.maxLength(255)]],
    description: [''],
    axeStrategiqueId: [null as number | null],
    poleId: [null as number | null, Validators.required],
    structurePorteuseId: [null as number | null],
    responsableId: [null as number | null],
    dateDebut: [null as Date | null],
    dateFinPrevue: [null as Date | null],
    dateFinReelle: [null as Date | null],
    statut: ['NON_DEMARREE', Validators.required],
    niveauAvancement: [0, [Validators.required, Validators.min(0), Validators.max(100)]],
  });

  ngOnInit(): void {
    this.referentielService.listPoles().subscribe((poles) => {
      this.poles.set(poles);
      const user = this.authService.currentUser();
      if (this.isChefPole && user?.poleId) {
        this.form.patchValue({ poleId: user.poleId });
      }
    });
    this.referentielService.listAxes().subscribe((axes) => this.axes.set(axes));
    this.referentielService.listStructures().subscribe((structures) => this.structures.set(structures));
    this.userService.directory().subscribe((users) => this.users.set(users));

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      const id = Number(idParam);
      this.reformeId.set(id);
      this.reformeService.get(id).subscribe((reforme) => {
        this.form.patchValue({
          ...reforme,
          dateDebut: reforme.dateDebut ? new Date(reforme.dateDebut) : null,
          dateFinPrevue: reforme.dateFinPrevue ? new Date(reforme.dateFinPrevue) : null,
          dateFinReelle: reforme.dateFinReelle ? new Date(reforme.dateFinReelle) : null,
        });
      });
    }
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const raw = this.form.getRawValue();
    const request = {
      intitule: raw.intitule!,
      description: raw.description || null,
      axeStrategiqueId: raw.axeStrategiqueId,
      poleId: raw.poleId!,
      structurePorteuseId: raw.structurePorteuseId,
      responsableId: raw.responsableId,
      dateDebut: toIsoDate(raw.dateDebut),
      dateFinPrevue: toIsoDate(raw.dateFinPrevue),
      dateFinReelle: toIsoDate(raw.dateFinReelle),
      statut: raw.statut as never,
      niveauAvancement: raw.niveauAvancement!,
    };

    const id = this.reformeId();
    const request$ = id ? this.reformeService.update(id, request) : this.reformeService.create(request);
    request$.subscribe({
      next: (reforme) => this.router.navigate(['/reformes', reforme.id]),
      error: () => this.saving.set(false),
    });
  }
}
