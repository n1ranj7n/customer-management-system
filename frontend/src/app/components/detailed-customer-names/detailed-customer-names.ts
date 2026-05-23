import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DetailedCustomerService } from '../../services/detailed-customer.service';
import { CustomerName } from '../../models/detailed-customer.model';

@Component({
  selector: 'app-detailed-customer-names',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './detailed-customer-names.html',
  styleUrl: './detailed-customer-names.css',
})
export class DetailedCustomerNamesComponent implements OnInit {
  private readonly service = inject(DetailedCustomerService);
  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder);

  readonly customerNumber = signal<number | null>(null);
  readonly rows = signal<CustomerName[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly errorMsg = signal<string | null>(null);
  readonly successMsg = signal<string | null>(null);

  readonly form = this.fb.group({
    nameComponentType: ['FIRST_NAME', [Validators.required]],
    nameValue: ['', [Validators.required, Validators.maxLength(80)]],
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
    this.service.namesByCustomer(id).subscribe({
      next: (v) => { this.rows.set(v); this.loading.set(false); },
      error: (err) => {
        this.errorMsg.set(err?.error?.message || 'Failed to load names.');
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
    const payload: CustomerName = {
      customerNumber: this.customerNumber()!,
      nameComponentType: v.nameComponentType ?? 'FIRST_NAME',
      nameValue: (v.nameValue ?? '').trim(),
    };
    this.saving.set(true);
    this.service.createName(payload).subscribe({
      next: () => {
        this.saving.set(false);
        this.form.reset({ nameComponentType: 'FIRST_NAME', nameValue: '' });
        this.successMsg.set('Name component added.');
        setTimeout(() => this.successMsg.set(null), 2500);
        this.load(this.customerNumber()!);
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMsg.set(err?.error?.message || 'Failed to add name.');
      },
    });
  }

  remove(n: CustomerName): void {
    if (n.id == null) return;
    if (!window.confirm(`Delete name component "${n.nameComponentType}: ${n.nameValue}"?`)) return;
    this.service.deleteName(n.id).subscribe({
      next: () => this.load(this.customerNumber()!),
      error: (err) => this.errorMsg.set(err?.error?.message || 'Failed to delete name.'),
    });
  }
}
