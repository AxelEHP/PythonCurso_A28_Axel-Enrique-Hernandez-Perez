export interface Customer {
  id: number;
  fullName: string;
  address: string;
  birthDate: string;
  phone: string;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CustomerRequest {
  fullName: string;
  address: string;
  birthDate: string;
  phone: string;
  active: boolean;
}
