import { createContext, useContext, useEffect, useMemo, useState, ReactNode, useCallback } from "react";
import { tokenStore } from "../api/client";
import { authApi, userApi } from "../api/endpoints";
import type { UserProfile } from "../types";

interface AuthContextValue {
  user: UserProfile | null;
  loading: boolean;
  isAuthenticated: boolean;
  isAdmin: boolean;
  login: (usernameOrEmail: string, password: string) => Promise<void>;
  signup: (username: string, email: string, password: string, fullName?: string) => Promise<void>;
  logout: () => Promise<void>;
  refreshUser: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserProfile | null>(null);
  const [loading, setLoading] = useState(true);

  const refreshUser = useCallback(async () => {
    if (!tokenStore.getAccess()) {
      setUser(null);
      return;
    }
    try {
      setUser(await userApi.me());
    } catch {
      setUser(null);
    }
  }, []);

  useEffect(() => {
    (async () => {
      await refreshUser();
      setLoading(false);
    })();
    const onExpired = () => {
      tokenStore.clear();
      setUser(null);
    };
    window.addEventListener("oj:session-expired", onExpired);
    return () => window.removeEventListener("oj:session-expired", onExpired);
  }, [refreshUser]);

  const login = useCallback(async (usernameOrEmail: string, password: string) => {
    const res = await authApi.login({ usernameOrEmail, password });
    tokenStore.set(res.accessToken, res.refreshToken);
    setUser(await userApi.me());
  }, []);

  const signup = useCallback(
    async (username: string, email: string, password: string, fullName?: string) => {
      const res = await authApi.signup({ username, email, password, fullName });
      tokenStore.set(res.accessToken, res.refreshToken);
      setUser(await userApi.me());
    },
    []
  );

  const logout = useCallback(async () => {
    const refresh = tokenStore.getRefresh();
    if (refresh) {
      try {
        await authApi.logout(refresh);
      } catch {
        /* ignore */
      }
    }
    tokenStore.clear();
    setUser(null);
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      loading,
      isAuthenticated: !!user,
      isAdmin: user?.role === "ADMIN",
      login,
      signup,
      logout,
      refreshUser,
    }),
    [user, loading, login, signup, logout, refreshUser]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used within an AuthProvider");
  return ctx;
}
