import React from 'react';
import { BrowserRouter as Router, Routes, Route, Link, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import Home from './pages/Home';
import Login from './pages/Login';
import Register from './pages/Register';
import VerifyOtp from './pages/VerifyOtp';
import AddProduct from './pages/AddProduct';
import MyProducts from './pages/MyProducts';
import ProductDetails from './pages/ProductDetails';
import MyOrders from './pages/MyOrders';
import FarmerBids from './pages/FarmerBids';
import FarmerOrders from './pages/FarmerOrders';
import AdminDashboard from './pages/AdminDashboard';
import Payment from './pages/Payment';
import PendingPayments from './pages/PendingPayments';
import './App.css';

function AppContent() {
  const { user, logout, loading } = useAuth();

  console.log('AppContent: Current user:', user, 'Loading:', loading);

  // Show loading state while checking authentication
  if (loading) {
    return (
      <div className="App">
        <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100vh' }}>
          <div>Loading...</div>
        </div>
      </div>
    );
  }

  const isAuthenticated = () => {
    const authenticated = user !== null;
    console.log('isAuthenticated:', authenticated, 'User:', user);
    return authenticated;
  };

  const isFarmer = () => {
    return user?.role === 'Farmer';
  };

  const isBuyer = () => {
    return user?.role === 'Buyer';
  };

  const isAdmin = () => {
    const admin = user?.role === 'Admin';
    console.log('isAdmin:', admin, 'User role:', user?.role);
    return admin;
  };

  return (
    <div className="App">
      <nav className="navbar">
        <div className="nav-container">
          <Link to="/" className="nav-logo">
            E-AgriTrade
          </Link>
          <ul className="nav-menu">
            {isAuthenticated() ? (
              <>
                {isAdmin() && (
                  <li className="nav-item">
                    <Link to="/admin" className="nav-link">
                      Dashboard
                    </Link>
                  </li>
                )}
                {isFarmer() && (
                  <>
                    <li className="nav-item">
                      <Link to="/my-products" className="nav-link">
                        My Products
                      </Link>
                    </li>
                    <li className="nav-item">
                      <Link to="/add-product" className="nav-link">
                        Add Product
                      </Link>
                    </li>
                    <li className="nav-item">
                      <Link to="/farmer-bids" className="nav-link">
                        Bids
                      </Link>
                    </li>
                    <li className="nav-item">
                      <Link to="/farmer-orders" className="nav-link">
                        Orders
                      </Link>
                    </li>
                  </>
                )}
                {isBuyer() && (
                  <>
                    <li className="nav-item">
                      <Link to="/" className="nav-link">
                        Products
                      </Link>
                    </li>
                    <li className="nav-item">
                      <Link to="/pending-payments" className="nav-link">
                        Pending Payments
                      </Link>
                    </li>
                    <li className="nav-item">
                      <Link to="/my-orders" className="nav-link">
                        My Orders
                      </Link>
                    </li>
                  </>
                )}
                <li className="nav-item">
                  <span className="nav-link">Welcome, {user?.name}</span>
                </li>
                <li className="nav-item">
                  <button onClick={logout} className="nav-link logout-btn">
                    Logout
                  </button>
                </li>
              </>
            ) : (
              <>
                <li className="nav-item">
                  <Link to="/login" className="nav-link">
                    Login
                  </Link>
                </li>
                <li className="nav-item">
                  <Link to="/register" className="nav-link">
                    Register
                  </Link>
                </li>
              </>
            )}
          </ul>
        </div>
      </nav>

      <div className="main-content">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/verify-otp" element={<VerifyOtp />} />
          <Route
            path="/admin"
            element={
              isAdmin() ? <AdminDashboard /> : <Navigate to="/" />
            }
          />
          <Route
            path="/add-product"
            element={
              isFarmer() ? <AddProduct /> : <Navigate to="/" />
            }
          />
          <Route
            path="/my-products"
            element={
              isFarmer() ? <MyProducts /> : <Navigate to="/" />
            }
          />
          <Route path="/products/:id" element={<ProductDetails />} />
          <Route
            path="/my-orders"
            element={
              isAuthenticated() ? <MyOrders /> : <Navigate to="/login" />
            }
          />
          <Route
            path="/farmer-bids"
            element={
              isFarmer() ? <FarmerBids /> : <Navigate to="/" />
            }
          />
          <Route
            path="/farmer-orders"
            element={
              isFarmer() ? <FarmerOrders /> : <Navigate to="/" />
            }
          />
          <Route
            path="/payment"
            element={
              isBuyer() ? <Payment /> : <Navigate to="/" />
            }
          />
          <Route
            path="/pending-payments"
            element={
              isBuyer() ? <PendingPayments /> : <Navigate to="/" />
            }
          />
        </Routes>
      </div>
    </div>
  );
}

function App() {
  return (
    <AuthProvider>
      <Router>
        <AppContent />
      </Router>
    </AuthProvider>
  );
}

export default App;
