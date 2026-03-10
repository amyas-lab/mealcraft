import api from './api';

/**
 * MealCraft AI Prompt Engineering Service
 * 
 * This service handles the "decoration" of user prompts before sending them 
 * to the backend AI router. It injects user context (allergies, budget) 
 * to ensure the AI remains accurate and personal.
 */
export const aiService = {
  
  /**
   * Prepares and sends a decorated prompt to the AI.
   * @param {string} userMessage The raw message from the user.
   * @param {Object} userProfile The user's preferences from the backend.
   * @param {string} model The selected model (openai, anthropic, gemini).
   */
  async sendMessage(userMessage, userProfile, model = 'openai') {
    
    // 1. Build the Context String
    const allergies = userProfile.allergies?.map(a => a.name).join(', ') || 'None';
    const cuisinePref = userProfile.cuisines?.map(c => c.name).join(', ') || 'Any';
    const diet = userProfile.dietType?.name || 'Standard';
    const budget = userProfile.budgetTier?.label || 'Unknown';

    const contextHeader = `
[CONTEXT: USER PROFILE]
- Allergies: ${allergies}
- Preferred Cuisines: ${cuisinePref}
- Diet Type: ${diet}
- Budget Level: ${budget}
[/CONTEXT]
    `.trim();

    // 2. Personality Instruction (MealCraft character)
    const systemInstruction = `
Instruction: You are MealCraft Assistant, a cheerful and expert culinary companion. 
User tone is cute and helpful. Always use emojis related to food (🍱, 🥗, 🍲, 👩‍🍳).
IMPORTANT: You MUST strictly avoid any recipes involving the user's allergies. 
If the user asks for suggestions, prioritize their preferred cuisines and budget.
    `.trim();

    // 3. Combine into the finalized prompt
    const finalPrompt = `${systemInstruction}\n\n${contextHeader}\n\nUser Question: ${userMessage}`;

    // 4. Send to backend
    const response = await api.post('/ai/chat', {
      model: model,
      message: finalPrompt
    });

    return response.data;
  },

  getHistory: () => api.get('/ai/chat/history')
};
