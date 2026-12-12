import React from 'react';
import { useFilingChecklist } from '../lib/useFilingChecklist';
import { Link, useSearchParams } from 'react-router-dom';
import { ArrowRight, CheckCheck, Printer, Scale } from 'lucide-react';
import { useApp } from '../context/AppContext';
import { filingBriefs } from '../data/filingBriefs';
import { serviceGroups } from '../data/serviceDirectory';

function Checklist({ service }) {
  const { marked, toggle } = useFilingChecklist(service.slug);
  const documents = (service.documentGroups || []).flatMap(group => group.items.map(item => item.label));
  const items = [...new Set(documents.length ? documents : (serviceGroups.find(group => group.category === service.category)?.preparation || []))];
  const count = items.filter(item => marked.includes(item)).length;
  return <article className="plan-checklist">
    <div className="plan-section-title"><CheckCheck /><h2>{documents.length ? 'Document checklist' : 'Preparation checklist'}</h2></div>
    <p>{service.shortTitle} · <span aria-live="polite">{count} of {items.length} ready</span></p>
    <progress value={count} max={items.length || 1} aria-label="Checklist progress" />
    {items.map(item => <label key={item}><input type="checkbox" checked={marked.includes(item)} onChange={() => toggle(item)} /><span>{item}</span></label>)}
  </article>;
}

export default function FilingPlannerPage() {
  const { services, servicesStatus } = useApp();
  const [params, setParams] = useSearchParams();
  const first = services.find(s => s.slug === params.get('service')) || services.find(s => s.slug === 'private-limited-company') || services[0];
  const others = services.filter(s => s.slug !== first?.slug);
  const alternative = others.find(s => s.slug === params.get('compare')) || others.find(s => s.slug === 'llp-registration' && s.category === first?.category) || others.find(s => s.category === first?.category) || others[0];
  const selections = [first, alternative].filter(Boolean);
  function select(index, slug) {
    const next = new URLSearchParams(params);
    next.set(index === 0 ? 'service' : 'compare', slug);
    if (!index && slug === alternative?.slug) next.set('compare', first.slug);
    setParams(next, { preventScrollReset: true });
  }
  return <div className="service-directory filing-planner">
    <header className="plan-mast"><div className="desk-wrap">
      <Link to="/services">Service directory</Link>
      <h1>Plan your filing</h1>
      <p>Compare two services, prepare your checklist and take a copy to your first consultation.</p>
    </div></header>
    <div className="desk-wrap desk-section">
      {servicesStatus === 'loading' ? <p role="status">Loading services…</p> : !first ? <p role="alert">The catalogue is unavailable. <button onClick={() => window.location.reload()}>Retry</button></p> : <>
        <div className="plan-section-title"><Scale /><h2>Compare services</h2></div>
        <div className="plan-pickers">{selections.map((service, index) => <label key={index}>
          {index ? 'Compare with' : 'My filing'}
          <select value={service.slug} onChange={event => select(index, event.target.value)}>
            {(index ? others : services).map(s => <option key={s.slug} value={s.slug}>{s.shortTitle}</option>)}
          </select>
        </label>)}</div>
        <div className="plan-table-wrap" tabIndex={0} role="region" aria-label="Service comparison">
          <table><thead><tr><th scope="col">Filing details</th>{selections.map(s => <th scope="col" key={s.slug}>{s.shortTitle}</th>)}</tr></thead>
            <tbody>{[['Starting fee', 'startingFeeDisplay'], ['Fee notes', 'feeFootnote'], ['Estimated timing', 'timelineDisplay'], ['Scope', 'shortDescription']].map(([label, key]) => <tr key={key}><th scope="row">{label}</th>{selections.map(s => <td key={s.slug}>{s[key] || 'Confirm with your advisor'}</td>)}</tr>)}
            <tr><th scope="row">Explore</th>{selections.map(s => <td key={s.slug}><Link className="desk-text-link" to={'/services/' + s.slug}>Service details <ArrowRight size={14} /></Link></td>)}</tr></tbody>
          </table>
        </div>
        <div className="plan-prep-grid"><Checklist key={first.slug} service={first} />
          <aside className="plan-brief"><h2>Your advisor brief</h2><h3>{first.shortTitle}</h3>
            <p>{filingBriefs[first.slug] || first.shortDescription}</p>
            <Link className="plan-button" to={'/quote?service=' + first.slug}>Request a quote <ArrowRight size={16} /></Link>
            <button className="plan-print" onClick={() => window.print()}><Printer size={16} /> Print filing plan</button>
          </aside></div>
      </>}
    </div>
  </div>;
}
