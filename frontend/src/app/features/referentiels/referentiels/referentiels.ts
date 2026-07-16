import { Component, OnInit, inject, signal } from '@angular/core';
import { MatTabsModule } from '@angular/material/tabs';
import { MatButtonModule } from '@angular/material/button';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { ReferentielService } from '../referentiel.service';
import { AxeStrategique, Pole, StructurePorteuse } from '../../../core/models/referentiel.model';
import {
  ReferentielFormDialog,
  ReferentielFormDialogData,
  ReferentielItem,
  ReferentielKind,
} from '../referentiel-form-dialog/referentiel-form-dialog';

@Component({
  selector: 'app-referentiels',
  imports: [MatTabsModule, MatButtonModule, MatListModule, MatIconModule, MatCardModule],
  templateUrl: './referentiels.html',
  styleUrl: './referentiels.scss',
})
export class Referentiels implements OnInit {
  private readonly referentielService = inject(ReferentielService);
  private readonly dialog = inject(MatDialog);

  readonly poles = signal<Pole[]>([]);
  readonly axes = signal<AxeStrategique[]>([]);
  readonly structures = signal<StructurePorteuse[]>([]);

  ngOnInit(): void {
    this.reloadAll();
  }

  private reloadAll(): void {
    this.referentielService.listPoles().subscribe((poles) => this.poles.set(poles));
    this.referentielService.listAxes().subscribe((axes) => this.axes.set(axes));
    this.referentielService.listStructures().subscribe((structures) => this.structures.set(structures));
  }

  openDialog(kind: ReferentielKind, item: ReferentielItem | null): void {
    const data: ReferentielFormDialogData = { kind, item };
    this.dialog
      .open(ReferentielFormDialog, { data })
      .afterClosed()
      .subscribe((result) => {
        if (result) this.reloadAll();
      });
  }
}
