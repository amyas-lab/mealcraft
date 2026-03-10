import React, { useState, useEffect } from 'react';
import { recipeService, authService } from '../services/api';

const RecipeBrowser = () => {
  const [recipes, setRecipes] = useState([]);
  const [search, setSearch] = useState('');
  const [userProfile, setUserProfile] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const init = async () => {
      try {
        const profileRes = await authService.getProfile();
        setUserProfile(profileRes.data);
        // Initial search
        handleSearch();
      } catch (err) {
        console.error('Failed to load recipe context', err);
      }
    };
    init();
  }, []);

  const handleSearch = async (e) => {
    if (e) e.preventDefault();
    setLoading(true);
    try {
      const res = await recipeService.search(search);
      setRecipes(res.data);
    } catch (err) {
      console.error('Search failed', err);
    } finally {
      setLoading(false);
    }
  };

  const calculateMatchScore = (recipe) => {
    if (!userProfile) return 0;
    let score = 0;
    const favCuisines = userProfile.cuisines?.map(c => c.name.toLowerCase()) || [];
    if (favCuisines.includes(recipe.cuisineType?.toLowerCase())) {
      score += 70;
    }
    // Add randomness for "surprise" factor
    score += Math.floor(Math.random() * 25);
    return Math.min(score, 100);
  };

  return (
    <div className="fade-in">
      <h2 style={{ color: 'var(--secondary-blue)', marginBottom: '20px' }}>Discover Recipes 📖</h2>
      
      <form onSubmit={handleSearch} style={{ marginBottom: '20px', display: 'flex', gap: '10px' }}>
        <input 
          type="text" 
          placeholder="Try 'Pasta' or 'Spicy'..." 
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          style={{ 
            flex: 1, 
            padding: '12px', 
            borderRadius: 'var(--radius-full)', 
            border: '2px solid var(--bg-pastel-blue)',
            outline: 'none'
          }}
        />
        <button type="submit" className="btn-secondary" style={{ padding: '0 20px', borderRadius: 'var(--radius-full)' }}>
          🔍
        </button>
      </form>

      {loading ? (
        <p>Searching for deliciousness... 🥘</p>
      ) : (
        <div style={{ display: 'grid', gridTemplateColumns: '1fr', gap: '20px' }}>
          {recipes.map(recipe => {
            const matchScore = calculateMatchScore(recipe);
            return (
              <div key={recipe.id} className="card" style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                  <h3 style={{ fontSize: '1.1rem' }}>{recipe.title}</h3>
                  <div style={{ 
                    background: matchScore > 70 ? 'var(--primary-yellow)' : 'var(--bg-pastel-yellow)',
                    padding: '4px 8px',
                    borderRadius: 'var(--radius-sm)',
                    fontSize: '0.7rem',
                    fontWeight: '700'
                  }}>
                    {matchScore}% Match ✨
                  </div>
                </div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-light)', display: '-webkit-box', WebkitLineClamp: '2', WebkitBoxOrient: 'vertical', overflow: 'hidden' }}>
                  {recipe.description}
                </p>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '5px' }}>
                  <span style={{ fontSize: '0.75rem', fontWeight: '600', color: 'var(--secondary-blue)' }}>
                    🏷️ {recipe.cuisineType}
                  </span>
                  <button style={{ background: 'none', fontSize: '1.2rem' }}>❤️</button>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
};

export default RecipeBrowser;
