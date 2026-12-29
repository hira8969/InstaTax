import React from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { ChevronLeft, ChevronRight, Search, X } from 'lucide-react';
import { useApp } from '../context/AppContext';
import ServiceIcon from '../components/ui/ServiceIcon';
import { matchesService, serviceGroups } from '../data/serviceDirectory';
import { SITE_URL, usePageSeo } from '../lib/seo';
import '../discovery.css';

const PAGE_SIZE = 8;

function getPageItems(current, total) {
  if (total <= 5) return Array.from({ length: total }, (_, i) => i + 1);
  if (current <= 3) return [1, 2, 3, '…', total];
  if (current >= total - 2) return [1, '…', total - 2, total - 1, total];
  return [1, '…', current - 1, current, current + 1, '…', total];
}

export default function ServicesCatalogPage() {
  const { services, servicesStatus, openQuoteModal } = useApp();
  const [params, setParams] = useSearchParams();
  const query = params.get('q') || '';
  const selected = params.get('category') || '';
  const rawPage = Math.max(1, parseInt(params.get('page') || '1', 10) || 1);

  const group = serviceGroups.find((item) => item.category === selected);
  const filtered = services.filter(
    (service) => (!selected || service.category === selected) && matchesService(service, query)
  );

  const totalPages = Math.max(1, Math.ceil(filtered.length / PAGE_SIZE));
  const currentPage = Math.min(rawPage, totalPages);
  const pagedServices = filtered.slice((currentPage - 1) * PAGE_SIZE, currentPage * PAGE_SIZE);
  const pageItems = getPageItems(currentPage, totalPages);

  usePageSeo({
    title: selected
      ? `${group?.title || selected} Services Online | InstaTax.ai`
      : 'Business Services Directory (90+ Online Filings) | InstaTax.ai',
    description: selected
      ? `${group?.description || `Explore ${selected} filings`} Compare scope, timelines, and checklists online at InstaTax.ai.`
      : 'Compare Private Limited, LLP, OPC, GST, Trademark, FSSAI, BIS, ISO, and ROC annual compliance services online across India.',
    canonicalPath: selected ? `/services?category=${encodeURIComponent(selected)}` : '/services',
    robots: query ? 'noindex, follow' : 'index, follow',
    jsonLd: {
      '@context': 'https://schema.org',
      '@type': 'CollectionPage',
      name: group?.title || selected || 'InstaTax.ai Business Services Directory',
      url: `${SITE_URL}/services`,
      numberOfItems: filtered.length,
    },
  });

  function updateParam(key, value) {
    setParams(
      (previous) => {
        const next = new URLSearchParams(previous);
        if (value) next.set(key, value);
        else next.delete(key);
        if (key !== 'page') next.delete('page');
        return next;
      },
      { replace: key === 'q', preventScrollReset: key === 'q' }
    );
  }

  function goToPage(pageNum) {
    updateParam('page', pageNum > 1 ? String(pageNum) : '');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  return (
    <div className="service-directory">
      <section className="directory-heading">
        <div className="desk-wrap">
          <nav aria-label="Breadcrumb">
            <Link to="/">Home</Link>
            <ChevronRight size={13} />
            <Link to="/categories" className="md:hidden">Categories</Link>
            <ChevronRight size={13} className="md:hidden" />
            <span aria-current="page">{group?.title || 'Services'}</span>
          </nav>
          <h1>{group?.title || 'Business service directory'}</h1>
          <p className="hidden sm:block">
            Compare registration, tax and compliance services. Open a service to check its scope, documents and filing process.
          </p>
          <p className="sm:hidden">
            Select a category or search across {services.length}+ online filings.
          </p>
          <label className="directory-search">
            <Search size={18} className="shrink-0" />
            <input
              type="search"
              value={query}
              aria-label="Search services in the directory"
              placeholder="Search by service or keyword"
              onChange={(event) => updateParam('q', event.target.value)}
            />
            {query && (
              <button
                type="button"
                aria-label="Clear search"
                onClick={() => updateParam('q', '')}
                className="w-6 h-6 rounded-full bg-[#EEE9FF] text-[#4F2BC0] flex items-center justify-center shrink-0 hover:bg-[#673EE4] hover:text-white transition-colors"
              >
                <X size={13} />
              </button>
            )}
          </label>
          <div className="flex flex-wrap items-center gap-3 mt-3.5">
            <Link to="/planner" className="desk-text-link">Compare two services</Link>
            <Link to="/entity-finder" className="desk-text-link">Entity finder</Link>
          </div>
        </div>
      </section>

      <div className="desk-wrap directory-layout">
        <aside>
          <h2>Service categories</h2>
          <div className="directory-filter-list" aria-label="Filter by category">
            {[{ category: '', title: 'All services' }, ...serviceGroups].map((item) => (
              <button
                type="button"
                key={item.title}
                aria-pressed={selected === item.category}
                onClick={() => updateParam('category', item.category)}
              >
                {item.title}
                <ChevronRight size={14} />
              </button>
            ))}
          </div>
        </aside>

        <section aria-labelledby="directory-results">
          <div className="directory-results-head flex-wrap">
            <div className="flex items-center gap-2 flex-wrap">
              <h2 id="directory-results">{group?.title || selected || 'All services'}</h2>
              {(selected || query) && (
                <button
                  type="button"
                  onClick={() => setParams({})}
                  className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full bg-[#EEE9FF] text-[#4F2BC0] text-[11px] font-bold hover:bg-[#673EE4] hover:text-white transition-colors cursor-pointer"
                >
                  <X size={12} />
                  <span>Reset</span>
                </button>
              )}
            </div>
            {servicesStatus === 'ready' && (
              <span role="status">
                {filtered.length} {filtered.length === 1 ? 'service' : 'services'}
                {totalPages > 1 ? ` · Page ${currentPage}/${totalPages}` : ''}
              </span>
            )}
          </div>
          {group && <p className="directory-group-intro hidden sm:block">{group.description}</p>}
          {servicesStatus === 'loading' && <p role="status">Loading services…</p>}
          {servicesStatus === 'error' && (
            <p role="alert">
              The service directory couldn’t load.{' '}
              <button className="desk-text-link" onClick={() => window.location.reload()}>
                Try again
              </button>
            </p>
          )}

          <div className="directory-cards">
            {pagedServices.map((service) => (
              <article key={service.slug} className="directory-card group">
                <div className="directory-card-top">
                  <span className="desk-icon">
                    <ServiceIcon name={service.icon} />
                  </span>
                  <span className="px-2.5 py-1 rounded-full bg-[#F7F5FF] border border-[#EAE6F3] text-[#4F2BC0] font-bold">
                    {service.startingFeeDisplay || service.category}
                  </span>
                </div>
                <h3>
                  <Link to={`/services/${service.slug}`} className="group-hover:text-[#673EE4] transition-colors">
                    {service.shortTitle}
                  </Link>
                </h3>
                <p className="line-clamp-2">{service.shortDescription}</p>
                <div className="directory-facts">
                  {service.timelineDisplay && (
                    <span>
                      Timeline <strong>{service.timelineDisplay}</strong>
                    </span>
                  )}
                  <span>
                    Mode <strong>{service.processType || '100% Online'}</strong>
                  </span>
                </div>
                <div className="directory-card-actions">
                  <Link className="desk-text-link" to={`/services/${service.slug}`}>
                    View details
                    <ChevronRight size={14} />
                  </Link>
                  <button
                    onClick={() => openQuoteModal(service.slug)}
                    type="button"
                    aria-label={`Get a quote for ${service.shortTitle}`}
                    className="active:scale-95 transition-transform"
                  >
                    Get quote
                  </button>
                </div>
              </article>
            ))}
          </div>

          {/* Smart Compact Multi-Page Pagination */}
          {totalPages > 1 && (
            <nav
              aria-label="Services pagination"
              className="mt-7 pt-5 border-t border-[#EAE6F3] flex items-center justify-between gap-2"
            >
              <button
                type="button"
                disabled={currentPage <= 1}
                onClick={() => goToPage(currentPage - 1)}
                className="inline-flex items-center gap-1 px-3 py-2 rounded-xl border border-[#EAE6F3] bg-white text-xs font-bold text-[#171525] disabled:opacity-40 hover:border-[#673EE4] active:scale-95 transition-all cursor-pointer"
              >
                <ChevronLeft size={15} />
                <span>Prev</span>
              </button>

              <div className="flex items-center gap-1.5">
                {pageItems.map((item, idx) =>
                  item === '…' ? (
                    <span key={`ellipsis-${idx}`} className="px-1 text-xs font-bold text-[#5A566E]">
                      …
                    </span>
                  ) : (
                    <button
                      key={item}
                      type="button"
                      aria-current={item === currentPage ? 'page' : undefined}
                      onClick={() => goToPage(item)}
                      className={`w-8 h-8 rounded-xl text-xs font-bold shrink-0 active:scale-95 transition-all cursor-pointer ${
                        item === currentPage
                          ? 'bg-[#673EE4] text-white shadow-[0_4px_12px_rgba(103,62,228,0.28)]'
                          : 'bg-white border border-[#EAE6F3] text-[#171525] hover:border-[#673EE4]'
                      }`}
                    >
                      {item}
                    </button>
                  )
                )}
              </div>

              <button
                type="button"
                disabled={currentPage >= totalPages}
                onClick={() => goToPage(currentPage + 1)}
                className="inline-flex items-center gap-1 px-3 py-2 rounded-xl border border-[#EAE6F3] bg-white text-xs font-bold text-[#171525] disabled:opacity-40 hover:border-[#673EE4] active:scale-95 transition-all cursor-pointer"
              >
                <span>Next</span>
                <ChevronRight size={15} />
              </button>
            </nav>
          )}

          {servicesStatus === 'ready' && !filtered.length && (
            <div className="directory-empty items-center text-center py-10">
              <h3>No matching services</h3>
              <p>Try a different keyword or clear the filters to see all services.</p>
              <button
                type="button"
                className="px-4 py-2 rounded-xl bg-[#673EE4] text-white text-xs font-bold cursor-pointer"
                onClick={() => setParams({})}
              >
                Clear filters
              </button>
            </div>
          )}
        </section>
      </div>
    </div>
  );
}
