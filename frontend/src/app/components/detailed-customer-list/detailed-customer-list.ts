import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { DetailedCustomerService } from '../../services/detailed-customer.service';
import {
  CustomerDetails,
  DetailedListFilters,
} from '../../models/detailed-customer.model';

@Component({
  selector: 'app-detailed-customer-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './detailed-customer-list.html',
  styleUrl: './detailed-customer-list.css',
})
export class DetailedCustomerListComponent implements OnInit {
  private readonly service = inject(DetailedCustomerService);
  private readonly router = inject(Router);

  readonly customers = signal<CustomerDetails[]>([]);
  readonly filteredCustomers = computed(() => this.applyClientFilters(this.customers()));
  readonly currentPage = signal(0);
  readonly totalPages = signal(0);
  readonly totalItems = signal(0);
  readonly pageSize = signal(10);
  readonly loading = signal(false);
  readonly generating = signal(false);
  readonly errorMsg = signal<string | null>(null);
  readonly successMsg = signal<string | null>(null);

  // Filters (client-side, since the backend list endpoint is unfiltered)
  filterName = '';
  filterStatus = '';
  filterCountry = '';
  filterType = '';
  filterGender = '';
  sortBy = 'customerNumber';
  direction: 'asc' | 'desc' = 'desc';

  readonly pageNumbers = computed(() => {
    const total = this.totalPages();
    const current = this.currentPage();
    const window = 5;
    let start = Math.max(0, current - Math.floor(window / 2));
    let end = Math.min(total, start + window);
    start = Math.max(0, end - window);
    const out: number[] = [];
    for (let i = start; i < end; i++) out.push(i);
    return out;
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.errorMsg.set(null);
    const filters: DetailedListFilters = {
      page: this.currentPage(),
      size: this.pageSize(),
      sortBy: this.sortBy,
      direction: this.direction,
    };
    this.service.listDetails(filters).subscribe({
      next: (res) => {
        this.customers.set(res.content);
        this.currentPage.set(res.currentPage);
        this.totalPages.set(res.totalPages);
        this.totalItems.set(res.totalItems);
        this.pageSize.set(res.pageSize);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMsg.set(err?.error?.message || 'Failed to load detailed customers.');
        this.loading.set(false);
      },
    });
  }

  /**
   * Backend list is unfiltered; we apply the filter bar client-side over the
   * page's content so the UX still feels filter-able. Server-side pagination
   * is preserved for navigation between pages.
   */
  private applyClientFilters(rows: CustomerDetails[]): CustomerDetails[] {
    let out = rows;
    const name = this.filterName.trim().toLowerCase();
    if (name) out = out.filter(c => (c.fullName || '').toLowerCase().includes(name));
    if (this.filterStatus)  out = out.filter(c => c.status === this.filterStatus);
    if (this.filterCountry) out = out.filter(c => (c.countryOfOrigin || '').toLowerCase().includes(this.filterCountry.toLowerCase()));
    if (this.filterType)    out = out.filter(c => c.customerType === this.filterType);
    if (this.filterGender)  out = out.filter(c => c.gender === this.filterGender);
    return out;
  }

  applyFilters(): void {
    // No reload needed — filters are client-side over the current page.
  }

  clearFilters(): void {
    this.filterName = '';
    this.filterStatus = '';
    this.filterCountry = '';
    this.filterType = '';
    this.filterGender = '';
  }

  toggleSort(field: string): void {
    if (this.sortBy === field) {
      this.direction = this.direction === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortBy = field;
      this.direction = 'asc';
    }
    this.currentPage.set(0);
    this.load();
  }

  changePageSize(size: number | string): void {
    this.pageSize.set(Number(size));
    this.currentPage.set(0);
    this.load();
  }

  goTo(page: number): void {
    if (page < 0 || page >= this.totalPages()) return;
    this.currentPage.set(page);
    this.load();
  }
  prev(): void { this.goTo(this.currentPage() - 1); }
  next(): void { this.goTo(this.currentPage() + 1); }

  openCustomer(c: CustomerDetails): void {
    if (c.customerNumber == null) return;
    this.router.navigate(['/detailed/customers', c.customerNumber]);
  }

  editCustomer(event: Event, c: CustomerDetails): void {
    event.stopPropagation();
    if (c.customerNumber == null) return;
    this.router.navigate(['/detailed/customers', c.customerNumber, 'edit']);
  }

  deleteCustomer(event: Event, c: CustomerDetails): void {
    event.stopPropagation();
    if (c.customerNumber == null) return;
    const ok = window.confirm(`Delete customer ${c.fullName} (#${c.customerNumber})? Related child rows will cascade.`);
    if (!ok) return;
    this.service.deleteDetails(c.customerNumber).subscribe({
      next: () => {
        this.successMsg.set(`Deleted ${c.fullName}`);
        setTimeout(() => this.successMsg.set(null), 3500);
        if (this.customers().length === 1 && this.currentPage() > 0) {
          this.currentPage.set(this.currentPage() - 1);
        }
        this.load();
      },
      error: (err) => this.errorMsg.set(err?.error?.message || 'Failed to delete customer.'),
    });
  }

  generate500(): void {
    if (this.generating()) return;
    this.generating.set(true);
    this.errorMsg.set(null);
    this.successMsg.set(null);
    this.service.generate(500).subscribe({
      next: (res) => {
        this.generating.set(false);
        this.successMsg.set(res.message);
        setTimeout(() => this.successMsg.set(null), 4000);
        this.currentPage.set(0);
        this.load();
      },
      error: (err) => {
        this.generating.set(false);
        this.errorMsg.set(err?.error?.message || 'Generation failed.');
      },
    });
  }

  formatNumber(n?: number): string {
    if (n == null) return '—';
    return '#' + String(n).padStart(6, '0');
  }

  formatDate(d?: string): string {
    if (!d) return '—';
    return d.length >= 10 ? d.substring(0, 10) : d;
  }
}
