import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import {
  MapPin,
  Phone,
  Mail,
  Clock,
  CheckCircle2,
  Send,
} from 'lucide-react';
import BrandLogo from '../ui/BrandLogo';
import { api } from '../../lib/api';

const COMPANY_LINKS = [
  { label: 'About Us', to: '/about' },
  { label: 'Business Tools', to: '/tools' },
  { label: 'Filing Planner', to: '/planner' },
  { label: 'Compliance Calendar', to: '/compliance-calendar' },
  { label: 'Track Application', to: '/dashboard' },
  { label: 'Contact Us', to: '/quote' },
];

const LEGAL_LINKS = [
  { label: 'Privacy Policy', to: '/privacy' },
  { label: 'Terms & Conditions', to: '/terms' },
  { label: 'Refund Policy', to: '/refund' },
  { label: 'Disclaimer', to: '/disclaimer' },
];

const SERVICE_LINKS = [
  { label: 'Private Limited Co.', to: '/services/private-limited-company' },
  { label: 'GST Registration', to: '/services/gst-registration' },
  { label: 'Trademark & IP', to: '/services/trademark-registration' },
  { label: 'LLP Registration', to: '/services/llp-registration' },
  { label: 'Accounting & Payroll', to: '/services/accounting-payroll' },
];

const SOCIAL_LINKS = [
  {
    name: 'LinkedIn',
    href: 'https://www.linkedin.com/company/instatax-ai/home/',
    icon: (
      <svg viewBox="0 0 24 24" fill="currentColor" className="w-4 h-4" aria-hidden="true">
        <path d="M19 3a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h14m-.5 15.5v-5.3a3.26 3.26 0 0 0-3.26-3.26c-.85 0-1.84.52-2.28 1.3v-1.11h-2.79v8.37h2.79v-4.93c0-.77.62-1.4 1.39-1.4a1.4 1.4 0 0 1 1.4 1.4v4.93h2.75M6.88 8.56a1.68 1.68 0 0 0 1.68-1.68c0-.93-.75-1.69-1.68-1.69a1.69 1.69 0 0 0-1.69 1.69c0 .93.76 1.68 1.69 1.68m1.39 9.94v-8.37H5.5v8.37h2.77z" />
      </svg>
    ),
  },
  {
    name: 'YouTube',
    href: 'https://www.youtube.com/@InstaTaxai',
    icon: (
      <svg viewBox="0 0 24 24" fill="currentColor" className="w-4 h-4" aria-hidden="true">
        <path d="M23.498 6.186a3.016 3.016 0 0 0-2.122-2.136C19.505 3.545 12 3.545 12 3.545s-7.505 0-9.377.505A3.017 3.017 0 0 0 .502 6.186C0 8.07 0 12 0 12s0 3.93.502 5.814a3.016 3.016 0 0 0 2.122 2.136c1.871.505 9.376.505 9.376.505s7.505 0 9.377-.505a3.015 3.015 0 0 0 2.122-2.136C24 15.93 24 12 24 12s0-3.93-.502-5.814zM9.545 15.568V8.432L15.818 12l-6.273 3.568z" />
      </svg>
    ),
  },
  {
    name: 'X',
    href: 'https://x.com/instatax_ai',
    icon: (
      <svg viewBox="0 0 24 24" fill="currentColor" className="w-4 h-4" aria-hidden="true">
        <path d="M18.244 2.25h3.308l-7.227 8.26 8.502 11.24H16.17l-5.214-6.817L4.99 21.75H1.68l7.73-8.835L1.254 2.25H8.08l4.713 6.231zm-1.161 17.52h1.833L7.084 4.126H5.117z" />
      </svg>
    ),
  },
  {
    name: 'Facebook',
    href: 'https://www.facebook.com/instataxaiofficial/',
    icon: (
      <svg viewBox="0 0 24 24" fill="currentColor" className="w-4 h-4" aria-hidden="true">
        <path d="M22 12c0-5.523-4.477-10-10-10S2 6.477 2 12c0 4.991 3.657 9.128 8.438 9.878v-6.987h-2.54V12h2.54V9.797c0-2.506 1.492-3.89 3.777-3.89 1.094 0 2.238.195 2.238.195v2.46h-1.26c-1.243 0-1.63.771-1.63 1.562V12h2.773l-.443 2.89h-2.33v6.988C18.343 21.128 22 16.991 22 12z" />
      </svg>
    ),
  },
  {
    name: 'Instagram',
    href: 'https://www.instagram.com/instatax.ai',
    icon: (
      <svg viewBox="0 0 24 24" fill="currentColor" className="w-4 h-4" aria-hidden="true">
        <path d="M7.8 2h8.4C19.4 2 22 4.6 22 7.8v8.4a5.8 5.8 0 0 1-5.8 5.8H7.8C4.6 22 2 19.4 2 16.2V7.8A5.8 5.8 0 0 1 7.8 2m-.2 2A3.6 3.6 0 0 0 4 7.6v8.8C4 18.39 5.61 20 7.6 20h8.8a3.6 3.6 0 0 0 3.6-3.6V7.6C20 5.61 18.39 4 16.4 4H7.6m9.65 1.5a1.25 1.25 0 0 1 1.25 1.25A1.25 1.25 0 0 1 17.25 8 1.25 1.25 0 0 1 16 6.75a1.25 1.25 0 0 1 1.25-1.25M12 7a5 5 0 0 1 5 5 5 5 0 0 1-5 5 5 5 0 0 1-5-5 5 5 0 0 1 5-5m0 2a3 3 0 0 0-3 3 3 3 0 0 0 3 3 3 3 0 0 0 3-3 3 3 0 0 0-3-3z" />
      </svg>
    ),
  },
];

export default function SiteFooter() {
  const [email, setEmail] = useState('');
  const [subscribed, setSubscribed] = useState(false);

  const [sending, setSending] = useState(false);
  const [subscriptionError, setSubscriptionError] = useState('');
  const handleSubscribe = async (e) => {
    e.preventDefault();
    if (!email.trim()) return;
    setSending(true);
    setSubscriptionError('');
    try {
      await api.subscribeNewsletter(email.trim());
      setSubscribed(true);
      setEmail('');
    } catch (err) {
      setSubscriptionError(err.message || 'Please try again.');
    } finally {
      setSending(false);
    }
  };

  return (
    <footer id="footer" className="bg-[#141221] text-slate-200 pt-16 pb-24 border-t border-white/10">
      <div className="site-footer-inner">
        {/* Top Grid: Five columns appear only when there is room for them */}
        <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-[minmax(250px,1.35fr)_minmax(145px,.8fr)_minmax(145px,.8fr)_minmax(175px,1fr)_minmax(290px,1.35fr)] gap-x-8 gap-y-10 pb-12 border-b border-white/10">
          {/* Col 1: Brand + Newsletter */}
          <div className="sm:col-span-2 xl:col-span-1 flex flex-col gap-6">
            <div>
              <BrandLogo variant="white-on-dark" size="md" className="w-fit mb-4" />
              <p className="text-[15px] text-slate-300/85 leading-7 max-w-sm">
                Your trusted partner for legal, tax, and compliance services across India.
              </p>
            </div>

            <div className="max-w-sm">
              <h3 className="text-sm font-medium text-slate-200 mb-3">
                Get compliance updates
              </h3>
              {subscribed ? (
                <div className="flex items-center gap-2 rounded-xl bg-emerald-500/10 border border-emerald-400/25 px-3.5 py-3 text-sm text-emerald-300">
                  <CheckCircle2 className="w-4 h-4 shrink-0" />
                  <span>Your subscription is confirmed.</span>
                </div>
              ) : (
                <form
                  onSubmit={handleSubscribe}
                  className="flex items-center gap-2 rounded-lg bg-white/[0.05] border border-white/15 p-1.5 focus-within:border-[#9F85F7] transition-colors"
                >
                  <input
                    type="email"
                    required
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="Enter your work email"
                    aria-label="Email address for compliance updates"
                    className="w-full min-w-0 bg-transparent px-3 py-2 text-sm text-white placeholder:text-slate-400 focus:outline-none"
                  />
                  <button
                    type="submit"
                    disabled={sending}
                    className="shrink-0 inline-flex items-center gap-2 px-4 py-2.5 rounded-md bg-[#673EE4] hover:bg-[#5730CE] text-white text-sm font-semibold transition-colors cursor-pointer focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-white"
                  >
                    <span>{sending ? 'Subscribing...' : 'Subscribe'}</span>
                    <Send className="w-4 h-4" />
                  </button>
                </form>
              )}
              {subscriptionError && <p role="alert" className="mt-2 text-sm text-red-200">{subscriptionError}</p>}
            </div>
          </div>

          {/* Col 2: Company */}
          <div className="min-w-0">
            <h3 className="text-sm font-semibold text-white mb-4">
              Company
            </h3>
            <ul className="space-y-3 text-[15px] leading-6">
              {COMPANY_LINKS.map((item) => (
                <li key={item.label}>
                  <Link
                    to={item.to}
                    className="text-slate-300/85 hover:text-white transition-colors focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-[#9F85F7] rounded-sm"
                  >
                    {item.label}
                  </Link>
                </li>
              ))}
            </ul>
          </div>

          {/* Col 3: Legal */}
          <div className="min-w-0">
            <h3 className="text-sm font-semibold text-white mb-4">
              Legal
            </h3>
            <ul className="space-y-3 text-[15px] leading-6">
              {LEGAL_LINKS.map((item) => (
                <li key={item.label}>
                  <Link
                    to={item.to}
                    className="text-slate-300/85 hover:text-white transition-colors focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-[#9F85F7] rounded-sm"
                  >
                    {item.label}
                  </Link>
                </li>
              ))}
            </ul>
          </div>

          {/* Col 4: Services */}
          <div className="min-w-0">
            <h3 className="text-sm font-semibold text-white mb-4">
              Services
            </h3>
            <ul className="space-y-3 text-[15px] leading-6">
              {SERVICE_LINKS.map((item) => (
                <li key={item.label}>
                  <Link
                    to={item.to}
                    className="text-slate-300/85 hover:text-white transition-colors focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-[#9F85F7] rounded-sm"
                  >
                    {item.label}
                  </Link>
                </li>
              ))}
            </ul>
          </div>

          {/* Col 5: Get in touch */}
          <div className="min-w-0">
            <h3 className="text-sm font-semibold text-white mb-4">
              Get in touch
            </h3>
            <ul className="space-y-4 text-[15px] leading-6 text-slate-300/90">
              <li className="flex items-start gap-3">
                <MapPin className="w-4 h-4 text-[#9F85F7] shrink-0 mt-0.5" />
                <span className="leading-relaxed">
                  Mallick Complex, Plot No. A/69, Kharavela Nagar, Unit 3, Bhubaneswar, Odisha, 751001
                </span>
              </li>
              <li className="flex items-start gap-3">
                <Phone className="w-4 h-4 text-[#9F85F7] shrink-0 mt-0.5" />
                <div className="leading-relaxed">
                  <div className="flex flex-wrap gap-x-2">
                    <a href="tel:+919090607089" className="hover:text-white transition-colors focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-[#9F85F7] rounded-sm">
                      9090607089
                    </a>
                    <span className="text-slate-500">·</span>
                    <a href="tel:+919583958999" className="hover:text-white transition-colors focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-[#9F85F7] rounded-sm">
                      9583958999
                    </a>
                  </div>
                  <div className="text-sm text-slate-400 mt-1">Tel: 0674-2917699</div>
                </div>
              </li>
              <li className="flex items-center gap-3">
                <Mail className="w-4 h-4 text-[#9F85F7] shrink-0" />
                <a
                  href="mailto:contact@instatax.ai"
                  className="hover:text-white transition-colors focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-[#9F85F7] rounded-sm"
                >
                  contact@instatax.ai
                </a>
              </li>
              <li className="flex items-center gap-3">
                <Clock className="w-4 h-4 text-[#9F85F7] shrink-0" />
                <span className="whitespace-nowrap">Mon - Sat, 10 AM - 6 PM</span>
              </li>
            </ul>
          </div>
        </div>

        {/* Bottom Copyright & Social Bar */}
        <div className="pt-6 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-5">
          <p className="text-sm text-slate-400">
            Copyright {new Date().getFullYear()} InstaTax.ai. All rights reserved.
          </p>

          <div className="flex items-center gap-2.5">
            {SOCIAL_LINKS.map((social) => (
              <a
                key={social.name}
                href={social.href}
                target="_blank"
                rel="noopener noreferrer"
                aria-label={`InstaTax.ai on ${social.name}`}
                title={social.name}
                className="w-10 h-10 rounded-lg bg-white/[0.04] border border-white/10 flex items-center justify-center text-slate-300 hover:bg-[#673EE4] hover:border-[#673EE4] hover:text-white transition-colors focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-white"
              >
                {social.icon}
              </a>
            ))}
          </div>
        </div>
      </div>
    </footer>
  );
}



