import { createContext, useContext, useEffect, useState } from 'react';
import { authApi } from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const stored = localStorage.getItem('user');
    const token = localStorage.getItem('token');
    if (stored && token) {
      try {
        setUser(JSON.parse(stored));
      } catch {
        localStorage.clear();
      }
    }
    setLoading(false);
  }, []);

  function persist(authResponse) {
    const { token, ...profile } = authResponse;
    localStorage.setItem('token', token);
    localStorage.setItem('user', JSON.stringify(profile));
    setUser(profile);
    return profile;
  }

  async function login(loginId, password) {
    return persist(await authApi.login({ login: loginId, password }));
  }

  /** Returns { profile } when registered directly, or { requiresOtp, devOtp } when OTP is enabled. */
  async function register(payload) {
    const data = await authApi.register(payload);
    if (data.auth) {
      return { profile: persist(data.auth) };
    }
    return { requiresOtp: true, devOtp: data.devOtp, message: data.message };
  }

  async function verifyOtp(email, otp) {
    return persist(await authApi.verifyOtp({ email, otp }));
  }

  function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  }

  function updateUser(partial) {
    setUser((u) => {
      const next = { ...u, ...partial };
      localStorage.setItem('user', JSON.stringify(next));
      return next;
    });
  }

  const value = {
    user,
    loading,
    isAdmin: Array.isArray(user?.roles) && user.roles.includes('ADMIN'),
    login,
    register,
    verifyOtp,
    logout,
    updateUser,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
