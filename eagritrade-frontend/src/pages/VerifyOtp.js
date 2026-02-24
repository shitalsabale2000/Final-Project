import React, { useState, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { authAPI } from '../services/api';
import { useAuth } from '../contexts/AuthContext';
import './Auth.css';

const VerifyOtp = () => {
  const [otp, setOtp] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [resending, setResending] = useState(false);
  const [timer, setTimer] = useState(300); // 5 minutes in seconds
  const navigate = useNavigate();
  const location = useLocation();
  const { login } = useAuth();

  const email = location.state?.email;
  const password = location.state?.password;
  const name = location.state?.name;

  useEffect(() => {
    if (!email || !password) {
      navigate('/register');
      return;
    }

    // Countdown timer
    const interval = setInterval(() => {
      setTimer((prev) => {
        if (prev <= 0) {
          clearInterval(interval);
          return 0;
        }
        return prev - 1;
      });
    }, 1000);

    return () => clearInterval(interval);
  }, [email, password, navigate]);

  const formatTime = (seconds) => {
    const mins = Math.floor(seconds / 60);
    const secs = seconds % 60;
    return `${mins}:${secs.toString().padStart(2, '0')}`;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    if (otp.length !== 6) {
      setError('OTP must be 6 digits');
      setLoading(false);
      return;
    }

    try {
      const response = await authAPI.verifyOtp({
        email,
        otpCode: otp,
        password
      });

      // Handle both .NET (PascalCase) and Java (camelCase) responses
      const data = response.data;
      const token = data.token || data.Token;
      const userData = {
        userId: data.userId || data.UserId,
        name: data.name || data.Name,
        email: data.email || data.Email,
        role: data.role || data.Role
      };
      login(userData, token);
      navigate('/');
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid OTP. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleResendOtp = async () => {
    setResending(true);
    setError('');

    try {
      await authAPI.sendOtp({ email });
      setTimer(300); // Reset timer
      alert('New OTP sent to your email!');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to resend OTP');
    } finally {
      setResending(false);
    }
  };

  return (
    <div className="auth-container">
      <div className="auth-card">
        <h2>Verify Your Email</h2>
        <p className="otp-instruction">
          We've sent a 6-digit OTP to <strong>{email}</strong>
        </p>
        <p className="otp-instruction">Hello {name}, please check your email and enter the code below.</p>
        
        {error && <div className="error-message">{error}</div>}
        
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Enter OTP</label>
            <input
              type="text"
              value={otp}
              onChange={(e) => setOtp(e.target.value.replace(/\D/g, '').slice(0, 6))}
              placeholder="123456"
              maxLength="6"
              className="otp-input"
              required
            />
          </div>

          <div className="otp-timer">
            {timer > 0 ? (
              <span>OTP expires in: <strong>{formatTime(timer)}</strong></span>
            ) : (
              <span className="expired">OTP expired!</span>
            )}
          </div>

          <button 
            type="submit" 
            className="btn-primary" 
            disabled={loading || timer === 0}
          >
            {loading ? 'Verifying...' : 'Verify OTP'}
          </button>
        </form>

        <div className="otp-resend">
          <p>Didn't receive the code?</p>
          <button 
            onClick={handleResendOtp} 
            className="btn-link" 
            disabled={resending || timer > 240}
          >
            {resending ? 'Resending...' : 'Resend OTP'}
          </button>
          {timer > 240 && (
            <span className="resend-timer"> (available in {formatTime(timer - 240)})</span>
          )}
        </div>
      </div>
    </div>
  );
};

export default VerifyOtp;
