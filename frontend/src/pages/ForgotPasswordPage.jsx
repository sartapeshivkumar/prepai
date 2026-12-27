import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ArrowLeft, CheckCircle2, Mail } from 'lucide-react';
import { BrandLogo } from '../components/common/BrandLogo';
import { ThemeToggle } from '../components/common/ThemeToggle';
import { useToast } from '../context/ToastContext';
import { authService } from '../services';
import { getErrorMessage } from '../services/api';

export function ForgotPasswordPage() {
  const [step, setStep] = useState('request'); // request | reset | done
  const [email, setEmail] = useState('');
  const [token, setToken] = useState('');
  const [demoToken, setDemoToken] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const { showToast } = useToast();
  const navigate = useNavigate();

  const handleRequest = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await authService.forgotPassword(email);
      if (res.resetToken) {
        setDemoToken(res.resetToken);
        setToken(res.resetToken);
      }
      showToast(res.message, 'success');
      setStep('reset');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  const handleReset = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await authService.resetPassword(token, newPassword);
      showToast(res.message, 'success');
      setStep('done');
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#F4F6FA] dark:bg-navy-950 flex flex-col">
      <div className="p-4 sm:p-6 flex items-center justify-between max-w-6xl w-full mx-auto">
        <BrandLogo />
        <ThemeToggle />
      </div>
      <div className="flex-1 flex items-center justify-center p-4">
        <div className="w-full max-w-md card p-7 sm:p-8 space-y-6">
          {step === 'request' && (
            <>
              <div>
                <h1 className="text-2xl font-extrabold text-navy-900 dark:text-white">Reset your password</h1>
                <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
                  Enter your registered email to generate a reset token.
                </p>
              </div>
              <form onSubmit={handleRequest} className="space-y-4">
                <div>
                  <label className="label-text" htmlFor="fp-email">Email Address</label>
                  <input
                    id="fp-email"
                    type="email"
                    required
                    className="input-field"
                    placeholder="student@prepai.dev"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                  />
                </div>
                <button type="submit" disabled={loading} className="btn-primary w-full">
                  <Mail className="h-4 w-4" /> {loading ? 'Generating token...' : 'Send Reset Token'}
                </button>
              </form>
            </>
          )}

          {step === 'reset' && (
            <>
              <div>
                <h1 className="text-2xl font-extrabold text-navy-900 dark:text-white">Set a new password</h1>
                <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
                  Enter the reset token and choose a new password.
                </p>
              </div>
              {demoToken && (
                <div className="rounded-xl bg-cyan-50 dark:bg-cyan-950/50 border border-cyan-200 dark:border-cyan-800 p-3 text-xs text-cyan-900 dark:text-cyan-200">
                  <span className="font-bold">Demo Mode Reset Token:</span>{' '}
                  <code className="font-mono font-bold">{demoToken}</code>
                </div>
              )}
              <form onSubmit={handleReset} className="space-y-4">
                <div>
                  <label className="label-text" htmlFor="fp-token">Reset Token</label>
                  <input
                    id="fp-token"
                    required
                    className="input-field font-mono"
                    value={token}
                    onChange={(e) => setToken(e.target.value)}
                  />
                </div>
                <div>
                  <label className="label-text" htmlFor="fp-pass">New Password</label>
                  <input
                    id="fp-pass"
                    type="password"
                    required
                    minLength={6}
                    className="input-field"
                    placeholder="At least 6 characters"
                    value={newPassword}
                    onChange={(e) => setNewPassword(e.target.value)}
                  />
                </div>
                <button type="submit" disabled={loading} className="btn-primary w-full">
                  {loading ? 'Updating...' : 'Reset Password'}
                </button>
              </form>
            </>
          )}

          {step === 'done' && (
            <div className="text-center space-y-4 py-4">
              <CheckCircle2 className="h-12 w-12 text-emerald-500 mx-auto" />
              <h2 className="text-xl font-extrabold text-navy-900 dark:text-white">Password updated</h2>
              <p className="text-sm text-slate-500 dark:text-slate-400">
                Your password has been reset successfully.
              </p>
              <button onClick={() => navigate('/login')} className="btn-primary w-full">
                Return to Sign In
              </button>
            </div>
          )}

          <Link to="/login" className="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-500 hover:text-navy-900 dark:hover:text-white">
            <ArrowLeft className="h-3.5 w-3.5" /> Back to Sign In
          </Link>
        </div>
      </div>
    </div>
  );
}
