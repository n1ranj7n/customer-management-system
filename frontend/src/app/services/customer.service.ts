import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Customer, CustomerFilters, PagedResponse } from '../models/customer.model';

@Injectable({ providedIn: 'root' })
export class CustomerService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/customers';

  list(filters: CustomerFilters = {}): Observable<PagedResponse<Customer>> {
    let params = new HttpParams()
      .set('page', String(filters.page ?? 0))
      .set('size', String(filters.size ?? 10))
      .set('sortBy', filters.sortBy ?? 'id')
      .set('direction', filters.direction ?? 'asc');

    if (filters.name)         params = params.set('name', filters.name);
    if (filters.country)      params = params.set('country', filters.country);
    if (filters.status)       params = params.set('status', filters.status);
    if (filters.customerType) params = params.set('customerType', filters.customerType);

    return this.http.get<PagedResponse<Customer>>(this.baseUrl, { params });
  }

  get(id: number): Observable<Customer> {
    return this.http.get<Customer>(`${this.baseUrl}/${id}`);
  }

  create(customer: Customer): Observable<Customer> {
    return this.http.post<Customer>(this.baseUrl, customer);
  }

  update(id: number, customer: Customer): Observable<Customer> {
    return this.http.put<Customer>(`${this.baseUrl}/${id}`, customer);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  generate(count: number = 500): Observable<{ requested: number; created: number; message: string }> {
    const params = new HttpParams().set('count', String(count));
    return this.http.post<{ requested: number; created: number; message: string }>(
      `${this.baseUrl}/generate`,
      null,
      { params }
    );
  }
}
