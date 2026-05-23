import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'customers', pathMatch: 'full' },

  // -------- Flat-customer screens (unchanged) --------
  {
    path: 'customers',
    loadComponent: () =>
      import('./components/customer-list/customer-list').then(m => m.CustomerListComponent),
  },
  {
    path: 'customers/new',
    loadComponent: () =>
      import('./components/customer-form/customer-form').then(m => m.CustomerFormComponent),
  },
  {
    path: 'customers/:id/edit',
    loadComponent: () =>
      import('./components/customer-form/customer-form').then(m => m.CustomerFormComponent),
  },

  // -------- Detailed-model screens --------
  {
    path: 'detailed',
    loadComponent: () =>
      import('./components/detailed-landing/detailed-landing').then(m => m.DetailedLandingComponent),
  },
  {
    path: 'detailed/customers',
    loadComponent: () =>
      import('./components/detailed-customer-list/detailed-customer-list').then(m => m.DetailedCustomerListComponent),
  },
  {
    path: 'detailed/customers/new',
    loadComponent: () =>
      import('./components/detailed-customer-form/detailed-customer-form').then(m => m.DetailedCustomerFormComponent),
  },
  {
    path: 'detailed/customers/:id',
    loadComponent: () =>
      import('./components/detailed-customer-view/detailed-customer-view').then(m => m.DetailedCustomerViewComponent),
  },
  {
    path: 'detailed/customers/:id/edit',
    loadComponent: () =>
      import('./components/detailed-customer-form/detailed-customer-form').then(m => m.DetailedCustomerFormComponent),
  },
  {
    path: 'detailed/customers/:id/names',
    loadComponent: () =>
      import('./components/detailed-customer-names/detailed-customer-names').then(m => m.DetailedCustomerNamesComponent),
  },
  {
    path: 'detailed/customers/:id/addresses',
    loadComponent: () =>
      import('./components/detailed-customer-addresses/detailed-customer-addresses').then(m => m.DetailedCustomerAddressesComponent),
  },
  {
    path: 'detailed/customers/:id/proofs',
    loadComponent: () =>
      import('./components/detailed-customer-proofs/detailed-customer-proofs').then(m => m.DetailedCustomerProofsComponent),
  },
  {
    path: 'detailed/customers/:id/contacts',
    loadComponent: () =>
      import('./components/detailed-customer-contacts/detailed-customer-contacts').then(m => m.DetailedCustomerContactsComponent),
  },

  { path: '**', redirectTo: 'customers' },
];
