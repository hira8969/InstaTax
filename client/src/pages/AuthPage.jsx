import React, { useEffect, useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  Camera,
  CheckCircle2,
  FileCheck2,
  Headphones,
  KeyRound,
  Loader2,
  Mail,
  MapPin,
  Phone,
  ShieldCheck,
  Smartphone,
  Trash2,
  Upload,
  User,
} from 'lucide-react';
import { useApp } from '../context/AppContext';
import { api } from '../lib/api';
import {
  clearRecaptcha,
  isFirebaseConfigured,
  sendFirebasePhoneOtp,
  verifyFirebasePhoneOtp,
} from '../lib/firebase';
import { compressAvatarFile } from '../lib/avatarUpload';
import { COUNTRY_CODES, INDIAN_STATES } from '../data/fullServiceCatalog';
import BrandLogo from '../components/ui/BrandLogo';

/**
 * Client-only Mobile Number + OTP Authentication Flow:
 * 1. Enter Mobile Number -> sends 6-digit OTP
 * 2. Verify 6-digit OTP:
 *    - Existing client account -> immediately signs in & redirects to /dashboard
 *    - First-time client -> asks basic details (Name, Email, Gender, State) & redirects to Home (/)
 */
export default function AuthPage() {
  const { user, loginSuccess } = useApp();
  const navigate = useNavigate();

  // step: 'phone' | 'otp' | 'onboarding'
  const [step, setStep] = useState('phone');
  const [countryCode, setCountryCode] = useState('+91');
  const [phone, setPhone] = useState('');
  const [normalizedPhone, setNormalizedPhone] = useState('');
  const [otp, setOtp] = useState('');
  const [demoOtpBanner, setDemoOtpBanner] = useState('');
  const [onboardingToken, setOnboardingToken] = useState('');
  const [localFallback, setLocalFallback] = useState(false);
  const [resendCooldown, setResendCooldown] = useState(0);

  // First-time user basic profile fields
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [gender, setGender] = useState('Male');
  const [state, setState] = useState('Odisha');
  const [avatarUrl, setAvatarUrl] = useState('');

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const confirmationRef = useRef(null);
  const firebaseEnabled = isFirebaseConfigured();

  const normalizeDigits = (raw = '') => {
    const d = String(raw).replace(/\D/g, '');
    if (d.length === 12 && d.startsWith('91')) return d.slice(2);
    if (d.length === 11 && d.startsWith('0')) return d.slice(1);
    return d;
  };

  const getLocalDemoAccounts = () => {
    try {
      const stored = JSON.parse(localStorage.getItem('instatax_demo_accounts') || '{}');
      return {
        '9810000000': {
          name: 'Aarav Mehta',
          email: 'founder@technova.in',
          phone: '+91 9810000000',
          gender: 'Male',
          state: 'Karnataka',
          clientId: 'ITX-2026-8492',
          phoneVerified: true,
          role: 'client',
        },
        ...stored,
      };
    } catch {
      return {};
    }
  };

  useEffect(() => {
    if (user && step !== 'onboarding') {
      navigate('/dashboard', { replace: true });
    }
  }, [user, step, navigate]);

  useEffect(() => {
    if (resendCooldown <= 0) return;
    const t = setTimeout(() => setResendCooldown((c) => c - 1), 1000);
    return () => clearTimeout(t);
  }, [resendCooldown]);

  useEffect(() => () => clearRecaptcha(), []);

  const handleSendOtp = async (e) => {
    if (e) e.preventDefault();
    const digits = normalizeDigits(phone);
    if (digits.length < 10 || digits.length > 15) {
      setError('Please enter a valid 10-digit mobile number.');
      return;
    }
    setLoading(true);
    setError('');
    if (firebaseEnabled) {
      try {
        const e164 = `${countryCode}${digits}`;
        confirmationRef.current = await sendFirebasePhoneOtp(e164, 'firebase-recaptcha-container');
        setLocalFallback(false);
        setNormalizedPhone(digits);
        setDemoOtpBanner('');
        setStep('otp');
        setResendCooldown(30);
      } catch (err) {
        setError(err?.message || 'Unable to send SMS OTP. Check Firebase Phone Auth / Authorized Domains.');
      } finally {
        setLoading(false);
      }
      return;
    }
    try {
      const res = await api.sendOtp(digits, countryCode);
      setLocalFallback(false);
      setNormalizedPhone(res.phone || digits);
      setDemoOtpBanner(res.demoOtp || '123456');
      setStep('otp');
      setResendCooldown(30);
    } catch {
      // Seamless Demo OTP fallback if backend is waking up / unconfigured
      setLocalFallback(true);
      setNormalizedPhone(digits);
      setDemoOtpBanner('123456');
      setStep('otp');
      setResendCooldown(30);
    } finally {
      setLoading(false);
    }
  };

  const handleVerifyOtp = async (e) => {
    e.preventDefault();
    const targetPhone = normalizedPhone || normalizeDigits(phone);
    setLoading(true);
    setError('');

    if (firebaseEnabled) {
      try {
        const idToken = await verifyFirebasePhoneOtp(confirmationRef.current, otp);
        const res = await api.verifyFirebasePhone(idToken);
        if (res.exists && res.token && res.user) {
          loginSuccess(res.token, res.user);
          navigate('/dashboard', { replace: true });
          return;
        }
        if (res.requiresProfile && res.onboardingToken) {
          setOnboardingToken(res.onboardingToken);
          setDemoOtpBanner('');
          setStep('onboarding');
          return;
        }
      } catch (err) {
        setError(err?.message || 'Incorrect or expired OTP. Please try again.');
      } finally {
        setLoading(false);
      }
      return;
    }

    try {
      const res = await api.verifyOtp(targetPhone, otp);
      setLocalFallback(false);
      if (res.exists && res.token && res.user) {
        loginSuccess(res.token, res.user);
        navigate('/dashboard', { replace: true });
        return;
      }
      if (res.requiresProfile && res.onboardingToken) {
        setOnboardingToken(res.onboardingToken);
        setDemoOtpBanner('');
        setStep('onboarding');
        return;
      }
    } catch (err) {
      if (otp !== '123456') {
        setError(err.message || 'Invalid OTP. Please enter Demo OTP 123456.');
        setLoading(false);
        return;
      }
      setLocalFallback(true);
    }

    // Demo OTP fallback verification (123456)
    if (otp !== '123456') {
      setError('Incorrect Demo OTP. Please enter 123456.');
      setLoading(false);
      return;
    }

    const demoAccounts = getLocalDemoAccounts();
    const existingDemo = demoAccounts[targetPhone];
    if (existingDemo) {
      loginSuccess(`demo-otp:${targetPhone}`, existingDemo);
      navigate('/dashboard', { replace: true });
    } else {
      setOnboardingToken(`demo-onboard:${targetPhone}`);
      setDemoOtpBanner('');
      setStep('onboarding');
    }
    setLoading(false);
  };

  const handleCompleteOnboarding = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    if (onboardingToken && !String(onboardingToken).startsWith('demo-onboard:')) {
      try {
        const res = await api.completeOtpProfile({
          onboardingToken,
          name,
          email,
          gender,
          state,
          avatarUrl,
        });
        loginSuccess(res.token, res.user);
        navigate('/', { replace: true });
        return;
      } catch (err) {
        setError(err.message || 'Could not complete your profile. Please check all fields.');
        setLoading(false);
        return;
      }
    }

    const targetPhone = normalizedPhone || normalizeDigits(phone);
    const newProfile = {
      name: name.trim(),
      email: email.trim().toLowerCase(),
      phone: `${countryCode} ${targetPhone}`,
      gender,
      state,
      avatarUrl,
      phoneVerified: true,
      clientId: `ITX-2026-${Math.floor(1000 + Math.random() * 8999)}`,
      role: 'client',
    };
    try {
      const stored = JSON.parse(localStorage.getItem('instatax_demo_accounts') || '{}');
      stored[targetPhone] = newProfile;
      localStorage.setItem('instatax_demo_accounts', JSON.stringify(stored));
    } catch {
      // ignore storage errors
    }
    loginSuccess(`demo-otp:${targetPhone}`, newProfile);
    navigate('/', { replace: true });
    setLoading(false);
  };

  return (
    <div className="min-h-screen bg-[#F7F5FF] text-[#171525] flex flex-col">
      {/* Focused Header */}
      <header className="bg-white border-b border-[#EAE6F3]">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8 h-16 sm:h-20 flex items-center justify-between gap-3">
          <div className="flex items-center gap-3 sm:gap-6">
            <BrandLogo variant="purple-on-light" size="sm" />
            <Link
              to="/"
              className="inline-flex items-center gap-1 text-xs sm:text-sm font-semibold text-[#5A566E] hover:text-[#171525] transition-colors"
            >
              <span>← Home</span>
            </Link>
          </div>
          <div className="flex items-center gap-1.5 text-[11px] sm:text-xs font-semibold text-[#5A566E]">
            <ShieldCheck className="w-4 h-4 text-[#16A36A] shrink-0" />
            <span className="hidden xs:inline sm:inline">Client Portal</span>
          </div>
        </div>
      </header>

      {/* Main Split Mobile OTP Entry Card */}
      <main className="flex-1 flex items-start sm:items-center justify-center px-4 md:px-8 py-5 sm:py-10 md:py-16">
        <div className="max-w-5xl w-full bg-white rounded-2xl border border-[#EAE6F3] shadow-xl overflow-hidden grid grid-cols-1 lg:grid-cols-12">
          {/* Left Panel (Desktop only so mobile stays a crisp single-screen OTP login) */}
          <div className="hidden lg:flex lg:col-span-5 bg-[#171525] text-white p-8 md:p-10 flex-col justify-between gap-8">
            <div className="flex flex-col gap-6">
              <BrandLogo variant="white-on-dark" size="sm" />

              <div>
                <h1 className="text-2xl md:text-3xl font-bold text-white leading-snug">
                  Sign In with Your Mobile Number
                </h1>
                <p className="text-sm text-[#EEE9FF]/80 mt-2 leading-relaxed">
                  Enter your mobile number to access your filings, GST returns, and compliance dashboard in seconds.
                </p>
              </div>

              <ul className="flex flex-col gap-4 pt-2 border-t border-white/10">
                <li className="flex items-start gap-3">
                  <CheckCircle2 className="w-5 h-5 text-[#16A36A] shrink-0 mt-0.5" />
                  <div>
                    <p className="text-sm font-semibold text-white">Existing Accounts Auto-Detected</p>
                    <p className="text-xs text-[#EEE9FF]/75">
                      Returning clients jump straight into their active compliance dashboard.
                    </p>
                  </div>
                </li>
                <li className="flex items-start gap-3">
                  <FileCheck2 className="w-5 h-5 text-[#9F85F7] shrink-0 mt-0.5" />
                  <div>
                    <p className="text-sm font-semibold text-white">Quick 1-Step Onboarding</p>
                    <p className="text-xs text-[#EEE9FF]/75">
                      First-time visitors just add Name, Email, Gender &amp; State and begin.
                    </p>
                  </div>
                </li>
                <li className="flex items-start gap-3">
                  <Headphones className="w-5 h-5 text-[#9F85F7] shrink-0 mt-0.5" />
                  <div>
                    <p className="text-sm font-semibold text-white">Dedicated Profile &amp; Purchase Vault</p>
                    <p className="text-xs text-[#EEE9FF]/75">
                      Inspect every purchased service, milestone, and coordinator in your Profile.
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

          {/* Right Panel: Mobile OTP + Conditional 1st-Time Profile Form */}
          <div className="lg:col-span-7 p-5 sm:p-8 md:p-12 flex flex-col justify-center">
            {step === 'phone' && (
              <form onSubmit={handleSendOtp} className="space-y-5">
                <div>
                  <h2 className="text-2xl font-bold text-[#171525]">Enter Your Mobile Number</h2>
                  <p className="text-sm text-[#5A566E] mt-1">
                    We&apos;ll send a 6-digit verification code to enter your InstaTax.ai client portal.
                  </p>
                </div>

                <div>
                  <label htmlFor="otp-phone" className="block text-xs font-semibold text-[#171525] mb-1.5">
                    Mobile Number *
                  </label>
                  <div className="flex gap-2">
                    <select
                      aria-label="Country code"
                      value={countryCode}
                      onChange={(e) => setCountryCode(e.target.value)}
                      className="w-24 sm:w-28 rounded-lg border border-[#D4CCE8] bg-white px-2 sm:px-2.5 py-3 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                    >
                      {COUNTRY_CODES.map((c) => (
                        <option key={c.code} value={c.code}>
                          {c.code}
                        </option>
                      ))}
                    </select>
                    <div className="relative flex-1 min-w-0">
                      <Smartphone className="w-4 h-4 text-[#5A566E] absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                      <input
                        id="otp-phone"
                        type="tel"
                        required
                        autoFocus
                        inputMode="numeric"
                        value={phone}
                        onChange={(e) => setPhone(e.target.value)}
                        placeholder="90906 07089"
                        className="w-full rounded-lg border border-[#D4CCE8] bg-white pl-10 pr-4 py-3 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                      />
                    </div>
                  </div>
                </div>

                {/* Quick Demo Helper Bar (Step 1 only) */}
                <div className="rounded-xl bg-[#F7F5FF] border border-[#EAE6F3] px-4 py-3 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                  <div className="text-xs text-[#5A566E]">
                    <span className="font-bold text-[#171525] block">Demo Testing Credentials</span>
                    <span>
                      Existing client: <strong className="font-mono text-[#4F2BC0]">9810000000</strong> · Demo OTP:{' '}
                      <strong className="font-mono text-[#4F2BC0]">123456</strong>
                    </span>
                  </div>
                  <button
                    type="button"
                    onClick={() => {
                      setCountryCode('+91');
                      setPhone('9810000000');
                      setError('');
                    }}
                    className="shrink-0 px-3 py-1.5 rounded-lg bg-[#EEE9FF] hover:bg-[#673EE4] text-[#4F2BC0] hover:text-white text-xs font-semibold transition-colors cursor-pointer"
                  >
                    Fill Demo Number
                  </button>
                </div>

                {error && (
                  <p role="alert" className="text-xs font-semibold text-red-700 bg-red-50 border border-red-200 rounded-lg px-3.5 py-2.5">
                    {error}
                  </p>
                )}

                <button
                  type="submit"
                  disabled={loading}
                  className="btn-tactile w-full py-3.5 rounded-lg bg-[#673EE4] text-white hover:bg-[#4F2BC0] font-semibold text-sm shadow-sm flex items-center justify-center gap-2 disabled:opacity-60 cursor-pointer"
                >
                  {loading ? <Loader2 className="w-4 h-4 animate-spin" /> : <Phone className="w-4 h-4" />}
                  <span>{loading ? 'Sending OTP…' : 'Send 6-Digit OTP'}</span>
                </button>
              </form>
            )}

            {step === 'otp' && (
              <form onSubmit={handleVerifyOtp} className="space-y-5">
                <div>
                  <h2 className="text-2xl font-bold text-[#171525]">Verify 6-Digit OTP</h2>
                  <p className="text-sm text-[#5A566E] mt-1">
                    Enter the verification code sent to <strong className="text-[#171525]">{countryCode} {normalizedPhone}</strong>.{' '}
                    <button
                      type="button"
                      onClick={() => {
                        setStep('phone');
                        setOtp('');
                        setError('');
                      }}
                      className="text-[#673EE4] font-semibold hover:underline cursor-pointer"
                    >
                      Change Number
                    </button>
                  </p>
                </div>

                {demoOtpBanner && (
                  <div className="rounded-xl bg-[#EEE9FF] border border-[#673EE4]/30 px-4 py-3 flex items-center justify-between gap-3">
                    <div>
                      <p className="text-[11px] font-bold uppercase tracking-wider text-[#4F2BC0]">
                        Instant Verification Code
                      </p>
                      <p className="text-xs text-[#171525]">
                        Use OTP <strong className="font-mono text-sm text-[#4F2BC0]">{demoOtpBanner}</strong> to verify right now.
                      </p>
                    </div>
                    <button
                      type="button"
                      onClick={() => setOtp(demoOtpBanner)}
                      className="shrink-0 px-3 py-1.5 rounded-lg bg-[#673EE4] text-white text-xs font-semibold cursor-pointer"
                    >
                      Auto-Fill
                    </button>
                  </div>
                )}

                <div>
                  <label htmlFor="otp-code" className="block text-xs font-semibold text-[#171525] mb-1.5">
                    6-Digit OTP Code *
                  </label>
                  <div className="relative">
                    <KeyRound className="w-4 h-4 text-[#5A566E] absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                    <input
                      id="otp-code"
                      type="text"
                      required
                      autoFocus
                      maxLength={6}
                      inputMode="numeric"
                      value={otp}
                      onChange={(e) => setOtp(e.target.value.replace(/\D/g, ''))}
                      placeholder="Enter 6-digit OTP"
                      className="w-full rounded-lg border border-[#D4CCE8] bg-white pl-10 pr-4 py-3 text-base font-mono tracking-[0.25em] text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                    />
                  </div>
                </div>

                {error && (
                  <p role="alert" className="text-xs font-semibold text-red-700 bg-red-50 border border-red-200 rounded-lg px-3.5 py-2.5">
                    {error}
                  </p>
                )}

                <button
                  type="submit"
                  disabled={loading || otp.length !== 6}
                  className="btn-tactile w-full py-3.5 rounded-lg bg-[#673EE4] text-white hover:bg-[#4F2BC0] font-semibold text-sm shadow-sm flex items-center justify-center gap-2 disabled:opacity-60 cursor-pointer"
                >
                  {loading ? <Loader2 className="w-4 h-4 animate-spin" /> : null}
                  <span>{loading ? 'Verifying OTP…' : 'Verify & Continue'}</span>
                </button>

                <div className="text-center text-xs text-[#5A566E]">
                  {resendCooldown > 0 ? (
                    <span>Resend OTP available in {resendCooldown}s</span>
                  ) : (
                    <button
                      type="button"
                      onClick={() => handleSendOtp()}
                      className="text-[#673EE4] font-semibold hover:underline cursor-pointer"
                    >
                      Resend OTP Code
                    </button>
                  )}
                </div>
              </form>
            )}

            {step === 'onboarding' && (
              <form onSubmit={handleCompleteOnboarding} className="space-y-4">
                <div>
                  <span className="inline-flex items-center gap-1.5 text-xs font-bold text-emerald-700 bg-emerald-50 border border-emerald-200 px-2.5 py-1 rounded-full mb-2">
                    <CheckCircle2 className="w-3.5 h-3.5" />
                    <span>{countryCode} {normalizedPhone} Verified</span>
                  </span>
                  <h2 className="text-2xl font-bold text-[#171525]">Welcome! Complete Your Profile</h2>
                  <p className="text-sm text-[#5A566E] mt-1">
                    Looks like this is your first visit. Share your basic details to enter InstaTax.ai.
                  </p>
                </div>

                {/* Optional Profile Photo Upload */}
                <div className="flex flex-col sm:flex-row sm:items-center gap-4 p-4 rounded-xl bg-[#FAF9FF] border border-[#EAE6F3]">
                  <div className="relative w-16 h-16 rounded-full bg-[#EEE9FF] border-2 border-[#673EE4]/30 flex items-center justify-center overflow-hidden shrink-0">
                    {avatarUrl ? (
                      <img src={avatarUrl} alt="Profile preview" className="w-full h-full object-cover" />
                    ) : (
                      <Camera className="w-6 h-6 text-[#673EE4]" />
                    )}
                  </div>
                  <div className="flex-1 min-w-0">
                    <p className="text-xs font-bold text-[#171525]">Profile Photo (Optional)</p>
                    <p className="text-[11px] text-[#5A566E] mt-0.5">
                      JPG, PNG or WebP · Displayed on your client profile pass
                    </p>
                    <div className="flex flex-wrap items-center gap-2 mt-2.5">
                      <label className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-white border border-[#D4CCE8] hover:border-[#673EE4] text-xs font-semibold text-[#171525] cursor-pointer transition-colors">
                        <Upload className="w-3.5 h-3.5 text-[#673EE4]" />
                        <span>{avatarUrl ? 'Change Photo' : 'Upload Photo'}</span>
                        <input
                          type="file"
                          accept="image/*"
                          className="sr-only"
                          onChange={async (e) => {
                            const file = e.target.files?.[0];
                            if (!file) return;
                            try {
                              setError('');
                              const compressed = await compressAvatarFile(file);
                              setAvatarUrl(compressed);
                            } catch (err) {
                              setError(err.message || 'Could not process profile photo.');
                            }
                            e.target.value = '';
                          }}
                        />
                      </label>
                      {avatarUrl && (
                        <button
                          type="button"
                          onClick={() => setAvatarUrl('')}
                          className="inline-flex items-center gap-1 px-2.5 py-1.5 rounded-lg text-xs font-semibold text-red-600 hover:bg-red-50 cursor-pointer"
                        >
                          <Trash2 className="w-3.5 h-3.5" />
                          <span>Remove</span>
                        </button>
                      )}
                    </div>
                  </div>
                </div>

                <div>
                  <label htmlFor="onboard-name" className="block text-xs font-semibold text-[#171525] mb-1">
                    Full Name *
                  </label>
                  <div className="relative">
                    <User className="w-4 h-4 text-[#5A566E] absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                    <input
                      id="onboard-name"
                      type="text"
                      required
                      autoFocus
                      value={name}
                      onChange={(e) => setName(e.target.value)}
                      placeholder="e.g., Hiralal Kumar"
                      className="w-full rounded-lg border border-[#D4CCE8] bg-white pl-10 pr-4 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                    />
                  </div>
                </div>

                <div>
                  <label htmlFor="onboard-email" className="block text-xs font-semibold text-[#171525] mb-1">
                    Email Address *
                  </label>
                  <div className="relative">
                    <Mail className="w-4 h-4 text-[#5A566E] absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                    <input
                      id="onboard-email"
                      type="email"
                      required
                      value={email}
                      onChange={(e) => setEmail(e.target.value)}
                      placeholder="you@company.in"
                      className="w-full rounded-lg border border-[#D4CCE8] bg-white pl-10 pr-4 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                    />
                  </div>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-xs font-semibold text-[#171525] mb-1">Gender *</label>
                    <div className="grid grid-cols-3 gap-2">
                      {['Male', 'Female', 'Other'].map((g) => (
                        <button
                          key={g}
                          type="button"
                          onClick={() => setGender(g)}
                          className={`py-2.5 rounded-lg text-xs font-semibold border cursor-pointer transition-colors ${
                            gender === g
                              ? 'bg-[#673EE4] text-white border-[#673EE4]'
                              : 'bg-white text-[#171525] border-[#D4CCE8] hover:border-[#673EE4]'
                          }`}
                        >
                          {g}
                        </button>
                      ))}
                    </div>
                  </div>

                  <div>
                    <label htmlFor="onboard-state" className="block text-xs font-semibold text-[#171525] mb-1">
                      State *
                    </label>
                    <div className="relative">
                      <MapPin className="w-4 h-4 text-[#5A566E] absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none" />
                      <select
                        id="onboard-state"
                        value={state}
                        onChange={(e) => setState(e.target.value)}
                        className="w-full rounded-lg border border-[#D4CCE8] bg-white pl-9 pr-3 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                      >
                        {INDIAN_STATES.map((st) => (
                          <option key={st} value={st}>
                            {st}
                          </option>
                        ))}
                      </select>
                    </div>
                  </div>
                </div>

                {error && (
                  <p role="alert" className="text-xs font-semibold text-red-700 bg-red-50 border border-red-200 rounded-lg px-3.5 py-2.5">
                    {error}
                  </p>
                )}

                <button
                  type="submit"
                  disabled={loading}
                  className="btn-tactile w-full py-3.5 rounded-lg bg-[#673EE4] text-white hover:bg-[#4F2BC0] font-semibold text-sm shadow-sm flex items-center justify-center gap-2 disabled:opacity-60 cursor-pointer"
                >
                  {loading ? <Loader2 className="w-4 h-4 animate-spin" /> : null}
                  <span>{loading ? 'Saving Profile…' : 'Enter InstaTax.ai Homepage'}</span>
                </button>
              </form>
            )}

            <p className="text-xs text-[#5A566E] text-center mt-6 pt-5 border-t border-[#EAE6F3]">
              Protected under DPDPA 2023. Need help?{' '}
              <Link to="/quote" className="font-semibold text-[#673EE4] hover:underline">
                Contact Compliance Support
              </Link>
            </p>
            <div id="firebase-recaptcha-container" />
          </div>
        </div>
      </main>
    </div>
  );
}
