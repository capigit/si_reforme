import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../auth/auth.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const snackBar = inject(MatSnackBar);
  const authService = inject(AuthService);
  const isAuthCall = req.url.includes('/auth/login') || req.url.includes('/auth/refresh');

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401 && !isAuthCall) {
        authService.logout();
        snackBar.open('Votre session a expiré, veuillez vous reconnecter.', 'Fermer', { duration: 5000 });
      } else if (error.status === 403) {
        snackBar.open("Vous n'avez pas les droits pour effectuer cette action.", 'Fermer', { duration: 5000 });
      } else if (error.status === 0) {
        snackBar.open('Impossible de contacter le serveur.', 'Fermer', { duration: 5000 });
      } else if (!isAuthCall) {
        const message = error.error?.message ?? 'Une erreur est survenue.';
        snackBar.open(message, 'Fermer', { duration: 5000 });
      }
      return throwError(() => error);
    }),
  );
};
