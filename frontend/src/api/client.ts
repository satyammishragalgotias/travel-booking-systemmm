import type { Destination, TourPackage, BookingRequest, BookingResponse, Review } from '../types';

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

async function handleResponse<T>(res: Response): Promise<T> {
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    const errorMsg = data.message || data.error || (data.details && data.details.join(', ')) || `HTTP ${res.status}`;
    throw new Error(errorMsg);
  }
  return data as T;
}

export const api = {
  // Destinations
  async getDestinations(): Promise<Destination[]> {
    const res = await fetch(`${API_BASE}/destinations`);
    return handleResponse<Destination[]>(res);
  },

  // Tour Packages
  async getPackages(destination?: string, maxPrice?: number): Promise<TourPackage[]> {
    const params = new URLSearchParams();
    if (destination && destination.trim()) {
      params.append('destination', destination.trim());
    }
    if (maxPrice && maxPrice > 0) {
      params.append('maxPrice', maxPrice.toString());
    }
    const query = params.toString();
    const url = `${API_BASE}/packages${query ? '?' + query : ''}`;
    const res = await fetch(url);
    return handleResponse<TourPackage[]>(res);
  },

  async getPackageById(id: number): Promise<TourPackage> {
    const res = await fetch(`${API_BASE}/packages/${id}`);
    return handleResponse<TourPackage>(res);
  },

  // Bookings
  async createBooking(req: BookingRequest): Promise<BookingResponse> {
    const res = await fetch(`${API_BASE}/bookings`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(req)
    });
    return handleResponse<BookingResponse>(res);
  },

  async getBooking(reference: string): Promise<BookingResponse> {
    const res = await fetch(`${API_BASE}/bookings/${encodeURIComponent(reference.trim())}`);
    return handleResponse<BookingResponse>(res);
  },

  async getBookingsByEmail(email: string): Promise<BookingResponse[]> {
    const res = await fetch(`${API_BASE}/bookings?email=${encodeURIComponent(email.trim())}`);
    return handleResponse<BookingResponse[]>(res);
  },

  async cancelBooking(reference: string): Promise<BookingResponse> {
    const res = await fetch(`${API_BASE}/bookings/${encodeURIComponent(reference.trim())}/cancel`, {
      method: 'POST'
    });
    return handleResponse<BookingResponse>(res);
  },

  // Reviews
  async getReviews(packageId?: number): Promise<Review[]> {
    const query = packageId ? `?packageId=${packageId}` : '';
    const res = await fetch(`${API_BASE}/reviews${query}`);
    return handleResponse<Review[]>(res);
  },

  async submitReview(review: { packageId: number; reviewerName: string; reviewerEmail: string; rating: number; comment: string }): Promise<Review> {
    const res = await fetch(`${API_BASE}/reviews`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(review)
    });
    return handleResponse<Review>(res);
  }
};
