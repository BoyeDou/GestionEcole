import { DOCUMENT, isPlatformBrowser } from '@angular/common';
import { Injectable, PLATFORM_ID, inject } from '@angular/core';

/**
 * Fige l'en-tete des tableaux de liste pendant le defilement de la page.
 *
 * <p>Le conteneur du tableau doit rester defilable horizontalement : il ne peut
 * donc pas utiliser {@code position: sticky} en CSS. On duplique l'en-tete dans
 * un calque fixe, aligne sur les colonnes du tableau, et on synchronise le
 * defilement horizontal.</p>
 */
@Injectable({ providedIn: 'root' })
export class StickyTableHeaderService {
  private readonly document = inject(DOCUMENT);
  private readonly isBrowser = isPlatformBrowser(inject(PLATFORM_ID));

  private overlay?: HTMLDivElement;
  private overlayTable?: HTMLTableElement;
  private activeWrapper?: HTMLElement;

  init(): void {
    if (!this.isBrowser) {
      return;
    }
    window.addEventListener('scroll', this.onWindowChange, { passive: true });
    window.addEventListener('resize', this.onWindowChange, { passive: true });
  }

  private schedule(): void {
    this.update();
  }

  private update(): void {
    const navbar = this.document.querySelector<HTMLElement>('.ds-navbar');
    const pinTop = navbar ? Math.max(0, navbar.getBoundingClientRect().bottom) : 0;
    const wrappers = Array.from(this.document.querySelectorAll<HTMLElement>('.table-entities'));
    const wrapper = wrappers.find(element => {
      const rect = element.getBoundingClientRect();
      return rect.top < pinTop && rect.bottom > pinTop + 32;
    });

    if (!wrapper) {
      this.hide();
      return;
    }

    const table = wrapper.querySelector('table');
    if (!(table instanceof HTMLTableElement)) {
      this.hide();
      return;
    }

    if (this.activeWrapper !== wrapper || this.overlayTable?.dataset.tableId !== this.tableId(wrapper)) {
      this.detachWrapper();
      this.activeWrapper = wrapper;
      wrapper.addEventListener('scroll', this.onWrapperScroll, { passive: true });
      this.buildOverlay(table, wrapper);
    }

    if (!this.overlay || !this.overlayTable) {
      return;
    }

    const rect = wrapper.getBoundingClientRect();
    this.overlay.style.display = 'block';
    this.overlay.style.top = `${pinTop}px`;
    this.overlay.style.left = `${rect.left + wrapper.clientLeft}px`;
    this.overlay.style.width = `${wrapper.clientWidth}px`;
    this.syncColumnWidths(table);
    this.syncHorizontal();
  }

  private buildOverlay(table: HTMLTableElement, wrapper: HTMLElement): void {
    this.ensureOverlay();
    if (!this.overlayTable) {
      return;
    }
    const oldHead = this.overlayTable.querySelector('thead');
    if (oldHead) {
      oldHead.remove();
    }
    const head = table.querySelector('thead');
    if (!head) {
      return;
    }
    this.overlayTable.appendChild(head.cloneNode(true));
    this.overlayTable.dataset.tableId = this.tableId(wrapper);
  }

  private ensureOverlay(): void {
    if (this.overlay) {
      return;
    }
    const overlay = this.document.createElement('div');
    overlay.className = 'table-sticky-head';
    const table = this.document.createElement('table');
    table.className = 'table';
    overlay.appendChild(table);
    this.document.body.appendChild(overlay);
    this.overlay = overlay;
    this.overlayTable = table;
  }

  private syncColumnWidths(table: HTMLTableElement): void {
    if (!this.overlayTable) {
      return;
    }
    const sourceCells = Array.from(table.querySelectorAll<HTMLTableCellElement>('thead th'));
    const cloneCells = Array.from(this.overlayTable.querySelectorAll<HTMLTableCellElement>('thead th'));
    sourceCells.forEach((cell, index) => {
      if (cloneCells[index]) {
        cloneCells[index].style.width = `${cell.getBoundingClientRect().width}px`;
      }
    });
    this.overlayTable.style.width = `${table.getBoundingClientRect().width}px`;
  }

  private syncHorizontal(): void {
    if (!this.activeWrapper || !this.overlayTable) {
      return;
    }
    this.overlayTable.style.transform = `translateX(-${this.activeWrapper.scrollLeft}px)`;
  }

  private hide(): void {
    if (this.overlay) {
      this.overlay.style.display = 'none';
    }
    this.detachWrapper();
  }

  private detachWrapper(): void {
    if (this.activeWrapper) {
      this.activeWrapper.removeEventListener('scroll', this.onWrapperScroll);
    }
    this.activeWrapper = undefined;
  }

  private tableId(wrapper: HTMLElement): string {
    const table = wrapper.querySelector('table');
    return table ? `${wrapper.id || 'entities'}-${table.querySelectorAll('tbody tr').length}` : '';
  }

  private readonly onWindowChange = (): void => this.schedule();
  private readonly onWrapperScroll = (): void => this.syncHorizontal();
}
