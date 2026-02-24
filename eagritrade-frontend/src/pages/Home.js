import React, { useState, useEffect } from 'react';
import { productAPI } from '../services/api';
import { Link } from 'react-router-dom';
import './Home.css';

const Home = () => {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadProducts();
  }, []);

  const loadProducts = async () => {
    try {
      const response = await productAPI.getAll();
      setProducts(response.data);
    } catch (err) {
      setError('Failed to load products');
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <div className="loading">Loading products...</div>;
  if (error) return <div className="error">{error}</div>;

  return (
    <div className="home-container">
      <div className="hero-section">
        <h1>E-AgriTrade Platform</h1>
        <p>Direct connection between farmers and buyers</p>
      </div>

      <div className="products-section">
        <h2>Available Products</h2>
        {products.length === 0 ? (
          <p className="no-products">No products available at the moment.</p>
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
                  <p className="product-farmer">
                    By: {product.farmerName}
                  </p>
                  <Link to={`/products/${product.productId}`} className="btn-view">
                    View Details
                  </Link>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default Home;
