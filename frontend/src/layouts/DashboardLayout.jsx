import { useState } from 'react';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  LayoutDashboard,
  MessageSquareCode,
  FileText,
  Sparkles,
  Code2,
  Mic,
  BarChart3,
  Map,
  ShieldCheck,
  UserCircle,
  LogOut,
  Menu,
  X,
} from 'lucide-react';
import { BrandLogo } from '../components/common/BrandLogo';
import { ThemeToggle } from '../components/common/ThemeToggle';
import { Badge } from '../components/common/UiElements';
import { useAuth } from '../context/AuthContext';

const navItems = [
  { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/interviews', label: 'AI Mock Interview', icon: MessageSquareCode },
  { to: '/resume', label: 'Resume Analyzer', icon: FileText },
  { to: '/questions', label: 'Question Generator', icon: Sparkles },
  { to: '/coding', label: 'Coding Practice', icon: Code2 },
  { to: '/communication', label: 'Communication', icon: Mic },
  { to: '/analytics', label: 'Analytics', icon: BarChart3 },
  { to: '/roadmap', label: 'Learning Roadmap', icon: Map },
];

export function DashboardLayout() {
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const { user, isAdmin, aiMode, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  const renderLinks = (onNavigate) => (
    <nav className="flex-1 space-y-1 px-3 py-4 overflow-y-auto">
      <p className="px-3 pb-2 text-[10px] font-bold uppercase tracking-widest text-slate-400">
        Preparation Suite
      </p>
      {navItems.map(({ to, label, icon: Icon }) => (
        <NavLink
          key={to}
          to={to}
          onClick={onNavigate}
          className={({ isActive }) =>
            `flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition-colors ${
              isActive
                ? 'bg-navy-900 text-white dark:bg-brand-purple/20 dark:text-purple-200 dark:border dark:border-brand-purple/40 shadow-sm'
                : 'text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-navy-800 hover:text-navy-900 dark:hover:text-white'
            }`
          }
        >
          <Icon className="h-4 w-4 shrink-0" />
          <span>{label}</span>
        </NavLink>
      ))}

      {isAdmin && (
        <>
          <p className="px-3 pt-5 pb-2 text-[10px] font-bold uppercase tracking-widest text-slate-400">
            Administration
          </p>
          <NavLink
            to="/admin"
            onClick={onNavigate}
            className={({ isActive }) =>
              `flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition-colors ${
                isActive
                  ? 'bg-navy-900 text-white dark:bg-brand-cyan/20 dark:text-cyan-200'
                  : 'text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-navy-800'
              }`
            }
          >
            <ShieldCheck className="h-4 w-4 shrink-0" />
            <span>Admin Panel</span>
          </NavLink>
        </>
      )}
    </nav>
  );

  return (
    <div className="min-h-screen flex bg-[#F4F6FA] dark:bg-navy-950">
      {/* Desktop Sidebar */}
      <aside className="hidden lg:flex lg:flex-col lg:w-64 lg:fixed lg:inset-y-0 bg-white dark:bg-navy-900 border-r border-slate-200 dark:border-slate-800 z-30">
        <div className="h-16 px-5 flex items-center border-b border-slate-200 dark:border-slate-800">
          <BrandLogo to="/dashboard" showTag />
        </div>
        {renderLinks()}
        <div className="p-3 border-t border-slate-200 dark:border-slate-800 space-y-2">
          <Link
            to="/profile"
            className="flex items-center gap-3 rounded-xl px-3 py-2 hover:bg-slate-100 dark:hover:bg-navy-800 transition-colors"
          >
            <div className="h-8 w-8 rounded-full bg-navy-900 dark:bg-brand-purple text-white flex items-center justify-center text-xs font-bold shrink-0">
              {user?.fullName?.[0]?.toUpperCase() || 'U'}
            </div>
            <div className="min-w-0 flex-1">
              <p className="text-sm font-semibold text-navy-900 dark:text-white truncate">{user?.fullName}</p>
              <p className="text-xs text-slate-500 dark:text-slate-400 truncate">{user?.role}</p>
            </div>
            <UserCircle className="h-4 w-4 text-slate-400" />
          </Link>
          <button
            onClick={handleLogout}
            className="w-full flex items-center justify-center gap-2 rounded-xl px-3 py-2 text-xs font-semibold text-slate-600 dark:text-slate-300 hover:bg-rose-50 hover:text-rose-600 dark:hover:bg-rose-950/50 dark:hover:text-rose-300 transition-colors"
          >
            <LogOut className="h-4 w-4" />
            Sign Out
          </button>
        </div>
      </aside>

      {/* Mobile Drawer */}
      {sidebarOpen && (
        <div className="fixed inset-0 z-50 lg:hidden flex">
          <div className="fixed inset-0 bg-slate-950/50 backdrop-blur-sm" onClick={() => setSidebarOpen(false)} />
          <aside className="relative w-72 max-w-[85vw] bg-white dark:bg-navy-900 h-full flex flex-col shadow-2xl">
            <div className="h-16 px-5 flex items-center justify-between border-b border-slate-200 dark:border-slate-800">
              <BrandLogo to="/dashboard" showTag />
              <button onClick={() => setSidebarOpen(false)} className="p-1.5 rounded-lg hover:bg-slate-100 dark:hover:bg-navy-800">
                <X className="h-5 w-5" />
              </button>
            </div>
            {renderLinks(() => setSidebarOpen(false))}
            <div className="p-4 border-t border-slate-200 dark:border-slate-800">
              <button onClick={handleLogout} className="btn-secondary w-full">
                <LogOut className="h-4 w-4" /> Sign Out
              </button>
            </div>
          </aside>
        </div>
      )}

      {/* Main Content */}
      <div className="flex-1 lg:pl-64 flex flex-col min-w-0">
        <header className="sticky top-0 z-20 h-16 bg-white/85 dark:bg-navy-900/85 backdrop-blur-md border-b border-slate-200 dark:border-slate-800 px-4 sm:px-6 flex items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <button
              onClick={() => setSidebarOpen(true)}
              className="lg:hidden p-2 rounded-xl border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-navy-800"
              aria-label="Open menu"
            >
              <Menu className="h-5 w-5" />
            </button>
            <div className="hidden sm:flex items-center gap-2">
              <Badge variant={aiMode === 'LIVE' ? 'emerald' : 'cyan'}>
                <span className="h-1.5 w-1.5 rounded-full bg-current" />
                {aiMode === 'LIVE' ? 'Live LLM AI' : 'Intelligent Mock AI'}
              </Badge>
            </div>
          </div>

          <div className="flex items-center gap-2.5">
            <Link to="/interviews" className="hidden sm:inline-flex btn-primary !py-2 !px-3.5 !text-xs">
              New Mock Interview
            </Link>
            <ThemeToggle />
            <Link
              to="/profile"
              className="h-9 w-9 rounded-xl bg-slate-100 dark:bg-navy-800 border border-slate-200 dark:border-slate-700 flex items-center justify-center text-xs font-bold text-navy-900 dark:text-white hover:border-brand-cyan transition-colors"
              title="Profile & Settings"
            >
              {user?.fullName?.[0]?.toUpperCase() || 'U'}
            </Link>
          </div>
        </header>

        <main className="flex-1 p-4 sm:p-6 lg:p-8 max-w-7xl w-full mx-auto">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
