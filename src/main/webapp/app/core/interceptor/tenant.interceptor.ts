import { HttpInterceptorFn } from '@angular/common/http';

import { ETABLISSEMENT_STORAGE_KEY } from 'app/core/etablissement/etablissement.constants';

/**
 * Ajoute l'etablissement selectionne par le super-administrateur.
 * L'en-tete est ignore cote serveur pour les autres utilisateurs.
 */
export const tenantInterceptor: HttpInterceptorFn = (req, next) => {
  if (typeof localStorage === 'undefined') {
    return next(req);
  }
  // Le compte et l'authentification restent ceux de l'utilisateur connecte.
  if (req.url.includes('/api/authenticate') || req.url.includes('/api/account')) {
    return next(req);
  }
  const etablissementId = localStorage.getItem(ETABLISSEMENT_STORAGE_KEY);
  if (!etablissementId) {
    return next(req);
  }
  return next(
    req.clone({
      setHeaders: {
        'X-Etablissement-Id': etablissementId,
      },
    }),
  );
};
