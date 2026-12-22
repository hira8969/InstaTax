import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  Briefcase,
  Camera,
  CheckCircle2,
  ClipboardList,
  Edit3,
  ExternalLink,
  FileCheck2,
  Loader2,
  LogOut,
  Mail,
  MapPin,
  Phone,
  Save,
  ShieldCheck,
  Trash2,
  Upload,
  User,
} from 'lucide-react';
import { useApp } from '../context/AppContext';
import { api } from '../lib/api';
import { compressAvatarFile } from '../lib/avatarUpload';
import { INDIAN_STATES } from '../data/fullServiceCatalog';

const STATUS_BADGES = {
  Completed: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  'In Progress': 'bg-[#EEE9FF] text-[#4F2BC0] border-[#673EE4]/25',
  'Action Needed': 'bg-amber-50 text-amber-800 border-amber-200',
  Queued: 'bg-slate-100 text-slate-700 border-slate-200',
};

export default function ProfilePage() {
  const { user, loginSuccess, logout } = useApp();
  const navigate = useNavigate();

  const [activeTab, setActiveTab] = useState('purchases'); // 'purchases' | 'details'
  const [loading, setLoading] = useState(true);
  const [applications, setApplications] = useState([]);
  const [quotes, setQuotes] = useState([]);
  const [loadError, setLoadError] = useState('');

  // Editable details form
  const [editing, setEditing] = useState(false);
  const [form, setForm] = useState({
    name: user?.name || '',
    email: user?.email || '',
    gender: user?.gender || 'Male',
    state: user?.state || 'Odisha',
    avatarUrl: user?.avatarUrl || '',
  });
  const [saving, setSaving] = useState(false);
  const [saveMsg, setSaveMsg] = useState('');
  const [saveErr, setSaveErr] = useState('');

  useEffect(() => {
    if (!user) {
      navigate('/login', { replace: true });
      return;
    }
    setForm({
      name: user.name || '',
      email: user.email || '',
      gender: user.gender || 'Male',
      state: user.state || 'Odisha',
      avatarUrl: user.avatarUrl || '',
    });

    let active = true;
    const token = localStorage.getItem('instatax_token') || '';
    if (token.startsWith('demo-otp:')) {
      const isSeededDemo = (user.phone || '').includes('9810000000') || user.clientId === 'ITX-2026-8492';
      setApplications(
        isSeededDemo
          ? [
              {
                referenceId: 'ITX-2026-8492',
                serviceTitle: 'Private Limited Company Registration',
                packageName: 'Startup Growth',
                status: 'In Progress',
                state: 'Karnataka',
                companyProposedName: 'TechNova Ventures Pvt. Ltd.',
              },
              {
                referenceId: 'ITX-2026-8104',
                serviceTitle: 'Trademark Search Report',
                packageName: 'Trademark Filing (TM-A)',
                status: 'Completed',
                state: 'Karnataka',
                companyProposedName: 'TechNova (Class 42)',
              },
            ]
          : []
      );
      setQuotes([]);
      setLoading(false);
      return () => { active = false; };
    }

    setLoading(true);
    api
      .getPurchases()
      .then((res) => {
        if (!active) return;
        setApplications(res.applications || []);
        setQuotes(res.quotes || []);
        if (res.user) {
          setForm({
            name: res.user.name || '',
            email: res.user.email || '',
            gender: res.user.gender || 'Male',
            state: res.user.state || 'Odisha',
            avatarUrl: res.user.avatarUrl || '',
          });
        }
      })
      .catch((err) => {
        if (active) setLoadError(err.message || 'Unable to load your profile purchases.');
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [user, navigate]);

  const syncDemoAccountsStore = (updatedUser) => {
    try {
      const digits = String(updatedUser?.phone || '').replace(/\D/g, '').slice(-10);
      if (digits.length === 10) {
        const stored = JSON.parse(localStorage.getItem('instatax_demo_accounts') || '{}');
        stored[digits] = updatedUser;
        localStorage.setItem('instatax_demo_accounts', JSON.stringify(stored));
      }
    } catch {
      // ignore storage errors
    }
  };

  const persistProfilePayload = async (payload, closeEdit = true) => {
    setSaving(true);
    setSaveMsg('');
    setSaveErr('');
    const token = localStorage.getItem('instatax_token') || '';
    try {
      if (token.startsWith('demo-otp:')) {
        const updated = { ...user, ...payload };
        syncDemoAccountsStore(updated);
        loginSuccess(token, updated);
        if (closeEdit) setEditing(false);
        setSaveMsg('Profile details saved cleanly.');
      } else {
        const res = await api.updateProfile(payload);
        loginSuccess(res.token, res.user);
        if (closeEdit) setEditing(false);
        setSaveMsg('Profile details saved cleanly.');
      }
    } catch (err) {
      setSaveErr(err.message || 'Could not update profile.');
    } finally {
      setSaving(false);
    }
  };

  const handleSaveProfile = async (e) => {
    e.preventDefault();
    await persistProfilePayload(form, true);
  };

  const handleInstantPhotoUpload = async (file) => {
    if (!file) return;
    try {
      setSaveErr('');
      const compressed = await compressAvatarFile(file);
      const nextForm = {
        name: form.name || user?.name || '',
        email: form.email || user?.email || '',
        gender: form.gender || user?.gender || 'Male',
        state: form.state || user?.state || 'Odisha',
        avatarUrl: compressed,
      };
      setForm(nextForm);
      await persistProfilePayload(nextForm, false);
    } catch (err) {
      setSaveErr(err.message || 'Could not upload selected photo.');
    }
  };

  const handleRemovePhoto = async () => {
    const nextForm = {
      name: form.name || user?.name || '',
      email: form.email || user?.email || '',
      gender: form.gender || user?.gender || 'Male',
      state: form.state || user?.state || 'Odisha',
      avatarUrl: '',
    };
    setForm(nextForm);
    await persistProfilePayload(nextForm, false);
  };

  if (!user) return null;

  const initials = (user.name || 'IT')
    .split(/\s+/)
    .slice(0, 2)
    .map((p) => p[0]?.toUpperCase() || '')
    .join('');

  return (
    <div className="bg-[#FAF9FF] min-h-screen pb-16">
      {/* Dark Header Card */}
      <section className="bg-gradient-to-br from-[#110D22] via-[#1C153A] to-[#261B52] text-white border-b border-white/10">
        <div className="max-w-[1280px] mx-auto px-4 md:px-8 py-7 sm:py-10 md:py-12 flex flex-col lg:flex-row lg:items-center justify-between gap-6 sm:gap-8">
          <div className="flex items-start sm:items-center gap-4 sm:gap-5">
            <label
              title="Click to upload or change profile photo"
              className="relative group w-16 h-16 sm:w-20 sm:h-20 rounded-2xl bg-[#673EE4] text-white font-extrabold text-2xl sm:text-3xl flex items-center justify-center shadow-lg border border-white/20 shrink-0 overflow-hidden cursor-pointer"
            >
              {user.avatarUrl ? (
                <img src={user.avatarUrl} alt={user.name} className="w-full h-full object-cover" />
              ) : (
                initials
              )}
              <span className="absolute inset-0 bg-black/45 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center">
                <Camera className="w-5 h-5 text-white" />
              </span>
              <span className="absolute bottom-1 right-1 w-6 h-6 rounded-full bg-[#110D22]/90 border border-white/30 flex items-center justify-center">
                <Camera className="w-3.5 h-3.5 text-white" />
              </span>
              <input
                type="file"
                accept="image/*"
                className="sr-only"
                onChange={async (e) => {
                  const file = e.target.files?.[0];
                  e.target.value = '';
                  await handleInstantPhotoUpload(file);
                }}
              />
            </label>
            <div className="space-y-1.5">
              <div className="flex flex-wrap items-center gap-2">
                <span className="px-2.5 py-0.5 rounded-full bg-white/10 border border-white/15 text-[11px] font-bold text-[#C4B5FD]">
                  {user.clientId}
                </span>
                <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full bg-emerald-500/20 text-emerald-300 text-[11px] font-semibold">
                  <ShieldCheck className="w-3.5 h-3.5" />
                  <span>OTP Verified Client</span>
                </span>
              </div>
              <h1 className="text-2xl sm:text-3xl font-extrabold tracking-tight">{user.name}</h1>
              <div className="flex flex-wrap items-center gap-x-4 gap-y-1 text-xs sm:text-sm text-slate-300">
                <span className="inline-flex items-center gap-1.5">
                  <Phone className="w-3.5 h-3.5 text-[#B49DFF]" /> {user.phone || 'Mobile linked'}
                </span>
                <span className="inline-flex items-center gap-1.5">
                  <Mail className="w-3.5 h-3.5 text-[#B49DFF]" /> {user.email}
                </span>
                {user.state && (
                  <span className="inline-flex items-center gap-1.5">
                    <MapPin className="w-3.5 h-3.5 text-[#B49DFF]" /> {user.state}
                  </span>
                )}
              </div>
            </div>
          </div>

          <div className="grid grid-cols-3 sm:flex sm:flex-wrap items-center gap-2.5 sm:gap-3 w-full lg:w-auto shrink-0">
            <div className="rounded-xl bg-white/[0.07] border border-white/10 px-3 sm:px-4 py-2.5 text-center sm:min-w-[110px]">
              <p className="text-lg sm:text-xl font-extrabold text-white tabular-nums">{applications.length}</p>
              <p className="text-[10px] sm:text-[11px] text-slate-300">Filings</p>
            </div>
            <div className="rounded-xl bg-white/[0.07] border border-white/10 px-3 sm:px-4 py-2.5 text-center sm:min-w-[110px]">
              <p className="text-lg sm:text-xl font-extrabold text-[#B49DFF] tabular-nums">{quotes.length}</p>
              <p className="text-[10px] sm:text-[11px] text-slate-300">Quotes</p>
            </div>
            <button
              type="button"
              onClick={() => {
                logout();
                navigate('/');
              }}
              className="inline-flex items-center justify-center gap-1.5 px-3 sm:px-4 py-2.5 h-full rounded-xl bg-white/10 hover:bg-white/20 text-white text-xs font-semibold transition-colors cursor-pointer"
            >
              <LogOut className="w-4 h-4 shrink-0" />
              <span>Log out</span>
            </button>
          </div>
        </div>
      </section>

      {/* Main Content Workspace */}
      <div className="max-w-[1280px] mx-auto px-4 md:px-8 pt-8 space-y-6">
        {saveMsg && (
          <div className="p-3.5 rounded-xl bg-emerald-50 border border-emerald-200 text-xs font-semibold text-emerald-700 flex items-center gap-2">
            <CheckCircle2 className="w-4 h-4 shrink-0" />
            <span>{saveMsg}</span>
          </div>
        )}
        {saveErr && (
          <div className="p-3.5 rounded-xl bg-red-50 border border-red-200 text-xs font-semibold text-red-700">
            {saveErr}
          </div>
        )}

        {/* Section Tabs */}
        <div className="flex flex-wrap items-center justify-between gap-4 border-b border-[#EAE6F3] pb-4">
          <div className="flex flex-wrap gap-2">
            <button
              type="button"
              onClick={() => setActiveTab('purchases')}
              className={`inline-flex items-center gap-2 px-4 py-2.5 rounded-xl text-sm font-semibold border transition-colors cursor-pointer ${
                activeTab === 'purchases'
                  ? 'bg-[#673EE4] text-white border-[#673EE4]'
                  : 'bg-white text-[#171525] border-[#EAE6F3] hover:border-[#673EE4]'
              }`}
            >
              <Briefcase className="w-4 h-4" />
              <span>My Purchased Services ({applications.length + quotes.length})</span>
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('details')}
              className={`inline-flex items-center gap-2 px-4 py-2.5 rounded-xl text-sm font-semibold border transition-colors cursor-pointer ${
                activeTab === 'details'
                  ? 'bg-[#673EE4] text-white border-[#673EE4]'
                  : 'bg-white text-[#171525] border-[#EAE6F3] hover:border-[#673EE4]'
              }`}
            >
              <User className="w-4 h-4" />
              <span>Personal Details</span>
            </button>
          </div>

          <Link
            to="/services"
            className="text-xs font-semibold text-[#673EE4] hover:underline"
          >
            + Add New Service Filing
          </Link>
        </div>

        {/* Tab 1: Purchased Services & Requests */}
        {activeTab === 'purchases' && (
          <div className="space-y-8">
            {loading ? (
              <div className="bg-white rounded-2xl border border-[#EAE6F3] p-12 flex items-center justify-center gap-3 text-sm text-[#5A566E]">
                <Loader2 className="w-5 h-5 animate-spin text-[#673EE4]" />
                <span>Loading your purchased services and compliance requests…</span>
              </div>
            ) : loadError ? (
              <div className="bg-red-50 border border-red-200 rounded-2xl p-6 text-sm text-red-700 font-semibold">
                {loadError}
              </div>
            ) : (
              <>
                {/* Active / Purchased Applications */}
                <section className="space-y-4">
                  <h2 className="text-lg font-bold text-[#171525] flex items-center gap-2">
                    <FileCheck2 className="w-5 h-5 text-[#673EE4]" />
                    <span>Active &amp; Purchased Compliance Filings</span>
                  </h2>

                  {applications.length === 0 ? (
                    <div className="bg-white rounded-2xl border border-[#EAE6F3] p-8 text-center space-y-3">
                      <p className="text-base font-bold text-[#171525]">No active compliance filings yet</p>
                      <p className="text-sm text-[#5A566E] max-w-md mx-auto">
                        Start a company incorporation, GST registration, or trademark filing using your verified mobile number and it will appear right here.
                      </p>
                      <div className="pt-2 flex flex-wrap justify-center gap-3">
                        <Link
                          to="/services"
                          className="btn-tactile px-5 py-2.5 rounded-xl bg-[#673EE4] text-white text-xs font-semibold"
                        >
                          Explore Services
                        </Link>
                        <Link
                          to="/quote"
                          className="px-5 py-2.5 rounded-xl bg-[#F7F5FF] text-[#4F2BC0] border border-[#EAE6F3] text-xs font-semibold"
                        >
                          Request a Quote
                        </Link>
                      </div>
                    </div>
                  ) : (
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
                      {applications.map((app) => {
                        const badgeCls = STATUS_BADGES[app.status] || 'bg-slate-100 text-slate-700 border-slate-200';
                        return (
                          <article
                            key={app.referenceId}
                            className="bg-white rounded-2xl border border-[#EAE6F3] p-6 flex flex-col justify-between gap-4 shadow-sm hover:border-[#673EE4] transition-colors"
                          >
                            <div className="space-y-2.5">
                              <div className="flex items-center justify-between gap-2">
                                <span className="text-xs font-mono font-bold text-[#673EE4]">
                                  {app.referenceId}
                                </span>
                                <span className={`px-2.5 py-1 rounded-full text-[11px] font-bold border ${badgeCls}`}>
                                  {app.status}
                                </span>
                              </div>
                              <h3 className="text-lg font-bold text-[#171525]">{app.serviceTitle}</h3>
                              <div className="flex flex-wrap gap-2 text-xs text-[#5A566E]">
                                {app.packageName && (
                                  <span className="px-2.5 py-1 rounded-md bg-[#F7F5FF] font-semibold text-[#4F2BC0]">
                                    Tier: {app.packageName}
                                  </span>
                                )}
                                {app.state && (
                                  <span className="px-2.5 py-1 rounded-md bg-slate-100 font-medium">
                                    {app.state}
                                  </span>
                                )}
                              </div>
                              {app.companyProposedName && (
                                <p className="text-xs text-[#5A566E]">
                                  Entity: <strong className="text-[#171525]">{app.companyProposedName}</strong>
                                </p>
                              )}
                            </div>

                            <div className="pt-3 border-t border-[#EAE6F3] flex items-center justify-between gap-3">
                              <span className="text-xs text-[#5A566E]">
                                {app.createdAt
                                  ? `Submitted ${new Date(app.createdAt).toLocaleDateString('en-IN', {
                                      day: 'numeric',
                                      month: 'short',
                                      year: 'numeric',
                                    })}`
                                  : 'Tracked Online'}
                              </span>
                              <Link
                                to={`/dashboard?ref=${encodeURIComponent(app.referenceId)}`}
                                className="inline-flex items-center gap-1.5 text-xs font-bold text-[#673EE4] hover:underline"
                              >
                                <span>Track &amp; Upload Docs</span>
                                <ExternalLink className="w-3.5 h-3.5" />
                              </Link>
                            </div>
                          </article>
                        );
                      })}
                    </div>
                  )}
                </section>

                {/* Quote History */}
                {quotes.length > 0 && (
                  <section className="space-y-4">
                    <h2 className="text-lg font-bold text-[#171525] flex items-center gap-2">
                      <ClipboardList className="w-5 h-5 text-[#673EE4]" />
                      <span>Requested Service Quotes ({quotes.length})</span>
                    </h2>
                    <div className="bg-white rounded-2xl border border-[#EAE6F3] overflow-hidden shadow-sm">
                      <div className="overflow-x-auto">
                        <table className="w-full min-w-[540px] text-left border-collapse text-xs sm:text-sm">
                          <thead>
                            <tr className="bg-[#F7F5FF] text-[#171525] border-b border-[#EAE6F3]">
                              <th className="py-3 px-4 font-bold">Ref ID</th>
                              <th className="py-3 px-4 font-bold">Service</th>
                              <th className="py-3 px-4 font-bold">Location</th>
                              <th className="py-3 px-4 font-bold">Status</th>
                              <th className="py-3 px-4 font-bold">Date</th>
                            </tr>
                          </thead>
                          <tbody className="divide-y divide-[#EAE6F3]">
                            {quotes.map((q) => (
                              <tr key={q.referenceId} className="hover:bg-[#FAF9FF]">
                                <td className="py-3 px-4 font-mono font-bold text-[#673EE4]">{q.referenceId}</td>
                                <td className="py-3 px-4 font-semibold text-[#171525]">{q.serviceTitle}</td>
                                <td className="py-3 px-4 text-[#5A566E]">{q.cityState || 'India'}</td>
                                <td className="py-3 px-4">
                                  <span className="px-2.5 py-1 rounded-full bg-[#EEE9FF] text-[#4F2BC0] text-xs font-semibold">
                                    {q.status || 'New'}
                                  </span>
                                </td>
                                <td className="py-3 px-4 text-[#5A566E]">
                                  {q.createdAt
                                    ? new Date(q.createdAt).toLocaleDateString('en-IN')
                                    : '—'}
                                </td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    </div>
                  </section>
                )}
              </>
            )}
          </div>
        )}

        {/* Tab 2: Personal Details & Update Form */}
        {activeTab === 'details' && (
          <div className="bg-white rounded-2xl border border-[#EAE6F3] p-6 sm:p-8 max-w-2xl shadow-sm space-y-6">
            <div className="flex items-center justify-between gap-4 border-b border-[#EAE6F3] pb-4">
              <div>
                <h2 className="text-xl font-bold text-[#171525]">Client Profile Information</h2>
                <p className="text-xs text-[#5A566E] mt-0.5">
                  Your verified details pre-fill incorporation, tax, and trademark requests.
                </p>
              </div>
              {!editing && (
                <button
                  type="button"
                  onClick={() => {
                    setEditing(true);
                    setSaveMsg('');
                    setSaveErr('');
                  }}
                  className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg bg-[#F7F5FF] text-[#4F2BC0] hover:bg-[#EEE9FF] text-xs font-semibold cursor-pointer"
                >
                  <Edit3 className="w-3.5 h-3.5" />
                  <span>Edit Profile</span>
                </button>
              )}
            </div>

            {saveMsg && (
              <div className="p-3 rounded-lg bg-emerald-50 border border-emerald-200 text-xs font-semibold text-emerald-700 flex items-center gap-2">
                <CheckCircle2 className="w-4 h-4 shrink-0" />
                <span>{saveMsg}</span>
              </div>
            )}
            {saveErr && (
              <div className="p-3 rounded-lg bg-red-50 border border-red-200 text-xs font-semibold text-red-700">
                {saveErr}
              </div>
            )}

            <form onSubmit={handleSaveProfile} className="space-y-4">
              <div className="flex flex-col sm:flex-row sm:items-center gap-4 p-4 rounded-xl bg-[#FAF9FF] border border-[#EAE6F3]">
                <div className="w-16 h-16 rounded-full bg-[#EEE9FF] border-2 border-[#673EE4]/30 flex items-center justify-center overflow-hidden shrink-0">
                  {form.avatarUrl ? (
                    <img src={form.avatarUrl} alt={form.name || 'Profile'} className="w-full h-full object-cover" />
                  ) : (
                    <Camera className="w-6 h-6 text-[#673EE4]" />
                  )}
                </div>
                <div className="flex-1">
                  <p className="text-xs font-bold text-[#171525]">Profile Picture</p>
                  <p className="text-[11px] text-[#5A566E] mt-0.5">
                    Select a photo to update your profile avatar immediately across Web &amp; Mobile.
                  </p>
                  <div className="flex flex-wrap items-center gap-2 mt-2">
                    <label className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-white border border-[#D4CCE8] hover:border-[#673EE4] text-xs font-semibold text-[#171525] cursor-pointer">
                      <Upload className="w-3.5 h-3.5 text-[#673EE4]" />
                      <span>{saving ? 'Uploading…' : form.avatarUrl ? 'Change Photo' : 'Upload Photo'}</span>
                      <input
                        type="file"
                        accept="image/*"
                        disabled={saving}
                        className="sr-only"
                        onChange={async (e) => {
                          const file = e.target.files?.[0];
                          e.target.value = '';
                          await handleInstantPhotoUpload(file);
                        }}
                      />
                    </label>
                    {form.avatarUrl && (
                      <button
                        type="button"
                        disabled={saving}
                        onClick={handleRemovePhoto}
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
                <label className="block text-xs font-semibold text-[#5A566E] mb-1">
                  Verified Mobile Number (Primary Login ID)
                </label>
                <div className="px-3.5 py-2.5 rounded-lg bg-slate-50 border border-slate-200 text-sm font-semibold text-[#171525] flex items-center justify-between">
                  <span>{user.phone || 'Verified Mobile'}</span>
                  <span className="text-xs text-emerald-700 font-bold">OTP Verified</span>
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                  <label className="block text-xs font-semibold text-[#171525] mb-1">Full Name</label>
                  <input
                    type="text"
                    required
                    disabled={!editing}
                    value={form.name}
                    onChange={(e) => setForm((f) => ({ ...f, name: e.target.value }))}
                    className="w-full rounded-lg border border-[#D4CCE8] bg-white disabled:bg-slate-50 px-3.5 py-2.5 text-sm text-[#171525]"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-[#171525] mb-1">Email Address</label>
                  <input
                    type="email"
                    required
                    disabled={!editing}
                    value={form.email}
                    onChange={(e) => setForm((f) => ({ ...f, email: e.target.value }))}
                    className="w-full rounded-lg border border-[#D4CCE8] bg-white disabled:bg-slate-50 px-3.5 py-2.5 text-sm text-[#171525]"
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                  <label className="block text-xs font-semibold text-[#171525] mb-1">Gender</label>
                  <select
                    disabled={!editing}
                    value={form.gender}
                    onChange={(e) => setForm((f) => ({ ...f, gender: e.target.value }))}
                    className="w-full rounded-lg border border-[#D4CCE8] bg-white disabled:bg-slate-50 px-3.5 py-2.5 text-sm text-[#171525]"
                  >
                    <option value="Male">Male</option>
                    <option value="Female">Female</option>
                    <option value="Other">Other</option>
                  </select>
                </div>
                <div>
                  <label className="block text-xs font-semibold text-[#171525] mb-1">State</label>
                  <select
                    disabled={!editing}
                    value={form.state}
                    onChange={(e) => setForm((f) => ({ ...f, state: e.target.value }))}
                    className="w-full rounded-lg border border-[#D4CCE8] bg-white disabled:bg-slate-50 px-3.5 py-2.5 text-sm text-[#171525]"
                  >
                    {INDIAN_STATES.map((st) => (
                      <option key={st} value={st}>
                        {st}
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              {editing && (
                <div className="pt-2 flex flex-wrap gap-3">
                  <button
                    type="submit"
                    disabled={saving}
                    className="btn-tactile inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-[#673EE4] hover:bg-[#4F2BC0] text-white text-xs font-semibold cursor-pointer"
                  >
                    {saving ? <Loader2 className="w-4 h-4 animate-spin" /> : <Save className="w-4 h-4" />}
                    <span>{saving ? 'Saving…' : 'Save Changes'}</span>
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setEditing(false);
                      setForm({
                        name: user.name || '',
                        email: user.email || '',
                        gender: user.gender || 'Male',
                        state: user.state || 'Odisha',
                        avatarUrl: user.avatarUrl || '',
                      });
                    }}
                    className="px-4 py-2.5 rounded-xl border border-[#EAE6F3] text-xs font-semibold text-[#5A566E] cursor-pointer"
                  >
                    Cancel
                  </button>
                </div>
              )}
            </form>
          </div>
        )}
      </div>
    </div>
  );
}

