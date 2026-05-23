import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { DetailedCustomerService } from '../../services/detailed-customer.service';
import {
  CustomerDetails,
  CustomerName,
  CustomerAddress,
  CustomerProofOfId,
  CustomerContactInformation,
  CustomerIdentification,
} from '../../models/detailed-customer.model';

@Component({
  selector: 'app-detailed-customer-view',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './detailed-customer-view.html',
  styleUrl: './detailed-customer-view.css',
})
export class DetailedCustomerViewComponent implements OnInit {
  private readonly service = inject(DetailedCustomerService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly customer = signal<CustomerDetails | null>(null);
  readonly names = signal<CustomerName[]>([]);
  readonly addresses = signal<CustomerAddress[]>([]);
  readonly proofs = signal<CustomerProofOfId[]>([]);
  readonly contacts = signal<CustomerContactInformation[]>([]);
  readonly ids = signal<CustomerIdentification[]>([]);

  readonly loading = signal(false);
  readonly errorMsg = signal<string | null>(null);

  readonly composedFullName = computed(() => {
    const parts = this.names()
      .filter(n => ['FIRST_NAME', 'MIDDLE_NAME', 'LAST_NAME'].includes(n.nameComponentType))
      .sort((a, b) => this.nameOrder(a.nameComponentType) - this.nameOrder(b.nameComponentType));
    return parts.map(p => p.nameValue).join(' ');
  });

  readonly addressCountry = computed(() => {
    return this.addresses().find(a => a.addressComponentType === 'COUNTRY')?.addressValue || '';
  });

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (!idParam) return;
    const id = Number(idParam);
    this.loadAll(id);
  }

  loadAll(id: number): void {
    this.loading.set(true);
    this.errorMsg.set(null);
    this.service.getDetails(id).subscribe({
      next: (c) => this.customer.set(c),
      error: (err) => this.errorMsg.set(err?.error?.message || 'Failed to load customer.'),
    });
    this.service.namesByCustomer(id).subscribe({ next: (v) => this.names.set(v) });
    this.service.addressesByCustomer(id).subscribe({ next: (v) => this.addresses.set(v) });
    this.service.proofsByCustomer(id).subscribe({ next: (v) => this.proofs.set(v) });
    this.service.contactsByCustomer(id).subscribe({ next: (v) => this.contacts.set(v) });
    this.service.identificationsByCustomer(id).subscribe({
      next: (v) => { this.ids.set(v); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  edit(): void {
    const c = this.customer();
    if (c?.customerNumber != null) {
      this.router.navigate(['/detailed/customers', c.customerNumber, 'edit']);
    }
  }

  delete(): void {
    const c = this.customer();
    if (c?.customerNumber == null) return;
    const ok = window.confirm(`Delete ${c.fullName} (#${c.customerNumber}) and all related rows?`);
    if (!ok) return;
    this.service.deleteDetails(c.customerNumber).subscribe({
      next: () => this.router.navigate(['/detailed/customers']),
      error: (err) => this.errorMsg.set(err?.error?.message || 'Failed to delete.'),
    });
  }

  isProofExpired(p: CustomerProofOfId): boolean {
    return this.isExpired(p.endDate);
  }
  isContactExpired(c: CustomerContactInformation): boolean {
    return this.isExpired(c.endDate);
  }
  isLifetime(p: CustomerProofOfId): boolean {
    return p.endDate?.startsWith('9999') ?? false;
  }

  private isExpired(endDate?: string): boolean {
    if (!endDate) return false;
    if (endDate.startsWith('9999')) return false;
    return new Date(endDate).getTime() < Date.now();
  }

  formatDate(d?: string): string {
    if (!d) return '—';
    if (d.startsWith('9999')) return 'Lifetime';
    return d.length >= 10 ? d.substring(0, 10) : d;
  }

  formatNumber(n?: number): string {
    if (n == null) return '—';
    return '#' + String(n).padStart(6, '0');
  }

  private nameOrder(type: string): number {
    switch (type) {
      case 'FIRST_NAME': return 0;
      case 'MIDDLE_NAME': return 1;
      case 'LAST_NAME': return 2;
      default: return 9;
    }
  }
}
