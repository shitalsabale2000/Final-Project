import React, { useState, useEffect } from 'react';
import { bidAPI } from '../services/api';
import { useAuth } from '../contexts/AuthContext';
import './FarmerBids.css';

const FarmerBids = () => {
  const { user, isAuthenticated } = useAuth();
  const [bids, setBids] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (isAuthenticated() && user?.role === 'Farmer') {
      loadBids();
    } else {
      setLoading(false);
    }
  }, [user, isAuthenticated]);

  const loadBids = async () => {
    try {
      const response = await bidAPI.getFarmerBids();
      console.log('Bids response:', response);
      setBids(response.data || []);
      setError(''); // Clear any previous errors
    } catch (err) {
      console.error('Error loading bids:', err);
      console.error('Error response:', err.response);
      if (err.response?.status === 401) {
        setError('Please login to view bids');
      } else if (err.response?.status === 403) {
        setError('You do not have permission to view bids. Make sure you are logged in as a Farmer.');
      } else if (err.response?.status === 404) {
        setError('Bids endpoint not found');
      } else {
        setError(err.response?.data?.message || err.message || 'Failed to load bids. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleUpdateBidStatus = async (bidId, newStatus) => {
    const confirmMessage = newStatus === 'Accepted' 
      ? 'Are you sure you want to accept this bid? This will create an order.'
      : 'Are you sure you want to reject this bid?';
    
    if (!window.confirm(confirmMessage)) return;

    try {
      await bidAPI.updateStatus(bidId, newStatus);
      alert(`Bid ${newStatus.toLowerCase()} successfully!`);
      loadBids(); // Reload bids
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to update bid status');
    }
  };

  const getStatusBadgeClass = (status) => {
    const statusMap = {
      'Pending': 'status-pending',
      'Accepted': 'status-accepted',
      'Rejected': 'status-rejected'
    };
    return statusMap[status] || 'status-pending';
  };

  if (!isAuthenticated()) {
    return (
      <div className="farmer-bids-container">
        <div className="error-message">
          Please login to view this page.
        </div>
      </div>
    );
  }

  if (user?.role !== 'Farmer') {
    return (
      <div className="farmer-bids-container">
        <div className="error-message">
          Only farmers can view this page. Your role is: {user?.role}
        </div>
      </div>
    );
  }

  if (loading) return <div className="loading">Loading bids...</div>;

  return (
    <div className="farmer-bids-container">
      <div className="bids-header">
        <h2>Bids on My Products</h2>
        <p className="bids-info">
          Buyers can negotiate prices by placing bids. Accept bids to create orders.
        </p>
      </div>

      {error && <div className="error-message">{error}</div>}

      {!error && bids.length === 0 ? (
        <div className="empty-state">
          <h3>No Bids Yet</h3>
          <p>You haven't received any bids on your products yet.</p>
          <p className="help-text">
            💡 Buyers can place bids by viewing your product details and clicking "Place a Bid"
          </p>
        </div>
      ) : !error && bids.length > 0 ? (
        <div className="bids-list">
          {bids.map((bid) => (
            <div key={bid.bidId} className="bid-card">
              <div className="bid-header">
                <div>
                  <h3>Bid #{bid.bidId}</h3>
                  <p className="bid-date">
                    Placed on: {new Date(bid.createdAt).toLocaleDateString()}
                  </p>
                </div>
                <span className={`status-badge ${getStatusBadgeClass(bid.status)}`}>
                  {bid.status}
                </span>
              </div>

              <div className="bid-details">
                <div className="bid-product">
                  <strong>Product:</strong> {bid.productName || 'N/A'}
                </div>
                <div className="bid-buyer">
                  <strong>Buyer:</strong> {bid.buyerName || 'N/A'}
                </div>
                <div className="bid-quantity">
                  <strong>Quantity:</strong> {bid.quantity}
                </div>
                <div className="bid-amount">
                  <strong>Bid Amount:</strong> ₹{bid.bidAmount} per unit
                </div>
                <div className="bid-total">
                  <strong>Total Value:</strong> ₹{(bid.bidAmount * bid.quantity).toFixed(2)}
                </div>
                {bid.message && (
                  <div className="bid-message">
                    <strong>Message:</strong> {bid.message}
                  </div>
                )}
              </div>

              {bid.status === 'Pending' && (
                <div className="bid-actions">
                  <button 
                    className="btn-accept"
                    onClick={() => handleUpdateBidStatus(bid.bidId, 'Accepted')}
                  >
                    Accept Bid
                  </button>
                  <button 
                    className="btn-reject"
                    onClick={() => handleUpdateBidStatus(bid.bidId, 'Rejected')}
                  >
                    Reject Bid
                  </button>
                </div>
              )}
            </div>
          ))}
        </div>
      ) : null}
    </div>
  );
};

export default FarmerBids;
