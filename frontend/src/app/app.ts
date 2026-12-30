import { HttpErrorResponse } from '@angular/common/http';
import {
  Component,
  DestroyRef,
  ElementRef,
  Injector,
  afterNextRender,
  computed,
  inject,
  signal,
  viewChild,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterOutlet } from '@angular/router';
import { Subscription, finalize } from 'rxjs';
import { ShoppingApi, ShoppingItem, ShoppingList } from './shopping-api';

function validText(value: string, max = 120) {
  return value.length > 0 && Array.from(value).length <= max;
}

function parseQuantity(text: string) {
  const value = text.trim().replace(',', '.');
  if (!/^\d+(?:\.\d{1,3})?$/.test(value)) return null;
  const number = Number(value);
  return number > 0 && number <= 999999999.999 ? number : null;
}

@Component({
  imports: [RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly api = inject(ShoppingApi);
  private readonly productInput = viewChild<ElementRef<HTMLInputElement>>('product');
  private readonly injector = inject(Injector);
  private readonly destroyRef = inject(DestroyRef);
  private itemRequest?: Subscription;

  protected readonly lists = signal<ShoppingList[]>([]);
  protected readonly selected = signal<ShoppingList | null>(null);
  protected readonly items = signal<ShoppingItem[]>([]);
  protected readonly loadingLists = signal(false);
  protected readonly loadingItems = signal(false);
  protected readonly saving = signal<'list' | 'item' | null>(null);
  protected readonly listLoadError = signal(false);
  protected readonly itemLoadError = signal('');
  protected readonly listError = signal('');
  protected readonly itemError = signal('');
  protected readonly action = signal<{ type: 'edit' | 'delete'; item: ShoppingItem } | null>(null);
  protected readonly actionError = signal('');
  protected readonly success = signal('');
  protected readonly formatter = new Intl.NumberFormat('pt-BR');
  protected readonly options = computed(() => {
    const counts = new Map<string, number>();
    return this.lists().map((list) => {
      const index = (counts.get(list.name) ?? 0) + 1;
      counts.set(list.name, index);
      return { id: list.id, label: index === 1 ? list.name : `${list.name} (${index})` };
    });
  });

  constructor() {
    this.loadLists();
  }

  protected loadLists() {
    this.loadingLists.set(true);
    this.listLoadError.set(false);
    this.api
      .lists()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (lists) => {
          this.loadingLists.set(false);
          this.lists.set(lists);
          if (lists.length) this.selectList(lists[0].id);
        },
        error: () => {
          this.loadingLists.set(false);
          this.listLoadError.set(true);
        },
      });
  }

  protected selectList(id: string) {
    const list = this.lists().find((entry) => entry.id === id);
    if (!list || this.saving() === 'item' || this.action()) return;
    this.itemRequest?.unsubscribe();
    this.selected.set(list);
    this.items.set([]);
    this.success.set('');
    this.itemError.set('');
    this.itemLoadError.set('');
    this.loadingItems.set(true);
    this.itemRequest = this.api
      .items(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (items) => {
          this.items.set(items);
          this.loadingItems.set(false);
        },
        error: (error: HttpErrorResponse) => {
          this.loadingItems.set(false);
          this.itemLoadError.set(
            error.status === 404 ? 'Lista não encontrada.' : 'Não foi possível carregar os itens.',
          );
        },
      });
  }

  protected createList(input: HTMLInputElement) {
    if (this.saving() || this.action()) return;
    this.success.set('');
    const name = input.value.trim();
    if (!validText(name)) {
      this.listError.set('Use de 1 a 120 caracteres no nome da lista.');
      input.focus();
      return;
    }
    this.listError.set('');
    this.saving.set('list');
    this.api
      .createList(name)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.saving.set(null)),
      )
      .subscribe({
        next: (list) => {
          this.lists.update((lists) => [...lists, list]);
          this.selectList(list.id);
          input.value = '';
          this.success.set('Lista criada e selecionada.');
        },
        error: (error: HttpErrorResponse) =>
          this.listError.set(
            error.status === 400
              ? 'Confira o nome da lista.'
              : 'Não foi possível criar a lista. Tente novamente.',
          ),
      });
  }

  protected openAction(type: 'edit' | 'delete', item: ShoppingItem, dialog: HTMLDialogElement) {
    if (this.saving() || this.action()) return;
    this.action.set({ type, item });
    this.actionError.set('');
    this.success.set('');
    afterNextRender(
      () => {
        dialog.showModal();
        dialog.querySelector<HTMLElement>('input, button')?.focus();
      },
      { injector: this.injector },
    );
  }

  protected closeAction(dialog: HTMLDialogElement) {
    if (this.saving()) return;
    this.dismissAction(dialog);
  }

  private dismissAction(dialog: HTMLDialogElement) {
    dialog.close();
    this.action.set(null);
  }

  private finishAction(dialog: HTMLDialogElement, message: string) {
    this.success.set(message);
    this.dismissAction(dialog);
    afterNextRender(() => this.productInput()?.nativeElement.focus(), { injector: this.injector });
  }

  protected deleteItem(dialog: HTMLDialogElement) {
    const list = this.selected();
    const action = this.action();
    if (!list || action?.type !== 'delete' || this.saving()) return;
    this.saving.set('item');
    this.actionError.set('');
    this.api
      .deleteItem(list.id, action.item.id)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.saving.set(null)),
      )
      .subscribe({
        next: () => {
          this.items.update((items) => items.filter((entry) => entry.id !== action.item.id));
          this.finishAction(dialog, `${action.item.name} excluído da lista.`);
        },
        error: (error: HttpErrorResponse) =>
          this.actionError.set(
            error.status === 404
              ? 'Item ou lista não encontrado.'
              : error.status === 400
                ? 'Identificador de lista ou item inválido.'
                : 'Não foi possível excluir o item. Tente novamente.',
          ),
      });
  }

  protected saveItem(
    product: HTMLInputElement,
    amount: HTMLInputElement,
    measure: HTMLInputElement,
    dialog?: HTMLDialogElement,
  ) {
    const list = this.selected();
    if (!list || this.saving() || this.loadingItems() || this.itemLoadError()) return;
    const action = this.action();
    if (dialog ? action?.type !== 'edit' : !!action) return;
    const message = dialog ? this.actionError : this.itemError;
    this.success.set('');
    const name = product.value.trim();
    const quantity = parseQuantity(amount.value);
    const unit = measure.value.trim();
    if (!validText(name)) {
      message.set('Use de 1 a 120 caracteres no nome do item.');
      product.focus();
      return;
    }
    if (!quantity) {
      message.set('Informe uma quantidade de 0,001 a 999.999.999,999 com até 3 casas decimais.');
      amount.focus();
      return;
    }
    if (!validText(unit, 20)) {
      message.set('Use de 1 a 20 caracteres na unidade.');
      measure.focus();
      return;
    }
    message.set('');
    this.saving.set('item');
    const input = { name, quantity, unit };
    const request = action
      ? this.api.updateItem(list.id, action.item.id, input)
      : this.api.createItem(list.id, input);
    request
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.saving.set(null)),
      )
      .subscribe({
        next: (item) => {
          if (action && dialog) {
            this.items.update((items) =>
              items.map((entry) => (entry.id === action.item.id ? item : entry)),
            );
            this.finishAction(dialog, `${item.name} atualizado.`);
            return;
          }
          this.items.update((items) => [...items, item]);
          product.form?.reset();
          product.focus();
          this.success.set(`${item.name} adicionado à lista.`);
        },
        error: (error: HttpErrorResponse) => {
          if (error.status === 404)
            message.set(
              action
                ? 'Item ou lista não encontrado.'
                : 'Lista não encontrada. Escolha outra lista.',
            );
          else
            message.set(
              error.status === 400
                ? 'Confira os dados do item.'
                : 'Não foi possível salvar o item. Tente novamente.',
            );
        },
      });
  }
}
