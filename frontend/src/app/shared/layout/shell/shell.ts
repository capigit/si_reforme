import {
  Component,
  DestroyRef,
  ElementRef,
  Injector,
  afterNextRender,
  computed,
  effect,
  inject,
  signal,
  viewChild,
} from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { map } from 'rxjs';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { BreakpointObserver } from '@angular/cdk/layout';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';
import { MatTooltipModule } from '@angular/material/tooltip';
import { AuthService } from '../../../core/auth/auth.service';
import { ROLE_LABELS } from '../../../core/models/role.model';

interface NavItem {
  label: string;
  icon: string;
  path: string;
  roles?: string[];
}

const HANDSET_QUERY = '(max-width: 768px)';
const RAIL_COLLAPSED_KEY = 'ctsprfp_sidenav_collapsed';

@Component({
  selector: 'app-shell',
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatSidenavModule,
    MatListModule,
    MatIconModule,
    MatButtonModule,
    MatMenuModule,
    MatTooltipModule,
  ],
  templateUrl: './shell.html',
  styleUrl: './shell.scss',
})
export class Shell {
  private readonly breakpointObserver = inject(BreakpointObserver);
  private readonly injector = inject(Injector);
  private readonly destroyRef = inject(DestroyRef);
  private readonly sidenavEl = viewChild<unknown, ElementRef<HTMLElement>>('sidenavEl', { read: ElementRef });
  private readonly sidenavContentEl = viewChild<unknown, ElementRef<HTMLElement>>('sidenavContentEl', {
    read: ElementRef,
  });

  private readonly navItems: NavItem[] = [
    { label: 'Tableau de bord', icon: 'dashboard', path: '/tableau-de-bord' },
    { label: 'Réformes', icon: 'flag', path: '/reformes' },
    { label: 'Référentiels', icon: 'category', path: '/referentiels', roles: ['ADMIN'] },
    { label: 'Utilisateurs', icon: 'group', path: '/utilisateurs', roles: ['ADMIN'] },
    { label: "Journal d'audit", icon: 'history', path: '/audit', roles: ['ADMIN', 'SECRETAIRE_EXECUTIF'] },
  ];

  readonly roleLabels = ROLE_LABELS;

  readonly isHandset = toSignal(
    this.breakpointObserver.observe(HANDSET_QUERY).pipe(map((result) => result.matches)),
    { initialValue: this.breakpointObserver.isMatched(HANDSET_QUERY) },
  );

  readonly handsetSidenavOpen = signal(false);
  readonly railCollapsed = signal(localStorage.getItem(RAIL_COLLAPSED_KEY) === 'true');

  readonly sidenavMode = computed<'over' | 'side'>(() => (this.isHandset() ? 'over' : 'side'));
  readonly sidenavOpened = computed(() => (this.isHandset() ? this.handsetSidenavOpen() : true));
  readonly railIsCollapsed = computed(() => !this.isHandset() && this.railCollapsed());

  readonly visibleNavItems = computed(() => {
    const user = this.authService.currentUser();
    return this.navItems.filter((item) => !item.roles || (user && item.roles.includes(user.role)));
  });

  constructor(readonly authService: AuthService) {
    // Material ne repositionne le contenu (marge de mat-sidenav-content) que lors d'une
    // ouverture/fermeture du drawer, via une propriété interne non réactive (pas un signal) :
    // un simple changement de largeur sur un drawer qui reste ouvert (notre rail qui se replie)
    // ne déclenche donc jamais ce recalcul. On pose la marge nous-mêmes en observant la boîte
    // réelle du rail : un ResizeObserver appelle son callback avec la taille déjà posée par le
    // navigateur après CHAQUE recalcul de mise en page, quelle qu'en soit la cause (bascule
    // utilisateur, restauration de l'état replié depuis localStorage au chargement, etc.) — pas
    // besoin de deviner le bon instant pour lire offsetWidth, contrairement à un rAF/afterNextRender
    // ponctuel qui peut tomber avant que le navigateur ait fini d'appliquer la classe CSS.
    afterNextRender(
      () => {
        const sidenav = this.sidenavEl();
        if (!sidenav) return;
        const observer = new ResizeObserver(() => this.syncContentMargin());
        observer.observe(sidenav.nativeElement);
        this.destroyRef.onDestroy(() => observer.disconnect());
      },
      { injector: this.injector },
    );

    // Si la fenêtre passe le point de rupture mobile, le drawer passe en mode "over" (il
    // recouvre le contenu au lieu de le pousser) : la marge doit alors être nettoyée, ce que le
    // ResizeObserver seul ne ferait pas forcément détecter à temps.
    effect(() => {
      this.isHandset();
      this.syncContentMargin();
    });
  }

  toggleSidenav(): void {
    this.handsetSidenavOpen.update((open) => !open);
  }

  toggleRail(): void {
    this.railCollapsed.update((collapsed) => {
      const next = !collapsed;
      localStorage.setItem(RAIL_COLLAPSED_KEY, String(next));
      return next;
    });
  }

  private syncContentMargin(): void {
    const sidenav = this.sidenavEl();
    const content = this.sidenavContentEl();
    if (!sidenav || !content) return;
    content.nativeElement.style.marginLeft = this.isHandset() ? '' : `${sidenav.nativeElement.offsetWidth}px`;
  }

  onNavClick(): void {
    if (this.isHandset()) {
      this.handsetSidenavOpen.set(false);
    }
  }

  logout(): void {
    this.authService.logout();
  }
}
