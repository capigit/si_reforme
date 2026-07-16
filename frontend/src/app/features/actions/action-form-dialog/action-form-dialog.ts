import { Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatButtonModule } from '@angular/material/button';
import { ActionService } from '../action.service';
import { ActionItem, ALL_ETATS_EXECUTION, ETAT_EXECUTION_LABELS } from '../../../core/models/action.model';
import { UserResponse } from '../../../core/models/user.model';

export interface ActionFormDialogData {
  reformeId: number;
  action: ActionItem | null;
  users: UserResponse[];
}

function toIsoDate(date: Date | string | null): string | null {
  if (!date) return null;
  if (typeof date === 'string') return date;
  return date.toISOString().substring(0, 10);
}

@Component({
  selector: 'app-action-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatDatepickerModule,
    MatButtonModule,
  ],
  templateUrl: './action-form-dialog.html',
  styleUrl: './action-form-dialog.scss',
})
export class ActionFormDialog {
  readonly data = inject<ActionFormDialogData>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<ActionFormDialog>);
  private readonly fb = inject(FormBuilder);
  private readonly actionService = inject(ActionService);

  readonly saving = signal(false);
  readonly etatLabels = ETAT_EXECUTION_LABELS;
  readonly allEtats = ALL_ETATS_EXECUTION;

  readonly form = this.fb.group({
    intitule: [this.data.action?.intitule ?? '', Validators.required],
    description: [this.data.action?.description ?? ''],
    responsableId: [this.data.action?.responsableId ?? (null as number | null)],
    echeance: [this.data.action?.echeance ? new Date(this.data.action.echeance) : (null as Date | null)],
    indicateurAssocie: [this.data.action?.indicateurAssocie ?? ''],
    etatExecution: [this.data.action?.etatExecution ?? 'NON_DEMARREE'],
    commentaires: [this.data.action?.commentaires ?? ''],
  });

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
      responsableId: raw.responsableId,
      echeance: toIsoDate(raw.echeance ?? null),
      indicateurAssocie: raw.indicateurAssocie || null,
      etatExecution: raw.etatExecution as never,
      commentaires: raw.commentaires || null,
    };

    const request$ = this.data.action
      ? this.actionService.update(this.data.reformeId, this.data.action.id, request)
      : this.actionService.create(this.data.reformeId, request);

    request$.subscribe({
      next: (action) => this.dialogRef.close(action),
      error: () => this.saving.set(false),
    });
  }

  cancel(): void {
    this.dialogRef.close(null);
  }
}
