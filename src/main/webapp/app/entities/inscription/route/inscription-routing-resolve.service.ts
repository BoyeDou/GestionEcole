import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { IInscription } from '../inscription.model';
import { InscriptionService } from '../service/inscription.service';

const inscriptionResolve = (route: ActivatedRouteSnapshot): Observable<null | IInscription> => {
  const id = route.params.id;
  if (id) {
    const router = inject(Router);
    const service = inject(InscriptionService);
    return service.find(id).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 404) {
          router.navigate(['404']);
        } else {
          router.navigate(['error']);
        }
        return EMPTY;
      }),
    );
  }

  return of(null);
};

export default inscriptionResolve;
