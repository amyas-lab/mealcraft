import React, { useState, useEffect } from 'react';
import { recipeService, authService } from '../services/api';

const RecipeBrowser = () => {
  const [recipes, setRecipes] = useState([]);
  const [search, setSearch] = useState('');
  const [scrapeUrl, setScrapeUrl] = useState('');
  const [scrapeCuisine, setScrapeCuisine] = useState('Global');
  const [userProfile, setUserProfile] = useState(null);
  const [loading, setLoading] = useState(false);
  const [isScraping, setIsScraping] = useState(false);

  const init = async () => {
    try {
      const profileRes = await authService.getProfile();
      setUserProfile(profileRes.data);
      handleSearch();
    } catch (err) {
      console.error('Failed to load recipe context', err);
    }
  };

  useEffect(() => {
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

  const handleScrape = async (e) => {
    e.preventDefault();
    setIsScraping(true);
    try {
      await recipeService.scrape(scrapeUrl, scrapeCuisine);
      setScrapeUrl('');
      alert('Recipe scraped and saved! 🎉');
      handleSearch();
    } catch (err) {
      alert('Failed to scrape. The website might be protected or incompatible. 🍲');
    } finally {
      setIsScraping(false);
    }
  };

  const calculateMatchScore = (recipe) => {
// ... same logic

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
      <h2 style={{ color: 'var(--secondary-blue)', marginBottom: '10px' }}>Discover Recipes 📖</h2>
      
      {/* Search Bar */}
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

      {/* Scrape Tool */}
      <div className="card" style={{ marginBottom: '30px', border: '1px dashed var(--secondary-blue)', background: '#F8FBFF' }}>
        <h4 style={{ fontSize: '0.9rem', marginBottom: '10px', color: 'var(--secondary-blue)' }}>✨ Add from URL (Scrape)</h4>
        <form onSubmit={handleScrape} style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
          <input 
            required
            type="url" 
            placeholder="https://example.com/recipe-url" 
            value={scrapeUrl}
            onChange={(e) => setScrapeUrl(e.target.value)}
            style={{ padding: '10px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--bg-pastel-blue)' }}
          />
          <div style={{ display: 'flex', gap: '10px' }}>
            <input 
              placeholder="Cuisine (e.g. Italian)" 
              value={scrapeCuisine}
              onChange={(e) => setScrapeCuisine(e.target.value)}
              style={{ flex: 1, padding: '10px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--bg-pastel-blue)' }}
            />
            <button type="submit" className="btn-primary" disabled={isScraping} style={{ padding: '0 20px' }}>
              {isScraping ? 'Scraping...' : 'Add 🥘'}
            </button>
          </div>
        </form>
      </div>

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
