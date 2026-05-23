import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  CustomerDetails,
  CustomerName,
  CustomerAddress,
  CustomerProofOfId,
  CustomerContactInformation,
  CustomerIdentification,
  CustomerClassification,
  DetailedPaged,
  DetailedListFilters,
  GenerateResponse,
} from '../models/detailed-customer.model';

@Injectable({ providedIn: 'root' })
export class DetailedCustomerService {
  private readonly http = inject(HttpClient);
  private readonly base = 'http://localhost:8080/api/detailed';

  // -------- Customer Details --------
  listDetails(filters: DetailedListFilters = {}): Observable<DetailedPaged<CustomerDetails>> {
    const params = this.pagingParams(filters, 'customerNumber');
    return this.http.get<DetailedPaged<CustomerDetails>>(`${this.base}/customer-details`, { params });
  }
  getDetails(id: number): Observable<CustomerDetails> {
    return this.http.get<CustomerDetails>(`${this.base}/customer-details/${id}`);
  }
  createDetails(c: CustomerDetails): Observable<CustomerDetails> {
    return this.http.post<CustomerDetails>(`${this.base}/customer-details`, c);
  }
  updateDetails(id: number, c: CustomerDetails): Observable<CustomerDetails> {
    return this.http.put<CustomerDetails>(`${this.base}/customer-details/${id}`, c);
  }
  deleteDetails(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/customer-details/${id}`);
  }

  // -------- Generate --------
  generate(count: number = 500): Observable<GenerateResponse> {
    const params = new HttpParams().set('count', String(count));
    return this.http.post<GenerateResponse>(`${this.base}/generate`, null, { params });
  }

  // -------- Customer Name --------
  namesByCustomer(customerNumber: number): Observable<CustomerName[]> {
    return this.http.get<CustomerName[]>(`${this.base}/customer-name/by-customer/${customerNumber}`);
  }
  createName(n: CustomerName): Observable<CustomerName> {
    return this.http.post<CustomerName>(`${this.base}/customer-name`, n);
  }
  deleteName(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/customer-name/${id}`);
  }

  // -------- Customer Address --------
  addressesByCustomer(customerNumber: number): Observable<CustomerAddress[]> {
    return this.http.get<CustomerAddress[]>(`${this.base}/customer-address/by-customer/${customerNumber}`);
  }
  createAddress(a: CustomerAddress): Observable<CustomerAddress> {
    return this.http.post<CustomerAddress>(`${this.base}/customer-address`, a);
  }
  deleteAddress(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/customer-address/${id}`);
  }

  // -------- Customer Proof Of Id --------
  proofsByCustomer(customerNumber: number): Observable<CustomerProofOfId[]> {
    return this.http.get<CustomerProofOfId[]>(`${this.base}/customer-proof-of-id/by-customer/${customerNumber}`);
  }
  createProof(p: CustomerProofOfId): Observable<CustomerProofOfId> {
    return this.http.post<CustomerProofOfId>(`${this.base}/customer-proof-of-id`, p);
  }
  deleteProof(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/customer-proof-of-id/${id}`);
  }

  // -------- Customer Contact Information --------
  contactsByCustomer(customerNumber: number): Observable<CustomerContactInformation[]> {
    return this.http.get<CustomerContactInformation[]>(`${this.base}/customer-contact-information/by-customer/${customerNumber}`);
  }
  createContact(c: CustomerContactInformation): Observable<CustomerContactInformation> {
    return this.http.post<CustomerContactInformation>(`${this.base}/customer-contact-information`, c);
  }
  deleteContact(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/customer-contact-information/${id}`);
  }

  // -------- Customer Identification --------
  identificationsByCustomer(customerNumber: number): Observable<CustomerIdentification[]> {
    return this.http.get<CustomerIdentification[]>(`${this.base}/customer-identification/by-customer/${customerNumber}`);
  }

  // -------- Classifications (lookup) --------
  listClassifications(): Observable<DetailedPaged<CustomerClassification>> {
    const params = new HttpParams().set('page', '0').set('size', '200');
    return this.http.get<DetailedPaged<CustomerClassification>>(`${this.base}/customer-classification`, { params });
  }

  // -------- helpers --------
  private pagingParams(filters: DetailedListFilters, defaultSort: string): HttpParams {
    return new HttpParams()
      .set('page', String(filters.page ?? 0))
      .set('size', String(filters.size ?? 10))
      .set('sortBy', filters.sortBy ?? defaultSort)
      .set('direction', filters.direction ?? 'asc');
  }
}
