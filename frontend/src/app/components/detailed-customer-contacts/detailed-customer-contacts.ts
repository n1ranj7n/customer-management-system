import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DetailedCustomerService } from '../../services/detailed-customer.service';
import { CustomerContactInformation } from '../../models/detailed-customer.model';

@Component({
  selector: 'app-detailed-customer-contacts',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './detailed-customer-contacts.html',
  styleUrl: './detailed-customer-contacts.css',
})
export class DetailedCustomerContactsComponent implements OnInit {
  private readonly service = inject(DetailedCustomerService);
  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder);

  readonly customerNumber = signal<number | null>(null);
  readonly rows = signal<CustomerContactInformation[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly errorMsg = signal<string | null>(null);
  readonly successMsg = signal<string | null>(null);

  readonly form = this.fb.group({
    contactType: ['EMAIL', [Validators.required]],
    contactValue: ['', [Validators.required, Validators.maxLength(120)]],
    startDate: [''],
    endDate: [''],
  });

  readonly activeCount = computed(() => this.rows().filter(r => !this.isExpired(r)).length);
  readonly expiredCount = computed(() => this.rows().filter(r => this.isExpired(r)).length);

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (!idParam) return;
    const id = Number(idParam);
    this.customerNumber.set(id);
    this.load(id);
  }

  load(id: number): void {
    this.loading.set(true);
    this.service.contactsByCustomer(id).subscribe({
      next: (v) => { this.rows.set(v); this.loading.set(false); },
      error: (err) => {
        this.errorMsg.set(err?.error?.message || 'Failed to load contacts.');
        this.loading.set(false);
      },
    });
  }

  add(): void {
    if (this.form.invalid || this.customerNumber() == null) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.value;
    const payload: CustomerContactInformation = {
      customerNumber: this.customerNumber()!,
      contactType: v.contactType ?? 'EMAIL',
      contactValue: (v.contactValue ?? '').trim(),
      startDate: v.startDate || undefined,
      endDate: v.endDate || undefined,
    };
    this.saving.set(true);
    this.service.createContact(payload).subscribe({
      next: () => {
        this.saving.set(false);
        this.form.reset({ contactType: 'EMAIL', contactValue: '', startDate: '', endDate: '' });
        this.successMsg.set('Contact added.');
        setTimeout(() => this.successMsg.set(null), 2500);
        this.load(this.customerNumber()!);
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMsg.set(err?.error?.message || 'Failed to add contact.');
      },
    });
  }

  remove(c: CustomerContactInformation): void {
    if (c.id == null) return;
    if (!window.confirm(`Delete contact "${c.contactType}: ${c.contactValue}"?`)) return;
    this.service.deleteContact(c.id).subscribe({
      next: () => this.load(this.customerNumber()!),
      error: (err) => this.errorMsg.set(err?.error?.message || 'Failed to delete contact.'),
    });
  }

  isExpired(c: CustomerContactInformation): boolean {
    if (!c.endDate) return false;
    if (c.endDate.startsWith('9999')) return false;
    return new Date(c.endDate).getTime() < Date.now();
  }

  formatDate(d?: string): string {
    if (!d) return '—';
    return d.length >= 10 ? d.substring(0, 10) : d;
  }
}
