import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { ArrowRight, KeyRound, ShieldCheck } from 'lucide-react';
import { BrandLogo } from '../components/common/BrandLogo';
import { ThemeToggle } from '../components/common/ThemeToggle';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { getErrorMessage } from '../services/api';

export function LoginPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const location = useLocation();
  const from = location.state?.from || '/dashboard';

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const user = await login(email, password);
      showToast(`Welcome back, ${user.fullName}!`, 'success');
      navigate(user.role === 'ADMIN' && from === '/dashboard' ? '/admin' : from, { replace: true });
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  const fillDemo = (demoEmail, demoPass) => {
    setEmail(demoEmail);
    setPassword(demoPass);
  };

  return (
    <div className="min-h-screen bg-[#F4F6FA] dark:bg-navy-950 flex flex-col">
      <div className="p-4 sm:p-6 flex items-center justify-between max-w-6xl w-full mx-auto">
        <BrandLogo />
        <ThemeToggle />
      </div>
      <div className="flex-1 flex items-center justify-center p-4">
        <div className="w-full max-w-md card p-7 sm:p-8 space-y-6">
          <div>
            <h1 className="text-2xl font-extrabold text-navy-900 dark:text-white">Sign in to PrepAI</h1>
            <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
              Continue your mock interviews, coding streak, and roadmap.
            </p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="label-text" htmlFor="login-email">Email Address</label>
              <input
                id="login-email"
                type="email"
                required
                className="input-field"
                placeholder="you@example.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
            </div>
            <div>
              <div className="flex items-center justify-between mb-1.5">
                <label className="label-text !mb-0" htmlFor="login-password">Password</label>
                <Link to="/forgot-password" className="text-xs font-semibold text-brand-cyan hover:underline">
                  Forgot password?
                </Link>
              </div>
              <input
                id="login-password"
                type="password"
                required
                className="input-field"
                placeholder="••••••••"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
            </div>
            <button type="submit" disabled={loading} className="btn-primary w-full">
              {loading ? 'Signing in...' : 'Sign In'} <ArrowRight className="h-4 w-4" />
            </button>
          </form>

          {/* Convenient Demo Accounts */}
          <div className="rounded-xl bg-slate-50 dark:bg-navy-950 border border-slate-200 dark:border-slate-800 p-4 space-y-2.5">
            <p className="text-[11px] font-bold uppercase tracking-wider text-slate-500 flex items-center gap-1.5">
              <KeyRound className="h-3.5 w-3.5 text-brand-cyan" /> Demo Accounts (Quick Fill)
            </p>
            <div className="grid grid-cols-2 gap-2">
              <button
                type="button"
                onClick={() => fillDemo('student@prepai.dev', 'Student@123')}
                className="text-left rounded-lg border border-slate-200 dark:border-slate-700 bg-white dark:bg-navy-900 px-3 py-2 text-xs hover:border-brand-cyan transition-colors"
              >
                <p className="font-bold text-navy-900 dark:text-white">Student</p>
                <p className="text-slate-500 truncate">student@prepai.dev</p>
              </button>
              <button
                type="button"
                onClick={() => fillDemo('admin@prepai.dev', 'Admin@123')}
                className="text-left rounded-lg border border-slate-200 dark:border-slate-700 bg-white dark:bg-navy-900 px-3 py-2 text-xs hover:border-brand-purple transition-colors"
              >
                <p className="font-bold text-navy-900 dark:text-white flex items-center gap-1">
                  <ShieldCheck className="h-3 w-3 text-brand-purple" /> Admin
                </p>
                <p className="text-slate-500 truncate">admin@prepai.dev</p>
              </button>
            </div>
          </div>

          <p className="text-center text-sm text-slate-500 dark:text-slate-400">
            New to PrepAI?{' '}
            <Link to="/register" className="font-semibold text-brand-purple dark:text-purple-400 hover:underline">
              Create an account
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
