export interface Destination {
  id?: number;
  name: string;
  country: string;
  price: number;
  image: string;
  description?: string;
}

export interface TourPackage {
  id: number;
  destinationId?: number;
  title: string;
  location: string;
  days: string;
  price: number;
  image: string;
  tag?: string;
  description?: string;
  availableSlots?: number;
}

export interface BookingRequest {
  packageId: number;
  customerName: string;
  customerEmail: string;
  customerPhone: string;
  travelDate: string;
  travelersCount: number;
  paymentMethod: string;
  specialRequests?: string;
}

export interface BookingResponse {
  id: number;
  bookingReference: string;
  packageId: number;
  packageTitle: string;
  packageLocation: string;
  customerName: string;
  customerEmail: string;
  customerPhone: string;
  travelDate: string;
  travelersCount: number;
  totalPrice: number;
  paymentMethod: string;
  paymentStatus: string;
  status: string;
  specialRequests?: string;
  createdAt: string;
}

export interface Review {
  id?: number;
  packageId: number;
  reviewerName: string;
  reviewerEmail?: string;
  rating: number;
  comment: string;
  createdAt?: string;
}
