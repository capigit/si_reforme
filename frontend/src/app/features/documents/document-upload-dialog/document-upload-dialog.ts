import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { DocumentService } from '../document.service';
import { ActionItem } from '../../../core/models/action.model';

export interface DocumentUploadDialogData {
  reformeId: number;
  actions: ActionItem[];
}

@Component({
  selector: 'app-document-upload-dialog',
  imports: [FormsModule, MatDialogModule, MatFormFieldModule, MatSelectModule, MatButtonModule, MatIconModule],
  templateUrl: './document-upload-dialog.html',
  styleUrl: './document-upload-dialog.scss',
})
export class DocumentUploadDialog {
  readonly data = inject<DocumentUploadDialogData>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<DocumentUploadDialog>);
  private readonly documentService = inject(DocumentService);

  readonly selectedFile = signal<File | null>(null);
  readonly actionId = signal<number | null>(null);
  readonly uploading = signal(false);
  readonly errorMessage = signal<string | null>(null);

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.selectedFile.set(input.files?.[0] ?? null);
  }

  submit(): void {
    const file = this.selectedFile();
    if (!file) {
      this.errorMessage.set('Veuillez sélectionner un fichier.');
      return;
    }
    this.uploading.set(true);
    this.documentService.upload(this.data.reformeId, file, this.actionId() ?? undefined).subscribe({
      next: (document) => this.dialogRef.close(document),
      error: () => {
        this.uploading.set(false);
        this.errorMessage.set("Échec de l'envoi du fichier.");
      },
    });
  }

  cancel(): void {
    this.dialogRef.close(null);
  }
}
