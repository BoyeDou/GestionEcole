import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap/modal';
import { of } from 'rxjs';

import { PaiementService } from '../service/paiement.service';

import { PaiementDeleteDialog } from './paiement-delete-dialog';

describe('Paiement Management Delete Component', () => {
  let comp: PaiementDeleteDialog;
  let fixture: ComponentFixture<PaiementDeleteDialog>;
  let service: PaiementService;
  let mockActiveModal: NgbActiveModal;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [NgbActiveModal],
    });
    fixture = TestBed.createComponent(PaiementDeleteDialog);
    comp = fixture.componentInstance;
    service = TestBed.inject(PaiementService);
    mockActiveModal = TestBed.inject(NgbActiveModal);
  });

  describe('confirmAnnuler', () => {
    it('should call annuler service on confirmAnnuler', () => {
      // GIVEN
      vitest.spyOn(service, 'annuler').mockReturnValue(of({} as any));
      vitest.spyOn(mockActiveModal, 'close');
      comp.motif = 'Erreur de saisie';

      // WHEN
      comp.confirmAnnuler(123);

      // THEN
      expect(service.annuler).toHaveBeenCalledWith(123, 'Erreur de saisie');
      expect(mockActiveModal.close).toHaveBeenCalledWith('deleted');
    });

    it('should not call annuler service on clear', () => {
      // GIVEN
      vitest.spyOn(service, 'annuler');
      vitest.spyOn(mockActiveModal, 'close');
      vitest.spyOn(mockActiveModal, 'dismiss');

      // WHEN
      comp.cancel();

      // THEN
      expect(service.annuler).not.toHaveBeenCalled();
      expect(mockActiveModal.close).not.toHaveBeenCalled();
      expect(mockActiveModal.dismiss).toHaveBeenCalled();
    });
  });
});
