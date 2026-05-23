import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators, AbstractControl } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { DetailedCustomerService } from '../../services/detailed-customer.service';
import { CustomerDetails } from '../../models/detailed-customer.model';

@Component({
  selector: 'app-detailed-customer-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './detailed-customer-form.html',
  styleUrl: './detailed-customer-form.css',
})
export class DetailedCustomerFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(DetailedCustomerService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  readonly mode = signal<'create' | 'edit'>('create');
  readonly customerNumber = signal<number | null>(null);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly serverError = signal<string | null>(null);
  readonly fieldErrors = signal<Record<string, string>>({});

  readonly form = this.fb.group({
    fullName:          ['', [Validators.required, Validators.minLength(3), Validators.maxLength(60)]],
    email:             ['', [Validators.email, Validators.maxLength(120)]],
    mobileNumber:      ['', [Validators.maxLength(30)]],
    gender:            ['MALE', [Validators.required]],
    dob:               ['', [pastDateValidator]],
    customerType:      ['INDIVIDUAL', [Validators.required]],
    status:            ['ACTIVE', [Validators.required]],
    countryOfOrigin:   ['', [Validators.maxLength(60)]],
    preferredLanguage: ['English', [Validators.maxLength(40)]],
  });

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      const id = Number(idParam);
      this.mode.set('edit');
      this.customerNumber.set(id);
      this.loadCustomer(id);
    }
  }

  private loadCustomer(id: number): void {
    this.loading.set(true);
    this.service.getDetails(id).subscribe({
      next: (c) => {
        this.form.patchValue({
          fullName: c.fullName ?? '',
          email: c.email ?? '',
          mobileNumber: c.mobileNumber ?? '',
          gender: c.gender ?? 'MALE',
          dob: c.dob ? c.dob.substring(0, 10) : '',
          customerType: c.customerType ?? 'INDIVIDUAL',
          status: c.status ?? 'ACTIVE',
          countryOfOrigin: c.countryOfOrigin ?? '',
          preferredLanguage: c.preferredLanguage ?? 'English',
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
    const payload: CustomerDetails = {
      fullName: (v.fullName ?? '').trim(),
      email: (v.email ?? '').trim() || undefined,
      mobileNumber: (v.mobileNumber ?? '').trim() || undefined,
      gender: v.gender ?? 'MALE',
      dob: v.dob || undefined,
      customerType: v.customerType ?? 'INDIVIDUAL',
      status: v.status ?? 'ACTIVE',
      countryOfOrigin: (v.countryOfOrigin ?? '').trim() || undefined,
      preferredLanguage: (v.preferredLanguage ?? '').trim() || undefined,
    };

    this.saving.set(true);
    const obs = this.mode() === 'edit' && this.customerNumber() != null
      ? this.service.updateDetails(this.customerNumber()!, payload)
      : this.service.createDetails(payload);

    obs.subscribe({
      next: (saved) => {
        this.saving.set(false);
        if (this.mode() === 'edit' && this.customerNumber() != null) {
          this.router.navigate(['/detailed/customers', this.customerNumber()]);
        } else {
          this.router.navigate(['/detailed/customers', saved.customerNumber]);
        }
      },
      error: (err) => {
        this.saving.set(false);
        const body = err?.error;
        if (body?.fieldErrors) this.fieldErrors.set(body.fieldErrors);
        this.serverError.set(body?.message || 'Failed to save customer.');
      },
    });
  }

  cancel(): void {
    if (this.mode() === 'edit' && this.customerNumber() != null) {
      this.router.navigate(['/detailed/customers', this.customerNumber()]);
    } else {
      this.router.navigate(['/detailed/customers']);
    }
  }
}

function pastDateValidator(control: AbstractControl) {
  const v = control.value;
  if (!v) return null;
  const d = new Date(v);
  if (isNaN(d.getTime())) return { pastDate: true };
  return d.getTime() < Date.now() ? null : { pastDate: true };
}
