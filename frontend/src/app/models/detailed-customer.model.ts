// =====================================================================
// Detailed-model TypeScript interfaces, mirroring com.mit.cms.detailed.*
// =====================================================================

export interface CustomerDetails {
  customerNumber?: number;
  customerType?: string;
  fullName: string;
  gender?: string;
  dob?: string;          // ISO yyyy-MM-dd
  status?: string;
  email?: string;
  mobileNumber?: string;
  countryOfOrigin?: string;
  preferredLanguage?: string;
  createdAt?: string;
}

export interface CustomerName {
  id?: number;
  customerNumber: number;
  nameComponentType: string;   // FIRST_NAME / MIDDLE_NAME / LAST_NAME
  nameValue: string;
  createdAt?: string;
}

export interface CustomerAddress {
  id?: number;
  customerNumber: number;
  addressComponentType: string; // FIRST_LINE / CITY / STATE / COUNTRY / PINCODE
  addressValue: string;
  createdAt?: string;
}

export interface CustomerProofOfId {
  id?: number;
  customerNumber: number;
  proofType: string;            // AADHAR / PASSPORT / DRIVING_LICENSE
  proofValue: string;
  startDate?: string;           // ISO yyyy-MM-dd
  endDate?: string;             // ISO yyyy-MM-dd (9999-12-31 = lifetime)
  createdAt?: string;
}

export interface CustomerContactInformation {
  id?: number;
  customerNumber: number;
  contactType: string;          // EMAIL / PHONE
  contactValue: string;
  startDate?: string;
  endDate?: string;
  createdAt?: string;
}

export interface CustomerIdentification {
  id?: number;
  customerNumber: number;
  identificationType: string;   // INTERNAL / EXTERNAL
  identificationItem: string;
  createdAt?: string;
}

export interface CustomerClassification {
  classificationId?: number;
  classificationType: string;
  classificationValue: string;
  effectiveDate?: string;
  createdAt?: string;
}

export interface DetailedPaged<T> {
  content: T[];
  currentPage: number;
  totalPages: number;
  totalItems: number;
  pageSize: number;
}

export interface DetailedListFilters {
  page?: number;
  size?: number;
  sortBy?: string;
  direction?: 'asc' | 'desc';
  // client-side post-filter (since the backend list endpoint doesn't filter)
  name?: string;
  status?: string;
  country?: string;
  customerType?: string;
  gender?: string;
}

export interface GenerateResponse {
  requested: number;
  created: number;
  message: string;
}
