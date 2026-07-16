import { Component, computed, input } from '@angular/core';

export type BadgeTone = 'neutral' | 'success' | 'warn' | 'danger' | 'info';

const STATUT_REFORME_TONES: Record<string, BadgeTone> = {
  NON_DEMARREE: 'neutral',
  EN_COURS: 'info',
  ACHEVEE: 'success',
  EN_RETARD: 'danger',
  SUSPENDUE: 'warn',
};

const ETAT_EXECUTION_TONES: Record<string, BadgeTone> = {
  NON_DEMARREE: 'neutral',
  EN_COURS: 'info',
  TERMINEE: 'success',
  EN_RETARD: 'danger',
};

@Component({
  selector: 'app-status-badge',
  imports: [],
  templateUrl: './status-badge.html',
  styleUrl: './status-badge.scss',
})
export class StatusBadge {
  readonly label = input.required<string>();
  readonly code = input<string>('');
  readonly tone = input<BadgeTone | ''>('');

  readonly resolvedTone = computed<BadgeTone>(() => {
    if (this.tone()) {
      return this.tone() as BadgeTone;
    }
    return STATUT_REFORME_TONES[this.code()] ?? ETAT_EXECUTION_TONES[this.code()] ?? 'neutral';
  });
}
