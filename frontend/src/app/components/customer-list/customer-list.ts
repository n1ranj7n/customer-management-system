import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CustomerService } from '../../services/customer.service';
import { Customer, CustomerFilters, PagedResponse } from '../../models/customer.model';

@Component({
  selector: 'app-customer-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './customer-list.html',
  styleUrl: './customer-list.css',
})
export class CustomerListComponent implements OnInit {
  private readonly service = inject(CustomerService);
  private readonly router = inject(Router);

  readonly customers = signal<Customer[]>([]);
  readonly currentPage = signal(0);
  readonly totalPages = signal(0);
  readonly totalItems = signal(0);
  readonly pageSize = signal(10);
  readonly loading = signal(false);
  readonly generating = signal(false);
  readonly errorMsg = signal<string | null>(null);
  readonly successMsg = signal<string | null>(null);

  // Filters (bound to inputs)
  filterName = '';
  filterCountry = '';
  filterStatus = '';
  filterType = '';
  sortBy: string = 'id';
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
    const filters: CustomerFilters = {
      page: this.currentPage(),
      size: this.pageSize(),
      sortBy: this.sortBy,
      direction: this.direction,
      name: this.filterName.trim() || undefined,
      country: this.filterCountry.trim() || undefined,
      status: this.filterStatus || undefined,
      customerType: this.filterType || undefined,
    };
    this.service.list(filters).subscribe({
      next: (res: PagedResponse<Customer>) => {
        this.customers.set(res.content);
        this.currentPage.set(res.currentPage);
        this.totalPages.set(res.totalPages);
        this.totalItems.set(res.totalItems);
        this.pageSize.set(res.pageSize);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMsg.set(err?.error?.message || 'Failed to load customers. Is the backend running on :8080?');
        this.loading.set(false);
      },
    });
  }

  applyFilters(): void {
    this.currentPage.set(0);
    this.load();
  }

  clearFilters(): void {
    this.filterName = '';
    this.filterCountry = '';
    this.filterStatus = '';
    this.filterType = '';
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

  toggleSort(field: string): void {
    if (this.sortBy === field) {
      this.direction = this.direction === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortBy = field;
      this.direction = 'asc';
    }
    this.load();
  }

  editCustomer(id: number | undefined): void {
    if (id == null) return;
    this.router.navigate(['/customers', id, 'edit']);
  }

  deleteCustomer(c: Customer): void {
    if (c.id == null) return;
    const ok = window.confirm(`Delete customer "${c.name}"? This cannot be undone.`);
    if (!ok) return;
    this.service.delete(c.id).subscribe({
      next: () => {
        this.successMsg.set(`Deleted ${c.name}`);
        setTimeout(() => this.successMsg.set(null), 3500);
        // If we just deleted the last item on a page, step back.
        if (this.customers().length === 1 && this.currentPage() > 0) {
          this.currentPage.set(this.currentPage() - 1);
        }
        this.load();
      },
      error: (err) => {
        this.errorMsg.set(err?.error?.message || 'Failed to delete customer.');
      },
    });
  }

  generate500(): void {
    if (this.generating()) return;
    this.generating.set(true);
    this.errorMsg.set(null);
    this.successMsg.set(null);
    this.service.generate(500).subscribe({
      next: (res) => {
        this.successMsg.set(res.message);
        this.generating.set(false);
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

  formatDate(d?: string): string {
    if (!d) return '—';
    return d.length >= 10 ? d.substring(0, 10) : d;
  }

  formatId(id?: number): string {
    if (id == null) return '—';
    return '#' + String(id).padStart(6, '0');
  }
}
