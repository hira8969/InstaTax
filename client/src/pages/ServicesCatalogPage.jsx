import React from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { ArrowRight, ArrowUpRight, ChevronRight, Search } from 'lucide-react';
import { useApp } from '../context/AppContext';
import ServiceIcon from '../components/ui/ServiceIcon';
import { matchesService, serviceGroups } from '../data/serviceDirectory';
import '../discovery.css';

export default function ServicesCatalogPage() {
  const { services, servicesStatus, openQuoteModal } = useApp();
  const [params, setParams] = useSearchParams();
  const query = params.get('q') || '';
  const selected = params.get('category') || '';
  const group = serviceGroups.find((item) => item.category === selected);
  const filtered = services.filter((service) =>
    (!selected || service.category === selected) && matchesService(service, query)
  );

  function updateParam(key, value) {
    setParams((previous) => {
      const next = new URLSearchParams(previous);
      if (value) next.set(key, value);
      else next.delete(key);
      return next;
    }, { replace: key === 'q', preventScrollReset: true });
  }

  return (
    <div className="service-directory">
      <section className="directory-heading">
        <div className="desk-wrap">
          <nav aria-label="Breadcrumb"><Link to="/">Home</Link><ChevronRight size={13} /><span aria-current="page">Services</span></nav>
          <h1>Business service directory</h1>
          <p>Compare registration, tax and compliance services. Open a service to check its scope, documents and filing process.</p>
          <label className="directory-search"><Search size={19} /><input type="search" value={query} aria-label="Search services in the directory" placeholder="Search by service or keyword" onChange={(event) => updateParam('q', event.target.value)} /></label>
          <Link to="/planner" className="desk-text-link mt-4">Compare two services <ArrowRight size={16} /></Link>
        </div>
      </section>
      <div className="desk-wrap directory-layout">
        <aside>
          <h2>Service categories</h2>
          <div className="directory-filter-list" aria-label="Filter by category">
            {[{ category: '', title: 'All services' }, ...serviceGroups].map((item) => (
              <button type="button" key={item.title} aria-pressed={selected === item.category}
                onClick={() => updateParam('category', item.category)}>{item.title}<ChevronRight size={14} /></button>
            ))}
          </div>
        </aside>
        <section aria-labelledby="directory-results">
          <div className="directory-results-head">
            <h2 id="directory-results">{group?.title || selected || 'All services'}</h2>
            {servicesStatus === 'ready' && <span role="status">{filtered.length} {filtered.length === 1 ? 'service' : 'services'}</span>}
          </div>
          {group && <p className="directory-group-intro">{group.description}</p>}
          {servicesStatus === 'loading' && <p role="status">Loading services…</p>}
          {servicesStatus === 'error' && <p role="alert">The service directory couldn’t load. <button className="desk-text-link" onClick={() => window.location.reload()}>Try again</button></p>}
          <div className="directory-cards">{filtered.map((service) => (
            <article key={service.slug} className="directory-card">
              <div className="directory-card-top"><span className="desk-icon"><ServiceIcon name={service.icon} /></span><span>{service.category}</span></div>
              <h3><Link to={`/services/${service.slug}`}>{service.shortTitle}</Link></h3>
              <p>{service.shortDescription}</p>
              <div className="directory-facts">
                {service.startingFeeDisplay && <span>Starting fee <strong>{service.startingFeeDisplay}</strong></span>}
                {service.timelineDisplay && <span>Timeline <strong>{service.timelineDisplay}</strong></span>}
              </div>
              <div className="directory-card-actions">
                <Link className="desk-text-link" to={`/services/${service.slug}`}>View details <ArrowRight size={14} /></Link>
                <button onClick={() => openQuoteModal(service.slug)} type="button" aria-label={`Get a quote for ${service.shortTitle}`}>Get a quote <ArrowUpRight size={14} /></button>
              </div>
            </article>
          ))}</div>
          {servicesStatus === 'ready' && !filtered.length && <div className="directory-empty"><h3>No matching services</h3><p>Try a different keyword or clear the filters to see all services.</p><button type="button" className="desk-text-link" onClick={() => setParams({})}>Clear filters <ArrowRight size={14} /></button></div>}
          {filtered.length > 0 && <p className="mt-4 text-xs text-[#605d68]">* See the service details for fee inclusions, additional charges and timing.</p>}
        </section>
      </div>
    </div>
  );
}
