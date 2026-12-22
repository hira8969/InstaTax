import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import {
  MapPin,
  Phone,
  Mail,
  Clock,
  CheckCircle2,
  Send,
  Building2,
} from 'lucide-react';
import BrandLogo from '../ui/BrandLogo';

const FOOTER_GROUPS = [
  {
    heading: 'Company',
    links: [
      { label: 'About Us', to: '/about' },
      { label: 'Client Reviews', to: '/reviews' },
      { label: 'Careers', to: '/careers' },
      { label: 'Contact Us', to: '/quote' },
    ],
  },
  {
    heading: 'Resources',
    links: [
      { label: 'Compliance Guides', to: '/guides' },
      { label: '21 Legal Templates', to: '/legal-agreements-library' },
      { label: 'Free Calculators', to: '/tools' },
      { label: 'Book Consultation', to: '/consultation' },
    ],
  },
  {
    heading: 'Popular Services',
    links: [
      { label: 'Private Limited Co.', to: '/services/private-limited-company' },
      { label: 'GST Registration', to: '/services/gst-registration' },
      { label: 'Trademark & IP', to: '/services/trademark-registration' },
      { label: 'Annual ROC Compliance', to: '/services/annual-roc-tax-compliance' },
    ],
  },
  {
    heading: 'Legal & Policies',
    links: [
      { label: 'Privacy Policy', to: '/privacy' },
      { label: 'Terms & Conditions', to: '/terms' },
      { label: 'Refund Policy', to: '/refund' },
      { label: 'Disclaimer', to: '/disclaimer' },
    ],
  },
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
      <svg viewBox="0 0 24 24" fill="currentColor" className="w-3.5 h-3.5" aria-hidden="true">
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

  const handleSubscribe = (e) => {
    e.preventDefault();
    if (!email.trim()) return;
    setSubscribed(true);
    setEmail('');
  };

  return (
    <footer
      id="footer"
      className="relative bg-[#0E0C1A] text-slate-200 pt-7 pb-8 md:pt-12 md:pb-14 border-t border-white/10 overflow-hidden"
    >
      <div
        aria-hidden="true"
        className="pointer-events-none absolute top-0 inset-x-0 h-px bg-gradient-to-r from-transparent via-[#7C5AF0]/70 to-transparent"
      />

      <div className="site-footer-inner">
        {/* Compact Mobile Footer (< 768px) — Minimal & Multi-Page Linked */}
        <div className="md:hidden space-y-5">
          <div className="flex items-center justify-between gap-3">
            <BrandLogo variant="white-on-dark" size="sm" />
            <a
              href="tel:+919090607089"
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-[#673EE4] text-white text-xs font-bold"
            >
              <Phone className="w-3.5 h-3.5" />
              <span>Call Desk</span>
            </a>
          </div>

          <div className="flex flex-wrap gap-x-4 gap-y-2 text-xs text-slate-300 border-y border-white/10 py-3.5">
            <Link to="/categories" className="hover:text-white">Categories</Link>
            <Link to="/entity-finder" className="hover:text-white">Entity Finder</Link>
            <Link to="/how-it-works" className="hover:text-white">How It Works</Link>
            <Link to="/guides" className="hover:text-white">Guides</Link>
            <Link to="/reviews" className="hover:text-white">Reviews</Link>
            <Link to="/about" className="hover:text-white">About</Link>
            <Link to="/privacy" className="hover:text-white">Privacy</Link>
            <Link to="/terms" className="hover:text-white">Terms</Link>
          </div>

          <div className="flex items-center justify-between gap-3 text-[11px] text-slate-400">
            <span>© 2024 InstaTax.ai · Bhubaneswar</span>
            <div className="flex items-center gap-1.5">
              {SOCIAL_LINKS.slice(0, 3).map((social) => (
                <a
                  key={social.name}
                  href={social.href}
                  target="_blank"
                  rel="noopener noreferrer"
                  aria-label={social.name}
                  className="w-7 h-7 rounded-md bg-white/[0.06] flex items-center justify-center text-slate-300"
                >
                  {social.icon}
                </a>
              ))}
            </div>
          </div>
        </div>

        {/* Full Desktop Footer (>= 768px) */}
        <div className="hidden md:block">
        {/* Top Action Banner */}
        <div className="mb-8 sm:mb-10 rounded-2xl bg-gradient-to-r from-[#1D163B] via-[#17132D] to-[#131024] border border-white/10 px-5 py-5 sm:px-8 sm:py-6 flex flex-col lg:flex-row lg:items-center justify-between gap-4 sm:gap-5">
          <div>
            <p className="text-[11px] font-bold uppercase tracking-widest text-[#B49DFF] mb-1">
              Start Your Filing Online
            </p>
            <h2 className="text-lg sm:text-2xl font-bold text-white tracking-tight leading-snug">
              Need help with incorporation, GST, trademark, or annual ROC?
            </h2>
            <p className="text-xs sm:text-sm text-slate-300/85 mt-1">
              Talk directly with our qualified CA, CS &amp; legal desk — transparent scope and zero hidden charges.
            </p>
          </div>
          <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-2.5 sm:gap-3 shrink-0">
            <Link
              to="/quote"
              className="btn-tactile justify-center inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-[#673EE4] hover:bg-[#5730CE] text-white text-xs sm:text-sm font-semibold shadow-sm"
            >
              <span>Request Free Quote</span>
            </Link>
            <Link
              to="/tools"
              className="justify-center inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-white/[0.06] hover:bg-white/[0.12] border border-white/15 text-white text-xs sm:text-sm font-semibold transition-colors"
            >
              <span>Free Calculators</span>
            </Link>
          </div>
        </div>

        {/* Brand + Newsletter + Office Contact Row */}
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 pb-10 border-b border-white/10 items-start">
          <div className="lg:col-span-6 flex flex-col gap-4">
            <BrandLogo variant="white-on-dark" size="md" className="w-fit" />
            <p className="text-sm text-slate-300/85 leading-relaxed max-w-md">
              Your trusted digital partner for incorporation, taxation, licensing, IPR, and regulatory compliance across India.
            </p>
            <div className="inline-flex items-center gap-1.5 text-[11px] font-medium text-slate-400">
              <Building2 className="w-3.5 h-3.5 text-[#9F85F7] shrink-0" />
              <span>An initiative of TSMTX Solutions Private Limited</span>
            </div>

            <div className="pt-1 max-w-sm">
              {subscribed ? (
                <div className="flex items-center gap-2 rounded-xl bg-emerald-500/10 border border-emerald-400/25 px-3.5 py-2.5 text-xs text-emerald-300">
                  <CheckCircle2 className="w-4 h-4 shrink-0" />
                  <span>Subscribed! You&apos;ll receive monthly GST &amp; ROC reminders.</span>
                </div>
              ) : (
                <form
                  onSubmit={handleSubscribe}
                  className="flex items-center gap-1.5 rounded-xl bg-white/[0.05] border border-white/15 p-1.5 focus-within:border-[#8F6EF2] transition-colors"
                >
                  <input
                    type="email"
                    required
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="Subscribe for compliance alerts"
                    aria-label="Email address for compliance updates"
                    className="w-full min-w-0 bg-transparent px-2.5 py-1.5 text-sm text-white placeholder:text-slate-400 focus:outline-none"
                  />
                  <button
                    type="submit"
                    className="shrink-0 inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg bg-[#673EE4] hover:bg-[#5730CE] text-white text-xs font-semibold transition-colors cursor-pointer"
                  >
                    <span>Subscribe</span>
                    <Send className="w-3.5 h-3.5" />
                  </button>
                </form>
              )}
            </div>
          </div>

          <div className="lg:col-span-6">
            <div className="rounded-2xl bg-white/[0.04] border border-white/10 p-4 sm:p-6">
              <h3 className="text-xs font-bold uppercase tracking-widest text-[#B49DFF] mb-4">
                Get In Touch
              </h3>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs sm:text-sm text-slate-300/90">
                <div className="flex items-start gap-2.5 sm:col-span-2">
                  <MapPin className="w-4 h-4 text-[#9F85F7] shrink-0 mt-0.5" />
                  <span>Mallick Complex, Plot No. A/69, Kharavela Nagar, Unit 3, Bhubaneswar, Odisha, 751001</span>
                </div>
                <div className="flex items-start gap-2.5">
                  <Phone className="w-4 h-4 text-[#9F85F7] shrink-0 mt-0.5" />
                  <div>
                    <div className="flex flex-wrap gap-x-2">
                      <a href="tel:+919090607089" className="hover:text-white transition-colors">9090607089</a>
                      <span className="text-slate-500">·</span>
                      <a href="tel:+919583958999" className="hover:text-white transition-colors">9583958999</a>
                    </div>
                    <div className="text-xs text-slate-400 mt-0.5">Tel: 0674-2917699</div>
                  </div>
                </div>
                <div className="space-y-2.5">
                  <div className="flex items-center gap-2.5">
                    <Mail className="w-4 h-4 text-[#9F85F7] shrink-0" />
                    <a href="mailto:contact@instatax.ai" className="hover:text-white transition-colors">
                      contact@instatax.ai
                    </a>
                  </div>
                  <div className="flex items-center gap-2.5">
                    <Clock className="w-4 h-4 text-[#9F85F7] shrink-0" />
                    <span>Mon - Sat, 10 AM - 6 PM</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Clean Symmetrical 4-Column Company, Resources, Services & Policies Section */}
        <div className="py-10 border-b border-white/10 grid grid-cols-2 md:grid-cols-4 gap-8">
          {FOOTER_GROUPS.map((group) => (
            <div key={group.heading}>
              <h3 className="text-xs font-bold uppercase tracking-widest text-white mb-4">
                {group.heading}
              </h3>
              <ul className="space-y-2.5 text-xs sm:text-sm">
                {group.links.map((item) => (
                  <li key={item.label}>
                    <Link
                      to={item.to}
                      className="inline-block text-slate-300/80 hover:text-white hover:translate-x-0.5 transition-all"
                    >
                      {item.label}
                    </Link>
                  </li>
                ))}
              </ul>
            </div>
          ))}
        </div>

        {/* Copyright & Social Bar */}
        <div className="pt-7 flex flex-col sm:flex-row items-center justify-between gap-4">
          <p className="text-xs sm:text-sm text-slate-300 font-medium">
            © 2024 InstaTax.ai. All rights reserved.
          </p>

          <div className="flex items-center gap-2">
            {SOCIAL_LINKS.map((social) => (
              <a
                key={social.name}
                href={social.href}
                target="_blank"
                rel="noopener noreferrer"
                aria-label={`InstaTax.ai on ${social.name}`}
                title={social.name}
                className="w-9 h-9 rounded-lg bg-white/[0.05] border border-white/10 flex items-center justify-center text-slate-300 hover:bg-[#673EE4] hover:border-[#673EE4] hover:text-white hover:-translate-y-0.5 transition-all"
              >
                {social.icon}
              </a>
            ))}
          </div>
        </div>
        </div>
      </div>
    </footer>
  );
}
