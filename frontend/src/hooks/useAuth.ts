import { useState } from 'react';
import { login as apiLogin } from '../services/api';
import { UserSession } from '../types';

const STORAGE_KEY = 'serre_session';

export function useAuth() {
  const [session, setSession] = useState<UserSession | null>(() => {
    const raw = sessionStorage.getItem(STORAGE_KEY);
    return raw ? (JSON.parse(raw) as UserSession) : null;
  });

  const signIn = async (username: string, password: string) => {
    const s = await apiLogin(username, password);
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(s));
    setSession(s);
  };

  const signOut = () => {
    sessionStorage.removeItem(STORAGE_KEY);
    setSession(null);
  };

  return { session, signIn, signOut };
}
