import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface ShoppingList {
  id: string;
  name: string;
}

export interface ItemInput {
  name: string;
  quantity: number;
  unit: string;
}

export interface ShoppingItem extends ItemInput {
  id: string;
}

@Injectable({ providedIn: 'root' })
export class ShoppingApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/lists';

  lists() {
    return this.http.get<ShoppingList[]>(this.url);
  }

  createList(name: string) {
    return this.http.post<ShoppingList>(this.url, { name });
  }

  items(id: string) {
    return this.http.get<ShoppingItem[]>(`${this.url}/${id}/items`);
  }

  createItem(id: string, item: ItemInput) {
    return this.http.post<ShoppingItem>(`${this.url}/${id}/items`, item);
  }

  updateItem(listId: string, itemId: string, item: ItemInput) {
    return this.http.put<ShoppingItem>(`${this.url}/${listId}/items/${itemId}`, item);
  }

  deleteItem(listId: string, itemId: string) {
    return this.http.delete<void>(`${this.url}/${listId}/items/${itemId}`);
  }
}
