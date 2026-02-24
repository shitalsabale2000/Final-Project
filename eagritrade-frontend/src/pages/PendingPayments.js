import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { paymentAPI } from '../services/api';
import './PendingPayments.css';

const PendingPayments = () => {
  const navigate = useNavigate();
  const [pendingPayments, setPendingPayments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadPendingPayments();
  }, []);

  const loadPendingPayments = async () => {
    try {
      const response = await paymentAPI.getPendingPayments();
      // Normalize response data to handle both .NET (PascalCase) and Java (PascalCase) backends
      const normalizedData = response.data.map(payment => ({
        bidId: payment.bidId || payment.BidId,
        productId: payment.productId || payment.ProductId,
        productName: payment.productName || payment.ProductName,
        quantity: payment.quantity || payment.Quantity,
        amount: payment.amount || payment.Amount,
        createdAt: payment.createdAt || payment.CreatedAt,
        message: payment.message || payment.Message,
      }));
      setPendingPayments(normalizedData);
    } catch (err) {
      setError('Failed to load pending payments');
    } finally {
      setLoading(false);
    }
  };

  const handlePayNow = (payment) => {
    navigate('/payment', {
      state: {
        bidId: payment.bidId,
        productId: payment.productId,
        productName: payment.productName,
        quantity: payment.quantity,
        amount: payment.amount,
      },
    });
  };

  if (loading) return <div className="loading">Loading pending payments...</div>;
  if (error) return <div className="error">{error}</div>;

  return (
    <div className="pending-payments-container">
      <h2>Pending Payments</h2>
      <p className="subtitle">Complete payment for your accepted bids</p>

      {pendingPayments.length === 0 ? (
        <div className="empty-state">
          <p>No pending payments</p>
          <button onClick={() => navigate('/')} className="btn-browse">
            Browse Products
          </button>
        </div>
      ) : (
        <div className="payments-grid">
          {pendingPayments.map((payment) => (
            <div key={payment.bidId} className="payment-card">
              <div className="payment-header">
                <span className="badge-pending">Payment Pending</span>
              </div>
              <h3>{payment.productName}</h3>
              <div className="payment-details">
                <div className="detail-row">
                  <span>Quantity:</span>
                  <strong>{payment.quantity}</strong>
                </div>
                <div className="detail-row amount">
                  <span>Amount:</span>
                  <strong>₹{payment.amount.toFixed(2)}</strong>
                </div>
                <div className="detail-row">
                  <span>Bid Accepted:</span>
                  <span>{new Date(payment.createdAt).toLocaleDateString()}</span>
                </div>
              </div>
              <p className="payment-message">{payment.message}</p>
              <button
                onClick={() => handlePayNow(payment)}
                className="btn-pay-now"
              >
                Pay Now
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default PendingPayments;
