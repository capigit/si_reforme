import { DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ChartConfiguration, ChartData } from 'chart.js';
import { BaseChartDirective } from 'ng2-charts';
import { DashboardService } from '../dashboard.service';
import { DashboardSummary } from '../../../core/models/dashboard.model';
import { STATUT_REFORME_LABELS } from '../../../core/models/reforme.model';

const STATUT_COLORS: Record<string, string> = {
  NON_DEMARREE: '#9497a1',
  EN_COURS: '#2a2f55',
  ACHEVEE: '#3e8b5f',
  EN_RETARD: '#c4472e',
  SUSPENDUE: '#a8681f',
};

@Component({
  selector: 'app-dashboard',
  imports: [DecimalPipe, MatCardModule, MatProgressSpinnerModule, BaseChartDirective],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class Dashboard implements OnInit {
  private readonly dashboardService = inject(DashboardService);

  readonly loading = signal(true);
  readonly summary = signal<DashboardSummary | null>(null);

  readonly statutChartData = computed<ChartData<'doughnut'>>(() => {
    const data = this.summary();
    if (!data) return { labels: [], datasets: [{ data: [] }] };
    return {
      labels: data.reformesParStatut.map((s) => STATUT_REFORME_LABELS[s.statut]),
      datasets: [
        {
          data: data.reformesParStatut.map((s) => s.total),
          backgroundColor: data.reformesParStatut.map((s) => STATUT_COLORS[s.statut] ?? '#a1a1aa'),
        },
      ],
    };
  });

  readonly poleChartData = computed<ChartData<'bar'>>(() => {
    const data = this.summary();
    if (!data) return { labels: [], datasets: [{ data: [] }] };
    return {
      labels: data.reformesParPole.map((p) => p.poleNom),
      datasets: [
        {
          label: 'Avancement moyen (%)',
          data: data.reformesParPole.map((p) => Math.round(p.avancementMoyen)),
          backgroundColor: '#171b2e',
        },
      ],
    };
  });

  readonly axeChartData = computed<ChartData<'bar'>>(() => {
    const data = this.summary();
    if (!data) return { labels: [], datasets: [{ data: [] }] };
    return {
      labels: data.progressionParAxe.map((a) => a.axeNom),
      datasets: [
        {
          label: 'Avancement moyen (%)',
          data: data.progressionParAxe.map((a) => Math.round(a.avancementMoyen)),
          backgroundColor: '#e0a72e',
        },
      ],
    };
  });

  readonly barOptions: ChartConfiguration<'bar'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    indexAxis: 'y',
    scales: { x: { min: 0, max: 100 } },
    plugins: { legend: { display: false } },
  };

  readonly doughnutOptions: ChartConfiguration<'doughnut'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
  };

  ngOnInit(): void {
    this.dashboardService.getSummary().subscribe((summary) => {
      this.summary.set(summary);
      this.loading.set(false);
    });
  }
}
