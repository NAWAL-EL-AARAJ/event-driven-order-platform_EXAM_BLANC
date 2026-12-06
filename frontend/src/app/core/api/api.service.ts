import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../auth/auth.service';
import { Category, CreateOrderRequest, Customer, Order, OrderWindowStats, Page, Product } from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);
  private readonly base = environment.apiBaseUrl;
  customers(): Observable<Page<Customer>> { return this.http.get<Page<Customer>>(`${this.base}/customers/queries`); }
  createCustomer(value: Omit<Customer, 'id'>): Observable<string> { return this.http.post(`${this.base}/customers/commands`, value, { responseType: 'text' }); }
  categories(): Observable<Page<Category>> { return this.http.get<Page<Category>>(`${this.base}/inventory/queries/categories`); }
  products(categoryId?: string): Observable<Page<Product>> {
    let params = new HttpParams(); if (categoryId) params = params.set('categoryId', categoryId);
    return this.http.get<Page<Product>>(`${this.base}/inventory/queries/products`, { params });
  }
  createCategory(value: Pick<Category, 'name' | 'description'>): Observable<string> { return this.http.post(`${this.base}/inventory/commands/categories`, value, { responseType: 'text' }); }
  createProduct(value: Pick<Product, 'name' | 'price' | 'stock' | 'categoryId'>): Observable<string> { return this.http.post(`${this.base}/inventory/commands/products`, value, { responseType: 'text' }); }
  orders(customerId?: string): Observable<Page<Order>> {
    const path = customerId ? `/orders/queries/customer/${encodeURIComponent(customerId)}` : '/orders/queries';
    return this.http.get<Page<Order>>(`${this.base}${path}`);
  }
  order(id: string): Observable<Order> { return this.http.get<Order>(`${this.base}/orders/queries/${encodeURIComponent(id)}`); }
  createOrder(value: CreateOrderRequest): Observable<string> { return this.http.post(`${this.base}/orders/commands`, value, { responseType: 'text' }); }
  windows(): Observable<OrderWindowStats[]> { return this.http.get<OrderWindowStats[]>(`${this.base}/analytics/orders/windows`); }
  subscribeOrderWindows(onData: (value: OrderWindowStats) => void): AbortController {
    const controller = new AbortController();
    fetch(`${this.base}/analytics/orders/stream`, { headers: { Authorization: `Bearer ${this.auth.accessToken()}`, Accept: 'text/event-stream' }, signal: controller.signal })
      .then(async response => {
        if (!response.ok || !response.body) throw new Error(`Flux analytics indisponible (${response.status})`);
        const reader = response.body.getReader(); const decoder = new TextDecoder(); let buffer = '';
        while (true) {
          const { value, done } = await reader.read(); if (done) break;
          buffer += decoder.decode(value, { stream: true });
          const frames = buffer.split(/\r?\n\r?\n/); buffer = frames.pop() ?? '';
          for (const frame of frames) {
            const data = frame.split(/\r?\n/).filter(line => line.startsWith('data:')).map(line => line.slice(5).trim()).join('\n');
            if (data) {
              try {
                const parsed = JSON.parse(data) as OrderWindowStats | OrderWindowStats[];
                for (const item of Array.isArray(parsed) ? parsed : [parsed]) onData(item);
              } catch { /* ignore malformed frame */ }
            }
          }
        }
      }).catch(error => { if (error?.name !== 'AbortError') console.error(error); });
    return controller;
  }
}
