export interface Customer {
  id?: number;
  name: string;
  email: string;
  phone?: string;
  dob?: string; // ISO yyyy-MM-dd
  country?: string;
  customerType?: string;
  preferredLanguage?: string;
  status?: string;
  createdAt?: string;
}

export interface PagedResponse<T> {
  content: T[];
  currentPage: number;
  totalPages: number;
  totalItems: number;
  pageSize: number;
}

export interface CustomerFilters {
  page?: number;
  size?: number;
  sortBy?: string;
  direction?: 'asc' | 'desc';
  name?: string;
  country?: string;
  status?: string;
  customerType?: string;
}
