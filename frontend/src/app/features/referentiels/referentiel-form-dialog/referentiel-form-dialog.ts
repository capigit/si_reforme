import { Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { Observable } from 'rxjs';
import { ReferentielService } from '../referentiel.service';
import { AxeStrategique, Pole, StructurePorteuse } from '../../../core/models/referentiel.model';

export type ReferentielKind = 'pole' | 'axe' | 'structure';
export type ReferentielItem = Pole | AxeStrategique | StructurePorteuse;

export interface ReferentielFormDialogData {
  kind: ReferentielKind;
  item: ReferentielItem | null;
}

interface KindConfig {
  create: string;
  edit: string;
  nomLabel: string;
  secondLabel: string;
}

const CONFIGS: Record<ReferentielKind, KindConfig> = {
  pole: { create: 'Nouveau pôle', edit: 'Modifier le pôle', nomLabel: 'Nom du pôle', secondLabel: 'Description' },
  axe: {
    create: 'Nouvel axe stratégique',
    edit: "Modifier l'axe stratégique",
    nomLabel: "Nom de l'axe",
    secondLabel: 'Description',
  },
  structure: {
    create: 'Nouvelle structure porteuse',
    edit: 'Modifier la structure porteuse',
    nomLabel: 'Nom de la structure',
    secondLabel: 'Sigle',
  },
};

@Component({
  selector: 'app-referentiel-form-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  templateUrl: './referentiel-form-dialog.html',
  styleUrl: './referentiel-form-dialog.scss',
})
export class ReferentielFormDialog {
  readonly data = inject<ReferentielFormDialogData>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<ReferentielFormDialog>);
  private readonly fb = inject(FormBuilder);
  private readonly referentielService = inject(ReferentielService);

  readonly saving = signal(false);
  readonly isEdit = !!this.data.item;
  readonly config = CONFIGS[this.data.kind];

  readonly form = this.fb.nonNullable.group({
    nom: [this.data.item?.nom ?? '', Validators.required],
    second: [this.secondValue()],
  });

  private secondValue(): string {
    const item = this.data.item;
    if (!item) return '';
    return this.data.kind === 'structure' ? ((item as StructurePorteuse).sigle ?? '') : ((item as Pole).description ?? '');
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const raw = this.form.getRawValue();
    this.buildRequest(raw.nom, raw.second || null).subscribe({
      next: (result) => this.dialogRef.close(result),
      error: () => this.saving.set(false),
    });
  }

  private buildRequest(nom: string, second: string | null): Observable<ReferentielItem> {
    const id = this.data.item?.id;
    if (this.data.kind === 'pole') {
      return id
        ? this.referentielService.updatePole(id, { nom, description: second })
        : this.referentielService.createPole({ nom, description: second });
    }
    if (this.data.kind === 'axe') {
      return id
        ? this.referentielService.updateAxe(id, { nom, description: second })
        : this.referentielService.createAxe({ nom, description: second });
    }
    return id
      ? this.referentielService.updateStructure(id, { nom, sigle: second })
      : this.referentielService.createStructure({ nom, sigle: second });
  }

  cancel(): void {
    this.dialogRef.close(null);
  }
}
