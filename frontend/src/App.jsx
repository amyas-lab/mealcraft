import React, { useState, useEffect } from 'react';
import AuthPage from './components/AuthPage';
import GroupList from './components/GroupList';
import RecipeBrowser from './components/RecipeBrowser';
import AiAssistant from './components/AiAssistant';
import { authService } from './services/api';

function App() {
  const [isAuthenticated, setIsAuthenticated] = useState(!!localStorage.getItem('token'));
  const [currentPage, setCurrentPage] = useState('home'); // home, groups, recipes, ai
  const [user, setUser] = useState(null);

  useEffect(() => {
    if (isAuthenticated) {
      authService.getProfile()
        .then(res => setUser(res.data))
        .catch(() => {
          localStorage.removeItem('token');
          setIsAuthenticated(false);
        });
    }
  }, [isAuthenticated]);

  const handleLogout = () => {
    localStorage.removeItem('token');
    setIsAuthenticated(false);
    setCurrentPage('home');
  };

  if (!isAuthenticated) {
    return (
      <div className="container min-h-screen fade-in">
        <header style={{ padding: '60px 0', textAlign: 'center' }}>
          <h1 className="floating" style={{ fontSize: '3.5rem', color: 'var(--secondary-blue)' }}>
            MealCraft 🍱
          </h1>
          <p style={{ color: 'var(--text-light)', marginTop: '10px', fontSize: '1.1rem' }}>
            Your cute culinary companion ✨
          </p>
        </header>
        <AuthPage onAuthSuccess={() => setIsAuthenticated(true)} />
      </div>
    );
  }

  return (
    <div className="container min-h-screen fade-in" style={{ paddingBottom: '100px' }}>
      {/* Top Navbar */}
      <header style={{ 
        padding: '20px 0', 
        display: 'flex', 
        justifyContent: 'space-between', 
        alignItems: 'center',
        borderBottom: '2px solid var(--bg-pastel-yellow)',
        marginBottom: '20px'
      }}>
        <h2 style={{ color: 'var(--secondary-blue)', fontSize: '1.5rem' }}>MealCraft 🍱</h2>
        <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
          <span style={{ fontSize: '0.9rem', fontWeight: '500' }}>Hi, {user?.displayName || 'Friend'}!</span>
          <button onClick={handleLogout} style={{ background: 'none', fontSize: '0.8rem', color: 'var(--error)' }}>
            Logout 🚪
          </button>
        </div>
      </header>

      {/* Main Content Sections */}
      <main>
        {currentPage === 'home' && (
          <div className="fade-in">
            <div className="card" style={{ background: 'var(--primary-yellow)', color: 'var(--text-dark)', marginBottom: '20px' }}>
              <h3>Happy Eating! 🍛</h3>
              <p style={{ fontSize: '0.9rem', marginTop: '5px' }}>What's on your mind today? Check your groups or ask the AI!</p>
            </div>
            <GroupList onSelectGroup={() => setCurrentPage('groups')} />
          </div>
        )}

        {currentPage === 'groups' && <GroupList onSelectGroup={() => {}} />}
        {currentPage === 'recipes' && <RecipeBrowser />}
        {currentPage === 'ai' && <AiAssistant />}
      </main>

      {/* Bottom Navigation Bar */}
      <nav style={{
        position: 'fixed',
        bottom: '20px',
        left: '20px',
        right: '20px',
        background: 'var(--white)',
        borderRadius: 'var(--radius-full)',
        padding: '12px 24px',
        display: 'flex',
        justifyContent: 'space-around',
        boxShadow: 'var(--shadow-lg)',
        border: '2px solid var(--bg-pastel-yellow)',
        zIndex: 1000
      }}>
        <div 
          onClick={() => setCurrentPage('home')}
          style={{ 
            fontSize: '1.5rem', 
            cursor: 'pointer',
            transform: currentPage === 'home' ? 'scale(1.2)' : 'none',
            opacity: currentPage === 'home' ? 1 : 0.5,
            transition: 'var(--transition)'
          }}
        >
          🏠
        </div>
        <div 
          onClick={() => setCurrentPage('groups')}
          style={{ 
            fontSize: '1.5rem', 
            cursor: 'pointer',
            transform: currentPage === 'groups' ? 'scale(1.2)' : 'none',
            opacity: currentPage === 'groups' ? 1 : 0.5,
            transition: 'var(--transition)'
          }}
        >
          👥
        </div>
        <div 
          onClick={() => setCurrentPage('recipes')}
          style={{ 
            fontSize: '1.5rem', 
            cursor: 'pointer',
            transform: currentPage === 'recipes' ? 'scale(1.2)' : 'none',
            opacity: currentPage === 'recipes' ? 1 : 0.5,
            transition: 'var(--transition)'
          }}
        >
          📖
        </div>
        <div 
          onClick={() => setCurrentPage('ai')}
          style={{ 
            fontSize: '1.5rem', 
            cursor: 'pointer',
            transform: currentPage === 'ai' ? 'scale(1.2)' : 'none',
            opacity: currentPage === 'ai' ? 1 : 0.5,
            transition: 'var(--transition)'
          }}
        >
          🤖
        </div>
      </nav>
    </div>
  );
}

export default App;
