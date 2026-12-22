import React, { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import {
  Calendar,
  Check,
  CheckCircle2,
  Clock,
  FileText,
  Loader2,
  MessageCircle,
  Phone,
  Plus,
  Search,
  Upload,
} from 'lucide-react';
import { api } from '../lib/api';
import { useApp } from '../context/AppContext';

export default function DashboardPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const { openQuoteModal, user } = useApp();

  const initialRef = searchParams.get('ref') || 'ITX-2026-8492';
  const [lookupInput, setLookupInput] = useState(initialRef);
  const [applications, setApplications] = useState([]);
  const [activeApp, setActiveApp] = useState(null);
  const [loading, setLoading] = useState(true);
  const [lookupError, setLookupError] = useState('');
  const [uploadingId, setUploadingId] = useState('');

  const loadAllAndTrack = async (refToLoad) => {
    setLoading(true);
    setLookupError('');
    try {
      const [listRes, trackRes] = await Promise.all([
        api.getApplications(),
        api.trackApplication(refToLoad),
      ]);
      setApplications(listRes.applications || []);
      setActiveApp(trackRes.application);
    } catch (err) {
      setLookupError(err.message || 'Application not found');
      try {
        const listRes = await api.getApplications();
        setApplications(listRes.applications || []);
      } catch {
        // ignore
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    const ref = searchParams.get('ref') || 'ITX-2026-8492';
    setLookupInput(ref);
    loadAllAndTrack(ref);
  }, [searchParams]);

  const handleTrackSubmit = (e) => {
    e.preventDefault();
    if (!lookupInput.trim()) return;
    setSearchParams({ ref: lookupInput.trim().toUpperCase() });
  };

  const handleUploadDocument = async (doc, file) => {
    if (!activeApp) return;
    setUploadingId(doc._id);
    try {
      const fileName = file?.name || `${doc.docKey || 'document'}_signed.pdf`;
      const res = await api.uploadApplicationDocument(activeApp.referenceId, doc._id, fileName);
      setActiveApp(res.application);
      setApplications((prev) =>
        prev.map((a) => (a.referenceId === res.application.referenceId ? res.application : a))
      );
    } catch (err) {
      setLookupError(err.message);
    } finally {
      setUploadingId('');
    }
  };

  const activeCount = applications.filter((a) => a.status !== 'Completed').length;
  const completedCount = applications.filter((a) => a.status === 'Completed').length;
  const pendingDocsCount = activeApp
    ? activeApp.documents.filter((d) => d.status === 'pending_upload').length
    : 0;

  return (
    <div className="min-h-screen bg-[#F7F5FF]">
      <div className="max-w-[1440px] mx-auto px-4 md:px-8 py-5 sm:py-8 flex flex-col gap-6 sm:gap-8">
        {/* Track Application Lookup Bar */}
        <section className="bg-[#171525] text-white rounded-2xl p-5 sm:p-6 md:p-8 flex flex-col lg:flex-row items-start lg:items-center justify-between gap-5 sm:gap-6 shadow-md">
          <div className="flex items-center gap-4">
            <img
              src={user?.avatarUrl || '/images/avatar_1.jpg'}
              alt={user ? user.name : 'Client profile'}
              className="hidden sm:block w-14 h-14 rounded-full object-cover border-2 border-[#673EE4] shrink-0"
            />
            <div>
              <div className="flex flex-wrap items-center gap-2.5">
                <h1 className="text-2xl md:text-3xl font-bold text-white">
                  Track Your Application Status
                </h1>
                {user ? (
                  <Link
                    to="/profile"
                    className="inline-flex px-3 py-1 rounded-full bg-[#673EE4]/35 hover:bg-[#673EE4] border border-[#673EE4] text-[#EEE9FF] text-xs font-semibold transition-colors"
                  >
                    {user.name} · View Profile &amp; Purchases
                  </Link>
                ) : (
                  <span className="hidden sm:inline-flex px-3 py-0.5 rounded-full bg-[#673EE4]/25 border border-[#673EE4] text-[#EEE9FF] text-xs font-semibold">
                    Client Portal
                  </span>
                )}
              </div>
              <p className="text-sm text-[#EEE9FF]/80 mt-1.5">
                Real-time milestone progress, pending document uploads, and compliance filings in one view.
              </p>
            </div>
          </div>

          <form onSubmit={handleTrackSubmit} className="w-full lg:w-auto flex flex-col sm:flex-row gap-2.5">
            <div className="relative">
              <Search className="w-4 h-4 text-[#5A566E] absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                id="application-ref-lookup"
                name="application-ref-lookup"
                type="text"
                value={lookupInput}
                onChange={(e) => setLookupInput(e.target.value)}
                aria-label="Application Reference ID"
                placeholder="ITX-2026-8492"
                className="w-full sm:w-64 rounded-lg bg-white text-[#171525] pl-10 pr-4 py-2.5 font-mono text-sm border border-[#EAE6F3] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
              />
            </div>
            <button
              type="submit"
              className="btn-tactile px-6 py-2.5 rounded-lg bg-[#673EE4] text-white hover:bg-[#4F2BC0] font-semibold text-sm shrink-0"
            >
              Track Status
            </button>
          </form>
        </section>

        {lookupError && (
          <div className="p-4 rounded-xl bg-red-50 border border-red-200 text-sm text-red-700 font-medium">
            {lookupError}
          </div>
        )}

        {/* Summary Metrics — Clean 2x2 Grid on Mobile */}
        <section className="grid grid-cols-2 lg:grid-cols-4 gap-3 sm:gap-5">
          <div className="bg-white rounded-xl border border-[#EAE6F3] p-3.5 sm:p-5 flex items-center gap-3 sm:gap-4 shadow-sm">
            <div className="w-10 h-10 sm:w-12 sm:h-12 rounded-xl bg-[#F7F5FF] text-[#171525] flex items-center justify-center shrink-0">
              <Clock className="w-5 h-5 sm:w-6 sm:h-6 text-[#673EE4]" />
            </div>
            <div className="min-w-0">
              <p className="text-[11px] sm:text-xs font-semibold text-[#5A566E] truncate">Active Filings</p>
              <p className="text-xl sm:text-2xl font-bold text-[#171525] tabular-nums">{activeCount}</p>
            </div>
          </div>

          <div className="bg-white rounded-xl border border-[#EAE6F3] p-3.5 sm:p-5 flex items-center gap-3 sm:gap-4 shadow-sm">
            <div className="w-10 h-10 sm:w-12 sm:h-12 rounded-xl bg-[#DCFCE7] text-[#16A36A] flex items-center justify-center shrink-0">
              <CheckCircle2 className="w-5 h-5 sm:w-6 sm:h-6" />
            </div>
            <div className="min-w-0">
              <p className="text-[11px] sm:text-xs font-semibold text-[#5A566E] truncate">Completed</p>
              <p className="text-xl sm:text-2xl font-bold text-[#171525] tabular-nums">{completedCount}</p>
            </div>
          </div>

          <div className="bg-white rounded-xl border border-[#EAE6F3] p-3.5 sm:p-5 flex items-center gap-3 sm:gap-4 shadow-sm">
            <div className="w-10 h-10 sm:w-12 sm:h-12 rounded-xl bg-[#EEE9FF] text-[#4F2BC0] flex items-center justify-center shrink-0">
              <Upload className="w-5 h-5 sm:w-6 sm:h-6" />
            </div>
            <div className="min-w-0">
              <p className="text-[11px] sm:text-xs font-semibold text-[#5A566E] truncate">Action Needed</p>
              <p className="text-xl sm:text-2xl font-bold text-[#4F2BC0] tabular-nums">
                {pendingDocsCount} {pendingDocsCount === 1 ? 'Doc' : 'Docs'}
              </p>
            </div>
          </div>

          <div className="bg-white rounded-xl border border-[#EAE6F3] p-3.5 sm:p-5 flex items-center gap-3 sm:gap-4 shadow-sm">
            <div className="w-10 h-10 sm:w-12 sm:h-12 rounded-xl bg-[#EEE9FF] text-[#171525] flex items-center justify-center shrink-0">
              <Calendar className="w-5 h-5 sm:w-6 sm:h-6 text-[#673EE4]" />
            </div>
            <div className="min-w-0">
              <p className="text-[11px] sm:text-xs font-semibold text-[#5A566E] truncate">Next Due</p>
              <p className="text-sm sm:text-xl font-bold text-[#171525] tabular-nums truncate">
                {activeApp?.nextComplianceDue || '20th GSTR-3B'}
              </p>
            </div>
          </div>
        </section>

        {loading && !activeApp ? (
          <div className="py-20 flex justify-center">
            <Loader2 className="w-8 h-8 animate-spin text-[#673EE4]" />
          </div>
        ) : (
          activeApp && (
            <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
              {/* Left 8 Cols: Milestone Stepper & Document Vault */}
              <div className="lg:col-span-8 flex flex-col gap-8">
                {/* Active Application Progress */}
                <section className="bg-white rounded-2xl border border-[#EAE6F3] p-5 sm:p-6 md:p-8 shadow-sm">
                  <div className="flex flex-wrap items-center justify-between gap-3 pb-4 sm:pb-5 border-b border-[#EAE6F3]">
                    <div>
                      <div className="flex flex-wrap items-center gap-2">
                        <h2 className="text-xl sm:text-2xl font-bold text-[#171525]">
                          {activeApp.serviceTitle}
                        </h2>
                        <span
                          className={`px-3 py-1 rounded-full text-xs font-semibold ${
                            activeApp.status === 'Completed'
                              ? 'bg-[#DCFCE7] text-[#16A36A]'
                              : 'bg-[#F7F5FF] text-[#4F2BC0] border border-[#D4CCE8]'
                          }`}
                        >
                          {activeApp.status}
                        </span>
                      </div>
                      <p className="font-mono text-xs text-[#5A566E] mt-1">
                        Ref: {activeApp.referenceId} • Proposed Name: {activeApp.companyProposedName}
                      </p>
                    </div>
                    <Link
                      to={`/services/${activeApp.serviceSlug}`}
                      className="text-sm font-semibold text-[#673EE4] hover:text-[#171525]"
                    >
                      View Service Details
                    </Link>
                  </div>

                  {/* Stage Stepper */}
                  <div className="mt-6 flex flex-col gap-5">
                    {activeApp.milestones.map((m, idx) => {
                      const isLast = idx === activeApp.milestones.length - 1;
                      return (
                        <div key={m.stage} className="flex items-start gap-4">
                          {m.status === 'completed' ? (
                            <span className="w-8 h-8 rounded-full bg-[#16A36A] text-white flex items-center justify-center shrink-0">
                              <Check className="w-4 h-4" />
                            </span>
                          ) : m.status === 'action_needed' || m.status === 'in_progress' ? (
                            <span className="w-8 h-8 rounded-full bg-[#673EE4] text-white flex items-center justify-center text-xs font-bold shrink-0">
                              {m.stage}
                            </span>
                          ) : (
                            <span className="w-8 h-8 rounded-full bg-[#EAE6F3] text-[#171525] flex items-center justify-center text-xs font-bold shrink-0">
                              {m.stage}
                            </span>
                          )}

                          <div className={`flex-1 ${!isLast ? 'pb-4 border-b border-[#EAE6F3]' : ''}`}>
                            <div className="flex flex-wrap items-center justify-between gap-2">
                              <h3 className="text-base font-semibold text-[#171525]">{m.title}</h3>
                              {m.status === 'completed' && (
                                <span className="text-xs font-semibold text-[#16A36A]">Completed</span>
                              )}
                              {m.status === 'action_needed' && (
                                <span className="text-xs font-semibold text-[#171525] bg-[#EEE9FF] px-2.5 py-0.5 rounded-full">
                                  Action Needed
                                </span>
                              )}
                              {m.status === 'in_progress' && (
                                <span className="text-xs font-semibold text-[#4F2BC0] bg-[#F7F5FF] px-2.5 py-0.5 rounded-full">
                                  In Progress
                                </span>
                              )}
                            </div>
                            <p className="text-sm text-[#5A566E] mt-1">{m.description}</p>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                </section>

                {/* Interactive Document Vault */}
                <section className="bg-white rounded-2xl border border-[#EAE6F3] p-5 sm:p-6 md:p-8 shadow-sm">
                  <div className="flex items-center justify-between gap-4 mb-4 sm:mb-5">
                    <h2 className="text-xl sm:text-2xl font-bold text-[#171525]">Document Vault</h2>
                    <span className="font-mono text-xs text-[#5A566E]">
                      {activeApp.documents.length} items
                    </span>
                  </div>

                  <div className="flex flex-col gap-3">
                    {activeApp.documents.map((doc) => {
                      const isPending = doc.status === 'pending_upload';
                      return (
                        <div
                          key={doc._id}
                          className={`p-4 rounded-xl border flex flex-wrap items-center justify-between gap-4 ${
                            isPending
                              ? 'bg-[#EEE9FF] border-[#673EE4]'
                              : 'bg-[#F7F5FF] border-[#EAE6F3]'
                          }`}
                        >
                          <div className="flex items-center gap-3">
                            {isPending ? (
                              <Upload className="w-5 h-5 text-[#171525] shrink-0" />
                            ) : (
                              <FileText className="w-5 h-5 text-[#16A36A] shrink-0" />
                            )}
                            <div>
                              <p className="text-sm font-semibold text-[#171525]">
                                {doc.fileName || doc.title}
                              </p>
                              <p
                                className={`text-xs font-medium ${
                                  isPending ? 'text-[#171525]' : 'text-[#16A36A]'
                                }`}
                              >
                                {doc.notes}
                              </p>
                            </div>
                          </div>

                          {isPending ? (
                            <label className="btn-tactile cursor-pointer px-4 py-2 rounded-lg bg-[#171525] text-white hover:bg-black text-xs font-semibold inline-flex items-center gap-1.5">
                              {uploadingId === doc._id ? (
                                <Loader2 className="w-3.5 h-3.5 animate-spin" />
                              ) : (
                                <Upload className="w-3.5 h-3.5" />
                              )}
                              <span>Upload Document</span>
                              <input
                                type="file"
                                accept=".pdf,.jpg,.jpeg,.png"
                                className="sr-only"
                                onChange={(e) => {
                                  const f = e.target.files?.[0];
                                  handleUploadDocument(doc, f);
                                }}
                              />
                            </label>
                          ) : (
                            <span className="font-mono text-xs text-[#5A566E]">
                              {doc.status === 'verified' ? 'Verified' : 'Uploaded ✓'}
                            </span>
                          )}
                        </div>
                      );
                    })}
                  </div>
                </section>
              </div>

              {/* Right 4 Cols: Coordinator & Recent Services Switcher */}
              <div className="lg:col-span-4 flex flex-col gap-8">
                <section className="bg-white rounded-2xl border border-[#EAE6F3] p-6 shadow-sm flex flex-col gap-4">
                  <h2 className="text-lg font-bold text-[#171525]">Your Compliance Coordinator</h2>
                  <div className="flex items-center gap-3.5">
                    <img
                      src="/images/support_consultant.jpg"
                      alt="Dedicated compliance coordinator"
                      className="w-14 h-14 rounded-full object-cover object-top border border-[#EAE6F3] shrink-0"
                    />
                    <div>
                      <p className="text-base font-bold text-[#171525]">
                        {activeApp.coordinator?.name || 'Compliance Advisor Desk'}
                      </p>
                      <p className="text-xs text-[#5A566E]">
                        {activeApp.coordinator?.role || 'Company Incorporation Specialist'}
                      </p>
                    </div>
                  </div>
                  <div className="grid grid-cols-2 gap-2.5 pt-1">
                    <Link
                      to="/quote"
                      className="btn-tactile inline-flex items-center justify-center gap-1.5 py-2.5 rounded-lg bg-[#171525] text-white hover:bg-black text-xs font-semibold"
                    >
                      <Phone className="w-3.5 h-3.5" />
                      <span>Request Call</span>
                    </Link>
                    <Link
                      to="/quote"
                      className="btn-tactile inline-flex items-center justify-center gap-1.5 py-2.5 rounded-lg bg-[#16A36A] text-white hover:bg-[#171525] text-xs font-semibold"
                    >
                      <MessageCircle className="w-3.5 h-3.5" />
                      <span>WhatsApp</span>
                    </Link>
                  </div>
                </section>

                <section className="bg-white rounded-2xl border border-[#EAE6F3] p-6 shadow-sm flex flex-col gap-4">
                  <div className="flex items-center justify-between gap-2">
                    <h2 className="text-lg font-bold text-[#171525]">Your Applications</h2>
                    <button
                      type="button"
                      onClick={() => openQuoteModal('New Compliance Service')}
                      className="inline-flex items-center gap-1 text-xs font-semibold text-[#673EE4] hover:text-[#4F2BC0]"
                    >
                      <Plus className="w-3.5 h-3.5" />
                      <span>New</span>
                    </button>
                  </div>
                  <div className="flex flex-col gap-2.5">
                    {applications.map((appItem) => {
                      const selected = appItem.referenceId === activeApp.referenceId;
                      return (
                        <button
                          key={appItem.referenceId}
                          type="button"
                          onClick={() => setSearchParams({ ref: appItem.referenceId })}
                          className={`w-full text-left p-3.5 rounded-xl border flex items-center justify-between gap-3 transition-colors ${
                            selected
                              ? 'bg-[#EEE9FF] border-[#673EE4]'
                              : 'bg-[#F7F5FF] border-[#EAE6F3] hover:border-[#D4CCE8]'
                          }`}
                        >
                          <div>
                            <p className="text-sm font-semibold text-[#171525]">
                              {appItem.serviceTitle}
                            </p>
                            <p className="font-mono text-xs text-[#5A566E]">
                              {appItem.referenceId}
                            </p>
                          </div>
                          <span
                            className={`px-2.5 py-1 rounded-full text-[11px] font-semibold shrink-0 ${
                              appItem.status === 'Completed'
                                ? 'bg-[#DCFCE7] text-[#16A36A]'
                                : 'bg-white text-[#171525] border border-[#EAE6F3]'
                            }`}
                          >
                            {appItem.status}
                          </span>
                        </button>
                      );
                    })}
                  </div>
                </section>
              </div>
            </div>
          )
        )}
      </div>
    </div>
  );
}

