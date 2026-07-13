import { Link, NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

const navItem =
  "px-3 py-2 rounded-lg text-sm font-medium transition-colors";
const active = "bg-slate-800 text-white";
const inactive = "text-slate-300 hover:bg-slate-800/60";

export default function Navbar() {
  const { user, isAuthenticated, isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  const onLogout = async () => {
    await logout();
    navigate("/login");
  };

  return (
    <nav className="sticky top-0 z-20 border-b border-slate-800 bg-slate-950/80 backdrop-blur">
      <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-3">
        <div className="flex items-center gap-6">
          <Link to="/" className="flex items-center gap-2 text-lg font-bold text-white">
            <span className="grid h-8 w-8 place-items-center rounded-lg bg-brand-600 font-mono">OJ</span>
            <span>OnlineJudge</span>
          </Link>
          <div className="hidden items-center gap-1 md:flex">
            <NavLink to="/problems" className={({ isActive }) => `${navItem} ${isActive ? active : inactive}`}>
              Problems
            </NavLink>
            <NavLink to="/contests" className={({ isActive }) => `${navItem} ${isActive ? active : inactive}`}>
              Contests
            </NavLink>
            {isAuthenticated && (
              <NavLink to="/dashboard" className={({ isActive }) => `${navItem} ${isActive ? active : inactive}`}>
                Dashboard
              </NavLink>
            )}
            {isAdmin && (
              <NavLink to="/admin" className={({ isActive }) => `${navItem} ${isActive ? active : inactive}`}>
                Admin
              </NavLink>
            )}
          </div>
        </div>

        <div className="flex items-center gap-2">
          {isAuthenticated ? (
            <>
              <Link to="/profile" className="hidden text-sm text-slate-300 hover:text-white sm:block">
                {user?.username} · <span className="text-brand-400">{user?.rating}</span>
              </Link>
              <Link to="/settings" className="btn-ghost">Settings</Link>
              <button className="btn-secondary" onClick={onLogout}>Logout</button>
            </>
          ) : (
            <>
              <Link to="/login" className="btn-ghost">Login</Link>
              <Link to="/signup" className="btn-primary">Sign up</Link>
            </>
          )}
        </div>
      </div>
    </nav>
  );
}
