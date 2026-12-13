import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  ArrowLeft,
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
  User,
} from 'lucide-react';
import { useApp } from '../context/AppContext';
import { api } from '../lib/api';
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
  const [resendCooldown, setResendCooldown] = useState(0);

  // First-time user basic profile fields
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [gender, setGender] = useState('Male');
  const [state, setState] = useState('Odisha');

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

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

  const handleSendOtp = async (e) => {
    if (e) e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const res = await api.sendOtp(phone, countryCode);
      setNormalizedPhone(res.phone || phone);
      setDemoOtpBanner(res.demoOtp || '');
      setStep('otp');
      setResendCooldown(30);
    } catch (err) {
      setError(err.message || 'Unable to send OTP. Please verify your mobile number.');
    } finally {
      setLoading(false);
    }
  };

  const handleVerifyOtp = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const res = await api.verifyOtp(normalizedPhone || phone, otp);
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
      setError('Unexpected verification response. Please try again.');
    } catch (err) {
      setError(err.message || 'Invalid or expired OTP. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const handleCompleteOnboarding = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const res = await api.completeOtpProfile({
        onboardingToken,
        name,
        email,
        gender,
        state,
      });
      loginSuccess(res.token, res.user);
      navigate('/', { replace: true });
    } catch (err) {
      setError(err.message || 'Could not complete your profile. Please check all fields.');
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
            <span>Mobile OTP Verified Portal</span>
          </div>
        </div>
      </header>

      {/* Main Split Mobile OTP Entry Card */}
      <main className="flex-1 flex items-center justify-center px-4 md:px-8 py-10 md:py-16">
        <div className="max-w-5xl w-full bg-white rounded-2xl border border-[#EAE6F3] shadow-xl overflow-hidden grid grid-cols-1 lg:grid-cols-12">
          {/* Left Panel */}
          <div className="lg:col-span-5 bg-[#171525] text-white p-8 md:p-10 flex flex-col justify-between gap-8">
            <div className="flex flex-col gap-6">
              <BrandLogo variant="white-on-dark" size="sm" />

              <div>
                <span className="inline-flex items-center px-3 py-1 rounded-full bg-black text-[#C4B5FD] text-xs font-semibold border border-[#673EE4]/40">
                  Client Access · Passwordless OTP
                </span>
                <h1 className="text-2xl md:text-3xl font-bold text-white leading-snug mt-3">
                  Enter Instantly with Your Mobile Number
                </h1>
                <p className="text-sm text-[#EEE9FF]/80 mt-2 leading-relaxed">
                  No password to remember. Sign in securely via 6-digit OTP to manage incorporations, GST returns, and purchased services.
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
          <div className="lg:col-span-7 p-8 md:p-12 flex flex-col justify-center">
            {/* Step Progress Dots */}
            <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-[#673EE4] mb-4">
              <span className={`px-2.5 py-1 rounded-full ${step === 'phone' ? 'bg-[#673EE4] text-white' : 'bg-[#EEE9FF] text-[#4F2BC0]'}`}>
                1. Mobile
              </span>
              <span className="text-[#D4CCE8]">→</span>
              <span className={`px-2.5 py-1 rounded-full ${step === 'otp' ? 'bg-[#673EE4] text-white' : 'bg-[#EEE9FF] text-[#4F2BC0]'}`}>
                2. Verify OTP
              </span>
              {step === 'onboarding' && (
                <>
                  <span className="text-[#D4CCE8]">→</span>
                  <span className="px-2.5 py-1 rounded-full bg-[#673EE4] text-white">
                    3. Basic Details
                  </span>
                </>
              )}
            </div>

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
                      className="w-28 rounded-lg border border-[#D4CCE8] bg-white px-2.5 py-3 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                    >
                      {COUNTRY_CODES.map((c) => (
                        <option key={c.code} value={c.code}>
                          {c.code}
                        </option>
                      ))}
                    </select>
                    <div className="relative flex-1">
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
          </div>
        </div>
      </main>
    </div>
  );
}
