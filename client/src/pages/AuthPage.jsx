import React, { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import {
  ArrowLeft,
  ArrowRight,
  CheckCircle2,
  Eye,
  EyeOff,
  FileCheck2,
  Headphones,
  Loader2,
  Lock,
  Mail,
  Phone,
  ShieldCheck,
  User,
} from 'lucide-react';
import { useApp } from '../context/AppContext';
import { api } from '../lib/api';
import BrandLogo from '../components/ui/BrandLogo';

export default function AuthPage({ defaultMode = 'login' }) {
  const { user, loginSuccess } = useApp();
  const navigate = useNavigate();
  const location = useLocation();

  const [mode, setMode] = useState(defaultMode);
  const [name, setName] = useState('');
  const [phone, setPhone] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    setMode(location.pathname === '/register' ? 'register' : 'login');
    setError('');
  }, [location.pathname]);

  useEffect(() => {
    if (user) {
      navigate('/dashboard', { replace: true });
    }
  }, [user, navigate]);

  const switchMode = (nextMode) => {
    setMode(nextMode);
    setError('');
    navigate(nextMode === 'register' ? '/register' : '/login', { replace: true });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const res =
        mode === 'login'
          ? await api.login(email, password)
          : await api.register({ name, email, password, phone });
      loginSuccess(res.token, res.user);
      navigate('/dashboard');
    } catch (err) {
      setError(err.message || 'Authentication failed. Please check your credentials.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#F7F5FF] text-[#171525] flex flex-col">
      {/* Focused Header */}
      <header className="bg-white border-b border-[#EAE6F3]">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8 h-20 flex items-center justify-between gap-4">
          <div className="flex items-center gap-6">
            <BrandLogo variant="purple-on-light" size="md" />
            <Link
              to="/"
              className="hidden sm:inline-flex items-center gap-1.5 text-sm font-semibold text-[#5A566E] hover:text-[#171525] transition-colors"
            >
              <ArrowLeft className="w-4 h-4" />
              <span>Back to Home</span>
            </Link>
          </div>
          <div className="flex items-center gap-2 text-xs font-semibold text-[#5A566E]">
            <ShieldCheck className="w-4 h-4 text-[#16A36A]" />
            <span>Encrypted Client Compliance Portal</span>
          </div>
        </div>
      </header>

      {/* Main Split Auth Card */}
      <main className="flex-1 flex items-center justify-center px-4 md:px-8 py-10 md:py-16">
        <div className="max-w-5xl w-full bg-white rounded-2xl border border-[#EAE6F3] shadow-xl overflow-hidden grid grid-cols-1 lg:grid-cols-12">
          {/* Left Panel: Charcoal Portal Overview */}
          <div className="lg:col-span-5 bg-[#171525] text-white p-8 md:p-10 flex flex-col justify-between gap-8">
            <div className="flex flex-col gap-6">
              <BrandLogo variant="white-on-dark" size="sm" />

              <div>
                <span className="inline-flex items-center px-3 py-1 rounded-full bg-black text-[#C4B5FD] text-xs font-semibold border border-[#673EE4]/40">
                  Client Compliance Portal
                </span>
                <h1 className="text-2xl md:text-3xl font-bold text-white leading-snug mt-3">
                  Manage Incorporations, GST &amp; Filings in One Place
                </h1>
                <p className="text-sm text-[#EEE9FF]/80 mt-2 leading-relaxed">
                  Track every ROC and GST milestone, upload director KYC documents securely, and download your official certificates anytime.
                </p>
              </div>

              <ul className="flex flex-col gap-4 pt-2 border-t border-white/10">
                <li className="flex items-start gap-3">
                  <CheckCircle2 className="w-5 h-5 text-[#16A36A] shrink-0 mt-0.5" />
                  <div>
                    <p className="text-sm font-semibold text-white">Real-Time Milestone Tracker</p>
                    <p className="text-xs text-[#EEE9FF]/75">
                      Live SPICe+, GSTIN, and Trademark application updates.
                    </p>
                  </div>
                </li>
                <li className="flex items-start gap-3">
                  <FileCheck2 className="w-5 h-5 text-[#9F85F7] shrink-0 mt-0.5" />
                  <div>
                    <p className="text-sm font-semibold text-white">Paperless Document Vault</p>
                    <p className="text-xs text-[#EEE9FF]/75">
                      Upload PAN, Aadhaar, and NOC files directly to your compliance desk.
                    </p>
                  </div>
                </li>
                <li className="flex items-start gap-3">
                  <Headphones className="w-5 h-5 text-[#9F85F7] shrink-0 mt-0.5" />
                  <div>
                    <p className="text-sm font-semibold text-white">Dedicated CA / CS Coordinator</p>
                    <p className="text-xs text-[#EEE9FF]/75">
                      Direct support via Phone, WhatsApp, and Video Meet.
                    </p>
                  </div>
                </li>
              </ul>
            </div>

            <div className="flex items-center gap-3.5 pt-5 border-t border-white/15">
              <img
                src="/images/support_consultant.jpg"
                alt="InstaTax.ai Advisor Desk"
                className="w-12 h-12 rounded-full object-cover object-top border-2 border-[#673EE4] shrink-0"
              />
              <div>
                <p className="text-sm font-bold text-white">InstaTax.ai Advisor Desk</p>
                <p className="text-xs text-[#EEE9FF]/75">Mon – Sat • 10:00 AM – 6:00 PM IST</p>
              </div>
            </div>
          </div>

          {/* Right Panel: Clean Login / Register Form */}
          <div className="lg:col-span-7 p-8 md:p-12 flex flex-col justify-center">
            {/* Segmented Mode Switcher */}
            <div
              role="tablist"
              aria-label="Authentication mode"
              className="grid grid-cols-2 p-1 rounded-xl bg-[#F7F5FF] border border-[#EAE6F3] mb-7"
            >
              <button
                type="button"
                role="tab"
                aria-selected={mode === 'login'}
                onClick={() => switchMode('login')}
                className={`py-2.5 rounded-lg text-sm font-semibold transition-all ${
                  mode === 'login'
                    ? 'bg-white text-[#171525] shadow-sm border border-[#EAE6F3]'
                    : 'text-[#5A566E] hover:text-[#171525]'
                }`}
              >
                Sign In
              </button>
              <button
                type="button"
                role="tab"
                aria-selected={mode === 'register'}
                onClick={() => switchMode('register')}
                className={`py-2.5 rounded-lg text-sm font-semibold transition-all ${
                  mode === 'register'
                    ? 'bg-white text-[#171525] shadow-sm border border-[#EAE6F3]'
                    : 'text-[#5A566E] hover:text-[#171525]'
                }`}
              >
                Create Account
              </button>
            </div>

            <div className="mb-6">
              <h2 className="text-2xl font-bold text-[#171525]">
                {mode === 'login' ? 'Welcome back' : 'Create your founder account'}
              </h2>
              <p className="text-sm text-[#5A566E] mt-1">
                {mode === 'login'
                  ? 'Sign in with your registered email and password to access your applications.'
                  : 'Register in seconds to start an incorporation, GST, or trademark filing.'}
              </p>
            </div>

            <form onSubmit={handleSubmit} className="flex flex-col gap-4">
              {mode === 'register' && (
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <div>
                    <label htmlFor="auth-name" className="block text-xs font-semibold text-[#171525] mb-1.5">
                      Full Name *
                    </label>
                    <div className="relative flex items-center">
                      <User className="w-4 h-4 text-[#5A566E] absolute left-3.5 pointer-events-none" />
                      <input
                        id="auth-name"
                        name="name"
                        type="text"
                        required
                        autoComplete="name"
                        value={name}
                        onChange={(e) => setName(e.target.value)}
                        placeholder="Aarav Sharma"
                        className="w-full rounded-xl border border-[#D4CCE8] pl-10 pr-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                      />
                    </div>
                  </div>

                  <div>
                    <label htmlFor="auth-phone" className="block text-xs font-semibold text-[#171525] mb-1.5">
                      Mobile / WhatsApp
                    </label>
                    <div className="relative flex items-center">
                      <Phone className="w-4 h-4 text-[#5A566E] absolute left-3.5 pointer-events-none" />
                      <input
                        id="auth-phone"
                        name="phone"
                        type="tel"
                        autoComplete="tel"
                        value={phone}
                        onChange={(e) => setPhone(e.target.value)}
                        placeholder="+91 98XXX XXXXX"
                        className="w-full rounded-xl border border-[#D4CCE8] pl-10 pr-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                      />
                    </div>
                  </div>
                </div>
              )}

              <div>
                <label htmlFor="auth-email" className="block text-xs font-semibold text-[#171525] mb-1.5">
                  Work Email Address *
                </label>
                <div className="relative flex items-center">
                  <Mail className="w-4 h-4 text-[#5A566E] absolute left-3.5 pointer-events-none" />
                  <input
                    id="auth-email"
                    name="email"
                    type="email"
                    required
                    autoComplete="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="you@company.in"
                    className="w-full rounded-xl border border-[#D4CCE8] pl-10 pr-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                  />
                </div>
              </div>

              <div>
                <div className="flex items-center justify-between mb-1.5">
                  <label htmlFor="auth-password" className="block text-xs font-semibold text-[#171525]">
                    Password *
                  </label>
                  {mode === 'login' && (
                    <Link
                      to="/quote"
                      className="text-xs font-semibold text-[#673EE4] hover:text-[#4F2BC0]"
                    >
                      Need help signing in?
                    </Link>
                  )}
                </div>
                <div className="relative flex items-center">
                  <Lock className="w-4 h-4 text-[#5A566E] absolute left-3.5 pointer-events-none" />
                  <input
                    id="auth-password"
                    name="password"
                    type={showPassword ? 'text' : 'password'}
                    required
                    minLength={6}
                    autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder={mode === 'login' ? 'Enter your password' : 'Minimum 6 characters'}
                    className="w-full rounded-xl border border-[#D4CCE8] pl-10 pr-10 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                  />
                  <button
                    type="button"
                    onClick={() => setShowPassword((v) => !v)}
                    aria-label={showPassword ? 'Hide password' : 'Show password'}
                    className="absolute right-3 text-[#5A566E] hover:text-[#171525]"
                  >
                    {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                  </button>
                </div>
              </div>

              {error && (
                <div
                  role="alert"
                  className="p-3 rounded-xl bg-red-50 border border-red-200 text-xs font-semibold text-red-700"
                >
                  {error}
                </div>
              )}

              <button
                type="submit"
                disabled={loading}
                className="btn-tactile mt-2 w-full py-3.5 rounded-xl bg-[#673EE4] text-white hover:bg-[#4F2BC0] font-semibold text-sm shadow-sm flex items-center justify-center gap-2 disabled:opacity-60"
              >
                {loading ? (
                  <>
                    <Loader2 className="w-4 h-4 animate-spin" />
                    <span>{mode === 'login' ? 'Signing in...' : 'Creating account...'}</span>
                  </>
                ) : (
                  <>
                    <span>{mode === 'login' ? 'Sign In to Portal' : 'Create Founder Account'}</span>
                    <ArrowRight className="w-4 h-4" />
                  </>
                )}
              </button>
            </form>

            <p className="text-xs text-center text-[#5A566E] mt-6">
              {mode === 'login' ? "Don't have an InstaTax.ai account yet?" : 'Already registered with InstaTax.ai?'}{' '}
              <button
                type="button"
                onClick={() => switchMode(mode === 'login' ? 'register' : 'login')}
                className="font-semibold text-[#673EE4] hover:text-[#4F2BC0]"
              >
                {mode === 'login' ? 'Create Account' : 'Sign In'}
              </button>
            </p>
          </div>
        </div>
      </main>
    </div>
  );
}

