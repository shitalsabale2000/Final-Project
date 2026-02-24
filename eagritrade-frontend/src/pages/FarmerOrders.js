import React, { useState, useEffect } from 'react';
import { orderAPI } from '../services/api';
import { useAuth } from '../contexts/AuthContext';
import './FarmerOrders.css';

const FarmerOrders = () => {
  const { user, isAuthenticated } = useAuth();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (isAuthenticated() && user?.role === 'Farmer') {
      loadOrders();
    } else {
      setLoading(false);
    }
  }, [user, isAuthenticated]);

  const loadOrders = async () => {
    try {
      const response = await orderAPI.getFarmerOrders();
      console.log('Orders response:', response);
      setOrders(response.data || []);
      setError(''); // Clear any previous errors
    } catch (err) {
      console.error('Error loading orders:', err);
      console.error('Error response:', err.response);
      if (err.response?.status === 401) {
        setError('Please login to view orders');
      } else if (err.response?.status === 403) {
        setError('You do not have permission to view orders');
      } else {
        setError(err.response?.data?.message || 'Failed to load orders. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleUpdateStatus = async (orderId, newStatus) => {
    try {
      await orderAPI.updateStatus(orderId, { status: newStatus });
      alert('Order status updated successfully!');
      loadOrders(); // Reload orders
    } catch (err) {
      alert('Failed to update order status');
    }
  };

  const getStatusBadgeClass = (status) => {
    const statusMap = {
      'Pending': 'status-pending',
      'Confirmed': 'status-confirmed',
      'Shipped': 'status-shipped',
      'Delivered': 'status-delivered',
      'Cancelled': 'status-cancelled'
    };
    return statusMap[status] || 'status-pending';
  };

  const getPaymentBadgeClass = (status) => {
    const statusMap = {
      'Pending': 'payment-pending',
      'Completed': 'payment-completed',
      'Failed': 'payment-failed'
    };
    return statusMap[status] || 'payment-pending';
  };

  if (!isAuthenticated()) {
    return (
      <div className="farmer-orders-container">
        <div className="error-message">
          Please login to view this page.
        </div>
      </div>
    );
  }

  if (user?.role !== 'Farmer') {
    return (
      <div className="farmer-orders-container">
        <div className="error-message">
          Only farmers can view this page. Your role is: {user?.role}
        </div>
      </div>
    );
  }

  if (loading) return <div className="loading">Loading orders...</div>;

  return (
    <div className="farmer-orders-container">
      <div className="orders-header">
        <h2>Orders for My Products</h2>
        <p className="orders-info">
          Orders are created when buyers purchase directly or when you accept their bids.
        </p>
      </div>

      {error && <div className="error-message">{error}</div>}

      {!error && orders.length === 0 ? (
        <div className="empty-state">
          <h3>No Orders Yet</h3>
          <p>You haven't received any orders yet.</p>
          <p className="help-text">
            💡 Orders are created when:
          </p>
          <ul className="help-list">
            <li>Buyers click "Buy Now" on your products, OR</li>
            <li>You accept a bid from the "Bids" page</li>
          </ul>
        </div>
      ) : !error ? (
        <div className="orders-list">
          {orders.map((order) => (
            <div key={order.orderId} className="order-card">
              <div className="order-header">
                <div>
                  <h3>Order #{order.orderId}</h3>
                  <p className="order-date">
                    Placed on: {new Date(order.orderDate).toLocaleDateString()}
                  </p>
                </div>
                <div className="order-badges">
                  <span className={`status-badge ${getStatusBadgeClass(order.status)}`}>
                    {order.status}
                  </span>
                  <span className={`payment-badge ${getPaymentBadgeClass(order.paymentStatus)}`}>
                    {order.paymentStatus}
                  </span>
                </div>
              </div>

              <div className="order-details">
                <div className="order-product">
                  <strong>Product:</strong> {order.productName || 'N/A'}
                </div>
                <div className="order-buyer">
                  <strong>Buyer:</strong> {order.buyerName || 'N/A'}
                </div>
                <div className="order-quantity">
                  <strong>Quantity:</strong> {order.quantity}
                </div>
                <div className="order-amount">
                  <strong>Total Amount:</strong> ₹{order.totalAmount}
                </div>
                {order.shippingAddress && (
                  <div className="order-address">
                    <strong>Shipping Address:</strong> {order.shippingAddress}
                  </div>
                )}
              </div>

              <div className="order-actions">
                {order.status === 'Pending' && (
                  <>
                    <button 
                      className="btn-confirm"
                      onClick={() => handleUpdateStatus(order.orderId, 'Confirmed')}
                    >
                      Confirm Order
                    </button>
                    <button 
                      className="btn-cancel"
                      onClick={() => handleUpdateStatus(order.orderId, 'Cancelled')}
                    >
                      Cancel Order
                    </button>
                  </>
                )}
                {order.status === 'Confirmed' && (
                  <button 
                    className="btn-ship"
                    onClick={() => handleUpdateStatus(order.orderId, 'Shipped')}
                  >
                    Mark as Shipped
                  </button>
                )}
                {order.status === 'Shipped' && (
                  <button 
                    className="btn-deliver"
                    onClick={() => handleUpdateStatus(order.orderId, 'Delivered')}
                  >
                    Mark as Delivered
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      ) : null}
    </div>
  );
};

export default FarmerOrders;
