import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { CalendarCheck2, CheckCircle2, Headphones, Loader2, ShieldCheck } from 'lucide-react';
import { api } from '../lib/api';
import { COUNTRY_CODES, INDIAN_STATES } from '../data/fullServiceCatalog';

const TOPICS = [
  'Business Structure & Company Incorporation',
  'GST Registration, Notice & Return Advisory',
  'Trademark, Patent & Brand Protection',
  'Annual ROC, Tax Audit & Virtual CFO',
  'FSSAI, BIS, CDSCO & Import-Export Licenses',
  'NGO Section 8, 12A/80G & FCRA Compliance',
];

export default function ConsultationPage() {
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    countryCode: '+91',
    phone: '',
    state: 'Odisha',
    topic: TOPICS[0],
    notes: '',
  });
  const [submitting, setSubmitting] = useState(false);
  const [done, setDone] = useState(null);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const res = await api.submitQuote({
        serviceSlug: 'consultation',
        serviceTitle: `Expert Consultation: ${form.topic}`,
        estimatedFeeDisplay: 'Free First Discovery Call',
        fullName: form.fullName,
        email: form.email,
        phone: `${form.countryCode} ${form.phone}`.trim(),
        cityState: form.state,
        notes: form.notes,
        preferredChannel: 'call',
        createTrackableApp: true,
      });
      setDone(res.quote);
      setForm((f) => ({ ...f, fullName: '', email: '', phone: '', notes: '' }));
    } catch (err) {
      setError(err.message || 'Unable to book consultation right now.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="bg-[#FAF9FF] min-h-screen py-12 md:py-16">
      <div className="max-w-[1280px] mx-auto px-4 md:px-8 grid grid-cols-1 lg:grid-cols-12 gap-10 items-start">
        <div className="lg:col-span-6 space-y-6">
          <span className="inline-flex items-center gap-2 px-3.5 py-1.5 rounded-full bg-[#EEE9FF] text-[#4F2BC0] text-xs font-bold">
            <Headphones className="w-3.5 h-3.5" />
            <span>InstaTax.ai Advisory Desk</span>
          </span>
          <h1 className="text-3xl sm:text-5xl font-extrabold text-[#171525] tracking-tight leading-tight">
            Consult Qualified CAs, Company Secretaries &amp; Legal Experts
          </h1>
          <p className="text-base text-[#5A566E] leading-relaxed">
            Whether deciding between Private Limited vs LLP, responding to an MCA/GST notice, or planning multi-license market entry, speak directly with our specialists before committing any filing fee.
          </p>

          <div className="bg-white rounded-2xl border border-[#EAE6F3] p-6 space-y-4">
            <h2 className="text-base font-bold text-[#171525] flex items-center gap-2">
              <CalendarCheck2 className="w-4 h-4 text-[#673EE4]" />
              <span>What Your Consultation Covers</span>
            </h2>
            <ul className="space-y-3 text-sm text-[#5A566E]">
              {[
                'Entity comparison tailored to ownership, FDI rules & fundraising plans',
                'Clear itemized estimate showing professional fee vs statutory stamp duty',
                'Customized document checklist for directors, NRIs, or corporate entities',
                'Same-day callback slot between Mon–Sat, 10 AM – 6 PM IST',
              ].map((line) => (
                <li key={line} className="flex items-start gap-2.5">
                  <CheckCircle2 className="w-4 h-4 text-[#16A36A] shrink-0 mt-0.5" />
                  <span>{line}</span>
                </li>
              ))}
            </ul>
          </div>

          <div className="flex items-center gap-3 text-xs text-[#5A566E]">
            <ShieldCheck className="w-4 h-4 text-[#673EE4]" />
            <span>Confidential NDA-backed review compliant with DPDPA 2023 guidelines.</span>
          </div>
        </div>

        <div className="lg:col-span-6 bg-white rounded-2xl border border-[#EAE6F3] p-6 md:p-8 shadow-sm">
          <h2 className="text-2xl font-bold text-[#171525]">Schedule Your Expert Call</h2>
          <p className="text-xs text-[#5A566E] mt-1 mb-6">
            Select your topic and preferred state — a specialist coordinator will reach out promptly.
          </p>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="block text-xs font-semibold text-[#171525] mb-1">Consultation Topic *</label>
              <select
                value={form.topic}
                onChange={(e) => setForm((f) => ({ ...f, topic: e.target.value }))}
                className="w-full rounded-lg border border-[#D4CCE8] bg-white px-3.5 py-2.5 text-sm text-[#171525]"
              >
                {TOPICS.map((t) => (
                  <option key={t} value={t}>{t}</option>
                ))}
              </select>
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-semibold text-[#171525] mb-1">Full Name *</label>
                <input
                  type="text"
                  required
                  value={form.fullName}
                  onChange={(e) => setForm((f) => ({ ...f, fullName: e.target.value }))}
                  placeholder="Enter your name"
                  className="w-full rounded-lg border border-[#D4CCE8] bg-white px-3.5 py-2.5 text-sm text-[#171525]"
                />
              </div>
              <div>
                <label className="block text-xs font-semibold text-[#171525] mb-1">Email *</label>
                <input
                  type="email"
                  required
                  value={form.email}
                  onChange={(e) => setForm((f) => ({ ...f, email: e.target.value }))}
                  placeholder="founder@company.in"
                  className="w-full rounded-lg border border-[#D4CCE8] bg-white px-3.5 py-2.5 text-sm text-[#171525]"
                />
              </div>
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-semibold text-[#171525] mb-1">Mobile / WhatsApp *</label>
                <div className="flex gap-2">
                  <select
                    aria-label="Country code"
                    value={form.countryCode}
                    onChange={(e) => setForm((f) => ({ ...f, countryCode: e.target.value }))}
                    className="w-24 rounded-lg border border-[#D4CCE8] bg-white px-2 py-2.5 text-xs text-[#171525]"
                  >
                    {COUNTRY_CODES.map((c) => (
                      <option key={c.code} value={c.code}>{c.code}</option>
                    ))}
                  </select>
                  <input
                    type="tel"
                    required
                    value={form.phone}
                    onChange={(e) => setForm((f) => ({ ...f, phone: e.target.value }))}
                    placeholder="98XXX XXXXX"
                    className="flex-1 min-w-0 rounded-lg border border-[#D4CCE8] bg-white px-3 py-2.5 text-sm text-[#171525]"
                  />
                </div>
              </div>
              <div>
                <label className="block text-xs font-semibold text-[#171525] mb-1">State / UT</label>
                <select
                  value={form.state}
                  onChange={(e) => setForm((f) => ({ ...f, state: e.target.value }))}
                  className="w-full rounded-lg border border-[#D4CCE8] bg-white px-3.5 py-2.5 text-sm text-[#171525]"
                >
                  {INDIAN_STATES.map((s) => (
                    <option key={s} value={s}>{s}</option>
                  ))}
                </select>
              </div>
            </div>
            <div>
              <label className="block text-xs font-semibold text-[#171525] mb-1">Brief Query (Optional)</label>
              <textarea
                rows={3}
                value={form.notes}
                onChange={(e) => setForm((f) => ({ ...f, notes: e.target.value }))}
                placeholder="Share questions about founders, capital, notices, or license scope..."
                className="w-full rounded-lg border border-[#D4CCE8] bg-white px-3.5 py-2.5 text-sm text-[#171525]"
              />
            </div>

            {error && <p role="alert" className="text-xs text-red-700 font-semibold">{error}</p>}

            <button
              type="submit"
              disabled={submitting}
              className="btn-tactile w-full py-3 rounded-lg bg-[#673EE4] hover:bg-[#4F2BC0] text-white font-semibold text-sm flex items-center justify-center gap-2 cursor-pointer"
            >
              {submitting ? <Loader2 className="w-4 h-4 animate-spin" /> : null}
              <span>Book Free Expert Consultation</span>
            </button>

            {done && (
              <div className="p-3.5 rounded-lg bg-[#DCFCE7] border border-[#16A36A] text-xs font-semibold text-[#171525]">
                Consultation booked! Ref: {done.referenceId}.{' '}
                {done.linkedApplicationRef && (
                  <Link to={`/dashboard?ref=${encodeURIComponent(done.linkedApplicationRef)}`} className="text-[#4F2BC0] underline">
                    Track Status
                  </Link>
                )}
              </div>
            )}
          </form>
        </div>
      </div>
    </div>
  );
}
