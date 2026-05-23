import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DetailedCustomerService } from '../../services/detailed-customer.service';
import { CustomerAddress } from '../../models/detailed-customer.model';

@Component({
  selector: 'app-detailed-customer-addresses',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './detailed-customer-addresses.html',
  styleUrl: './detailed-customer-addresses.css',
})
export class DetailedCustomerAddressesComponent implements OnInit {
  private readonly service = inject(DetailedCustomerService);
  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder);

  readonly customerNumber = signal<number | null>(null);
  readonly rows = signal<CustomerAddress[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly errorMsg = signal<string | null>(null);
  readonly successMsg = signal<string | null>(null);

  readonly form = this.fb.group({
    addressComponentType: ['FIRST_LINE', [Validators.required]],
    addressValue: ['', [Validators.required, Validators.maxLength(200)]],
  });

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (!idParam) return;
    const id = Number(idParam);
    this.customerNumber.set(id);
    this.load(id);
  }

  load(id: number): void {
    this.loading.set(true);
    this.service.addressesByCustomer(id).subscribe({
      next: (v) => { this.rows.set(v); this.loading.set(false); },
      error: (err) => {
        this.errorMsg.set(err?.error?.message || 'Failed to load addresses.');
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
    const payload: CustomerAddress = {
      customerNumber: this.customerNumber()!,
      addressComponentType: v.addressComponentType ?? 'FIRST_LINE',
      addressValue: (v.addressValue ?? '').trim(),
    };
    this.saving.set(true);
    this.service.createAddress(payload).subscribe({
      next: () => {
        this.saving.set(false);
        this.form.reset({ addressComponentType: 'FIRST_LINE', addressValue: '' });
        this.successMsg.set('Address component added.');
        setTimeout(() => this.successMsg.set(null), 2500);
        this.load(this.customerNumber()!);
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMsg.set(err?.error?.message || 'Failed to add address.');
      },
    });
  }

  remove(a: CustomerAddress): void {
    if (a.id == null) return;
    if (!window.confirm(`Delete address component "${a.addressComponentType}: ${a.addressValue}"?`)) return;
    this.service.deleteAddress(a.id).subscribe({
      next: () => this.load(this.customerNumber()!),
      error: (err) => this.errorMsg.set(err?.error?.message || 'Failed to delete address.'),
    });
  }
}
