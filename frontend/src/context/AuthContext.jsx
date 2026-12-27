import { createContext, useContext, useState } from 'react';
import { authService } from '../services';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('prepai_token'));
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('prepai_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [aiMode, setAiMode] = useState(() => localStorage.getItem('prepai_ai_mode') || 'MOCK');

  const persistSession = (data) => {
    localStorage.setItem('prepai_token', data.token);
    localStorage.setItem('prepai_user', JSON.stringify(data.user));
    if (data.aiMode) {
      localStorage.setItem('prepai_ai_mode', data.aiMode);
      setAiMode(data.aiMode);
    }
    setToken(data.token);
    setUser(data.user);
  };

  const login = async (email, password) => {
    const data = await authService.login({ email, password });
    persistSession(data);
    return data.user;
  };

  const register = async (payload) => {
    const data = await authService.register(payload);
    persistSession(data);
    return data.user;
  };

  const logout = () => {
    localStorage.removeItem('prepai_token');
    localStorage.removeItem('prepai_user');
    setToken(null);
    setUser(null);
  };

  const updateLocalUser = (partial) => {
    setUser((prev) => {
      const next = { ...prev, ...partial };
      localStorage.setItem('prepai_user', JSON.stringify(next));
      return next;
    });
  };

  return (
    <AuthContext.Provider
      value={{
        token,
        user,
        aiMode,
        isAuthenticated: Boolean(token && user),
        isAdmin: user?.role === 'ADMIN',
        login,
        register,
        logout,
        updateLocalUser,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
