import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { UserService } from '../user.service';
import { ReferentielService } from '../../referentiels/referentiel.service';
import { UserResponse } from '../../../core/models/user.model';
import { ROLE_LABELS, getRoleLabel } from '../../../core/models/role.model';
import { Pole } from '../../../core/models/referentiel.model';
import { UserFormDialog, UserFormDialogData } from '../user-form-dialog/user-form-dialog';
import { StatusBadge } from '../../../shared/components/status-badge/status-badge';
import { ConfirmDialog, ConfirmDialogData } from '../../../shared/components/confirm-dialog/confirm-dialog';

@Component({
  selector: 'app-user-list',
  imports: [DatePipe, MatTableModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule, StatusBadge],
  templateUrl: './user-list.html',
  styleUrl: './user-list.scss',
})
export class UserList implements OnInit {
  private readonly userService = inject(UserService);
  private readonly referentielService = inject(ReferentielService);
  private readonly dialog = inject(MatDialog);

  readonly roleLabels = ROLE_LABELS;
  readonly roleLabel = getRoleLabel;
  readonly displayedColumns = ['nom', 'email', 'role', 'pole', 'actif', 'derniereConnexion', 'actions'];

  readonly loading = signal(true);
  readonly users = signal<UserResponse[]>([]);
  readonly poles = signal<Pole[]>([]);

  ngOnInit(): void {
    this.referentielService.listPoles().subscribe((poles) => this.poles.set(poles));
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.userService.list(0, 100).subscribe((page) => {
      this.users.set(page.content);
      this.loading.set(false);
    });
  }

  openCreateDialog(): void {
    const data: UserFormDialogData = { user: null, poles: this.poles() };
    this.dialog
      .open(UserFormDialog, { data })
      .afterClosed()
      .subscribe((result) => {
        if (result) this.load();
      });
  }

  openEditDialog(user: UserResponse): void {
    const data: UserFormDialogData = { user, poles: this.poles() };
    this.dialog
      .open(UserFormDialog, { data })
      .afterClosed()
      .subscribe((result) => {
        if (result) this.load();
      });
  }

  toggleActive(user: UserResponse): void {
    if (!user.actif) {
      this.userService.activate(user.id).subscribe(() => this.load());
      return;
    }

    const data: ConfirmDialogData = {
      title: 'Désactiver le compte',
      message: `Confirmez-vous la désactivation du compte de ${user.prenom} ${user.nom} ? `
        + "L'utilisateur ne pourra plus se connecter tant que le compte n'est pas réactivé.",
      confirmLabel: 'Désactiver',
    };
    this.dialog
      .open(ConfirmDialog, { data })
      .afterClosed()
      .subscribe((confirmed) => {
        if (confirmed) {
          this.userService.deactivate(user.id).subscribe(() => this.load());
        }
      });
  }
}
