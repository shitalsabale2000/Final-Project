import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { productAPI, bidAPI, orderAPI } from '../services/api';
import { useAuth } from '../contexts/AuthContext';
import './ProductDetails.css';

const ProductDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, isAuthenticated } = useAuth();
  const [product, setProduct] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  
  // Bid form
  const [showBidForm, setShowBidForm] = useState(false);
  const [bidData, setBidData] = useState({
    bidAmount: '',
    quantity: '',
    message: ''
  });
  
  // Direct order form
  const [showOrderForm, setShowOrderForm] = useState(false);
  const [orderData, setOrderData] = useState({
    quantity: '',
    shippingAddress: ''
  });

  useEffect(() => {
    loadProduct();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  const loadProduct = async () => {
    try {
      const response = await productAPI.getById(id);
      setProduct(response.data);
    } catch (err) {
      setError('Failed to load product details');
    } finally {
      setLoading(false);
    }
  };

  const handleBidSubmit = async (e) => {
    e.preventDefault();
    if (!isAuthenticated()) {
      alert('Please login to place a bid');
      navigate('/login');
      return;
    }

    try {
      await bidAPI.create({
        productId: parseInt(id),
        bidAmount: parseFloat(bidData.bidAmount),
        quantity: parseInt(bidData.quantity),
        message: bidData.message
      });
      alert('Bid placed successfully!');
      setShowBidForm(false);
      setBidData({ bidAmount: '', quantity: '', message: '' });
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to place bid');
    }
  };

  const handleOrderSubmit = async (e) => {
    e.preventDefault();
    if (!isAuthenticated()) {
      alert('Please login to place an order');
      navigate('/login');
      return;
    }

    // Navigate to payment page instead of creating order directly
    const totalAmount = product.price * parseInt(orderData.quantity);
    navigate('/payment', {
      state: {
        productId: parseInt(id),
        productName: product.name,
        quantity: parseInt(orderData.quantity),
        amount: totalAmount
      }
    });
  };

  if (loading) return <div className="loading">Loading product details...</div>;
  if (error) return <div className="error">{error}</div>;
  if (!product) return <div className="error">Product not found</div>;

  const isBuyer = user?.role === 'Buyer';
  
  console.log('ProductDetails - User:', user);
  console.log('ProductDetails - isAuthenticated:', isAuthenticated());
  console.log('ProductDetails - isBuyer:', isBuyer);

  return (
    <div className="product-details-container">
      <div className="product-details-card">
        <div className="product-details-image">
          {product.imageUrl ? (
            <img src={product.imageUrl} alt={product.name} />
          ) : (
            <div className="placeholder-image">No Image</div>
          )}
        </div>
        
        <div className="product-details-info">
          <h1>{product.name}</h1>
          <p className="product-category">{product.category}</p>
          
          <div className="product-price-section">
            <span className="product-price">₹{product.price}</span>
            <span className="product-unit">per {product.unit}</span>
          </div>
          
          <div className="product-quantity-section">
            <strong>Available Quantity:</strong> {product.quantity} {product.unit}
          </div>
          
          <div className="product-description-section">
            <h3>Description</h3>
            <p>{product.description || 'No description available'}</p>
          </div>
          
          <div className="product-farmer-section">
            <strong>Sold by:</strong> {product.farmerName}
          </div>

          {isBuyer && (
            <div className="product-actions">
              <button 
                className="btn-bid"
                onClick={() => setShowBidForm(!showBidForm)}
              >
                Place a Bid
              </button>
              <button 
                className="btn-buy"
                onClick={() => setShowOrderForm(!showOrderForm)}
              >
                Buy Now
              </button>
            </div>
          )}

          {!isAuthenticated() && (
            <div className="login-prompt">
              <button onClick={() => navigate('/login')} className="btn-login">
                Login to Buy or Bid
              </button>
            </div>
          )}
        </div>
      </div>

      {/* Bid Form Modal */}
      {showBidForm && (
        <div className="modal-overlay" onClick={() => setShowBidForm(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <h2>Place a Bid</h2>
            <form onSubmit={handleBidSubmit}>
              <div className="form-group">
                <label>Bid Amount (per {product.unit})</label>
                <input
                  type="number"
                  step="0.01"
                  value={bidData.bidAmount}
                  onChange={(e) => setBidData({...bidData, bidAmount: e.target.value})}
                  placeholder={`Current price: ₹${product.price}`}
                  required
                />
              </div>
              
              <div className="form-group">
                <label>Quantity ({product.unit})</label>
                <input
                  type="number"
                  value={bidData.quantity}
                  onChange={(e) => setBidData({...bidData, quantity: e.target.value})}
                  max={product.quantity}
                  required
                />
              </div>
              
              <div className="form-group">
                <label>Message (Optional)</label>
                <textarea
                  value={bidData.message}
                  onChange={(e) => setBidData({...bidData, message: e.target.value})}
                  placeholder="Add a message for the farmer..."
                  rows="3"
                />
              </div>
              
              <div className="modal-actions">
                <button type="button" onClick={() => setShowBidForm(false)} className="btn-cancel">
                  Cancel
                </button>
                <button type="submit" className="btn-submit">
                  Submit Bid
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Order Form Modal */}
      {showOrderForm && (
        <div className="modal-overlay" onClick={() => setShowOrderForm(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <h2>Place Order</h2>
            <form onSubmit={handleOrderSubmit}>
              <div className="form-group">
                <label>Quantity ({product.unit})</label>
                <input
                  type="number"
                  value={orderData.quantity}
                  onChange={(e) => setOrderData({...orderData, quantity: e.target.value})}
                  max={product.quantity}
                  required
                />
              </div>
              
              {orderData.quantity && (
                <div className="total-amount">
                  <strong>Total Amount:</strong> ₹{(product.price * orderData.quantity).toFixed(2)}
                </div>
              )}
              
              <div className="form-group">
                <label>Shipping Address</label>
                <textarea
                  value={orderData.shippingAddress}
                  onChange={(e) => setOrderData({...orderData, shippingAddress: e.target.value})}
                  placeholder="Enter your delivery address..."
                  rows="3"
                  required
                />
              </div>
              
              <div className="modal-actions">
                <button type="button" onClick={() => setShowOrderForm(false)} className="btn-cancel">
                  Cancel
                </button>
                <button type="submit" className="btn-submit">
                  Place Order
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default ProductDetails;
