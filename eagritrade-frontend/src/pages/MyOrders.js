import React, { useState, useEffect } from 'react';
import { orderAPI } from '../services/api';
import { useAuth } from '../contexts/AuthContext';
import './MyOrders.css';

const MyOrders = () => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadOrders();
  }, []);

  const loadOrders = async () => {
    try {
      const response = await orderAPI.getMyOrders();
      setOrders(response.data || []);
    } catch (err) {
      console.error('Error loading orders:', err);
      if (err.response?.status === 401) {
        setError('Please login to view your orders');
      } else if (err.response?.status === 403) {
        setError('You do not have permission to view orders');
      } else {
        setError(err.response?.data?.message || 'Failed to load orders. Please try again.');
      }
    } finally {
      setLoading(false);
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

  if (loading) return <div className="loading">Loading your orders...</div>;

  return (
    <div className="my-orders-container">
      <div className="orders-header">
        <h2>My Orders</h2>
      </div>

      {error && <div className="error-message">{error}</div>}

      {orders.length === 0 ? (
        <div className="empty-state">
          <p>You haven't placed any orders yet.</p>
        </div>
      ) : (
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
                {order.deliveryDate && (
                  <div className="order-delivery">
                    <strong>Delivered on:</strong> {new Date(order.deliveryDate).toLocaleDateString()}
                  </div>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default MyOrders;
