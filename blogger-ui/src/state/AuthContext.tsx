import React, { createContext, useContext, useEffect, useMemo, useState } from "react";
import { api, setAuthTokens, clearAuthTokens, getAuthTokens } from "../utils/api";

type Tokens = { accessToken: string; refreshToken: string };

type AuthCtx = {
  isAuthed: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (email: string, password: string, name: string) => Promise<void>;
  logout: () => void;
};

const Ctx = createContext<AuthCtx | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [tokens, setTokens] = useState<Tokens | null>(getAuthTokens());

  useEffect(() => { setAuthTokens(tokens); }, [tokens]);

  const value = useMemo<AuthCtx>(() => ({
    isAuthed: !!tokens?.accessToken,
    async login(email, password) {
      const { data } = await api.post<Tokens>("/api/auth/login", { email, password });
      setTokens(data);
    },
    async register(email, password, name) {
      const { data } = await api.post<Tokens>("/api/auth/register", { email, password, name });
      setTokens(data);
    },
    logout() {
      setTokens(null);
      clearAuthTokens();
    }
  }), [tokens]);

  return <Ctx.Provider value={value}>{children}</Ctx.Provider>;
}

export function useAuth() {
  const v = useContext(Ctx);
  if (!v) throw new Error("useAuth must be used within AuthProvider");
  return v;
}
