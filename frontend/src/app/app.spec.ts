import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';
import { routes } from './app.routes';

describe('App', () => {
  const url = '/api/lists';
  const first = { id: 'a7052ea8-baf5-4794-ad68-bbf676fe15ef', name: 'Feira' };
  const second = { id: 'ae053310-f593-47bc-87ff-7de63d661ffc', name: 'Feira' };
  const item = {
    id: '81129529-7702-405b-8c09-b040cc515283',
    name: 'Arroz',
    quantity: 1.25,
    unit: 'kg',
  };
  const itemsUrl = `${url}/${first.id}/items`;
  const itemUrl = `${itemsUrl}/${item.id}`;
  let fixture: ComponentFixture<App>;
  let http: HttpTestingController;
  let root: HTMLElement;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter(routes), provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(App);
    root = fixture.nativeElement;
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  function inputs() {
    return Array.from(root.querySelectorAll<HTMLInputElement>('.item input'));
  }

  async function submit(selector: string) {
    root.querySelector<HTMLFormElement>(selector)!.requestSubmit();
    await fixture.whenStable();
  }

  async function openList() {
    http.expectOne({ method: 'GET', url }).flush([first]);
    http.expectOne({ method: 'GET', url: itemsUrl }).flush([]);
    await fixture.whenStable();
  }

  async function openSavedItems() {
    http.expectOne(url).flush([first, second]);
    http.expectOne(itemsUrl).flush([
      { ...item, quantity: 1000.25 },
      { ...item, id: second.id },
    ]);
    await fixture.whenStable();
    // O jsdom não implementa os métodos nativos de abertura e fechamento.
    const dialog = root.querySelector('dialog')!;
    dialog.showModal = () => (dialog.open = true);
    dialog.close = () => (dialog.open = false);
    return dialog;
  }

  async function click(selector: string) {
    root.querySelector<HTMLButtonElement>(selector)!.click();
    await fixture.whenStable();
  }

  it('prefills decimal values, cancels edits and updates only the selected item in place', async () => {
    const dialog = await openSavedItems();
    inputs()[0].value = 'Café';
    await click('li button');
    expect(dialog.open).toBe(true);
    const fields = () => Array.from(dialog.querySelectorAll('input'));
    expect(fields().map((field) => field.value)).toEqual(['Arroz', '1000,25', 'kg']);
    expect(document.activeElement).toBe(fields()[0]);
    fields()[0].value = 'Sal';
    await click('dialog button');
    expect(dialog.open).toBe(false);
    http.expectNone(itemUrl);
    await click('li button');
    const [product, amount, unit] = fields();
    expect(product.value).toBe('Arroz');
    amount.value = '1,2345';
    await submit('#edit-item');
    expect(document.activeElement).toBe(amount);
    http.expectNone(itemUrl);
    product.value = ' Farinha ';
    unit.value = ' g ';
    amount.value = '1000,25';
    await submit('#edit-item');
    await submit('#edit-item');
    expect(root.querySelector('select')?.disabled).toBe(true);
    const request = http.expectOne({ method: 'PUT', url: itemUrl });
    const body = { name: 'Farinha', quantity: 1000.25, unit: 'g' };
    expect(request.request.body).toEqual(body);
    request.flush(null, { status: 400, statusText: 'Bad Request' });
    await fixture.whenStable();
    expect(dialog.open).toBe(true);
    expect(dialog.textContent).toContain('Confira');
    expect(fields().map((field) => field.value)).toEqual([' Farinha ', '1000,25', ' g ']);
    await submit('#edit-item');
    http.expectOne({ method: 'PUT', url: itemUrl }).flush({ ...body, id: item.id });
    await fixture.whenStable();
    expect(dialog.open).toBe(false);
    expect(root.querySelector('li')?.textContent).toContain('Farinha');
    expect(root.querySelector('li:last-child')?.textContent).toContain('Arroz');
    expect(inputs()[0].value).toBe('Café');
    expect(document.activeElement).toBe(inputs()[0]);
    expect(root.querySelector('select')?.value).toBe(first.id);
  });

  it('requires confirmation, keeps rows on failure and deletes only once without a body', async () => {
    const dialog = await openSavedItems();
    await click('li .danger');
    expect(document.activeElement).toBe(dialog.querySelector('button'));
    await click('dialog button');
    http.expectNone(itemUrl);
    await click('li .danger');
    http.expectNone(itemUrl);
    await click('dialog .danger');
    await click('dialog .danger');
    expect(root.querySelector('select')?.disabled).toBe(true);
    const request = http.expectOne({ method: 'DELETE', url: itemUrl });
    expect(request.request.body).toBeNull();
    dialog.dispatchEvent(new Event('cancel', { cancelable: true }));
    expect(dialog.open).toBe(true);
    request.flush(null, { status: 404, statusText: 'Not Found' });
    await fixture.whenStable();
    expect(dialog.textContent).toContain('não encontrado');
    expect(root.querySelectorAll('li')).toHaveLength(2);
    await click('dialog .danger');
    http
      .expectOne({ method: 'DELETE', url: itemUrl })
      .flush(null, { status: 204, statusText: 'No Content' });
    await fixture.whenStable();
    expect(dialog.open).toBe(false);
    expect(root.querySelectorAll('li')).toHaveLength(1);
    expect(root.querySelector('li')?.textContent).toContain('1,25 kg');
    expect(root.querySelector('select')?.disabled).toBe(false);
    expect(document.activeElement).toBe(inputs()[0]);
  });

  it('creates and selects a list, preserves order and submits a decimal once', async () => {
    expect(root.querySelector('h1')?.textContent).toBe('ListaViva');
    expect(root.textContent).toContain('Carregando listas');
    http.expectOne({ method: 'GET', url }).flush([]);
    await fixture.whenStable();
    expect(root.textContent).toContain('primeira lista');
    const name = root.querySelector<HTMLInputElement>('#list-name')!;
    name.value = '  Feira ';
    await submit('aside form');
    await submit('aside form');
    const post = http.expectOne({ method: 'POST', url });
    expect(post.request.body).toEqual({ name: 'Feira' });
    post.flush(first, { status: 201, statusText: 'Created' });
    http
      .expectOne({ method: 'GET', url: itemsUrl })
      .flush([{ ...item, id: second.id, name: 'Leite' }]);
    await fixture.whenStable();
    expect(root.querySelector('select')?.value).toBe(first.id);
    const [product, amount, unit] = inputs();
    product.value = ' Arroz ';
    amount.value = '1,25';
    unit.value = ' kg ';
    await submit('.item');
    await submit('.item');
    expect(root.querySelector('select')?.disabled).toBe(true);
    const create = http.expectOne({ method: 'POST', url: itemsUrl });
    expect(create.request.body).toEqual({ name: 'Arroz', quantity: 1.25, unit: 'kg' });
    create.flush(item, { status: 201, statusText: 'Created' });
    await fixture.whenStable();
    const rows = root.querySelectorAll('li');
    expect(rows[0].textContent).toContain('Leite');
    expect(rows[1].textContent).toContain('Arroz');
    expect(rows[1].textContent).toContain('1,25 kg');
    expect(product.value).toBe('');
    expect(document.activeElement).toBe(product);
  });

  it('cancels stale reads for duplicate names and retries a missing list', async () => {
    http.expectOne(url).flush([first, second]);
    const stale = http.expectOne(itemsUrl);
    await fixture.whenStable();
    const select = root.querySelector('select')!;
    select.value = second.id;
    select.dispatchEvent(new Event('change'));
    expect(stale.cancelled).toBe(true);
    const target = `${url}/${second.id}/items`;
    http.expectOne(target).flush(null, { status: 404, statusText: 'Not Found' });
    await fixture.whenStable();
    expect(root.textContent).toContain('Lista não encontrada');
    root.querySelector<HTMLButtonElement>('section button')!.click();
    http.expectOne(target).flush([item]);
    await fixture.whenStable();
    expect(root.querySelector('li')?.textContent).toContain('Arroz');
  });

  it('validates trimmed values and keeps the draft after HTTP errors', async () => {
    await openList();
    const [product, amount, unit] = inputs();
    product.value = ' ';
    unit.value = 'kg';
    amount.value = '1';
    await submit('.item');
    expect(document.activeElement).toBe(product);
    product.value = 'Arroz';
    for (const value of ['0', '-1', '1,0001', '1000000000', '1e2', '']) {
      amount.value = value;
      await submit('.item');
      expect(document.activeElement).toBe(amount);
    }
    amount.value = '999999999,999';
    unit.value = 'x'.repeat(21);
    await submit('.item');
    expect(document.activeElement).toBe(unit);
    http.expectNone(itemsUrl);
    unit.value = 'kg';
    for (const status of [400, 404]) {
      await submit('.item');
      const request = http.expectOne(itemsUrl);
      expect(request.request.body.quantity).toBe(999999999.999);
      request.flush(null, { status, statusText: 'Error' });
      await fixture.whenStable();
      expect(root.querySelector('#item-error')?.textContent).toBeTruthy();
      expect(inputs().map((input) => input.value)).toEqual(['Arroz', '999999999,999', 'kg']);
    }
  });

  it('recovers from list loading errors and keeps the name on failed creation', async () => {
    http.expectOne(url).flush(null, { status: 500, statusText: 'Error' });
    await fixture.whenStable();
    root.querySelector('button')!.click();
    http.expectOne(url).flush([]);
    await fixture.whenStable();
    const name = root.querySelector('input')!;
    name.value = 'x'.repeat(121);
    await submit('aside form');
    http.expectNone(url);
    name.value = 'Feira';
    await submit('aside form');
    http.expectOne(url).flush(null, { status: 400, statusText: 'Bad Request' });
    await fixture.whenStable();
    expect(name.value).toBe('Feira');
    expect(root.querySelector('#list-error')?.textContent).toContain('Confira');
  });
});
