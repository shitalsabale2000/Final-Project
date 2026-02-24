import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { productAPI } from '../services/api';
import { useAuth } from '../contexts/AuthContext';
import './MyProducts.css';

const MyProducts = () => {
  const { user } = useAuth();
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadMyProducts();
  }, []);

  const loadMyProducts = async () => {
    try {
      const response = await productAPI.getMyProducts();
      setProducts(response.data);
    } catch (err) {
      setError('Failed to load your products');
      console.error('Error loading products:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (productId) => {
    if (window.confirm('Are you sure you want to delete this product?')) {
      try {
        await productAPI.delete(productId);
        alert('Product deleted successfully!');
        loadMyProducts(); // Reload the list
      } catch (err) {
        alert('Failed to delete product');
      }
    }
  };

  if (user?.role !== 'Farmer') {
    return (
      <div className="my-products-container">
        <div className="error-message">
          Only farmers can view this page.
        </div>
      </div>
    );
  }

  if (loading) return <div className="loading">Loading your products...</div>;

  return (
    <div className="my-products-container">
      <div className="products-header">
        <h2>My Products</h2>
        <Link to="/add-product" className="btn-add">
          + Add New Product
        </Link>
      </div>

      {error && <div className="error-message">{error}</div>}

      {products.length === 0 ? (
        <div className="empty-state">
          <p>You haven't added any products yet.</p>
          <Link to="/add-product" className="btn-primary">
            Add Your First Product
          </Link>
        </div>
      ) : (
        <div className="products-grid">
          {products.map((product) => (
            <div key={product.productId} className="product-card">
              <div className="product-image">
                {product.imageUrl ? (
                  <img src={product.imageUrl} alt={product.name} />
                ) : (
                  <div className="placeholder-image">No Image</div>
                )}
              </div>
              <div className="product-info">
                <h3>{product.name}</h3>
                <p className="product-category">{product.category}</p>
                <p className="product-description">{product.description}</p>
                <div className="product-details">
                  <span className="product-price">₹{product.price}/{product.unit}</span>
                  <span className="product-quantity">Qty: {product.quantity}</span>
                </div>
                <div className="product-status">
                  <span className={product.isAvailable ? 'status-available' : 'status-unavailable'}>
                    {product.isAvailable ? 'Available' : 'Unavailable'}
                  </span>
                </div>
                <div className="product-actions">
                  <button className="btn-edit">Edit</button>
                  <button 
                    className="btn-delete"
                    onClick={() => handleDelete(product.productId)}
                  >
                    Delete
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default MyProducts;
