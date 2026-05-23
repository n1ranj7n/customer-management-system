import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { DetailedCustomerService } from '../../services/detailed-customer.service';

@Component({
  selector: 'app-detailed-landing',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './detailed-landing.html',
  styleUrl: './detailed-landing.css',
})
export class DetailedLandingComponent {
  private readonly service = inject(DetailedCustomerService);

  readonly generating = signal(false);
  readonly resultMessage = signal<string | null>(null);
  readonly resultCount = signal<number | null>(null);
  readonly errorMessage = signal<string | null>(null);

  generate500(): void {
    if (this.generating()) return;
    this.generating.set(true);
    this.resultMessage.set(null);
    this.errorMessage.set(null);
    this.service.generate(500).subscribe({
      next: (res) => {
        this.generating.set(false);
        this.resultMessage.set(res.message);
        this.resultCount.set(res.created);
        setTimeout(() => {
          this.resultMessage.set(null);
          this.resultCount.set(null);
        }, 6000);
      },
      error: (err) => {
        this.generating.set(false);
        this.errorMessage.set(err?.error?.message || 'Generation failed. Is the backend on :8080 running?');
      },
    });
  }
}
