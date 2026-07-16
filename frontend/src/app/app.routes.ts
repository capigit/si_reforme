import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';
import { roleGuard } from './core/auth/role.guard';

export const routes: Routes = [
  {
    path: 'connexion',
    loadComponent: () => import('./features/auth/login/login').then((m) => m.Login),
  },
  {
    path: '',
    loadComponent: () => import('./shared/layout/shell/shell').then((m) => m.Shell),
    canActivate: [authGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'tableau-de-bord' },
      {
        path: 'tableau-de-bord',
        loadComponent: () => import('./features/dashboard/dashboard/dashboard').then((m) => m.Dashboard),
      },
      {
        path: 'reformes',
        loadComponent: () =>
          import('./features/reformes/reforme-list/reforme-list').then((m) => m.ReformeList),
      },
      {
        path: 'reformes/nouveau',
        loadComponent: () =>
          import('./features/reformes/reforme-form/reforme-form').then((m) => m.ReformeForm),
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'CHEF_POLE'] },
      },
      {
        path: 'reformes/:id/modifier',
        loadComponent: () =>
          import('./features/reformes/reforme-form/reforme-form').then((m) => m.ReformeForm),
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'CHEF_POLE'] },
      },
      {
        path: 'reformes/:id',
        loadComponent: () =>
          import('./features/reformes/reforme-detail/reforme-detail').then((m) => m.ReformeDetail),
      },
      {
        path: 'referentiels',
        loadComponent: () =>
          import('./features/referentiels/referentiels/referentiels').then((m) => m.Referentiels),
        canActivate: [roleGuard],
        data: { roles: ['ADMIN'] },
      },
      {
        path: 'utilisateurs',
        loadComponent: () => import('./features/users/user-list/user-list').then((m) => m.UserList),
        canActivate: [roleGuard],
        data: { roles: ['ADMIN'] },
      },
      {
        path: 'audit',
        loadComponent: () => import('./features/audit/audit-list/audit-list').then((m) => m.AuditList),
        canActivate: [roleGuard],
        data: { roles: ['ADMIN', 'SECRETAIRE_EXECUTIF'] },
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
