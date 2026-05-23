import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators, AbstractControl } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CustomerService } from '../../services/customer.service';
import { Customer } from '../../models/customer.model';

@Component({
  selector: 'app-customer-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './customer-form.html',
  styleUrl: './customer-form.css',
})
export class CustomerFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(CustomerService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  readonly mode = signal<'create' | 'edit'>('create');
  readonly customerId = signal<number | null>(null);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly serverError = signal<string | null>(null);
  readonly fieldErrors = signal<Record<string, string>>({});

  readonly form = this.fb.group({
    name: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(60)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(120)]],
    phone: ['', [Validators.maxLength(30)]],
    dob: ['', [pastDateValidator]],
    country: ['', [Validators.maxLength(60)]],
    customerType: ['INDIVIDUAL'],
    preferredLanguage: ['English'],
    status: ['ACTIVE'],
  });

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      const id = Number(idParam);
      this.mode.set('edit');
      this.customerId.set(id);
      this.loadCustomer(id);
    }
  }

  private loadCustomer(id: number): void {
    this.loading.set(true);
    this.service.get(id).subscribe({
      next: (c) => {
        this.form.patchValue({
          name: c.name ?? '',
          email: c.email ?? '',
          phone: c.phone ?? '',
          dob: c.dob ? c.dob.substring(0, 10) : '',
          country: c.country ?? '',
          customerType: c.customerType ?? 'INDIVIDUAL',
          preferredLanguage: c.preferredLanguage ?? 'English',
          status: c.status ?? 'ACTIVE',
        });
        this.loading.set(false);
      },
      error: (err) => {
        this.serverError.set(err?.error?.message || 'Failed to load customer.');
        this.loading.set(false);
      },
    });
  }

  hasError(field: string): boolean {
    const c = this.form.get(field);
    return !!(c && c.invalid && (c.dirty || c.touched));
  }

  errorMessageFor(field: string): string {
    const c = this.form.get(field);
    if (!c || !c.errors) return this.fieldErrors()[field] || '';
    if (c.errors['required']) return 'This field is required.';
    if (c.errors['minlength']) return `Minimum ${c.errors['minlength'].requiredLength} characters.`;
    if (c.errors['maxlength']) return `Maximum ${c.errors['maxlength'].requiredLength} characters.`;
    if (c.errors['email']) return 'Enter a valid email address.';
    if (c.errors['pastDate']) return 'Date of birth must be in the past.';
    return this.fieldErrors()[field] || 'Invalid value.';
  }

  submit(): void {
    this.serverError.set(null);
    this.fieldErrors.set({});
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.value;
    const payload: Customer = {
      name: (v.name ?? '').trim(),
      email: (v.email ?? '').trim(),
      phone: (v.phone ?? '').trim() || undefined,
      dob: v.dob || undefined,
      country: (v.country ?? '').trim() || undefined,
      customerType: v.customerType ?? undefined,
      preferredLanguage: v.preferredLanguage ?? undefined,
      status: v.status ?? 'ACTIVE',
    };

    this.saving.set(true);
    const obs = this.mode() === 'edit' && this.customerId() != null
      ? this.service.update(this.customerId()!, payload)
      : this.service.create(payload);

    obs.subscribe({
      next: () => {
        this.saving.set(false);
        this.router.navigate(['/customers']);
      },
      error: (err) => {
        this.saving.set(false);
        const body = err?.error;
        if (body?.fieldErrors) {
          this.fieldErrors.set(body.fieldErrors);
        }
        this.serverError.set(body?.message || 'Failed to save customer.');
      },
    });
  }

  cancel(): void {
    this.router.navigate(['/customers']);
  }
}

function pastDateValidator(control: AbstractControl) {
  const v = control.value;
  if (!v) return null;
  const d = new Date(v);
  if (isNaN(d.getTime())) return { pastDate: true };
  return d.getTime() < Date.now() ? null : { pastDate: true };
}
