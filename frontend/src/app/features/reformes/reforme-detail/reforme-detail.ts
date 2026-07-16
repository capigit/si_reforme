import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDialog } from '@angular/material/dialog';
import { ReformeService } from '../reforme.service';
import { ActionService } from '../../actions/action.service';
import { DocumentService } from '../../documents/document.service';
import { UserService } from '../../users/user.service';
import { ReportService } from '../../reports/report.service';
import { AuthService } from '../../../core/auth/auth.service';
import { Reforme, STATUT_REFORME_LABELS, getStatutReformeLabel } from '../../../core/models/reforme.model';
import { ActionItem, ETAT_EXECUTION_LABELS, getEtatExecutionLabel } from '../../../core/models/action.model';
import { DocumentItem } from '../../../core/models/document.model';
import { UserResponse } from '../../../core/models/user.model';
import { StatusBadge } from '../../../shared/components/status-badge/status-badge';
import { ActionFormDialog, ActionFormDialogData } from '../../actions/action-form-dialog/action-form-dialog';
import {
  DocumentUploadDialog,
  DocumentUploadDialogData,
} from '../../documents/document-upload-dialog/document-upload-dialog';

@Component({
  selector: 'app-reforme-detail',
  imports: [
    DatePipe,
    RouterLink,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatTableModule,
    MatProgressBarModule,
    MatProgressSpinnerModule,
    StatusBadge,
  ],
  templateUrl: './reforme-detail.html',
  styleUrl: './reforme-detail.scss',
})
export class ReformeDetail implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly reformeService = inject(ReformeService);
  private readonly actionService = inject(ActionService);
  private readonly documentService = inject(DocumentService);
  private readonly userService = inject(UserService);
  private readonly reportService = inject(ReportService);
  private readonly dialog = inject(MatDialog);
  readonly authService = inject(AuthService);

  readonly statutLabels = STATUT_REFORME_LABELS;
  readonly etatLabels = ETAT_EXECUTION_LABELS;
  readonly statutLabel = getStatutReformeLabel;
  readonly etatLabel = getEtatExecutionLabel;
  readonly actionColumns = ['intitule', 'responsable', 'echeance', 'etat'];
  readonly documentColumns = ['nomFichier', 'uploadePar', 'dateUpload', 'actions'];

  readonly loading = signal(true);
  readonly reforme = signal<Reforme | null>(null);
  readonly actions = signal<ActionItem[]>([]);
  readonly documents = signal<DocumentItem[]>([]);
  readonly users = signal<UserResponse[]>([]);
  readonly exporting = signal(false);

  readonly canEdit = computed(() => this.checkPoleScopedRole(['ADMIN', 'CHEF_POLE']));
  readonly canManageActions = computed(() => this.checkPoleScopedRole(['ADMIN', 'CHEF_POLE', 'ASSISTANT_TECHNIQUE']));

  private reformeId!: number;

  ngOnInit(): void {
    this.reformeId = Number(this.route.snapshot.paramMap.get('id'));
    this.userService.directory().subscribe((users) => this.users.set(users));
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.reformeService.get(this.reformeId).subscribe((reforme) => {
      this.reforme.set(reforme);
      this.loading.set(false);
    });
    this.loadActions();
    this.loadDocuments();
  }

  private loadActions(): void {
    this.actionService.list(this.reformeId).subscribe((actions) => this.actions.set(actions));
  }

  private loadDocuments(): void {
    this.documentService.list(this.reformeId).subscribe((documents) => this.documents.set(documents));
  }

  private checkPoleScopedRole(roles: string[]): boolean {
    const user = this.authService.currentUser();
    const reforme = this.reforme();
    if (!user || !reforme || !roles.includes(user.role)) {
      return false;
    }
    if (user.role === 'ADMIN') {
      return true;
    }
    return user.poleId === reforme.poleId;
  }

  openActionDialog(action: ActionItem | null): void {
    const data: ActionFormDialogData = { reformeId: this.reformeId, action, users: this.users() };
    this.dialog
      .open(ActionFormDialog, { data })
      .afterClosed()
      .subscribe((result) => {
        if (result) this.loadActions();
      });
  }

  openDocumentDialog(): void {
    const data: DocumentUploadDialogData = { reformeId: this.reformeId, actions: this.actions() };
    this.dialog
      .open(DocumentUploadDialog, { data })
      .afterClosed()
      .subscribe((result) => {
        if (result) this.loadDocuments();
      });
  }

  downloadDocument(doc: DocumentItem): void {
    this.documentService.download(doc.id).subscribe((blob) => {
      this.reportService.triggerDownload(blob, doc.nomFichier);
    });
  }

  exportSynthesePdf(): void {
    this.exporting.set(true);
    this.reportService.exportSynthesePdf(this.reformeId).subscribe({
      next: (blob) => {
        this.reportService.triggerDownload(blob, `synthese_reforme_${this.reformeId}.pdf`);
        this.exporting.set(false);
      },
      error: () => this.exporting.set(false),
    });
  }
}
