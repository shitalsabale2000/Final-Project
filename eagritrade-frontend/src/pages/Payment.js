import React, { useState, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { paymentAPI } from '../services/api';
import './Payment.css';

const Payment = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const { bidId, productId, productName, quantity, amount } = location.state || {};

  const [paymentData, setPaymentData] = useState({
    paymentMethod: 'UPI',
    upiId: '',
    cardNumber: '',
    cardHolder: '',
    expiryDate: '',
    cvv: '',
    shippingAddress: '',
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!bidId && !productId) {
      navigate('/');
    }
  }, [bidId, productId, navigate]);

  const handleChange = (e) => {
    setPaymentData({ ...paymentData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      // Generate transaction ID
      const transactionId = `TXN${Date.now()}${Math.floor(Math.random() * 1000)}`;

      // Complete payment
      const response = await paymentAPI.completePayment({
        bidId: bidId || null,
        productId: productId || null,
        quantity: quantity,
        transactionId: transactionId,
        shippingAddress: paymentData.shippingAddress,
        paymentMethod: paymentData.paymentMethod,
      });

      alert('Payment successful! Order created.');
      navigate('/my-orders');
    } catch (err) {
      setError(err.response?.data?.message || 'Payment failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="payment-container">
      <div className="payment-card">
        <h2>Complete Payment</h2>

        {/* Order Summary */}
        <div className="order-summary">
          <h3>Order Summary</h3>
          <div className="summary-item">
            <span>Product:</span>
            <strong>{productName}</strong>
          </div>
          <div className="summary-item">
            <span>Quantity:</span>
            <strong>{quantity}</strong>
          </div>
          <div className="summary-item total">
            <span>Total Amount:</span>
            <strong>₹{amount?.toFixed(2)}</strong>
          </div>
          {bidId && (
            <div className="info-message">
              <i className="icon-info"></i>
              Payment for accepted bid
            </div>
          )}
        </div>

        {error && <div className="error-message">{error}</div>}

        <form onSubmit={handleSubmit}>
          {/* Payment Method Selection */}
          <div className="form-group">
            <label>Payment Method</label>
            <select
              name="paymentMethod"
              value={paymentData.paymentMethod}
              onChange={handleChange}
              required
            >
              <option value="UPI">UPI</option>
              <option value="Card">Credit/Debit Card</option>
              <option value="NetBanking">Net Banking</option>
              <option value="COD">Cash on Delivery</option>
            </select>
          </div>

          {/* UPI Payment */}
          {paymentData.paymentMethod === 'UPI' && (
            <div className="form-group">
              <label>UPI ID</label>
              <input
                type="text"
                name="upiId"
                value={paymentData.upiId}
                onChange={handleChange}
                placeholder="example@upi"
                required={paymentData.paymentMethod === 'UPI'}
              />
            </div>
          )}

          {/* Card Payment */}
          {paymentData.paymentMethod === 'Card' && (
            <>
              <div className="form-group">
                <label>Card Number</label>
                <input
                  type="text"
                  name="cardNumber"
                  value={paymentData.cardNumber}
                  onChange={handleChange}
                  placeholder="1234 5678 9012 3456"
                  maxLength="16"
                  required={paymentData.paymentMethod === 'Card'}
                />
              </div>
              <div className="form-group">
                <label>Card Holder Name</label>
                <input
                  type="text"
                  name="cardHolder"
                  onChange={handleChange}
                  placeholder="John Doe"
                  required={paymentData.paymentMethod === 'Card'}
                />
              </div>
              <div className="form-row">
                <div className="form-group">
                  <label>Expiry Date</label>
                  <input
                    type="text"
                    name="expiryDate"
                    value={paymentData.expiryDate}
                    onChange={handleChange}
                    placeholder="MM/YY"
                    maxLength="5"
                    required={paymentData.paymentMethod === 'Card'}
                  />
                </div>
                <div className="form-group">
                  <label>CVV</label>
                  <input
                    type="text"
                    name="cvv"
                    value={paymentData.cvv}
                    onChange={handleChange}
                    placeholder="123"
                    maxLength="3"
                    required={paymentData.paymentMethod === 'Card'}
                  />
                </div>
              </div>
            </>
          )}

          {/* Shipping Address */}
          <div className="form-group">
            <label>Shipping Address *</label>
            <textarea
              name="shippingAddress"
              value={paymentData.shippingAddress}
              onChange={handleChange}
              placeholder="Enter complete delivery address"
              rows="4"
              required
            />
          </div>

          {/* Action Buttons */}
          <div className="form-actions">
            <button
              type="button"
              onClick={() => navigate(-1)}
              className="btn-cancel"
              disabled={loading}
            >
              Cancel
            </button>
            <button type="submit" className="btn-pay" disabled={loading}>
              {loading ? 'Processing...' : `Pay ₹${amount?.toFixed(2)}`}
            </button>
          </div>
        </form>

        {/* Security Note */}
        <div className="security-note">
          <i className="icon-lock"></i>
          <span>Your payment information is secure and encrypted</span>
        </div>
      </div>
    </div>
  );
};

export default Payment;
