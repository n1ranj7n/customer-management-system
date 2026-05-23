import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DetailedCustomerService } from '../../services/detailed-customer.service';
import { CustomerProofOfId } from '../../models/detailed-customer.model';

@Component({
  selector: 'app-detailed-customer-proofs',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './detailed-customer-proofs.html',
  styleUrl: './detailed-customer-proofs.css',
})
export class DetailedCustomerProofsComponent implements OnInit {
  private readonly service = inject(DetailedCustomerService);
  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder);

  readonly customerNumber = signal<number | null>(null);
  readonly rows = signal<CustomerProofOfId[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly errorMsg = signal<string | null>(null);
  readonly successMsg = signal<string | null>(null);

  readonly form = this.fb.group({
    proofType: ['PASSPORT', [Validators.required]],
    proofValue: ['', [Validators.required, Validators.maxLength(120)]],
    startDate: [''],
    endDate: [''],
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
    this.service.proofsByCustomer(id).subscribe({
      next: (v) => { this.rows.set(v); this.loading.set(false); },
      error: (err) => {
        this.errorMsg.set(err?.error?.message || 'Failed to load proofs.');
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
    const payload: CustomerProofOfId = {
      customerNumber: this.customerNumber()!,
      proofType: v.proofType ?? 'PASSPORT',
      proofValue: (v.proofValue ?? '').trim(),
      startDate: v.startDate || undefined,
      endDate: (v.endDate || (v.proofType === 'AADHAR' ? '9999-12-31' : undefined)) || undefined,
    };
    this.saving.set(true);
    this.service.createProof(payload).subscribe({
      next: () => {
        this.saving.set(false);
        this.form.reset({ proofType: 'PASSPORT', proofValue: '', startDate: '', endDate: '' });
        this.successMsg.set('Proof of identity added.');
        setTimeout(() => this.successMsg.set(null), 2500);
        this.load(this.customerNumber()!);
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMsg.set(err?.error?.message || 'Failed to add proof.');
      },
    });
  }

  remove(p: CustomerProofOfId): void {
    if (p.id == null) return;
    if (!window.confirm(`Delete proof "${p.proofType}: ${p.proofValue}"?`)) return;
    this.service.deleteProof(p.id).subscribe({
      next: () => this.load(this.customerNumber()!),
      error: (err) => this.errorMsg.set(err?.error?.message || 'Failed to delete proof.'),
    });
  }

  isExpired(p: CustomerProofOfId): boolean {
    if (!p.endDate) return false;
    if (p.endDate.startsWith('9999')) return false;
    return new Date(p.endDate).getTime() < Date.now();
  }
  isLifetime(p: CustomerProofOfId): boolean {
    return p.endDate?.startsWith('9999') ?? false;
  }

  formatDate(d?: string): string {
    if (!d) return '—';
    if (d.startsWith('9999')) return 'Lifetime';
    return d.length >= 10 ? d.substring(0, 10) : d;
  }
}
