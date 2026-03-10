import React, { useState } from 'react';
import { authService } from '../services/api';

const AuthPage = ({ onAuthSuccess }) => {
  const [isLogin, setIsLogin] = useState(true);
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [displayName, setDisplayName] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    
    try {
      let response;
      if (isLogin) {
        response = await authService.login(email, password);
      } else {
        response = await authService.register({ email, password, displayName });
      }
      
      localStorage.setItem('token', response.data.token);
      onAuthSuccess();
    } catch (err) {
      setError(err.response?.data?.message || 'Authentication failed. Please try again.');
    }
  };

  return (
    <div className="card fade-in" style={{ marginTop: '20px' }}>
      <h2 style={{ marginBottom: '10px', textAlign: 'center' }}>
        {isLogin ? 'Welcome Back! 👋' : 'Join MealCraft 🧁'}
      </h2>
      <p style={{ textAlign: 'center', color: 'var(--text-light)', marginBottom: '20px' }}>
        {isLogin ? 'Log in to start ordering' : 'Create an account to join groups'}
      </p>

      {error && (
        <div style={{ 
          background: 'var(--error)', 
          color: 'white', 
          padding: '10px', 
          borderRadius: 'var(--radius-sm)', 
          marginBottom: '15px',
          fontSize: '0.9rem'
        }}>
          {error}
        </div>
      )}

      <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '15px' }}>
        {!isLogin && (
          <div className="input-group">
            <label style={{ display: 'block', marginBottom: '5px', fontSize: '0.9rem' }}>Display Name</label>
            <input 
              required
              type="text" 
              placeholder="Your Name" 
              value={displayName}
              onChange={(e) => setDisplayName(e.target.value)}
              style={{ 
                width: '100%', 
                padding: '12px', 
                borderRadius: 'var(--radius-sm)', 
                border: '2px solid var(--bg-pastel-blue)',
                outline: 'none'
              }} 
            />
          </div>
        )}
        <div className="input-group">
          <label style={{ display: 'block', marginBottom: '5px', fontSize: '0.9rem' }}>Email</label>
          <input 
            required
            type="email" 
            placeholder="hello@mealcraft.com" 
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            style={{ 
              width: '100%', 
              padding: '12px', 
              borderRadius: 'var(--radius-sm)', 
              border: '2px solid var(--bg-pastel-blue)',
              outline: 'none'
            }} 
          />
        </div>
        <div className="input-group">
          <label style={{ display: 'block', marginBottom: '5px', fontSize: '0.9rem' }}>Password</label>
          <input 
            required
            type="password" 
            placeholder="••••••••" 
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            style={{ 
              width: '100%', 
              padding: '12px', 
              borderRadius: 'var(--radius-sm)', 
              border: '2px solid var(--bg-pastel-blue)',
              outline: 'none'
            }} 
          />
        </div>
        <button type="submit" className="btn-primary" style={{ marginTop: '10px', width: '100%', justifyContent: 'center' }}>
          {isLogin ? 'Sign In 🌟' : 'Sign Up 🚀'}
        </button>
      </form>

      <p style={{ textAlign: 'center', fontSize: '0.9rem', color: 'var(--text-light)', marginTop: '20px' }}>
        {isLogin ? "Don't have an account? " : "Already have an account? "}
        <span 
          style={{ color: 'var(--secondary-blue)', cursor: 'pointer', fontWeight: '600' }}
          onClick={() => setIsLogin(!isLogin)}
        >
          {isLogin ? 'Sign Up' : 'Sign In'}
        </span>
      </p>
    </div>
  );
};

export default AuthPage;
