import React, { useEffect, useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { X, CheckCircle2, Loader2 } from 'lucide-react';
import { Link } from 'react-router-dom';
import { useApp } from '../../context/AppContext';
import { api } from '../../lib/api';

export default function QuoteModal() {
  const { user, quoteModalOpen, quotePreselect, closeQuoteModal, services, servicesStatus } = useApp();
  const [selectedSlug, setSelectedSlug] = useState('private-limited-company');
  const [fullName, setFullName] = useState('');
  const [phone, setPhone] = useState('');
  const [email, setEmail] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [result, setResult] = useState(null);

  useEffect(() => {
    const match = services.find((service) =>
      service.slug === quotePreselect || service.shortTitle === quotePreselect || service.title === quotePreselect
    );
    setSelectedSlug(match?.slug || services[0]?.slug || '');
    if (user) {
      setFullName((prev) => prev || user.name || '');
      setPhone((prev) => prev || user.phone || '');
      setEmail((prev) => prev || user.email || '');
    }
    setResult(null);
    setError('');
  }, [quotePreselect, quoteModalOpen, services, user]);

  useEffect(() => {
    if (!quoteModalOpen) return undefined;
    const onKeyDown = (e) => {
      if (e.key === 'Escape') closeQuoteModal();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [quoteModalOpen, closeQuoteModal]);

  const currentOpt = services.find((service) => service.slug === selectedSlug);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!currentOpt) return;
    setSubmitting(true);
    setError('');
    try {
      const res = await api.submitQuote({
        serviceSlug: currentOpt.slug,
        serviceTitle: currentOpt.shortTitle,
        estimatedFeeDisplay: currentOpt.startingFeeDisplay,
        fullName,
        phone,
        email,
        preferredChannel: 'phone',
        createTrackableApp: true,
      });
      setResult(res.quote);
      setFullName('');
      setPhone('');
      setEmail('');
    } catch (err) {
      setError(err.message || 'Unable to submit request.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <AnimatePresence>
      {quoteModalOpen && (
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          exit={{ opacity: 0 }}
          transition={{ duration: 0.16 }}
          className="fixed inset-0 z-50 bg-black/70 flex items-end sm:items-center justify-center p-0 sm:p-4"
          onClick={closeQuoteModal}
        >
          <motion.div
            initial={{ opacity: 0, scale: 0.96, y: 16 }}
            animate={{ opacity: 1, scale: 1, y: 0 }}
            exit={{ opacity: 0, scale: 0.97, y: 12 }}
            transition={{ duration: 0.2, ease: [0.23, 1, 0.32, 1] }}
            onClick={(e) => e.stopPropagation()}
            className="bg-white rounded-t-2xl sm:rounded-2xl border border-[#EAE6F3] shadow-2xl max-w-md w-full max-h-[92dvh] overflow-y-auto overscroll-contain p-5 sm:p-7 relative"
            role="dialog"
            aria-modal="true"
            aria-labelledby="quote-modal-heading"
          >
            <button
              type="button"
              onClick={closeQuoteModal}
              aria-label="Close quote modal"
              className="btn-tactile absolute right-4 top-4 w-9 h-9 rounded-full bg-[#F7F5FF] text-[#171525] hover:bg-[#EEE9FF] flex items-center justify-center"
            >
              <X className="w-4 h-4" />
            </button>

            <span className="inline-flex items-center px-3 py-1 rounded-full bg-[#EEE9FF] text-[#4F2BC0] text-xs font-semibold">
              Free Expert Advisory
            </span>
            <h3 id="quote-modal-heading" className="text-2xl font-bold text-[#171525] mt-2">
              Get a Free Quote
            </h3>
            <p className="text-sm text-[#5A566E] mt-1 mb-5">
              Share your details and our compliance specialist will call you back with a complete fee breakup.
            </p>

            {result ? (
              <div className="p-4 rounded-xl bg-[#DCFCE7] border border-[#16A36A] text-[#171525] flex flex-col gap-3">
                <div className="flex items-start gap-2.5">
                  <CheckCircle2 className="w-5 h-5 text-[#16A36A] shrink-0 mt-0.5" />
                  <div>
                    <p className="font-semibold text-sm text-[#171525]">
                      Quote Request Confirmed!
                    </p>
                    <p className="text-xs text-[#171525]/80 mt-0.5 font-mono">
                      Quote ID: {result.referenceId}
                    </p>
                    {result.linkedApplicationRef && (
                      <p className="text-xs text-[#171525]/80 mt-0.5 font-mono">
                        Tracking ID: {result.linkedApplicationRef}
                      </p>
                    )}
                  </div>
                </div>
                {result.linkedApplicationRef && (
                  <Link
                    to={`/dashboard?ref=${encodeURIComponent(result.linkedApplicationRef)}`}
                    onClick={closeQuoteModal}
                    className="btn-tactile w-full inline-flex items-center justify-center gap-2 py-2.5 rounded-lg bg-[#171525] text-white text-sm font-semibold hover:bg-black"
                  >
                    <span>Track in Client Portal</span>
                  </Link>
                )}
              </div>
            ) : (
              <form onSubmit={handleSubmit} className="flex flex-col gap-4">
                <div>
                  <label htmlFor="qm-service" className="block text-xs font-semibold text-[#171525] mb-1.5">
                    Service Interested In
                  </label>
                  <select
                    id="qm-service"
                    value={selectedSlug}
                    onChange={(e) => setSelectedSlug(e.target.value)}
                    className="w-full rounded-lg border border-[#D4CCE8] px-3.5 py-2.5 text-sm text-[#171525] bg-white focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                  >
                    {!services.length && <option value="">{servicesStatus === 'loading' ? 'Loading services…' : 'Services unavailable'}</option>}
                    {services.map((opt) => (
                      <option key={opt.slug} value={opt.slug}>
                        {opt.shortTitle} ({opt.startingFeeDisplay})
                      </option>
                    ))}
                  </select>
                </div>

                <div>
                  <label htmlFor="qm-name" className="block text-xs font-semibold text-[#171525] mb-1.5">
                    Full Name *
                  </label>
                  <input
                    id="qm-name"
                    type="text"
                    required
                    value={fullName}
                    onChange={(e) => setFullName(e.target.value)}
                    placeholder="e.g., Aarav Sharma"
                    className="w-full rounded-lg border border-[#D4CCE8] px-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                  />
                </div>

                <div>
                  <label htmlFor="qm-phone" className="block text-xs font-semibold text-[#171525] mb-1.5">
                    Phone / WhatsApp Number *
                  </label>
                  <input
                    id="qm-phone"
                    type="tel"
                    required
                    value={phone}
                    onChange={(e) => setPhone(e.target.value)}
                    placeholder="+91 98XXX XXXXX"
                    className="w-full rounded-lg border border-[#D4CCE8] px-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                  />
                </div>

                <div>
                  <label htmlFor="qm-email" className="block text-xs font-semibold text-[#171525] mb-1.5">
                    Work Email (optional)
                  </label>
                  <input
                    id="qm-email"
                    type="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="you@company.in"
                    className="w-full rounded-lg border border-[#D4CCE8] px-3.5 py-2.5 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
                  />
                </div>

                {error && <p className="text-xs font-medium text-red-600">{error}</p>}

                <button
                  type="submit"
                  disabled={submitting || !currentOpt}
                  className="btn-tactile w-full py-3 rounded-lg bg-[#673EE4] text-white hover:bg-[#4F2BC0] font-semibold text-sm flex items-center justify-center gap-2 disabled:opacity-60"
                >
                  {submitting ? (
                    <>
                      <Loader2 className="w-4 h-4 animate-spin" />
                      <span>Submitting...</span>
                    </>
                  ) : (
                    <>
                      <span>Request Free Consultation</span>
                    </>
                  )}
                </button>
              </form>
            )}
          </motion.div>
        </motion.div>
      )}
    </AnimatePresence>
  );
}
