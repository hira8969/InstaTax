import React, { lazy, Suspense, useEffect } from 'react';
import { BrowserRouter, Navigate, Route, Routes, useLocation } from 'react-router-dom';
import { Headphones } from 'lucide-react';
import { AppProvider, useApp } from './context/AppContext';
import SiteHeader from './components/layout/SiteHeader';
import SiteFooter from './components/layout/SiteFooter';
import MobileBottomNav from './components/layout/MobileBottomNav';
import SeoManager from './components/seo/SeoManager';
import QuoteModal from './components/ui/QuoteModal';
import HomePage from './pages/HomePage';
import ServiceDetailPage from './pages/ServiceDetailPage';
import ServicesCatalogPage from './pages/ServicesCatalogPage';

const CategoriesPage = lazy(() => import('./pages/CategoriesPage'));
const EntityFinderPage = lazy(() => import('./pages/EntityFinderPage'));
const HowItWorksPage = lazy(() => import('./pages/HowItWorksPage'));
const QuotePage = lazy(() => import('./pages/QuotePage'));
const DashboardPage = lazy(() => import('./pages/DashboardPage'));
const AuthPage = lazy(() => import('./pages/AuthPage'));
const AboutPage = lazy(() => import('./pages/AboutPage'));
const LegalPage = lazy(() => import('./pages/LegalPage'));
const ToolsPage = lazy(() => import('./pages/ToolsPage'));
const FilingPlannerPage = lazy(() => import('./pages/FilingPlannerPage'));
const ComplianceCalendarPage = lazy(() => import('./pages/ComplianceCalendarPage'));
const AdminPanelPage = lazy(() => import('./pages/AdminPanelPage'));
const ProfilePage = lazy(() => import('./pages/ProfilePage'));
const LocationPage = lazy(() => import('./pages/LocationPage'));
const GuidesPage = lazy(() => import('./pages/GuidesPage'));
const ConsultationPage = lazy(() => import('./pages/ConsultationPage'));
const AgreementsLibraryPage = lazy(() => import('./pages/AgreementsLibraryPage'));
const ReviewsPage = lazy(() => import('./pages/ReviewsPage'));
const CareersPage = lazy(() => import('./pages/CareersPage'));

function ScrollManager() {
  const { pathname, hash } = useLocation();

  useEffect(() => {
    if (hash) {
      const targetId = hash.slice(1);
      const timer = setTimeout(() => {
        const el = document.getElementById(targetId);
        if (el) {
          el.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
      }, 60);
      return () => clearTimeout(timer);
    }
    window.scrollTo({ top: 0, behavior: 'instant' });
  }, [pathname, hash]);

  return null;
}

function AppShell() {
  const location = useLocation();
  const { openQuoteModal } = useApp();
  const isStandaloneFlow =
    location.pathname === '/quote' ||
    location.pathname === '/login' ||
    location.pathname === '/register' ||
    location.pathname === '/admin';

  return (
    <div className={`min-h-screen flex flex-col ${!isStandaloneFlow ? 'pb-[60px] md:pb-0' : ''}`}>
      <SeoManager />
      <ScrollManager />
      {!isStandaloneFlow && <SiteHeader />}
      <main className="flex-1">
        <Suspense fallback={<p role="status" className="masthead-inner py-16 text-sm">Loading page…</p>}>
          <Routes>
            <Route path="/" element={<HomePage />} />
            <Route path="/categories" element={<CategoriesPage />} />
            <Route path="/entity-finder" element={<EntityFinderPage />} />
            <Route path="/how-it-works" element={<HowItWorksPage />} />
            <Route path="/services" element={<ServicesCatalogPage />} />
            <Route path="/services/:slug" element={<ServiceDetailPage />} />
            <Route path="/locations/:citySlug" element={<LocationPage />} />
            <Route path="/guides" element={<GuidesPage />} />
            <Route path="/consultation" element={<ConsultationPage />} />
            <Route path="/legal-agreements-library" element={<AgreementsLibraryPage />} />
            <Route path="/reviews" element={<ReviewsPage />} />
            <Route path="/careers" element={<CareersPage />} />
            <Route path="/tools" element={<ToolsPage />} />
            <Route path="/planner" element={<FilingPlannerPage />} />
            <Route path="/compliance-calendar" element={<ComplianceCalendarPage />} />
            <Route path="/pricing" element={<Navigate to="/quote" replace />} />
            <Route path="/quote" element={<QuotePage />} />
            <Route path="/dashboard" element={<DashboardPage />} />
            <Route path="/profile" element={<ProfilePage />} />
            <Route path="/admin" element={<AdminPanelPage />} />
            <Route path="/login" element={<AuthPage />} />
            <Route path="/register" element={<AuthPage />} />
            <Route path="/about" element={<AboutPage />} />
            <Route path="/privacy" element={<LegalPage docKey="privacy" />} />
            <Route path="/terms" element={<LegalPage docKey="terms" />} />
            <Route path="/refund" element={<LegalPage docKey="refund" />} />
            <Route path="/disclaimer" element={<LegalPage docKey="disclaimer" />} />
          </Routes>
        </Suspense>
      </main>
      {!isStandaloneFlow && <SiteFooter />}
      {!isStandaloneFlow && <MobileBottomNav />}
      {!isStandaloneFlow && location.pathname !== '/' && (
        <button
          type="button"
          onClick={() => openQuoteModal('Expert Compliance Consultation')}
          aria-label="Talk to an Expert"
          className="btn-tactile hidden md:inline-flex fixed bottom-5 right-5 z-30 items-center gap-2 px-4 py-3 rounded-full bg-[#673EE4] text-white hover:bg-[#4F2BC0] shadow-xl text-xs font-bold ring-4 ring-white"
        >
          <Headphones className="w-4 h-4" />
          <span>Talk to an Expert</span>
        </button>
      )}
      <QuoteModal />
    </div>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <AppProvider>
        <AppShell />
      </AppProvider>
    </BrowserRouter>
  );
}
