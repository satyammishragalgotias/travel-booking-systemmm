import React, { useState } from 'react';
import type { TourPackage, BookingResponse } from '../types';
import { api } from '../api/client';
import { CalendarDays, Users, Phone, Mail, User, CreditCard, CheckCircle, AlertCircle, X, Loader2, Printer } from 'lucide-react';

interface BookingModalProps {
  pkg: TourPackage | null;
  initialDate?: string;
  initialTravelers?: string;
  onClose: () => void;
  onBookingSuccess?: (booking: BookingResponse) => void;
}

export const BookingModal: React.FC<BookingModalProps> = ({
  pkg,
  initialDate,
  initialTravelers,
  onClose,
  onBookingSuccess
}) => {
  if (!pkg) return null;

  const [customerName, setCustomerName] = useState('');
  const [customerEmail, setCustomerEmail] = useState('');
  const [customerPhone, setCustomerPhone] = useState('');
  const [travelDate, setTravelDate] = useState(initialDate || new Date().toISOString().split('T')[0]);
  const [travelersCount, setTravelersCount] = useState(initialTravelers ? parseInt(initialTravelers, 10) : 2);
  const [paymentMethod, setPaymentMethod] = useState('Credit Card');
  const [specialRequests, setSpecialRequests] = useState('');

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [confirmedBooking, setConfirmedBooking] = useState<BookingResponse | null>(null);

  const money = (amount: number) =>
    new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 0
    }).format(amount);

  const totalPrice = pkg.price * travelersCount;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    if (!customerName.trim()) {
      setError('Please enter your full name.');
      return;
    }
    if (!customerEmail.trim() || !customerEmail.includes('@')) {
      setError('Please provide a valid email address.');
      return;
    }
    if (!customerPhone.trim() || customerPhone.length < 8) {
      setError('Please enter a valid phone number (at least 8 digits).');
      return;
    }
    if (!travelDate) {
      setError('Please select a travel date.');
      return;
    }

    setLoading(true);
    try {
      const response = await api.createBooking({
        packageId: pkg.id,
        customerName: customerName.trim(),
        customerEmail: customerEmail.trim(),
        customerPhone: customerPhone.trim(),
        travelDate,
        travelersCount,
        paymentMethod,
        specialRequests: specialRequests.trim() || undefined
      });

      setConfirmedBooking(response);
      if (onBookingSuccess) {
        onBookingSuccess(response);
      }
    } catch (err: unknown) {
      const message = err instanceof Error ? err.message : 'Booking failed. Please try again.';
      setError(message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose} role="dialog" aria-modal="true">
      <div className="modal-container" onClick={(e) => e.stopPropagation()}>
        
        {/* Header */}
        <div className="modal-top">
          <div>
            <span className="modal-badge">RESERVATION</span>
            <h2 className="modal-heading">
              {confirmedBooking ? 'Booking Confirmed! 🎉' : `Book ${pkg.title}`}
            </h2>
          </div>
          <button className="modal-close" onClick={onClose} aria-label="Close modal">
            <X size={20} />
          </button>
        </div>

        {/* Confirmation Screen */}
        {confirmedBooking ? (
          <div className="confirmation-card">
            <div className="confirm-icon">
              <CheckCircle size={48} color="#10b981" />
            </div>
            <h3>Thank you, {confirmedBooking.customerName}!</h3>
            <p className="confirm-sub">Your travel reservation has been confirmed and saved.</p>

            <div className="confirm-details">
              <div className="confirm-row">
                <span>Booking Reference:</span>
                <strong className="pnr-badge">{confirmedBooking.bookingReference}</strong>
              </div>
              <div className="confirm-row">
                <span>Trip:</span>
                <strong>{pkg.title} ({pkg.location})</strong>
              </div>
              <div className="confirm-row">
                <span>Travel Date:</span>
                <strong>{confirmedBooking.travelDate}</strong>
              </div>
              <div className="confirm-row">
                <span>Travelers:</span>
                <strong>{confirmedBooking.travelersCount} Person(s)</strong>
              </div>
              <div className="confirm-row">
                <span>Total Amount Paid:</span>
                <strong style={{ color: '#047857', fontSize: '1.1rem' }}>
                  {money(confirmedBooking.totalPrice)}
                </strong>
              </div>
              <div className="confirm-row">
                <span>Payment Method:</span>
                <span>{confirmedBooking.paymentMethod} • Status: <span style={{ color: '#10b981', fontWeight: 600 }}>PAID</span></span>
              </div>
              <div className="confirm-row">
                <span>Confirmation Sent To:</span>
                <span>{confirmedBooking.customerEmail}</span>
              </div>
            </div>

            <div className="modal-actions" style={{ marginTop: '1.5rem', display: 'flex', gap: '0.75rem', justifyContent: 'flex-end' }}>
              <button
                type="button"
                className="btn-secondary"
                onClick={() => window.print()}
                style={{ display: 'inline-flex', alignItems: 'center', gap: '0.5rem' }}
              >
                <Printer size={16} /> Print Voucher
              </button>
              <button type="button" className="btn-primary" onClick={onClose}>
                Done
              </button>
            </div>
          </div>
        ) : (
          /* Booking Form */
          <form onSubmit={handleSubmit} className="booking-form">
            <div className="package-summary-strip">
              <img src={pkg.image} alt={pkg.title} className="summary-thumb" />
              <div>
                <h4>{pkg.title}</h4>
                <p className="summary-loc">{pkg.location} • {pkg.days}</p>
                <p className="summary-price">{money(pkg.price)} <small>/ person</small></p>
              </div>
            </div>

            {error && (
              <div className="form-error-banner" role="alert">
                <AlertCircle size={18} />
                <span>{error}</span>
              </div>
            )}

            <div className="form-grid-2">
              <label className="input-group">
                <span className="input-label"><User size={14} /> Full Name</span>
                <input
                  type="text"
                  required
                  placeholder="e.g. John Doe"
                  value={customerName}
                  onChange={(e) => setCustomerName(e.target.value)}
                />
              </label>

              <label className="input-group">
                <span className="input-label"><Mail size={14} /> Email Address</span>
                <input
                  type="email"
                  required
                  placeholder="john@example.com"
                  value={customerEmail}
                  onChange={(e) => setCustomerEmail(e.target.value)}
                />
              </label>
            </div>

            <div className="form-grid-2">
              <label className="input-group">
                <span className="input-label"><Phone size={14} /> Phone Number</span>
                <input
                  type="tel"
                  required
                  placeholder="+91 9876543210"
                  value={customerPhone}
                  onChange={(e) => setCustomerPhone(e.target.value)}
                />
              </label>

              <label className="input-group">
                <span className="input-label"><CalendarDays size={14} /> Travel Date</span>
                <input
                  type="date"
                  required
                  min={new Date().toISOString().split('T')[0]}
                  value={travelDate}
                  onChange={(e) => setTravelDate(e.target.value)}
                />
              </label>
            </div>

            <div className="form-grid-2">
              <label className="input-group">
                <span className="input-label"><Users size={14} /> Number of Travelers</span>
                <select
                  value={travelersCount}
                  onChange={(e) => setTravelersCount(parseInt(e.target.value, 10))}
                >
                  {[1, 2, 3, 4, 5, 6, 8, 10].map((num) => (
                    <option key={num} value={num}>
                      {num} {num === 1 ? 'Traveler' : 'Travelers'}
                    </option>
                  ))}
                </select>
              </label>

              <label className="input-group">
                <span className="input-label"><CreditCard size={14} /> Payment Method</span>
                <select
                  value={paymentMethod}
                  onChange={(e) => setPaymentMethod(e.target.value)}
                >
                  <option value="Credit Card">Credit / Debit Card</option>
                  <option value="UPI / GPay">Instant UPI / Google Pay</option>
                  <option value="Net Banking">Net Banking</option>
                </select>
              </label>
            </div>

            <label className="input-group">
              <span className="input-label">Special Requests or Notes (Optional)</span>
              <textarea
                rows={2}
                placeholder="Dietary preferences, flight timings, room preferences, etc."
                value={specialRequests}
                onChange={(e) => setSpecialRequests(e.target.value)}
              />
            </label>

            {/* Total calculation strip */}
            <div className="total-price-bar">
              <div>
                <span className="total-label">Total Payable Amount:</span>
                <span className="total-calc">
                  {money(pkg.price)} × {travelersCount} traveler{travelersCount > 1 ? 's' : ''}
                </span>
              </div>
              <strong className="total-amount">{money(totalPrice)}</strong>
            </div>

            <div className="modal-actions">
              <button type="button" className="btn-secondary" onClick={onClose} disabled={loading}>
                Cancel
              </button>
              <button type="submit" className="btn-primary" disabled={loading}>
                {loading ? (
                  <>
                    <Loader2 size={16} className="spin" /> Confirming Booking...
                  </>
                ) : (
                  `Confirm & Pay ${money(totalPrice)}`
                )}
              </button>
            </div>
          </form>
        )}

      </div>
    </div>
  );
};
