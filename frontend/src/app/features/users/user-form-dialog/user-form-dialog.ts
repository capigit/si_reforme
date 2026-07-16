import { Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { UserService } from '../user.service';
import { ALL_ROLES, ROLE_LABELS } from '../../../core/models/role.model';
import { Pole } from '../../../core/models/referentiel.model';
import { UserResponse } from '../../../core/models/user.model';

export interface UserFormDialogData {
  user: UserResponse | null;
  poles: Pole[];
}

@Component({
  selector: 'app-user-form-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule],
  templateUrl: './user-form-dialog.html',
  styleUrl: './user-form-dialog.scss',
})
export class UserFormDialog {
  readonly data = inject<UserFormDialogData>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<UserFormDialog>);
  private readonly fb = inject(FormBuilder);
  private readonly userService = inject(UserService);

  readonly saving = signal(false);
  readonly roleLabels = ROLE_LABELS;
  readonly allRoles = ALL_ROLES;
  readonly isEdit = !!this.data.user;

  readonly form = this.fb.group({
    nom: [this.data.user?.nom ?? '', Validators.required],
    prenom: [this.data.user?.prenom ?? '', Validators.required],
    email: [this.data.user?.email ?? '', [Validators.required, Validators.email]],
    motDePasse: ['', this.isEdit ? [] : [Validators.required, Validators.minLength(8)]],
    role: [this.data.user?.role ?? 'LECTEUR', Validators.required],
    poleId: [this.data.user?.poleId ?? (null as number | null)],
  });

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const raw = this.form.getRawValue();

    if (this.isEdit && this.data.user) {
      this.userService
        .update(this.data.user.id, {
          nom: raw.nom!,
          prenom: raw.prenom!,
          email: raw.email!,
          role: raw.role as never,
          poleId: raw.poleId,
        })
        .subscribe({
          next: (user) => {
            if (raw.motDePasse) {
              this.userService.changePassword(user.id, raw.motDePasse).subscribe({
                next: () => this.dialogRef.close(user),
                error: () => this.saving.set(false),
              });
            } else {
              this.dialogRef.close(user);
            }
          },
          error: () => this.saving.set(false),
        });
    } else {
      this.userService
        .create({
          nom: raw.nom!,
          prenom: raw.prenom!,
          email: raw.email!,
          motDePasse: raw.motDePasse!,
          role: raw.role as never,
          poleId: raw.poleId,
        })
        .subscribe({
          next: (user) => this.dialogRef.close(user),
          error: () => this.saving.set(false),
        });
    }
  }

  cancel(): void {
    this.dialogRef.close(null);
  }
}
