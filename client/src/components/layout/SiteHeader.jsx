import React, { useEffect, useRef, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import {
  ChevronDown,
  ChevronRight,
  LogOut,
  Menu,
  Search,
  User,
  X,
} from 'lucide-react';
import { useApp } from '../../context/AppContext';
import { FULL_SERVICE_LIST } from '../../data/fullServiceCatalog';
import BrandLogo from '../ui/BrandLogo';

const SPLIT_MEGA_MENUS = [
  {
    key: 'registrations',
    label: 'Registrations',
    tabs: [
      {
        key: 'company-registration',
        label: 'Company Registration',
        items: [
          { label: 'Company Incorporation', to: '/services/company-registration' },
          { label: 'Private Limited Company', to: '/services/private-limited-company' },
          { label: 'LLP Registration', to: '/services/llp-registration' },
          { label: 'Public Limited Company', to: '/services/public-limited-company' },
          { label: 'Partnership Firm', to: '/services/partnership-firm' },
          { label: 'Sole Proprietorship', to: '/services/sole-proprietorship' },
          { label: 'One Person Company', to: '/services/one-person-company' },
          { label: 'Startup India (DPIIT)', to: '/services/startup-india-registration' },
          { label: 'Virtual Office', to: '/services/virtual-office' },
          { label: 'Nidhi Company', to: '/services/nidhi-company' },
          { label: 'Microfinance Company', to: '/services/microfinance-company' },
          { label: 'Producer Company', to: '/services/producer-company' },
          { label: 'Indian Subsidiary', to: '/services/indian-subsidiary-registration' },
          { label: 'Foreign Subsidiary Company', to: '/services/foreign-subsidiary-company' },
          { label: 'Foreign Company Setup', to: '/services/international-business-setup' },
        ],
      },
      {
        key: 'ngo',
        label: 'NGO',
        items: [
          { label: 'Section 8 Company', to: '/services/section-8-company' },
          { label: 'Trust Registration', to: '/services/trust-registration' },
          { label: 'Society Registration', to: '/services/society-registration' },
          { label: 'Section 8 Microfinance', to: '/services/microfinance-company' },
          { label: 'NGO Darpan', to: '/services/ngo-darpan' },
          { label: '12A and 80G', to: '/services/12a-80g-registration' },
          { label: 'FCRA Registration', to: '/services/fcra-registration' },
          { label: 'CSR Registration', to: '/services/csr-1-registration' },
        ],
      },
      {
        key: 'licenses-certifications',
        label: 'Licenses & Certifications',
        items: [
          { label: 'MSME / Udyam Registration', to: '/services/udyam-registration' },
          { label: 'Professional Tax / PTEC', to: '/services/professional-tax-registration' },
          { label: 'PSARA License', to: '/services/psara-license' },
          { label: 'IEC Registration', to: '/services/import-export-code' },
          { label: 'AD Code Registration', to: '/services/ad-code-registration' },
          { label: 'CDSCO Registration', to: '/services/cdsco-registration' },
          { label: 'Drug License', to: '/services/drug-license' },
          { label: 'Medical Device Registration', to: '/services/medical-device-registration' },
          { label: 'ISO Certification', to: '/services/iso-certification' },
          { label: 'RERA Registration', to: '/services/rera-registration' },
          { label: 'ZED Certification', to: '/services/zed-certification' },
          { label: 'CMMI Certification', to: '/services/cmmi-certification' },
          { label: 'RCMC Registration', to: '/services/rcmc-registration' },
          { label: 'ICEGATE Registration', to: '/services/icegate-registration' },
          { label: 'CE Certification', to: '/services/ce-certification' },
        ],
      },
      {
        key: 'fssai',
        label: 'FSSAI Registration',
        items: [
          { label: 'FSSAI Basic Registration', to: '/services/fssai-registration' },
          { label: 'FSSAI State & Central License', to: '/services/fssai-registration' },
          { label: 'APEDA Food Export', to: '/services/apeda-registration' },
          { label: 'Spice Board CRES', to: '/services/spice-board-registration' },
          { label: 'Tea Board License', to: '/services/tea-board-registration' },
          { label: 'Halal Certification', to: '/services/halal-certification' },
        ],
      },
      {
        key: 'trade-license',
        label: 'Trade License',
        items: [
          { label: 'Shop & Establishment License', to: '/services/trade-shop-establishment-license' },
          { label: 'Gumasta License', to: '/services/trade-shop-establishment-license' },
          { label: 'Digital Signature (DSC)', to: '/services/digital-signature-certificate' },
          { label: 'EPF & ESIC Registration', to: '/services/pf-esic-registration' },
        ],
      },
      {
        key: 'bis',
        label: 'BIS Registration',
        items: [
          { label: 'BIS CRS Registration', to: '/services/bis-isi-certification' },
          { label: 'ISI Mark Certification', to: '/services/isi-mark-certification' },
          { label: 'GMP Certification', to: '/services/gmp-certification' },
        ],
      },
      {
        key: 'international-setup',
        label: 'International Business Setup',
        items: [
          { label: 'Indian Subsidiary (FDI)', to: '/services/indian-subsidiary-registration' },
          { label: 'Foreign Subsidiary Company', to: '/services/foreign-subsidiary-company' },
          { label: 'UAE / US / UK / SG Setup', to: '/services/international-business-setup' },
          { label: 'SEPC Export License', to: '/services/sepc-license' },
          { label: 'SAFTA Certificate', to: '/services/safta-license' },
          { label: 'TEXPROCIL Registration', to: '/services/texprocil-registration' },
        ],
      },
      {
        key: 'other-services',
        label: 'Other Services',
        items: [
          { label: 'RNI Registration', to: '/services/rni-registration' },
          { label: 'ISSN / ISBN Registration', to: '/services/issn-isbn-registration' },
          { label: 'Tobacco Board License', to: '/services/tobacco-license' },
          { label: 'PSARA / Drug / RERA', to: '/services/psara-drug-rera-license' },
          { label: 'All Services Directory', to: '/services' },
        ],
      },
    ],
  },
  {
    key: 'compliance',
    label: 'Compliance',
    tabs: [
      {
        key: 'annual-roc',
        label: 'Annual & ROC Filings',
        items: [
          { label: 'Pvt. Ltd. ROC Compliance AMC', to: '/services/annual-roc-tax-compliance' },
          { label: 'OPC ROC Compliance AMC', to: '/services/opc-roc-compliance' },
          { label: 'LLP ROC Compliance AMC', to: '/services/llp-roc-compliance' },
          { label: 'DIR-3 DIN KYC Filing', to: '/services/dir3-din-kyc' },
          { label: 'Pvt. Ltd. Annual Return', to: '/services/company-annual-roc-return' },
          { label: 'OPC Annual ROC Return', to: '/services/opc-annual-roc-return' },
          { label: 'LLP Annual ROC Return', to: '/services/llp-annual-roc-return' },
          { label: 'Appointment of Director', to: '/services/appointment-of-director' },
          { label: 'Resignation of Director', to: '/services/resignation-of-director' },
          { label: 'Transfer of Shares', to: '/services/transfer-of-shares' },
          { label: 'Increase Share Capital', to: '/services/increase-share-capital' },
          { label: 'Closure of Company (STK-2)', to: '/services/company-closure-strike-off' },
          { label: 'Closure of OPC', to: '/services/closure-of-opc' },
          { label: 'Closure of LLP', to: '/services/closure-of-llp' },
          { label: 'Change Company Name', to: '/services/change-company-name' },
        ],
      },
      {
        key: 'accounts-legal',
        label: 'Accounts & Legal',
        items: [
          { label: 'Bookkeeping & Accounting', to: '/services/accounting-payroll' },
          { label: 'Payroll, EPF & ESIC', to: '/services/pf-esic-registration' },
          { label: 'Virtual CFO & Pitch Deck', to: '/services/virtual-cfo-pitch-deck' },
          { label: 'Legal & Founders Agreements', to: '/services/legal-agreements' },
          { label: 'Free 21 Legal Agreements', to: '/legal-agreements-library' },
        ],
      },
      {
        key: 'sectoral',
        label: 'Environmental & RBI',
        items: [
          { label: 'EPR & Pollution Compliance', to: '/services/epr-environmental-compliance' },
          { label: 'NBFC & Fintech Licensing', to: '/services/nbfc-fintech-regulatory' },
          { label: 'CSR-1 NGO Eligibility', to: '/services/csr-1-registration' },
        ],
      },
    ],
  },
  {
    key: 'ipr',
    label: 'IPR',
    tabs: [
      {
        key: 'trademarks',
        label: 'Trademark & Brand',
        items: [
          { label: 'Trademark Registration', to: '/services/trademark-registration' },
          { label: 'Reply to Trademark Objection', to: '/services/trademark-objection' },
          { label: 'Trademark Opposition', to: '/services/trademark-opposition' },
          { label: 'Trademark Renewal', to: '/services/trademark-renewal' },
          { label: 'Trademark Licensing', to: '/services/trademark-licensing' },
          { label: 'Sell / Assign Trademark', to: '/services/trademark-assignment' },
          { label: 'Trademark Search Guide', to: '/tools?tool=trademark-search' },
        ],
      },
      {
        key: 'ip-rights',
        label: 'Copyright, Patent & Design',
        items: [
          { label: 'Copyright Registration', to: '/services/copyright-registration' },
          { label: 'Reply to Copyright Objection', to: '/services/copyright-objection' },
          { label: 'Patent Registration', to: '/services/patent-registration' },
          { label: 'Design Registration', to: '/services/design-registration' },
        ],
      },
    ],
  },
  {
    key: 'taxation',
    label: 'Taxation',
    tabs: [
      {
        key: 'gst',
        label: 'GST Filings',
        items: [
          { label: 'GST Registration', to: '/services/gst-registration' },
          { label: 'GST Return Filing', to: '/services/gst-return-filing' },
          { label: 'GST Amount Calculator', to: '/tools?tool=gst' },
          { label: 'GST Interest Calculator', to: '/tools?tool=gst-interest' },
          { label: 'HSN & SAC Finder', to: '/tools?tool=hsn' },
        ],
      },
      {
        key: 'income-tax',
        label: 'Income Tax & TDS',
        items: [
          { label: 'Income Tax Return Filing', to: '/services/income-tax-return' },
          { label: 'Quarterly TDS Returns', to: '/services/tds-return-filing' },
          { label: '12A & 80G NGO Exemption', to: '/services/12a-80g-registration' },
          { label: 'Income Tax Estimator', to: '/tools?tool=itr' },
          { label: 'TDS Section Calculator', to: '/tools?tool=tds' },
        ],
      },
    ],
  },
  {
    key: 'more',
    label: 'More',
    tabs: [
      {
        key: 'tools',
        label: 'Tools & Calculators',
        items: [
          { label: 'NIC Code Finder', to: '/tools?tool=name' },
          { label: 'Trademark Search Guide', to: '/tools?tool=trademark-search' },
          { label: 'Company Name & MCA Check', to: '/tools?tool=name' },
          { label: 'Registered Company Details', to: '/tools?tool=company-details' },
          { label: 'GST Interest Calculator', to: '/tools?tool=gst-interest' },
          { label: 'HSN Code Finder', to: '/tools?tool=hsn' },
          { label: 'ROC Stamp Duty Estimator', to: '/tools?tool=cost' },
          { label: 'Filing Planner', to: '/planner' },
        ],
      },
      {
        key: 'cities',
        label: 'Major Cities',
        items: [
          { label: 'Company Registration in Delhi', to: '/locations/company-registration-delhi' },
          { label: 'Company Registration in Mumbai', to: '/locations/company-registration-mumbai' },
          { label: 'Company Registration in Bangalore', to: '/locations/company-registration-bangalore' },
          { label: 'Company Registration in Hyderabad', to: '/locations/company-registration-hyderabad' },
          { label: 'Company Registration in Chennai', to: '/locations/company-registration-chennai' },
          { label: 'Company Registration in Pune', to: '/locations/company-registration-pune' },
          { label: 'Company Registration in Ahmedabad', to: '/locations/company-registration-ahmedabad' },
          { label: 'Company Registration in Kolkata', to: '/locations/company-registration-kolkata' },
          { label: 'Company Registration in Bhubaneswar', to: '/locations/company-registration-bhubaneswar' },
        ],
      },
      {
        key: 'guides-company',
        label: 'Guides, Reviews & Desk',
        items: [
          { label: 'Compliance & Tax Guides', to: '/guides' },
          { label: '21 Free Legal Agreements', to: '/legal-agreements-library' },
          { label: 'Client Reviews', to: '/reviews' },
          { label: 'Careers at InstaTax.ai', to: '/careers' },
          { label: 'Statutory Compliance Calendar', to: '/compliance-calendar' },
          { label: 'About InstaTax.ai', to: '/about' },
          { label: 'Track Application Status', to: '/dashboard' },
        ],
      },
    ],
  },
];

export default function SiteHeader() {
  const { user, services, openQuoteModal, logout } = useApp();
  const [openMenu, setOpenMenu] = useState(null);
  const [activeTabKey, setActiveTabKey] = useState('');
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

  const handleHoverEnter = (menu) => {
    clearCloseTimer();
    setOpenMenu(menu.key);
    setActiveTabKey(menu.tabs[0]?.key || '');
  };

  const handleHoverLeave = () => {
    clearCloseTimer();
    closeTimerRef.current = setTimeout(() => setOpenMenu(null), 150);
  };

  const closeAllMenus = () => {
    clearCloseTimer();
    setOpenMenu(null);
    setSearchOpen(false);
    setMobileOpen(false);
  };

  useEffect(() => {
    closeAllMenus();
  }, [location.pathname, location.search, location.hash]);

  useEffect(() => {
    document.body.style.overflow = mobileOpen ? 'hidden' : '';
    return () => {
      document.body.style.overflow = '';
    };
  }, [mobileOpen]);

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

  // Merge backend services + complete catalog so search covers every service slug
  const mergedServices = React.useMemo(() => {
    const map = new Map();
    FULL_SERVICE_LIST.forEach((s) => map.set(s.slug, s));
    services.forEach((s) => map.set(s.slug, { ...map.get(s.slug), ...s }));
    return Array.from(map.values());
  }, [services]);

  const filteredServices = searchQuery.trim()
    ? mergedServices.filter(
        (s) =>
          s.shortTitle.toLowerCase().includes(searchQuery.toLowerCase()) ||
          s.title.toLowerCase().includes(searchQuery.toLowerCase()) ||
          s.category.toLowerCase().includes(searchQuery.toLowerCase())
      )
    : [];

  const handleSearchPick = (slug) => {
    closeAllMenus();
    setSearchQuery('');
    navigate(`/services/${slug}`);
  };

  const activeMega = SPLIT_MEGA_MENUS.find((m) => m.key === openMenu) || null;
  const activeTab =
    activeMega?.tabs.find((t) => t.key === activeTabKey) || activeMega?.tabs[0] || null;

  return (
    <header ref={headerRef} className="site-masthead sticky top-0 z-40 bg-white border-b border-[#EAE6F3]">
      <div className="masthead-inner masthead-main flex items-center justify-between gap-3 relative">
        <BrandLogo variant="purple-on-light" size="md" />

        {/* Center Navigation */}
        <nav aria-label="Main navigation" className="hidden xl:flex items-center gap-0.5">
          {SPLIT_MEGA_MENUS.map((menu) => {
            const isOpen = openMenu === menu.key;
            return (
              <div
                key={menu.key}
                onMouseEnter={() => handleHoverEnter(menu)}
                onMouseLeave={handleHoverLeave}
              >
                <button
                  type="button"
                  aria-expanded={isOpen}
                  onClick={() => {
                    if (isOpen) {
                      setOpenMenu(null);
                    } else {
                      setOpenMenu(menu.key);
                      setActiveTabKey(menu.tabs[0]?.key || '');
                    }
                  }}
                  className={`inline-flex items-center gap-1 px-3 py-2.5 rounded-lg text-sm font-semibold transition-colors cursor-pointer ${
                    isOpen
                      ? 'bg-[#F7F5FF] text-[#673EE4]'
                      : 'text-[#171525] hover:bg-[#F7F5FF] hover:text-[#673EE4]'
                  }`}
                >
                  <span>{menu.label}</span>
                  <ChevronDown
                    className={`w-3.5 h-3.5 transition-transform duration-150 ${isOpen ? 'rotate-180' : ''}`}
                  />
                </button>
              </div>
            );
          })}

          <Link
            to="/consultation"
            className={`px-3 py-2.5 rounded-lg text-sm font-semibold transition-colors ${
              location.pathname === '/consultation'
                ? 'bg-[#F7F5FF] text-[#673EE4]'
                : 'text-[#171525] hover:bg-[#F7F5FF] hover:text-[#673EE4]'
            }`}
          >
            Consultation
          </Link>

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
        </nav>

        {/* Right Actions */}
        <div className="flex items-center gap-1.5 sm:gap-2 shrink-0">
          <button
            type="button"
            onClick={() => {
              setOpenMenu(null);
              setMobileOpen(false);
              setSearchOpen((v) => !v);
            }}
            aria-label="Search services"
            aria-expanded={searchOpen}
            className={`btn-tactile inline-flex items-center justify-center w-9 h-9 shrink-0 rounded-full transition-colors cursor-pointer ${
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
                to="/profile"
                className="btn-tactile inline-flex items-center gap-2 px-3 py-2 rounded-lg bg-[#F7F5FF] text-[#171525] border border-[#D4CCE8] hover:bg-[#EEE9FF] text-sm font-semibold"
                title="View Profile & Purchased Services"
              >
                {user.avatarUrl ? (
                  <img
                    src={user.avatarUrl}
                    alt={user.name}
                    className="w-5 h-5 rounded-full object-cover border border-[#673EE4]/40"
                  />
                ) : (
                  <User className="w-4 h-4 text-[#673EE4]" />
                )}
                <span>{user.name.split(' ')[0]}</span>
              </Link>
              <button
                type="button"
                onClick={logout}
                aria-label="Log out"
                className="btn-tactile w-9 h-9 rounded-lg border border-[#EAE6F3] text-[#5A566E] hover:text-[#171525] hover:bg-[#F7F5FF] flex items-center justify-center cursor-pointer"
              >
                <LogOut className="w-4 h-4" />
              </button>
            </div>
          ) : (
            <Link
              to="/login"
              className="btn-tactile hidden sm:inline-flex items-center justify-center px-3.5 py-2 rounded-lg bg-white text-[#171525] border border-[#D4CCE8] hover:bg-[#EEE9FF] text-sm font-semibold"
            >
              Login
            </Link>
          )}

          <button
            type="button"
            onClick={() => openQuoteModal('Private Limited Company Registration')}
            className="btn-tactile inline-flex items-center justify-center gap-1.5 px-3 sm:px-4 py-2 rounded-lg bg-[#673EE4] text-white hover:bg-[#4F2BC0] text-xs sm:text-sm font-semibold shadow-sm cursor-pointer whitespace-nowrap"
          >
            <span>Get Quote</span>
          </button>

          <button
            type="button"
            onClick={() => { setSearchOpen(false); setMobileOpen((v) => !v); }}
            aria-label="Toggle mobile menu"
            aria-expanded={mobileOpen}
            className="xl:hidden inline-flex items-center justify-center w-9 h-9 sm:w-10 sm:h-10 shrink-0 rounded-lg bg-[#F7F5FF] text-[#171525] hover:bg-[#EEE9FF] cursor-pointer"
          >
            {mobileOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
          </button>
        </div>

        {/* Split-Tab Interactive Mega-Menu Panel (Sidebar Categories + 3-Col Service Grid) */}
        {activeMega && activeTab && (
          <div
            onMouseEnter={clearCloseTimer}
            onMouseLeave={handleHoverLeave}
            className="masthead-mega hidden xl:block absolute left-4 right-4 top-full pt-1.5 z-50"
          >
            <div className="max-w-5xl mx-auto bg-white rounded-2xl border border-[#EAE6F3] border-b-4 border-b-[#673EE4] shadow-2xl overflow-hidden grid grid-cols-[260px_1fr] min-h-[300px]">
              {/* Left Sidebar Sub-category Tabs */}
              <div className="bg-[#FAF9FF] border-r border-[#EAE6F3] py-2 flex flex-col">
                {activeMega.tabs.map((tab) => {
                  const isTabActive = activeTab.key === tab.key;
                  return (
                    <button
                      key={tab.key}
                      type="button"
                      onMouseEnter={() => setActiveTabKey(tab.key)}
                      onClick={() => setActiveTabKey(tab.key)}
                      className={`w-full text-left px-5 py-3 text-sm font-medium flex items-center justify-between transition-colors cursor-pointer ${
                        isTabActive
                          ? 'bg-[#673EE4] text-white font-semibold shadow-sm'
                          : 'text-[#171525] hover:bg-[#EEE9FF] hover:text-[#4F2BC0]'
                      }`}
                    >
                      <span>{tab.label}</span>
                      <ChevronRight
                        className={`w-4 h-4 ${isTabActive ? 'opacity-100' : 'opacity-30'}`}
                      />
                    </button>
                  );
                })}
              </div>

              {/* Right 3-Column Item Grid */}
              <div className="p-6 flex flex-col justify-between bg-white">
                <div>
                  <p className="text-[11px] font-bold uppercase tracking-wider text-[#673EE4] mb-3 pb-2 border-b border-[#EAE6F3]">
                    {activeTab.label}
                  </p>
                  <div className="grid grid-cols-3 gap-x-6 gap-y-2.5">
                    {activeTab.items.map((item) => (
                      <Link
                        key={`${item.label}-${item.to}`}
                        to={item.to}
                        onClick={() => setOpenMenu(null)}
                        className="px-2.5 py-2 -mx-2 rounded-lg text-sm text-[#171525] hover:bg-[#F7F5FF] hover:text-[#673EE4] font-medium transition-colors"
                      >
                        {item.label}
                      </Link>
                    ))}
                  </div>
                </div>

                <div className="pt-4 mt-4 border-t border-[#EAE6F3] flex items-center justify-between text-xs text-[#5A566E]">
                  <span>Not sure which entity or license fits best?</span>
                  <Link
                    to="/consultation"
                    onClick={() => setOpenMenu(null)}
                    className="font-semibold text-[#673EE4] hover:underline"
                  >
                    Book a free CA / CS consultation
                  </Link>
                </div>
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
                placeholder="Search Pvt Ltd, Nidhi, FCRA, CDSCO, FSSAI, BIS, Trademark, GST..."
                className="w-full bg-white border border-[#D4CCE8] rounded-lg px-4 py-2 text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
              />
              <button
                type="button"
                onClick={() => setSearchOpen(false)}
                aria-label="Close search"
                className="px-3 py-2 rounded-lg text-xs font-semibold text-[#5A566E] hover:text-[#171525] cursor-pointer"
              >
                Close
              </button>
            </div>
            {filteredServices.length > 0 && (
              <div className="mt-2 bg-white rounded-xl border border-[#EAE6F3] shadow-lg divide-y divide-[#EAE6F3]">
                {filteredServices.slice(0, 8).map((svc) => (
                  <button
                    key={svc.slug}
                    type="button"
                    onClick={() => handleSearchPick(svc.slug)}
                    className="w-full text-left px-4 py-3 hover:bg-[#F7F5FF] flex items-center justify-between gap-4 cursor-pointer"
                  >
                    <div>
                      <p className="text-sm font-semibold text-[#171525]">{svc.shortTitle}</p>
                      <p className="text-xs text-[#5A566E]">{svc.category}</p>
                    </div>
                  </button>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* Full Accordion Mobile Drawer */}
      {mobileOpen && (
        <>
          <div
            aria-hidden="true"
            onClick={() => setMobileOpen(false)}
            className="xl:hidden fixed inset-x-0 top-[60px] md:top-[72px] bottom-0 bg-black/40 backdrop-blur-[1px] z-30"
          />
          <div className="xl:hidden relative z-40 border-t border-[#EAE6F3] bg-white px-4 py-4 max-h-[calc(100dvh-60px)] md:max-h-[calc(100dvh-72px)] overflow-y-auto overscroll-contain flex flex-col gap-2.5 shadow-2xl">
            {/* Top Mobile Quick Actions: Account + Track Status */}
            <div className="grid grid-cols-2 gap-2 pb-2 border-b border-[#EAE6F3]">
              {user ? (
                <Link
                  to="/profile"
                  onClick={() => setMobileOpen(false)}
                  className="inline-flex items-center justify-center gap-2 py-2.5 px-3 rounded-xl bg-[#F7F5FF] text-[#171525] border border-[#D4CCE8] text-xs font-bold truncate"
                >
                  <User className="w-3.5 h-3.5 text-[#673EE4] shrink-0" />
                  <span className="truncate">{user.name.split(' ')[0]} · Profile</span>
                </Link>
              ) : (
                <Link
                  to="/login"
                  onClick={() => setMobileOpen(false)}
                  className="inline-flex items-center justify-center gap-1.5 py-2.5 px-3 rounded-xl bg-[#F7F5FF] text-[#171525] border border-[#D4CCE8] text-xs font-bold"
                >
                  <User className="w-3.5 h-3.5 text-[#673EE4]" />
                  <span>Client Login</span>
                </Link>
              )}
              <Link
                to="/dashboard"
                onClick={() => setMobileOpen(false)}
                className="inline-flex items-center justify-center py-2.5 px-3 rounded-xl bg-[#171525] text-white text-xs font-bold"
              >
                Track Status
              </Link>
            </div>

            {SPLIT_MEGA_MENUS.map((menu) => {
              const expanded = mobileExpanded === menu.key;
              return (
                <div
                  key={menu.key}
                  className={`rounded-xl border transition-colors ${
                    expanded ? 'border-[#673EE4]/40 bg-[#FAF9FF]' : 'border-[#EAE6F3] bg-white'
                  }`}
                >
                  <button
                    type="button"
                    onClick={() => setMobileExpanded(expanded ? null : menu.key)}
                    aria-expanded={expanded}
                    className="w-full flex items-center justify-between px-3.5 py-3 text-sm font-bold text-[#171525] cursor-pointer"
                  >
                    <span>{menu.label}</span>
                    <ChevronDown
                      className={`w-4 h-4 transition-transform ${expanded ? 'rotate-180 text-[#673EE4]' : 'text-[#5A566E]'}`}
                    />
                  </button>
                  {expanded && (
                    <div className="px-3.5 pb-3.5 pt-1 flex flex-col gap-3.5 border-t border-[#EAE6F3]/80">
                      {menu.tabs.map((tab) => (
                        <div key={tab.key}>
                          <p className="text-[11px] font-bold uppercase tracking-wider text-[#673EE4] mb-1.5">
                            {tab.label}
                          </p>
                          <div className="grid grid-cols-1 sm:grid-cols-2 gap-1">
                            {tab.items.map((item) => (
                              <Link
                                key={`${item.label}-${item.to}`}
                                to={item.to}
                                onClick={() => setMobileOpen(false)}
                                className="py-2 px-2.5 rounded-lg bg-white border border-[#EAE6F3]/70 text-xs font-medium text-[#171525] active:bg-[#EEE9FF] active:text-[#673EE4] flex items-center justify-between"
                              >
                                <span>{item.label}</span>
                                <ChevronRight className="w-3.5 h-3.5 text-[#673EE4]/60 shrink-0" />
                              </Link>
                            ))}
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              );
            })}

            <div className="grid grid-cols-2 gap-2 pt-1">
              <Link
                to="/categories"
                onClick={() => setMobileOpen(false)}
                className="py-2.5 px-3 rounded-xl border border-[#EAE6F3] bg-[#FAF9FF] text-xs font-bold text-[#171525] text-center"
              >
                Categories
              </Link>
              <Link
                to="/services"
                onClick={() => setMobileOpen(false)}
                className="py-2.5 px-3 rounded-xl border border-[#EAE6F3] bg-[#FAF9FF] text-xs font-bold text-[#171525] text-center"
              >
                All Services
              </Link>
              <Link
                to="/entity-finder"
                onClick={() => setMobileOpen(false)}
                className="py-2.5 px-3 rounded-xl border border-[#EAE6F3] bg-[#FAF9FF] text-xs font-bold text-[#171525] text-center"
              >
                Entity Finder
              </Link>
              <Link
                to="/how-it-works"
                onClick={() => setMobileOpen(false)}
                className="py-2.5 px-3 rounded-xl border border-[#EAE6F3] bg-[#FAF9FF] text-xs font-bold text-[#171525] text-center"
              >
                How It Works
              </Link>
              <Link
                to="/tools"
                onClick={() => setMobileOpen(false)}
                className="py-2.5 px-3 rounded-xl border border-[#EAE6F3] bg-[#FAF9FF] text-xs font-bold text-[#171525] text-center"
              >
                Tax Calculators
              </Link>
              <Link
                to="/consultation"
                onClick={() => setMobileOpen(false)}
                className="py-2.5 px-3 rounded-xl border border-[#673EE4]/30 bg-[#EEE9FF] text-xs font-bold text-[#4F2BC0] text-center"
              >
                Book Call
              </Link>
            </div>

            {user && (
              <button
                type="button"
                onClick={() => {
                  logout();
                  setMobileOpen(false);
                }}
                className="mt-1 w-full py-2.5 rounded-xl border border-[#EAE6F3] text-xs font-semibold text-[#5A566E] hover:text-[#171525]"
              >
                Log out ({user.name})
              </button>
            )}
          </div>
        </>
      )}
    </header>
  );
}
