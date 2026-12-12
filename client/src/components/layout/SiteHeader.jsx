import React, { useEffect, useRef, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import {
  ArrowRight,
  ChevronDown,
  LogOut,
  Menu,
  Search,
  User,
  X,
} from 'lucide-react';
import { useApp } from '../../context/AppContext';
import BrandLogo from '../ui/BrandLogo';

const MEGA_MENUS = [
  {
    key: 'registrations',
    label: 'Registrations',
    columns: [
      {
        heading: 'Company & Startup',
        links: [
          { label: 'Private Limited Company', to: '/services/private-limited-company' },
          { label: 'One Person Company (OPC)', to: '/services/one-person-company' },
          { label: 'LLP Registration', to: '/services/llp-registration' },
          { label: 'Partnership Firm', to: '/services/partnership-firm' },
          { label: 'Sole Proprietorship', to: '/services/sole-proprietorship' },
          { label: 'Public Limited Company', to: '/services/public-limited-company' },
        ],
      },
      {
        heading: 'Specialized & NGO',
        links: [
          { label: 'DPIIT Startup India', to: '/services/startup-india-registration' },
          { label: 'Section 8 NGO Company', to: '/services/section-8-company' },
          { label: 'Indian Subsidiary (FDI)', to: '/services/indian-subsidiary-registration' },
          { label: 'Nidhi / Producer Company', to: '/services/nidhi-producer-company' },
          { label: 'Global Setup (UAE/US/UK)', to: '/services/international-business-setup' },
        ],
      },
      {
        heading: 'Licenses & Standards',
        links: [
          { label: 'MSME / Udyam Registration', to: '/services/udyam-registration' },
          { label: 'FSSAI Food License', to: '/services/fssai-registration' },
          { label: 'Trade & Shop Act (Gumasta)', to: '/services/trade-shop-establishment-license' },
          { label: 'BIS, ISI Mark & Hallmark', to: '/services/bis-isi-certification' },
          { label: 'ISO Certification', to: '/services/iso-certification' },
        ],
      },
      {
        heading: 'Trade & Sectoral',
        links: [
          { label: 'Import Export Code (IEC)', to: '/services/import-export-code' },
          { label: 'Digital Signature (DSC)', to: '/services/digital-signature-certificate' },
          { label: 'PSARA / Drug / RERA', to: '/services/psara-drug-rera-license' },
          { label: 'All Services Directory', to: '/services' },
        ],
      },
    ],
  },
  {
    key: 'compliance',
    label: 'Compliance',
    columns: [
      {
        heading: 'Annual & ROC',
        links: [
          { label: 'Annual ROC & Tax Compliance', to: '/services/annual-roc-tax-compliance' },
          { label: 'Business Compliance Calendar', to: '/compliance-calendar' },
          { label: 'Accounting & Payroll', to: '/services/accounting-payroll' },
          { label: 'EPF & ESIC Registration', to: '/services/pf-esic-registration' },
        ],
      },
      {
        heading: 'MCA & Event-Based',
        links: [
          { label: 'Director / Office Change & KYC', to: '/services/mca-event-based-compliance' },
          { label: 'Close Company / LLP (STK-2)', to: '/services/company-closure-strike-off' },
          { label: 'Virtual CFO & Pitch Deck', to: '/services/virtual-cfo-pitch-deck' },
        ],
      },
      {
        heading: 'Agreements & Legal',
        links: [
          { label: 'Founders, SHA, NDA & MSA', to: '/services/legal-agreements' },
          { label: 'Track Application Status', to: '/dashboard' },
        ],
      },
      {
        heading: 'Environmental & RBI',
        links: [
          { label: 'EPR & Pollution Control', to: '/services/epr-environmental-compliance' },
          { label: 'NBFC & Fintech Licensing', to: '/services/nbfc-fintech-regulatory' },
        ],
      },
    ],
  },
  {
    key: 'ipr-tax',
    label: 'IPR & Tax',
    columns: [
      {
        heading: 'Trademark & Brand',
        links: [
          { label: 'Trademark Registration', to: '/services/trademark-registration' },
          { label: 'Trademark Objection & Hearing', to: '/services/trademark-objection-opposition' },
          { label: 'Trademark Renewal (TM-R)', to: '/services/trademark-renewal' },
        ],
      },
      {
        heading: 'Copyright, Patent & Design',
        links: [
          { label: 'Copyright Registration', to: '/services/copyright-registration' },
          { label: 'Patent Search & Filing', to: '/services/patent-registration' },
          { label: 'Industrial Design IP', to: '/services/design-registration' },
        ],
      },
      {
        heading: 'GST Services',
        links: [
          { label: 'GST Registration', to: '/services/gst-registration' },
          { label: 'GST Return Filing (GSTR-1/3B)', to: '/services/gst-return-filing' },
        ],
      },
      {
        heading: 'Income Tax & TDS',
        links: [
          { label: 'Income Tax Return (ITR-1 to 7)', to: '/services/income-tax-return' },
          { label: 'Quarterly TDS Returns', to: '/services/tds-return-filing' },
        ],
      },
    ],
  },
  {
    key: 'tools',
    label: 'Tools & More',
    columns: [
      {
        heading: 'Free Calculators',
        links: [
          { label: 'GST calculator', to: '/tools?tool=gst' },
          { label: 'Income tax estimator', to: '/tools?tool=itr' },
          { label: 'TDS calculator', to: '/tools?tool=tds' },
          { label: 'Company Name & NIC Lookup', to: '/tools?tool=name' },
        ],
      },
      {
        heading: 'Calendars & Guides',
        links: [
          { label: 'Statutory Compliance Calendar', to: '/compliance-calendar' },
          { label: 'Filing preparation guides', to: '/#blog' },
          { label: 'Compare services & plan a filing', to: '/planner' },
        ],
      },
      {
        heading: 'Company & Support',
        links: [
          { label: 'About InstaTax.ai', to: '/about' },
          { label: 'Transparent Pricing', to: '/pricing' },
        ],
      },
      {
        heading: 'Expert Desk',
        links: [
          { label: 'Talk to a CA / CS', to: '/quote' },
          { label: 'Client Portal Login', to: '/login' },
        ],
      },
    ],
  },
];

export default function SiteHeader() {
  const { user, services, openQuoteModal, logout } = useApp();
  const [openMenu, setOpenMenu] = useState(null);
  const [searchOpen, setSearchOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [mobileOpen, setMobileOpen] = useState(false);
  const [mobileExpanded, setMobileExpanded] = useState(null);

  const closeTimerRef = useRef(null);
  const headerRef = useRef(null);
  const navigate = useNavigate();
  const location = useLocation();

  const clearCloseTimer = () => {
    if (closeTimerRef.current) {
      clearTimeout(closeTimerRef.current);
      closeTimerRef.current = null;
    }
  };

  const handleHoverEnter = (key) => {
    clearCloseTimer();
    setOpenMenu(key);
  };

  const handleHoverLeave = () => {
    clearCloseTimer();
    closeTimerRef.current = setTimeout(() => setOpenMenu(null), 130);
  };

  const closeAllMenus = () => {
    clearCloseTimer();
    setOpenMenu(null);
    setSearchOpen(false);
    setMobileOpen(false);
  };

  // Close menus on route change
  useEffect(() => {
    closeAllMenus();
  }, [location.pathname, location.search, location.hash]);

  // Close on Escape or outside click
  useEffect(() => {
    const handleKey = (e) => {
      if (e.key === 'Escape') closeAllMenus();
    };
    const handleClickOutside = (e) => {
      if (headerRef.current && !headerRef.current.contains(e.target)) {
        closeAllMenus();
      }
    };
    window.addEventListener('keydown', handleKey);
    document.addEventListener('mousedown', handleClickOutside);
    return () => {
      window.removeEventListener('keydown', handleKey);
      document.removeEventListener('mousedown', handleClickOutside);
    };
  }, []);

  const filteredServices = searchQuery.trim()
    ? services.filter(
        (s) =>
          s.shortTitle.toLowerCase().includes(searchQuery.toLowerCase()) ||
          s.category.toLowerCase().includes(searchQuery.toLowerCase())
      )
    : [];

  const handleSearchPick = (slug) => {
    closeAllMenus();
    setSearchQuery('');
    navigate(`/services/${slug}`);
  };

  const activeMega = MEGA_MENUS.find((m) => m.key === openMenu) || null;

  return (
    <header ref={headerRef} className="site-masthead sticky top-0 z-40 bg-white border-b border-[#EAE6F3]">
      <div className="masthead-inner masthead-main flex items-center justify-between gap-4 relative">
        <BrandLogo variant="purple-on-light" size="md" showTagline />

        {/* Center Navigation */}
        <nav aria-label="Main navigation" className="hidden xl:flex items-center gap-1">
          {MEGA_MENUS.map((menu) => {
            const isOpen = openMenu === menu.key;
            return (
              <div
                key={menu.key}
                onMouseEnter={() => handleHoverEnter(menu.key)}
                onMouseLeave={handleHoverLeave}
              >
                <button
                  type="button"
                  aria-expanded={isOpen}
                  onClick={() => setOpenMenu(isOpen ? null : menu.key)}
                  className={`inline-flex items-center gap-1 px-3 py-2.5 rounded-lg text-sm font-semibold transition-colors ${
                    isOpen
                      ? 'bg-[#F7F5FF] text-[#673EE4]'
                      : 'text-[#171525] hover:bg-[#F7F5FF] hover:text-[#673EE4]'
                  }`}
                >
                  <span>{menu.label}</span>
                  <ChevronDown
                    className={`w-4 h-4 transition-transform duration-150 ${isOpen ? 'rotate-180' : ''}`}
                  />
                </button>
              </div>
            );
          })}

          <Link
            to="/services"
            className={`px-3 py-2.5 rounded-lg text-sm font-semibold transition-colors ${
              location.pathname === '/services'
                ? 'bg-[#F7F5FF] text-[#673EE4]'
                : 'text-[#171525] hover:bg-[#F7F5FF] hover:text-[#673EE4]'
            }`}
          >
            All Services
          </Link>

          <Link
            to="/pricing"
            className={`px-3 py-2.5 rounded-lg text-sm font-semibold transition-colors ${
              location.pathname === '/pricing'
                ? 'bg-[#F7F5FF] text-[#673EE4]'
                : 'text-[#171525] hover:bg-[#F7F5FF] hover:text-[#673EE4]'
            }`}
          >
            Pricing
          </Link>

        </nav>

        {/* Right Actions */}
        <div className="flex items-center gap-2.5 shrink-0">
          <button
            type="button"
            onClick={() => {
              setOpenMenu(null);
              setMobileOpen(false);
              setSearchOpen((v) => !v);
            }}
            aria-label="Search services"
            aria-expanded={searchOpen}
            className={`btn-tactile inline-flex items-center justify-center w-10 h-10 rounded-full transition-colors ${
              searchOpen
                ? 'bg-[#673EE4] text-white'
                : 'bg-[#F7F5FF] text-[#171525] hover:bg-[#EEE9FF]'
            }`}
          >
            <Search className="w-4 h-4" />
          </button>

          {user ? (
            <div className="hidden sm:flex items-center gap-2">
              <Link
                to="/dashboard"
                className="btn-tactile inline-flex items-center gap-2 px-3.5 py-2 rounded-lg bg-[#F7F5FF] text-[#171525] border border-[#D4CCE8] hover:bg-[#EEE9FF] text-sm font-semibold"
              >
                <User className="w-4 h-4 text-[#673EE4]" />
                <span>{user.name.split(' ')[0]}</span>
              </Link>
              <button
                type="button"
                onClick={logout}
                aria-label="Log out"
                className="btn-tactile w-9 h-9 rounded-lg border border-[#EAE6F3] text-[#5A566E] hover:text-[#171525] hover:bg-[#F7F5FF] flex items-center justify-center"
              >
                <LogOut className="w-4 h-4" />
              </button>
            </div>
          ) : (
            <Link
              to="/login"
              className="btn-tactile hidden sm:inline-flex items-center justify-center px-4 py-2 rounded-lg bg-white text-[#171525] border border-[#D4CCE8] hover:bg-[#EEE9FF] text-sm font-semibold"
            >
              Login
            </Link>
          )}

          <button
            type="button"
            onClick={() => openQuoteModal('Private Limited Company Registration')}
            className="btn-tactile inline-flex items-center justify-center gap-1.5 px-4 md:px-5 py-2.5 rounded-lg bg-[#673EE4] text-white hover:bg-[#4F2BC0] text-sm font-semibold shadow-sm"
          >
            <span>Get a Quote</span>
            <ArrowRight className="w-4 h-4 hidden sm:inline" />
          </button>

          <button
            type="button"
            onClick={() => { setSearchOpen(false); setMobileOpen((v) => !v); }}
            aria-label="Toggle mobile menu"
            aria-expanded={mobileOpen}
            className="xl:hidden inline-flex items-center justify-center w-10 h-10 rounded-lg bg-[#F7F5FF] text-[#171525] hover:bg-[#EEE9FF]"
          >
            {mobileOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
          </button>
        </div>

        {/* Wide Opaque Mega-Menu Dropdown Panel */}
        {activeMega && (
          <div
            onMouseEnter={clearCloseTimer}
            onMouseLeave={handleHoverLeave}
            className="masthead-mega hidden xl:block absolute left-4 right-4 top-full pt-1.5 z-50"
          >
            <div className="max-w-5xl mx-auto bg-white rounded-2xl border border-[#EAE6F3] border-t-2 border-t-[#673EE4] shadow-2xl overflow-hidden">
              <div className="p-6 grid grid-cols-4 gap-6">
                {activeMega.columns.map((col) => (
                  <div key={col.heading} className="flex flex-col gap-1">
                    <p className="text-[11px] font-bold text-[#4F2BC0] uppercase tracking-wider pb-2 mb-1.5 border-b border-[#EAE6F3]">
                      {col.heading}
                    </p>
                    {col.links.map((item) => (
                      <Link
                        key={item.label}
                        to={item.to}
                        onClick={() => setOpenMenu(null)}
                        className="group/item flex items-center justify-between px-2.5 py-1.5 -mx-2.5 rounded-lg text-sm text-[#171525] hover:bg-[#F7F5FF] hover:text-[#673EE4] transition-colors"
                      >
                        <span>{item.label}</span>
                        <ArrowRight className="w-3.5 h-3.5 opacity-0 group-hover/item:opacity-100 transition-opacity text-[#673EE4]" />
                      </Link>
                    ))}
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Expandable Search Bar */}
      {searchOpen && (
        <div className="border-t border-[#EAE6F3] bg-[#F7F5FF]">
          <div className="max-w-[1440px] mx-auto px-4 md:px-8 py-4 relative">
            <div className="flex items-center gap-3">
              <Search className="w-4 h-4 text-[#5A566E] shrink-0" />
              <input
                id="header-service-search"
                name="header-service-search"
                type="search"
                autoFocus
                aria-label="Search the service directory"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Search Private Limited, GST, Trademark, ISO, Accounting..."
                className="w-full bg-white border border-[#D4CCE8] rounded-lg px-4 py-2 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
              />
              <button
                type="button"
                onClick={() => setSearchOpen(false)}
                aria-label="Close search"
                className="px-3 py-2 rounded-lg text-xs font-semibold text-[#5A566E] hover:text-[#171525]"
              >
                Close
              </button>
            </div>
            {filteredServices.length > 0 && (
              <div className="mt-2 bg-white rounded-xl border border-[#EAE6F3] shadow-lg divide-y divide-[#EAE6F3]">
                {filteredServices.slice(0, 6).map((svc) => (
                  <button
                    key={svc.slug}
                    type="button"
                    onClick={() => handleSearchPick(svc.slug)}
                    className="w-full text-left px-4 py-3 hover:bg-[#F7F5FF] flex items-center justify-between gap-4"
                  >
                    <div>
                      <p className="text-sm font-semibold text-[#171525]">{svc.shortTitle}</p>
                      <p className="text-xs text-[#5A566E]">{svc.category}</p>
                    </div>
                    <ArrowRight className="w-4 h-4 text-[#673EE4] shrink-0" />
                  </button>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* Full Accordion Mobile Drawer */}
      {mobileOpen && (
        <div className="xl:hidden border-t border-[#EAE6F3] bg-white px-4 py-4 max-h-[80vh] overflow-y-auto flex flex-col gap-2">
          {MEGA_MENUS.map((menu) => {
            const expanded = mobileExpanded === menu.key;
            return (
              <div key={menu.key} className="border-b border-[#EAE6F3] pb-2">
                <button
                  type="button"
                  onClick={() => setMobileExpanded(expanded ? null : menu.key)}
                  aria-expanded={expanded}
                  className="w-full flex items-center justify-between py-2 text-sm font-bold text-[#171525]"
                >
                  <span>{menu.label}</span>
                  <ChevronDown
                    className={`w-4 h-4 transition-transform ${expanded ? 'rotate-180 text-[#673EE4]' : ''}`}
                  />
                </button>
                {expanded && (
                  <div className="pl-3 pb-2 flex flex-col gap-1.5">
                    {menu.columns.flatMap((c) => c.links).map((item) => (
                      <Link
                        key={item.label}
                        to={item.to}
                        onClick={() => setMobileOpen(false)}
                        className="py-1 text-sm text-[#5A566E] hover:text-[#673EE4]"
                      >
                        {item.label}
                      </Link>
                    ))}
                  </div>
                )}
              </div>
            );
          })}

          <Link
            to="/services"
            onClick={() => setMobileOpen(false)}
            className="text-sm font-semibold text-[#171525] py-2 border-b border-[#EAE6F3]"
          >
            All Services
          </Link>
          <Link
            to="/pricing"
            onClick={() => setMobileOpen(false)}
            className="text-sm font-semibold text-[#171525] py-2 border-b border-[#EAE6F3]"
          >
            Pricing
          </Link>
          <Link
            to="/dashboard"
            onClick={() => setMobileOpen(false)}
            className="text-sm font-semibold text-[#171525] py-2 border-b border-[#EAE6F3]"
          >
            Track Status &amp; Portal
          </Link>
          <Link
            to="/quote"
            onClick={() => setMobileOpen(false)}
            className="text-sm font-semibold text-[#673EE4] py-2 border-b border-[#EAE6F3]"
          >
            Contact &amp; Expert Quote
          </Link>

          <div className="pt-2 flex flex-col gap-2">
            {user ? (
              <div className="flex items-center justify-between gap-2">
                <Link
                  to="/dashboard"
                  onClick={() => setMobileOpen(false)}
                  className="flex-1 py-2.5 rounded-lg bg-[#F7F5FF] text-[#171525] border border-[#D4CCE8] text-sm font-semibold text-center"
                >
                  {user.name}
                </Link>
                <button
                  type="button"
                  onClick={() => {
                    logout();
                    setMobileOpen(false);
                  }}
                  className="px-4 py-2.5 rounded-lg border border-[#EAE6F3] text-sm font-semibold text-[#5A566E]"
                >
                  Log out
                </button>
              </div>
            ) : (
              <Link
                to="/login"
                onClick={() => setMobileOpen(false)}
                className="w-full py-2.5 rounded-lg bg-[#F7F5FF] text-[#171525] border border-[#D4CCE8] text-sm font-semibold text-center"
              >
                Login / Register
              </Link>
            )}
          </div>
        </div>
      )}
    </header>
  );
}
