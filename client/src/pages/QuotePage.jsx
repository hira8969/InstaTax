import React, { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { CheckCircle2, Loader2, Lock } from 'lucide-react';
import { useApp } from '../context/AppContext';
import { api } from '../lib/api';
import BrandLogo from '../components/ui/BrandLogo';

export default function QuotePage() {
  const { services } = useApp();
  const [searchParams] = useSearchParams();
  const queryService = searchParams.get('service');
  const queryTopic = searchParams.get('topic');

  const [selectedSlug, setSelectedSlug] = useState(queryService || 'private-limited-company');
  const [fullName, setFullName] = useState('');
  const [phone, setPhone] = useState('');
  const [email, setEmail] = useState('');
  const [cityState, setCityState] = useState('');
  const [channel, setChannel] = useState('phone');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [confirmedQuote, setConfirmedQuote] = useState(null);

  const selectedService =
    services.find((s) => s.slug === selectedSlug) ||
    services[0] || {
      slug: 'private-limited-company',
      shortTitle: 'Private Limited Company Registration',
      startingFeeDisplay: '₹6,499*',
    };

  useEffect(() => {
    if (queryService && services.some((s) => s.slug === queryService)) {
      setSelectedSlug(queryService);
    } else if (services.length > 0) {
      setSelectedSlug((current) => services.some((s) => s.slug === current) ? current : services[0].slug);
    }
  }, [services, queryService]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError('');
    try {
      const res = await api.submitQuote({
        serviceSlug: selectedService.slug,
        serviceTitle: selectedService.shortTitle,
        estimatedFeeDisplay: selectedService.startingFeeDisplay,
        fullName,
        phone,
        email,
        cityState,
        preferredChannel: channel,
        createTrackableApp: true,
      });
      setConfirmedQuote(res.quote);
    } catch (err) {
      setError(err.message || 'Unable to submit quote request.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="min-h-screen bg-black text-[#171525] flex flex-col justify-between">
      {/* Focused Task Header */}
      <header className="bg-black border-b border-[#171525]">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8 h-16 sm:h-20 flex items-center justify-between gap-3">
          <div className="flex items-center gap-3 sm:gap-6">
            <BrandLogo variant="white-on-dark" size="sm" />
            <Link
              to="/"
              className="inline-flex items-center gap-1.5 text-white/85 hover:text-[#C4B5FD] transition-colors text-xs sm:text-sm font-semibold"
            >
              <span>← Home</span>
            </Link>
          </div>
          <div className="flex items-center gap-1.5">
            <Lock className="w-3.5 h-3.5 sm:w-4 sm:h-4 text-[#9F85F7] shrink-0" />
            <span className="text-[11px] sm:text-xs font-semibold text-[#EEE9FF]">
              Confidential
            </span>
          </div>
        </div>
      </header>

      {/* Main Split Consultation Card */}
      <main className="py-5 sm:py-10 md:py-14 px-4 md:px-8 flex-1 flex items-start sm:items-center justify-center">
        <div className="max-w-5xl w-full bg-white rounded-2xl border border-[#EAE6F3] shadow-2xl overflow-hidden grid grid-cols-1 lg:grid-cols-12">
          {/* Left: Dark Expert Trust Panel (Desktop only so mobile stays concise) */}
          <div className="hidden lg:flex lg:col-span-5 bg-[#171525] text-white p-8 flex-col justify-between gap-8">
            <div className="flex flex-col gap-4">
              <span className="inline-flex items-center px-3 py-1 rounded-full bg-black text-[#C4B5FD] text-xs font-semibold w-fit border border-[#673EE4]/40">
                Free Expert Advisory
              </span>
              <h1 className="text-2xl font-bold text-white leading-snug">
                Get Your Personalized Quote &amp; Document Checklist
              </h1>
              <p className="text-sm text-[#EEE9FF]/85 leading-relaxed">
                Speak with a qualified InstaTax compliance advisor to confirm the right business structure, estimated government fees, and timelines.
              </p>

              {/* Live Selected Service Estimate */}
              <div className="mt-2 p-5 rounded-xl bg-black/90 border border-white/15 flex flex-col gap-2">
                <p className="text-xs font-semibold text-[#C4B5FD]">
                  {queryTopic ? `Topic: ${queryTopic}` : 'Selected Service Estimate'}
                </p>
                <p className="text-base font-bold text-white">{selectedService.shortTitle}</p>
                <div className="flex items-baseline justify-between pt-2.5 border-t border-white/15">
                  <span className="text-sm text-[#EEE9FF]/80">Quote Format</span>
                  <span className="text-base font-bold text-[#9F85F7]">
                    Custom Itemized Estimate
                  </span>
                </div>
                <p className="font-mono text-[11px] text-[#EEE9FF]/70">
                  Shared clearly after reviewing your entity details &amp; state scope.
                </p>
              </div>
            </div>

            {/* Consultant Profile */}
            <div className="relative z-10 flex items-center gap-3.5 pt-5 border-t border-white/15">
              <img
                src="/images/support_consultant.jpg"
                alt="InstaTax compliance advisor"
                className="w-14 h-14 rounded-full object-cover object-top border-2 border-[#673EE4] shrink-0"
              />
              <div>
                <p className="text-base font-bold text-white">Dedicated Advisor Desk</p>
                <p className="text-xs text-[#EEE9FF]/80">Mon – Sat • 10:00 AM – 6:00 PM IST</p>
              </div>
            </div>
          </div>

          {/* Right: Form */}
          <div className="lg:col-span-7 p-5 sm:p-8 md:p-10 flex flex-col justify-between gap-5">
            <div>
              <span className="lg:hidden inline-flex items-center px-2.5 py-1 rounded-full bg-[#EEE9FF] text-[#4F2BC0] text-[11px] font-bold mb-2">
                Free CA / CS Callback &amp; Itemized Quote
              </span>
              <h2 className="text-xl sm:text-2xl font-bold text-[#171525]">Share Your Requirement</h2>
              <p className="text-xs sm:text-sm text-[#5A566E] mt-1 mb-4 sm:mb-6">
                Fill in the details below and choose your preferred callback mode.
              </p>

              <form onSubmit={handleSubmit} className="flex flex-col gap-4">
                <div>
                  <label htmlFor="q-service" className="block text-xs font-semibold text-[#171525] mb-1">
                    Select Service *
                  </label>
                  <select
                    id="q-service"
                    value={selectedSlug}
                    onChange={(e) => setSelectedSlug(e.target.value)}
                    className="w-full rounded-lg border border-[#D4CCE8] px-3.5 py-2.5 text-sm text-[#171525] bg-white focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                  >
                    {services.map((s) => (
                      <option key={s.slug} value={s.slug}>
                        {s.shortTitle}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <div>
                    <label htmlFor="q-name" className="block text-xs font-semibold text-[#171525] mb-1">
                      Full Name *
                    </label>
                    <input
                      id="q-name"
                      type="text"
                      required
                      value={fullName}
                      onChange={(e) => setFullName(e.target.value)}
                      placeholder="e.g., Aarav Sharma"
                      className="w-full rounded-lg border border-[#D4CCE8] px-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                    />
                  </div>
                  <div>
                    <label htmlFor="q-phone" className="block text-xs font-semibold text-[#171525] mb-1">
                      Phone / WhatsApp *
                    </label>
                    <input
                      id="q-phone"
                      type="tel"
                      required
                      value={phone}
                      onChange={(e) => setPhone(e.target.value)}
                      placeholder="+91 98XXX XXXXX"
                      className="w-full rounded-lg border border-[#D4CCE8] px-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                    />
                  </div>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <div>
                    <label htmlFor="q-email" className="block text-xs font-semibold text-[#171525] mb-1">
                      Email Address *
                    </label>
                    <input
                      id="q-email"
                      type="email"
                      required
                      value={email}
                      onChange={(e) => setEmail(e.target.value)}
                      placeholder="you@company.in"
                      className="w-full rounded-lg border border-[#D4CCE8] px-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                    />
                  </div>
                  <div>
                    <label htmlFor="q-city" className="block text-xs font-semibold text-[#171525] mb-1">
                      City / State
                    </label>
                    <input
                      id="q-city"
                      type="text"
                      value={cityState}
                      onChange={(e) => setCityState(e.target.value)}
                      placeholder="e.g., Bengaluru, Karnataka"
                      className="w-full rounded-lg border border-[#D4CCE8] px-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                    />
                  </div>
                </div>

                <div>
                  <span className="block text-xs font-semibold text-[#171525] mb-1.5">
                    Preferred Consultation Channel
                  </span>
                  <div className="grid grid-cols-3 gap-2.5">
                    {[
                      { id: 'phone', label: 'Phone Call' },
                      { id: 'whatsapp', label: 'WhatsApp' },
                      { id: 'video', label: 'Video Meet' },
                    ].map((c) => (
                      <label
                        key={c.id}
                        className={`flex items-center justify-center p-2.5 rounded-lg border cursor-pointer text-xs font-semibold transition-colors ${
                          channel === c.id
                            ? 'bg-[#EEE9FF] border-[#673EE4] text-[#4F2BC0]'
                            : 'border-[#D4CCE8] text-[#171525] hover:bg-[#F7F5FF]'
                        }`}
                      >
                        <input
                          type="radio"
                          name="channel"
                          checked={channel === c.id}
                          onChange={() => setChannel(c.id)}
                          className="sr-only"
                        />
                        <span>{c.label}</span>
                      </label>
                    ))}
                  </div>
                </div>

                {error && <p className="text-xs font-semibold text-red-600">{error}</p>}

                <button
                  type="submit"
                  disabled={submitting}
                  className="btn-tactile mt-1 w-full py-3.5 rounded-lg bg-[#673EE4] text-white hover:bg-[#4F2BC0] font-semibold text-sm shadow-sm flex items-center justify-center gap-2 disabled:opacity-60"
                >
                  {submitting ? (
                    <>
                      <Loader2 className="w-4 h-4 animate-spin" />
                      <span>Booking Consultation...</span>
                    </>
                  ) : (
                    <>
                      <span>Get Instant Quote &amp; Book Call</span>
                    </>
                  )}
                </button>

                {confirmedQuote && (
                  <div className="p-4 rounded-xl bg-[#DCFCE7] border border-[#16A36A] text-[#171525] flex flex-col gap-2">
                    <div className="flex items-start gap-2.5">
                      <CheckCircle2 className="w-5 h-5 text-[#16A36A] shrink-0 mt-0.5" />
                      <div className="text-xs">
                        <p className="font-bold">
                          Request confirmed! Quote ID: {confirmedQuote.referenceId}
                        </p>
                        {confirmedQuote.linkedApplicationRef && (
                          <p className="mt-0.5 font-mono">
                            Application Tracking ID: {confirmedQuote.linkedApplicationRef}
                          </p>
                        )}
                      </div>
                    </div>
                    {confirmedQuote.linkedApplicationRef && (
                      <Link
                        to={`/dashboard?ref=${encodeURIComponent(confirmedQuote.linkedApplicationRef)}`}
                        className="inline-flex items-center gap-1 text-xs font-bold text-[#4F2BC0] hover:underline ml-7"
                      >
                        <span>Track Status in Client Portal</span>
                      </Link>
                    )}
                  </div>
                )}
              </form>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
}

