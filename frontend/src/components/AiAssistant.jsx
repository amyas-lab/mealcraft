import React, { useState, useEffect, useRef } from 'react';
import { aiService } from '../services/aiService';
import { authService } from '../services/api';

const AiAssistant = () => {
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [userProfile, setUserProfile] = useState(null);
  const [selectedModel, setSelectedModel] = useState('openai');
  const scrollRef = useRef(null);

  useEffect(() => {
    // Load profile and history on mount
    const init = async () => {
      try {
        const [profileRes, historyRes] = await Promise.all([
          authService.getProfile(),
          aiService.getHistory()
        ]);
        setUserProfile(profileRes.data);
        setMessages(historyRes.data.map(m => ({
          role: m.role,
          content: m.content
        })));
      } catch (err) {
        console.error('Failed to load AI context', err);
      }
    };
    init();
  }, []);

  useEffect(() => {
    scrollRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const handleSend = async (e) => {
    e.preventDefault();
    if (!input.trim() || isLoading) return;

    const userMsg = input.trim();
    setInput('');
    setMessages(prev => [...prev, { role: 'user', content: userMsg }]);
    setIsLoading(true);

    try {
      const response = await aiService.sendMessage(userMsg, userProfile, selectedModel);
      setMessages(prev => [...prev, { role: 'assistant', content: response.reply }]);
    } catch (err) {
      setMessages(prev => [...prev, { role: 'assistant', content: 'Oh no! I had a little hiccup. Try again? 🧁' }]);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="card fade-in" style={{ display: 'flex', flexDirection: 'column', height: '70vh', padding: '0' }}>
      {/* Header / Model Selector */}
      <div style={{ padding: '15px', borderBottom: '2px solid var(--bg-pastel-yellow)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h3 style={{ fontSize: '1rem', color: 'var(--secondary-blue)' }}>MealCraft AI 🤖</h3>
        <select 
          value={selectedModel} 
          onChange={(e) => setSelectedModel(e.target.value)}
          style={{ padding: '5px', borderRadius: 'var(--radius-sm)', border: '1px solid var(--bg-pastel-blue)', fontSize: '0.8rem' }}
        >
          <option value="openai">GPT-4o</option>
          <option value="anthropic">Claude 3.5</option>
          <option value="gemini">Gemini 1.5</option>
        </select>
      </div>

      {/* Messages List */}
      <div style={{ flex: 1, overflowY: 'auto', padding: '15px', display: 'flex', flexDirection: 'column', gap: '12px' }}>
        {messages.map((msg, i) => (
          <div key={i} style={{
            alignSelf: msg.role === 'user' ? 'flex-end' : 'flex-start',
            maxWidth: '85%',
            padding: '10px 15px',
            borderRadius: msg.role === 'user' ? '18px 18px 0 18px' : '18px 18px 18px 0',
            background: msg.role === 'user' ? 'var(--secondary-blue)' : 'var(--bg-pastel-blue)',
            color: msg.role === 'user' ? 'white' : 'var(--text-dark)',
            fontSize: '0.9rem',
            boxShadow: 'var(--shadow-sm)'
          }}>
            {msg.content}
          </div>
        ))}
        {isLoading && (
          <div style={{ alignSelf: 'flex-start', padding: '10px', color: 'var(--text-light)', fontSize: '0.8rem' }}>
            MealCraft is thinking... ✨
          </div>
        )}
        <div ref={scrollRef} />
      </div>

      {/* Input Area */}
      <form onSubmit={handleSend} style={{ padding: '15px', borderTop: '2px solid var(--bg-pastel-yellow)', display: 'flex', gap: '10px' }}>
        <input 
          type="text" 
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Ask me anything about food! 🍕"
          style={{ 
            flex: 1, 
            padding: '12px', 
            borderRadius: 'var(--radius-full)', 
            border: '2px solid var(--bg-pastel-blue)',
            outline: 'none'
          }}
        />
        <button type="submit" className="btn-primary" style={{ padding: '10px', width: '50px', height: '50px', borderRadius: '50%', justifyContent: 'center' }}>
          ➔
        </button>
      </form>
    </div>
  );
};

export default AiAssistant;
