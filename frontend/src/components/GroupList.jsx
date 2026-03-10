import React, { useState, useEffect } from 'react';
import { groupService } from '../services/api';

const GroupList = ({ onSelectGroup }) => {
  const [groups, setGroups] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchGroups = async () => {
      try {
        const res = await groupService.list();
        setGroups(res.data);
      } catch (err) {
        console.error('Failed to fetch groups', err);
      } finally {
        setLoading(false);
      }
    };
    fetchGroups();
  }, []);

  return (
    <div className="fade-in">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
        <h2 style={{ color: 'var(--secondary-blue)' }}>Order Groups 👥</h2>
        <button className="btn-primary" style={{ padding: '8px 16px', fontSize: '0.8rem' }}>+ Create</button>
      </div>

      {loading ? (
        <p>Loading groups... 🥗</p>
      ) : groups.length === 0 ? (
        <div className="card" style={{ textAlign: 'center', padding: '40px' }}>
          <p style={{ color: 'var(--text-light)' }}>No active groups nearby. Why not start one? ✨</p>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '15px' }}>
          {groups.map(group => (
            <div key={group.id} className="card" onClick={() => onSelectGroup(group)}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                <div>
                  <h3 style={{ fontSize: '1.1rem' }}>{group.name}</h3>
                  <p style={{ fontSize: '0.8rem', color: 'var(--text-light)' }}>
                    📍 {group.location || 'Nearby'} • {group.memberCount || 1} members
                  </p>
                </div>
                <div style={{ 
                  background: 'var(--bg-pastel-blue)', 
                  padding: '4px 10px', 
                  borderRadius: 'var(--radius-full)',
                  fontSize: '0.7rem',
                  color: 'var(--secondary-blue)',
                  fontWeight: '600'
                }}>
                  Matching!
                </div>
              </div>
              <div style={{ marginTop: '10px', display: 'flex', gap: '5px' }}>
                {group.grabLink && (
                  <span style={{ fontSize: '0.7rem', background: '#E0F2F1', color: '#00796B', padding: '2px 6px', borderRadius: '4px' }}>
                    Grab Link Ready ✅
                  </span>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default GroupList;
