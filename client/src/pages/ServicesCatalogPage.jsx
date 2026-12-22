import React from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { ChevronLeft, ChevronRight, Search } from 'lucide-react';
import { useApp } from '../context/AppContext';
import ServiceIcon from '../components/ui/ServiceIcon';
import { matchesService, serviceGroups } from '../data/serviceDirectory';
import '../discovery.css';

const PAGE_SIZE = 8;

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
            <Search size={18} />
            <input
              type="search"
              value={query}
              aria-label="Search services in the directory"
              placeholder="Search by service or keyword"
              onChange={(event) => updateParam('q', event.target.value)}
            />
          </label>
          <div className="flex flex-wrap items-center gap-4 mt-3.5">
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
          <div className="directory-results-head">
            <h2 id="directory-results">{group?.title || selected || 'All services'}</h2>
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
              <article key={service.slug} className="directory-card">
                <div className="directory-card-top">
                  <span className="desk-icon">
                    <ServiceIcon name={service.icon} />
                  </span>
                  <span>{service.startingFeeDisplay || service.category}</span>
                </div>
                <h3>
                  <Link to={`/services/${service.slug}`}>{service.shortTitle}</Link>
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
                  </Link>
                  <button
                    onClick={() => openQuoteModal(service.slug)}
                    type="button"
                    aria-label={`Get a quote for ${service.shortTitle}`}
                  >
                    Get quote
                  </button>
                </div>
              </article>
            ))}
          </div>

          {/* Multi-Page Pagination Bar */}
          {totalPages > 1 && (
            <nav
              aria-label="Services pagination"
              className="mt-6 pt-4 border-t border-[#dfdce4] flex items-center justify-between gap-2"
            >
              <button
                type="button"
                disabled={currentPage <= 1}
                onClick={() => goToPage(currentPage - 1)}
                className="inline-flex items-center gap-1 px-3 py-2 rounded-lg border border-[#dfdce4] bg-white text-xs font-bold text-[#171525] disabled:opacity-40 cursor-pointer"
              >
                <ChevronLeft size={15} />
                <span>Prev</span>
              </button>

              <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar">
                {Array.from({ length: totalPages }, (_, idx) => idx + 1).map((pageNum) => (
                  <button
                    key={pageNum}
                    type="button"
                    aria-current={pageNum === currentPage ? 'page' : undefined}
                    onClick={() => goToPage(pageNum)}
                    className={`w-8 h-8 rounded-lg text-xs font-bold shrink-0 cursor-pointer ${
                      pageNum === currentPage
                        ? 'bg-[#673EE4] text-white'
                        : 'bg-white border border-[#dfdce4] text-[#171525] hover:border-[#673EE4]'
                    }`}
                  >
                    {pageNum}
                  </button>
                ))}
              </div>

              <button
                type="button"
                disabled={currentPage >= totalPages}
                onClick={() => goToPage(currentPage + 1)}
                className="inline-flex items-center gap-1 px-3 py-2 rounded-lg border border-[#dfdce4] bg-white text-xs font-bold text-[#171525] disabled:opacity-40 cursor-pointer"
              >
                <span>Next</span>
                <ChevronRight size={15} />
              </button>
            </nav>
          )}

          {servicesStatus === 'ready' && !filtered.length && (
            <div className="directory-empty">
              <h3>No matching services</h3>
              <p>Try a different keyword or clear the filters to see all services.</p>
              <button type="button" className="desk-text-link" onClick={() => setParams({})}>
                Clear filters
              </button>
            </div>
          )}
        </section>
      </div>
    </div>
  );
}
