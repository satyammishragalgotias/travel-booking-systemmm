import React, { useState } from 'react';
import type { BookingResponse } from '../types';
import { api } from '../api/client';
import { X, Search, AlertCircle, CheckCircle, Clock, Ban, Loader2 } from 'lucide-react';

interface MyBookingsModalProps {
  onClose: () => void;
}

export const MyBookingsModal: React.FC<MyBookingsModalProps> = ({ onClose }) => {
  const [query, setQuery] = useState('');
  const [bookings, setBookings] = useState<BookingResponse[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [hasSearched, setHasSearched] = useState(false);
  const [actionMessage, setActionMessage] = useState<string | null>(null);

  const money = (amount: number) =>
    new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 0
    }).format(amount);

  const handleSearch = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!query.trim()) return;

    setLoading(true);
    setError(null);
    setActionMessage(null);
    setHasSearched(true);

    try {
      const trimmed = query.trim();
      if (trimmed.includes('@')) {
        // Search by email
        const list = await api.getBookingsByEmail(trimmed);
        setBookings(list);
      } else {
        // Search by reference
        try {
          const single = await api.getBooking(trimmed);
          setBookings([single]);
        } catch {
          setBookings([]);
        }
      }
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Failed to retrieve bookings';
      setError(msg);
      setBookings([]);
    } finally {
      setLoading(false);
    }
  };

  const handleCancel = async (ref: string) => {
    if (!window.confirm(`Are you sure you want to cancel booking ${ref}?`)) {
      return;
    }

    setLoading(true);
    setError(null);
    try {
      const updated = await api.cancelBooking(ref);
      setBookings((prev) =>
        prev.map((b) => (b.bookingReference === ref ? updated : b))
      );
      setActionMessage(`Booking ${ref} was successfully cancelled.`);
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Cancellation failed';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose} role="dialog" aria-modal="true">
      <div className="modal-container" style={{ maxWidth: '640px' }} onClick={(e) => e.stopPropagation()}>
        
        <div className="modal-top">
          <div>
            <span className="modal-badge">MY ACCOUNT</span>
            <h2 className="modal-heading">Manage My Bookings</h2>
          </div>
          <button className="modal-close" onClick={onClose} aria-label="Close modal">
            <X size={20} />
          </button>
        </div>

        <form onSubmit={handleSearch} className="search-lookup-bar">
          <input
            type="text"
            placeholder="Enter Email (e.g. demo@wanderly.com) or PNR Reference (e.g. WAN-XXXXXX)"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
          <button type="submit" className="btn-primary" disabled={loading || !query.trim()}>
            {loading ? <Loader2 size={16} className="spin" /> : <Search size={16} />} Search
          </button>
        </form>

        {actionMessage && (
          <div className="form-success-banner">
            <CheckCircle size={18} />
            <span>{actionMessage}</span>
          </div>
        )}

        {error && (
          <div className="form-error-banner">
            <AlertCircle size={18} />
            <span>{error}</span>
          </div>
        )}

        <div className="bookings-list-wrap">
          {loading && (
            <div style={{ textAlign: 'center', padding: '2rem', color: '#6b7280' }}>
              <Loader2 size={32} className="spin" style={{ margin: '0 auto 0.5rem' }} />
              <p>Searching reservations...</p>
            </div>
          )}

          {!loading && hasSearched && bookings.length === 0 && !error && (
            <div className="empty-lookup-state">
              <p>No bookings found matching "<strong>{query}</strong>".</p>
              <small>Please check the email address or booking reference number.</small>
            </div>
          )}

          {!loading && bookings.map((b) => (
            <div key={b.id} className="booking-item-card">
              <div className="booking-item-header">
                <div>
                  <span className="pnr-badge">{b.bookingReference}</span>
                  <h4 style={{ margin: '0.4rem 0 0.2rem', fontSize: '1.05rem', fontWeight: 600 }}>
                    {b.packageTitle || 'Tour Package'}
                  </h4>
                  <span style={{ fontSize: '0.85rem', color: '#6b7280' }}>
                    {b.packageLocation || 'Destination'}
                  </span>
                </div>
                <div>
                  <span className={`status-pill status-${b.status.toLowerCase()}`}>
                    {b.status === 'CONFIRMED' ? (
                      <CheckCircle size={12} style={{ display: 'inline', marginRight: '4px' }} />
                    ) : (
                      <Ban size={12} style={{ display: 'inline', marginRight: '4px' }} />
                    )}
                    {b.status}
                  </span>
                </div>
              </div>

              <div className="booking-item-grid">
                <div>
                  <span className="item-label">Traveler:</span>
                  <span>{b.customerName}</span>
                </div>
                <div>
                  <span className="item-label">Travel Date:</span>
                  <span>{b.travelDate}</span>
                </div>
                <div>
                  <span className="item-label">Group:</span>
                  <span>{b.travelersCount} Person(s)</span>
                </div>
                <div>
                  <span className="item-label">Total Amount:</span>
                  <strong style={{ color: '#047857' }}>{money(b.totalPrice)}</strong>
                </div>
              </div>

              {b.specialRequests && (
                <div style={{ fontSize: '0.8rem', color: '#6b7280', marginTop: '0.5rem' }}>
                  <strong>Special Requests:</strong> {b.specialRequests}
                </div>
              )}

              <div className="booking-item-footer">
                <span style={{ fontSize: '0.75rem', color: '#9ca3af', display: 'flex', alignItems: 'center', gap: '4px' }}>
                  <Clock size={12} /> Booked on {b.createdAt ? b.createdAt.substring(0, 10) : 'Recent'}
                </span>

                {b.status === 'CONFIRMED' && (
                  <button
                    type="button"
                    className="cancel-btn"
                    onClick={() => handleCancel(b.bookingReference)}
                  >
                    Cancel Booking
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>

        <div className="modal-actions" style={{ marginTop: '1.5rem', borderTop: '1px solid #e5e7eb', paddingTop: '1rem' }}>
          <button type="button" className="btn-secondary" onClick={onClose}>
            Close
          </button>
        </div>

      </div>
    </div>
  );
};
