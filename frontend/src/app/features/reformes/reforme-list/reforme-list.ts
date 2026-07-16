import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ReactiveFormsModule, FormBuilder } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { debounceTime } from 'rxjs';
import { ReformeService } from '../reforme.service';
import { ReferentielService } from '../../referentiels/referentiel.service';
import { ReportService } from '../../reports/report.service';
import { AuthService } from '../../../core/auth/auth.service';
import {
  Reforme,
  ALL_STATUTS_REFORME,
  STATUT_REFORME_LABELS,
  getStatutReformeLabel,
} from '../../../core/models/reforme.model';
import { Pole, AxeStrategique } from '../../../core/models/referentiel.model';
import { StatusBadge } from '../../../shared/components/status-badge/status-badge';

@Component({
  selector: 'app-reforme-list',
  imports: [
    DatePipe,
    ReactiveFormsModule,
    RouterLink,
    MatTableModule,
    MatPaginatorModule,
    MatFormFieldModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    MatProgressSpinnerModule,
    StatusBadge,
  ],
  templateUrl: './reforme-list.html',
  styleUrl: './reforme-list.scss',
})
export class ReformeList implements OnInit {
  private readonly reformeService = inject(ReformeService);
  private readonly referentielService = inject(ReferentielService);
  private readonly reportService = inject(ReportService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);
  readonly authService = inject(AuthService);

  readonly exporting = signal(false);

  readonly displayedColumns = ['intitule', 'pole', 'axe', 'statut', 'avancement', 'dateFinPrevue'];
  readonly statutLabels = STATUT_REFORME_LABELS;
  readonly allStatuts = ALL_STATUTS_REFORME;
  readonly statutLabel = getStatutReformeLabel;

  readonly loading = signal(true);
  readonly reformes = signal<Reforme[]>([]);
  readonly totalElements = signal(0);
  readonly pageIndex = signal(0);
  readonly pageSize = signal(10);

  readonly poles = signal<Pole[]>([]);
  readonly axes = signal<AxeStrategique[]>([]);

  readonly filterForm = this.fb.group({
    poleId: [null as number | null],
    statut: [null as string | null],
    axeId: [null as number | null],
  });

  canCreate(): boolean {
    return this.authService.hasAnyRole(['ADMIN', 'CHEF_POLE']);
  }

  ngOnInit(): void {
    this.referentielService.listPoles().subscribe((poles) => this.poles.set(poles));
    this.referentielService.listAxes().subscribe((axes) => this.axes.set(axes));
    this.filterForm.valueChanges.pipe(debounceTime(200)).subscribe(() => {
      this.pageIndex.set(0);
      this.load();
    });
    this.load();
  }

  load(): void {
    this.loading.set(true);
    const { poleId, statut, axeId } = this.filterForm.value;
    this.reformeService
      .list({
        poleId: poleId ?? undefined,
        statut: (statut as never) ?? undefined,
        axeId: axeId ?? undefined,
        page: this.pageIndex(),
        size: this.pageSize(),
      })
      .subscribe((page) => {
        this.reformes.set(page.content);
        this.totalElements.set(page.totalElements);
        this.loading.set(false);
      });
  }

  onPage(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.load();
  }

  openDetail(reforme: Reforme): void {
    this.router.navigate(['/reformes', reforme.id]);
  }

  private currentFilters() {
    const { poleId, statut, axeId } = this.filterForm.value;
    return { poleId: poleId ?? undefined, statut: (statut as never) ?? undefined, axeId: axeId ?? undefined };
  }

  exportExcel(): void {
    this.exporting.set(true);
    this.reportService.exportExcel(this.currentFilters()).subscribe({
      next: (blob) => {
        this.reportService.triggerDownload(blob, 'reformes.xlsx');
        this.exporting.set(false);
      },
      error: () => this.exporting.set(false),
    });
  }

  exportGlobalPdf(): void {
    this.exporting.set(true);
    this.reportService.exportGlobalPdf(this.currentFilters()).subscribe({
      next: (blob) => {
        this.reportService.triggerDownload(blob, 'etat_global_reformes.pdf');
        this.exporting.set(false);
      },
      error: () => this.exporting.set(false),
    });
  }
}
