import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Briefcase,
  CheckCircle2,
  Edit3,
  ExternalLink,
  FileText,
  Layers,
  Loader2,
  Lock,
  LogOut,
  Mail,
  MessageCircle,
  RefreshCw,
  Save,
  Search,
  ShieldCheck,
  Users,
  X,
} from 'lucide-react';
import { api } from '../lib/api';
import { useApp } from '../context/AppContext';
import BrandLogo from '../components/ui/BrandLogo';

const QUOTE_STATUSES = ['New', 'Advisor Assigned', 'Quoted', 'Converted', 'Closed'];
const APP_STATUSES = ['In Progress', 'Action Needed', 'Queued', 'Completed'];

export default function AdminPanelPage() {
  const { user, loginSuccess, logout } = useApp();
  const isAdmin = user?.role === 'admin';

  // Admin Login Form
  const [email, setEmail] = useState('admin@instatax.ai');
  const [password, setPassword] = useState('');
  const [authError, setAuthError] = useState('');
  const [authLoading, setAuthLoading] = useState(false);

  // Admin Workspace State
  const [activeTab, setActiveTab] = useState('quotes');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [toast, setToast] = useState('');

  const [stats, setStats] = useState(null);
  const [quotes, setQuotes] = useState([]);
  const [applications, setApplications] = useState([]);
  const [services, setServices] = useState([]);
  const [users, setUsers] = useState([]);
  const [subscribers, setSubscribers] = useState([]);
  const [search, setSearch] = useState('');

  // Service inline edit modal
  const [editingSvc, setEditingSvc] = useState(null);
  const [svcSaving, setSvcSaving] = useState(false);

  const showToast = (msg) => {
    setToast(msg);
    window.setTimeout(() => setToast(''), 2600);
  };

  const loadAllData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [ov, qRes, aRes, sRes, uRes] = await Promise.all([
        api.adminOverview(),
        api.adminQuotes(),
        api.adminApplications(),
        api.adminServices(),
        api.adminUsers(),
      ]);
      setStats(ov.stats);
      setQuotes(qRes.quotes || []);
      setApplications(aRes.applications || []);
      setServices(sRes.services || []);
      setUsers(uRes.users || []);
      setSubscribers(uRes.subscribers || []);
    } catch (err) {
      setError(err.message || 'Failed to load admin data');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (isAdmin) {
      loadAllData();
    }
  }, [isAdmin, loadAllData]);

  const handleAdminLogin = async (e) => {
    e.preventDefault();
    setAuthError('');
    setAuthLoading(true);
    try {
      const res = await api.login(email, password);
      if (res.user?.role !== 'admin') {
        setAuthError('This account does not have Admin privileges.');
        return;
      }
      loginSuccess(res.token, res.user);
      setPassword('');
    } catch (err) {
      setAuthError(err.message || 'Invalid admin credentials');
    } finally {
      setAuthLoading(false);
    }
  };

  const handleQuoteStatus = async (id, status) => {
    try {
      const res = await api.adminUpdateQuote(id, status);
      setQuotes((prev) => prev.map((q) => (q._id === id ? res.quote : q)));
      showToast(`Quote status updated to "${status}"`);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleAppStatus = async (referenceId, status) => {
    try {
      const res = await api.adminUpdateApplication(referenceId, { status });
      setApplications((prev) =>
        prev.map((a) => (a.referenceId === referenceId ? res.application : a))
      );
      showToast(`Application ${referenceId} → ${status}`);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleSaveService = async (e) => {
    e.preventDefault();
    if (!editingSvc) return;
    setSvcSaving(true);
    try {
      const res = await api.adminUpdateService(editingSvc.slug, {
        shortTitle: editingSvc.shortTitle,
        startingFee: Number(editingSvc.startingFee) || 0,
        startingFeeDisplay: editingSvc.startingFeeDisplay,
        timelineDisplay: editingSvc.timelineDisplay,
        shortDescription: editingSvc.shortDescription,
      });
      setServices((prev) => prev.map((s) => (s.slug === editingSvc.slug ? res.service : s)));
      setEditingSvc(null);
      showToast(`Saved "${res.service.shortTitle}" to MongoDB`);
    } catch (err) {
      setError(err.message);
    } finally {
      setSvcSaving(false);
    }
  };

  const qLower = search.trim().toLowerCase();
  const filteredQuotes = quotes.filter(
    (q) =>
      !qLower ||
      q.fullName?.toLowerCase().includes(qLower) ||
      q.phone?.toLowerCase().includes(qLower) ||
      q.serviceTitle?.toLowerCase().includes(qLower) ||
      q.referenceId?.toLowerCase().includes(qLower)
  );
  const filteredApps = applications.filter(
    (a) =>
      !qLower ||
      a.referenceId?.toLowerCase().includes(qLower) ||
      a.applicantName?.toLowerCase().includes(qLower) ||
      a.serviceTitle?.toLowerCase().includes(qLower) ||
      a.companyProposedName?.toLowerCase().includes(qLower)
  );
  const filteredServices = services.filter(
    (s) =>
      !qLower ||
      s.shortTitle?.toLowerCase().includes(qLower) ||
      s.category?.toLowerCase().includes(qLower) ||
      s.slug?.toLowerCase().includes(qLower)
  );

  // Admin Sign-In Gate
  if (!isAdmin) {
    return (
      <div className="min-h-screen bg-[#0E0C1A] text-white flex flex-col items-center justify-center p-4">
        <div className="w-full max-w-md rounded-2xl bg-[#161329] border border-white/10 p-7 sm:p-8 shadow-2xl">
          <div className="flex items-center justify-between mb-6">
            <BrandLogo variant="white-on-dark" size="sm" />
            <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-[#673EE4]/20 border border-[#673EE4]/40 text-[11px] font-bold text-[#C4B5FD]">
              <Lock className="w-3 h-3" />
              Admin Portal
            </span>
          </div>

          <h1 className="text-2xl font-bold text-white">Sign in to Admin Console</h1>
          <p className="text-xs text-slate-400 mt-1 mb-6">
            Manage incoming leads, client filing statuses, and live service pricing.
          </p>

          {authError && (
            <div className="mb-4 rounded-xl bg-rose-500/15 border border-rose-500/30 px-3.5 py-2.5 text-xs text-rose-200">
              {authError}
            </div>
          )}

          <form onSubmit={handleAdminLogin} className="space-y-4">
            <div>
              <label className="block text-xs font-semibold text-slate-300 mb-1.5">
                Admin Email
              </label>
              <input
                type="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="w-full px-3.5 py-2.5 rounded-xl bg-[#0E0C1A] border border-white/15 text-sm text-white focus:outline-none focus:border-[#8F6EF2]"
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-300 mb-1.5">
                Password
              </label>
              <input
                type="password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Enter admin password"
                className="w-full px-3.5 py-2.5 rounded-xl bg-[#0E0C1A] border border-white/15 text-sm text-white focus:outline-none focus:border-[#8F6EF2]"
              />
            </div>

            <button
              type="submit"
              disabled={authLoading}
              className="w-full py-3 rounded-xl bg-[#673EE4] hover:bg-[#5730CE] text-white text-sm font-semibold flex items-center justify-center gap-2 transition-colors disabled:opacity-60 cursor-pointer"
            >
              {authLoading ? (
                <>
                  <Loader2 className="w-4 h-4 animate-spin" />
                  <span>Signing in…</span>
                </>
              ) : (
                <>
                  <ShieldCheck className="w-4 h-4" />
                  <span>Access Admin Panel</span>
                </>
              )}
            </button>
          </form>

          <div className="mt-6 pt-4 border-t border-white/10 flex items-center justify-between text-xs text-slate-400">
            <Link to="/" className="hover:text-white transition-colors">
              ← Back to Website
            </Link>
            <span>TSMTX Solutions Pvt. Ltd.</span>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-50 text-[#171525]">
      {/* Top Admin Navbar */}
      <header className="sticky top-0 z-30 bg-[#141221] text-white border-b border-white/10">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8 h-16 flex items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <BrandLogo variant="white-on-dark" size="sm" />
            <span className="hidden sm:inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-[#673EE4]/25 border border-[#8F6EF2]/40 text-[11px] font-bold text-[#D4C6FF]">
              <ShieldCheck className="w-3.5 h-3.5" />
              Admin Console
            </span>
          </div>

          <div className="flex items-center gap-2.5">
            <button
              type="button"
              onClick={loadAllData}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-white/10 hover:bg-white/15 text-xs font-semibold cursor-pointer"
            >
              <RefreshCw className={`w-3.5 h-3.5 ${loading ? 'animate-spin' : ''}`} />
              <span className="hidden sm:inline">Refresh</span>
            </button>
            <Link
              to="/"
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-white/10 hover:bg-white/15 text-xs font-semibold"
            >
              <span>View Site</span>
              <ExternalLink className="w-3.5 h-3.5" />
            </Link>
            <button
              type="button"
              onClick={logout}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-rose-500/20 hover:bg-rose-500/30 text-rose-200 text-xs font-semibold cursor-pointer"
            >
              <LogOut className="w-3.5 h-3.5" />
              <span>Logout</span>
            </button>
          </div>
        </div>
      </header>

      <div className="max-w-[1440px] mx-auto px-4 md:px-8 py-8 space-y-6">
        {toast && (
          <div className="fixed bottom-5 right-5 z-50 rounded-xl bg-[#171525] text-white px-4 py-3 text-xs font-semibold shadow-xl flex items-center gap-2 border border-[#673EE4]/50">
            <CheckCircle2 className="w-4 h-4 text-emerald-400" />
            <span>{toast}</span>
          </div>
        )}

        {error && (
          <div className="rounded-xl bg-rose-50 border border-rose-200 px-4 py-3 text-xs font-semibold text-rose-700">
            {error}
          </div>
        )}

        {/* KPI Cards */}
        <div className="grid grid-cols-2 lg:grid-cols-5 gap-4">
          {[
            { label: 'Quote Leads', value: stats?.quotesCount ?? '—', sub: `${stats?.newQuotesCount ?? 0} New`, icon: FileText },
            { label: 'Applications', value: stats?.applicationsCount ?? '—', sub: 'Tracked filings', icon: Briefcase },
            { label: 'Live Services', value: stats?.servicesCount ?? '—', sub: 'MongoDB Atlas', icon: Layers },
            { label: 'Client Accounts', value: stats?.usersCount ?? '—', sub: 'Registered users', icon: Users },
            { label: 'Alert Subscribers', value: stats?.subscribersCount ?? '—', sub: 'Compliance emails', icon: Mail },
          ].map((kpi) => {
            const Icon = kpi.icon;
            return (
              <div
                key={kpi.label}
                className="bg-white rounded-xl border border-slate-200 p-4 flex flex-col gap-1.5 shadow-sm"
              >
                <div className="flex items-center justify-between text-xs font-semibold text-[#5A566E]">
                  <span>{kpi.label}</span>
                  <Icon className="w-4 h-4 text-[#673EE4]" />
                </div>
                <div className="text-2xl font-extrabold text-[#171525] tabular-nums">{kpi.value}</div>
                <div className="text-[11px] text-[#5A566E]">{kpi.sub}</div>
              </div>
            );
          })}
        </div>

        {/* Navigation Tabs + Search */}
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
          <div className="flex flex-wrap gap-2">
            {[
              { id: 'quotes', label: `Quote Leads (${quotes.length})` },
              { id: 'applications', label: `Applications (${applications.length})` },
              { id: 'services', label: `Services & Fees (${services.length})` },
              { id: 'users', label: `Users & Subscribers (${users.length})` },
            ].map((t) => (
              <button
                key={t.id}
                type="button"
                onClick={() => setActiveTab(t.id)}
                className={`px-4 py-2 rounded-lg text-xs sm:text-sm font-semibold border transition-colors cursor-pointer ${
                  activeTab === t.id
                    ? 'bg-[#673EE4] text-white border-[#673EE4]'
                    : 'bg-white text-[#171525] border-slate-200 hover:border-[#673EE4]'
                }`}
              >
                {t.label}
              </button>
            ))}
          </div>

          <div className="relative w-full md:w-72">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="search"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Search name, ref, service..."
              className="w-full pl-9 pr-3 py-2 rounded-lg border border-slate-300 bg-white text-xs sm:text-sm focus:outline-none focus:border-[#673EE4]"
            />
          </div>
        </div>

        {/* TAB 1: QUOTE LEADS */}
        {activeTab === 'quotes' && (
          <div className="bg-white rounded-xl border border-slate-200 overflow-hidden shadow-sm">
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse text-xs sm:text-sm">
                <thead>
                  <tr className="bg-slate-50 border-b border-slate-200 text-[11px] font-bold uppercase tracking-wider text-[#5A566E]">
                    <th className="py-3 px-4">Ref ID</th>
                    <th className="py-3 px-4">Client</th>
                    <th className="py-3 px-4">Service</th>
                    <th className="py-3 px-4">State</th>
                    <th className="py-3 px-4">Status</th>
                    <th className="py-3 px-4 text-right">Quick Action</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {filteredQuotes.length === 0 ? (
                    <tr>
                      <td colSpan={6} className="py-8 text-center text-slate-500">
                        No quote leads found yet.
                      </td>
                    </tr>
                  ) : (
                    filteredQuotes.map((q) => {
                      const cleanPhone = (q.phone || '').replace(/\D/g, '');
                      const waPhone = cleanPhone.length === 10 ? `91${cleanPhone}` : cleanPhone;
                      return (
                        <tr key={q._id} className="hover:bg-slate-50/70">
                          <td className="py-3.5 px-4 font-mono text-xs font-bold text-[#673EE4]">
                            {q.referenceId}
                          </td>
                          <td className="py-3.5 px-4">
                            <div className="font-bold text-[#171525]">{q.fullName}</div>
                            <div className="text-xs text-[#5A566E]">{q.phone}</div>
                          </td>
                          <td className="py-3.5 px-4 font-medium text-[#171525]">{q.serviceTitle}</td>
                          <td className="py-3.5 px-4 text-xs text-[#5A566E]">{q.cityState || '—'}</td>
                          <td className="py-3.5 px-4">
                            <select
                              value={q.status}
                              onChange={(e) => handleQuoteStatus(q._id, e.target.value)}
                              className="rounded-lg border border-slate-300 bg-white px-2.5 py-1 text-xs font-semibold text-[#171525] focus:outline-none focus:border-[#673EE4]"
                            >
                              {QUOTE_STATUSES.map((st) => (
                                <option key={st} value={st}>
                                  {st}
                                </option>
                              ))}
                            </select>
                          </td>
                          <td className="py-3.5 px-4 text-right">
                            {waPhone && (
                              <a
                                href={`https://wa.me/${waPhone}?text=${encodeURIComponent(
                                  `Namaste ${q.fullName}, this is the InstaTax.ai Advisor Desk regarding your inquiry (${q.referenceId}) for ${q.serviceTitle}.`
                                )}`}
                                target="_blank"
                                rel="noopener noreferrer"
                                className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-emerald-50 text-emerald-700 hover:bg-emerald-100 text-xs font-semibold"
                              >
                                <MessageCircle className="w-3.5 h-3.5" />
                                <span>WhatsApp</span>
                              </a>
                            )}
                          </td>
                        </tr>
                      );
                    })
                  )}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* TAB 2: CLIENT APPLICATIONS */}
        {activeTab === 'applications' && (
          <div className="bg-white rounded-xl border border-slate-200 overflow-hidden shadow-sm">
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse text-xs sm:text-sm">
                <thead>
                  <tr className="bg-slate-50 border-b border-slate-200 text-[11px] font-bold uppercase tracking-wider text-[#5A566E]">
                    <th className="py-3 px-4">Ref ID</th>
                    <th className="py-3 px-4">Applicant &amp; Entity</th>
                    <th className="py-3 px-4">Service</th>
                    <th className="py-3 px-4">Next Due</th>
                    <th className="py-3 px-4">Filing Status</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {filteredApps.map((app) => (
                    <tr key={app.referenceId} className="hover:bg-slate-50/70">
                      <td className="py-3.5 px-4 font-mono text-xs font-bold text-[#673EE4]">
                        <Link to={`/dashboard?ref=${encodeURIComponent(app.referenceId)}`} className="hover:underline">
                          {app.referenceId}
                        </Link>
                      </td>
                      <td className="py-3.5 px-4">
                        <div className="font-bold text-[#171525]">{app.applicantName}</div>
                        <div className="text-xs text-[#5A566E]">{app.companyProposedName}</div>
                      </td>
                      <td className="py-3.5 px-4 font-medium">{app.serviceTitle}</td>
                      <td className="py-3.5 px-4 text-xs text-[#5A566E]">{app.nextComplianceDue}</td>
                      <td className="py-3.5 px-4">
                        <select
                          value={app.status}
                          onChange={(e) => handleAppStatus(app.referenceId, e.target.value)}
                          className="rounded-lg border border-slate-300 bg-white px-2.5 py-1 text-xs font-semibold text-[#171525] focus:outline-none focus:border-[#673EE4]"
                        >
                          {APP_STATUSES.map((st) => (
                            <option key={st} value={st}>
                              {st}
                            </option>
                          ))}
                        </select>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* TAB 3: SERVICES & FEES EDITOR */}
        {activeTab === 'services' && (
          <div className="bg-white rounded-xl border border-slate-200 overflow-hidden shadow-sm">
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse text-xs sm:text-sm">
                <thead>
                  <tr className="bg-slate-50 border-b border-slate-200 text-[11px] font-bold uppercase tracking-wider text-[#5A566E]">
                    <th className="py-3 px-4">Service</th>
                    <th className="py-3 px-4">Category</th>
                    <th className="py-3 px-4">Starting Fee</th>
                    <th className="py-3 px-4">Timeline</th>
                    <th className="py-3 px-4 text-right">Edit</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {filteredServices.map((svc) => (
                    <tr key={svc.slug} className="hover:bg-slate-50/70">
                      <td className="py-3.5 px-4 font-bold text-[#171525]">{svc.shortTitle}</td>
                      <td className="py-3.5 px-4">
                        <span className="px-2 py-0.5 rounded bg-[#EEE9FF] text-[#673EE4] text-xs font-semibold">
                          {svc.category}
                        </span>
                      </td>
                      <td className="py-3.5 px-4 font-semibold tabular-nums">{svc.startingFeeDisplay}</td>
                      <td className="py-3.5 px-4 text-xs text-[#5A566E]">{svc.timelineDisplay}</td>
                      <td className="py-3.5 px-4 text-right">
                        <button
                          type="button"
                          onClick={() => setEditingSvc({ ...svc })}
                          className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg border border-slate-200 hover:border-[#673EE4] hover:text-[#673EE4] text-xs font-semibold cursor-pointer"
                        >
                          <Edit3 className="w-3.5 h-3.5" />
                          <span>Edit</span>
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* TAB 4: USERS & SUBSCRIBERS */}
        {activeTab === 'users' && (
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
              <h2 className="text-base font-bold text-[#171525] mb-3">Registered Accounts</h2>
              <div className="divide-y divide-slate-100 text-sm">
                {users.map((u) => (
                  <div key={u._id} className="py-3 flex items-center justify-between gap-3">
                    <div>
                      <div className="font-bold text-[#171525]">{u.name}</div>
                      <div className="text-xs text-[#5A566E]">{u.email} · {u.phone || 'No phone'}</div>
                    </div>
                    <span
                      className={`px-2 py-0.5 rounded text-[11px] font-bold uppercase ${
                        u.role === 'admin'
                          ? 'bg-[#673EE4] text-white'
                          : 'bg-slate-100 text-[#5A566E]'
                      }`}
                    >
                      {u.role}
                    </span>
                  </div>
                ))}
              </div>
            </div>

            <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
              <h2 className="text-base font-bold text-[#171525] mb-3">
                Compliance Alert Subscribers ({subscribers.length})
              </h2>
              <div className="divide-y divide-slate-100 text-sm">
                {subscribers.length === 0 ? (
                  <p className="text-xs text-slate-500 py-4">No newsletter subscribers yet.</p>
                ) : (
                  subscribers.map((sub) => (
                    <div key={sub._id} className="py-2.5 flex items-center justify-between text-xs">
                      <span className="font-medium text-[#171525]">{sub.email}</span>
                      <span className="text-slate-400">
                        {new Date(sub.createdAt).toLocaleDateString('en-IN')}
                      </span>
                    </div>
                  ))
                )}
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Edit Service Modal */}
      {editingSvc && (
        <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl border border-slate-200 w-full max-w-lg p-6 shadow-2xl">
            <div className="flex items-center justify-between pb-3 border-b border-slate-200 mb-4">
              <h3 className="text-lg font-bold text-[#171525]">Edit Service: {editingSvc.slug}</h3>
              <button
                type="button"
                onClick={() => setEditingSvc(null)}
                className="p-1 text-slate-400 hover:text-[#171525] cursor-pointer"
              >
                <X className="w-5 h-5" />
              </button>
            </div>
            <form onSubmit={handleSaveService} className="space-y-4">
              <div>
                <label className="block text-xs font-semibold mb-1">Display Title</label>
                <input
                  type="text"
                  required
                  value={editingSvc.shortTitle}
                  onChange={(e) => setEditingSvc((s) => ({ ...s, shortTitle: e.target.value }))}
                  className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                />
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold mb-1">Numeric Fee (₹)</label>
                  <input
                    type="number"
                    required
                    value={editingSvc.startingFee}
                    onChange={(e) => setEditingSvc((s) => ({ ...s, startingFee: e.target.value }))}
                    className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold mb-1">Display Fee (e.g. ₹2,899*)</label>
                  <input
                    type="text"
                    required
                    value={editingSvc.startingFeeDisplay}
                    onChange={(e) =>
                      setEditingSvc((s) => ({ ...s, startingFeeDisplay: e.target.value }))
                    }
                    className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                  />
                </div>
              </div>
              <div>
                <label className="block text-xs font-semibold mb-1">Timeline</label>
                <input
                  type="text"
                  required
                  value={editingSvc.timelineDisplay}
                  onChange={(e) => setEditingSvc((s) => ({ ...s, timelineDisplay: e.target.value }))}
                  className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-semibold mb-1">Short Description</label>
                <textarea
                  rows={3}
                  value={editingSvc.shortDescription}
                  onChange={(e) =>
                    setEditingSvc((s) => ({ ...s, shortDescription: e.target.value }))
                  }
                  className="w-full px-3 py-2 rounded-lg border border-slate-300 text-sm"
                />
              </div>
              <div className="flex justify-end gap-2 pt-2">
                <button
                  type="button"
                  onClick={() => setEditingSvc(null)}
                  className="px-4 py-2 rounded-lg border border-slate-300 text-xs font-semibold cursor-pointer"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={svcSaving}
                  className="inline-flex items-center gap-1.5 px-5 py-2 rounded-lg bg-[#673EE4] hover:bg-[#5730CE] text-white text-xs font-semibold cursor-pointer disabled:opacity-60"
                >
                  <Save className="w-3.5 h-3.5" />
                  <span>{svcSaving ? 'Saving…' : 'Save Changes'}</span>
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

