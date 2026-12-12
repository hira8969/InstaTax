import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { Loader2 } from 'lucide-react';
import { useApp } from '../../context/AppContext';
import { api } from '../../lib/api';

export default function CallbackForm() {
  const { services, servicesStatus } = useApp();
  const [consultForm, setConsultForm] = useState({
    fullName: '',
    email: '',
    phone: '',
    serviceSlug: 'private-limited-company',
  });
  const [consultStatus, setConsultStatus] = useState({ loading: false, ref: '', error: '' });

  const handleConsultSubmit = async (e) => {
    e.preventDefault();
    setConsultStatus({ loading: true, ref: '', error: '' });
    try {
      const res = await api.submitQuote({
        ...consultForm,
        preferredChannel: 'phone',
        createTrackableApp: true,
      });
      setConsultStatus({
        loading: false,
        ref: res.quote.linkedApplicationRef || res.quote.referenceId,
        error: '',
      });
      setConsultForm((f) => ({ ...f, fullName: '', email: '', phone: '' }));
    } catch (err) {
      setConsultStatus({ loading: false, ref: '', error: err.message });
    }
  };

  return (
    <form onSubmit={handleConsultSubmit} className="mt-5 flex flex-col gap-4">
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div>
          <label htmlFor="consult-name" className="block text-xs font-semibold text-[#171525] mb-1">
            Full Name *
          </label>
          <input
            id="consult-name"
            name="consult-name"
            type="text"
            required
            value={consultForm.fullName}
            onChange={(e) => setConsultForm((f) => ({ ...f, fullName: e.target.value }))}
            placeholder="e.g., Aarav Sharma"
            className="w-full rounded-lg border border-slate-300 px-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
          />
        </div>
        <div>
          <label htmlFor="consult-phone" className="block text-xs font-semibold text-[#171525] mb-1">
            Phone / WhatsApp *
          </label>
          <input
            id="consult-phone"
            name="consult-phone"
            type="tel"
            required
            value={consultForm.phone}
            onChange={(e) => setConsultForm((f) => ({ ...f, phone: e.target.value }))}
            placeholder="+91 90906 07089"
            className="w-full rounded-lg border border-slate-300 px-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
          />
        </div>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div>
          <label htmlFor="consult-email" className="block text-xs font-semibold text-[#171525] mb-1">
            Email Address
          </label>
          <input
            id="consult-email"
            name="consult-email"
            type="email"
            value={consultForm.email}
            onChange={(e) => setConsultForm((f) => ({ ...f, email: e.target.value }))}
            placeholder="you@company.in"
            className="w-full rounded-lg border border-slate-300 px-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
          />
        </div>
        <div>
          <label htmlFor="consult-service" className="block text-xs font-semibold text-[#171525] mb-1">
            Service Required
          </label>
          <select
            id="consult-service"
            name="consult-service"
            value={consultForm.serviceSlug}
            onChange={(e) => setConsultForm((f) => ({ ...f, serviceSlug: e.target.value }))}
            className="w-full rounded-lg border border-slate-300 px-3.5 py-2.5 text-sm text-[#171525] bg-white focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
          >
            {!services.length && <option value="">{servicesStatus === 'loading' ? 'Loading services…' : 'Services unavailable'}</option>}
            {services.map((s) => (
              <option key={s.slug} value={s.slug}>
                {s.shortTitle} ({s.startingFeeDisplay})
              </option>
            ))}
          </select>
        </div>
      </div>

      <button
        type="submit"
        disabled={consultStatus.loading || !services.length}
        className="btn-tactile w-full py-3 rounded-lg bg-[#673EE4] text-white hover:bg-[#4F2BC0] font-semibold text-sm flex items-center justify-center gap-2 disabled:opacity-60"
      >
        {consultStatus.loading ? (
          <>
            <Loader2 className="w-4 h-4 animate-spin" />
            <span>Submitting...</span>
          </>
        ) : (
          <span>Request Free Consultation</span>
        )}
      </button>

      {consultStatus.error && (
        <p role="alert" className="text-xs font-semibold text-red-600">{consultStatus.error}</p>
      )}

      {consultStatus.ref && (
        <div className="p-3 rounded-lg bg-[#DCFCE7] border border-[#16A36A] text-xs font-semibold text-[#171525] flex items-center justify-between gap-2">
          <span>Confirmed! Tracking ID: {consultStatus.ref}</span>
          <Link
            to={`/dashboard?ref=${encodeURIComponent(consultStatus.ref)}`}
            className="text-[#4F2BC0] underline"
          >
            Open Tracker →
          </Link>
        </div>
      )}
    </form>
  );
}
