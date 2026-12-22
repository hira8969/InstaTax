import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { CheckCircle2, Download, FileText, Gavel, Search } from 'lucide-react';
import { STARTUP_AGREEMENTS_LIST } from '../data/fullServiceCatalog';

function downloadAgreementOutline(item) {
  const body = `INSTATAX.AI — STARTUP LEGAL DRAFTING OUTLINE\n` +
    `Template #${item.id}: ${item.title}\n` +
    `Category: ${item.category}\n` +
    `Prepared by: InstaTax.ai Legal Facilitation Desk (TSMTX Solutions Pvt. Ltd.)\n\n` +
    `KEY RECOMMENDED CLAUSES TO CUSTOMIZE BEFORE SIGNING:\n` +
    `1. Parties & Definitions (Full legal entity names, CIN/PAN, registered offices).\n` +
    `2. Scope of Engagement / Consideration / Vesting Schedule (Exact deliverables & dates).\n` +
    `3. Intellectual Property Ownership & Assignment (Clear ownership by the Company).\n` +
    `4. Confidentiality & Non-Disclosure Obligations (Aligned with Indian Contract Act & DPDPA 2023).\n` +
    `5. Term, Termination Notice & Dispute Resolution (Jurisdiction & Arbitration clause).\n\n` +
    `DISCLAIMER: For general structural reference only. Request a lawyer-reviewed customized draft at https://insta-tax.vercel.app/services/legal-agreements\n`;

  const blob = new Blob([body], { type: 'text/plain;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = `InstaTax-${item.title.toLowerCase().replace(/[^a-z0-9]+/g, '-')}.txt`;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  URL.revokeObjectURL(url);
}

export default function AgreementsLibraryPage() {
  const [search, setSearch] = useState('');
  const [cat, setCat] = useState('All');

  const categories = ['All', ...new Set(STARTUP_AGREEMENTS_LIST.map((a) => a.category))];

  const filtered = STARTUP_AGREEMENTS_LIST.filter(
    (a) =>
      (cat === 'All' || a.category === cat) &&
      (a.title.toLowerCase().includes(search.toLowerCase()) ||
        a.category.toLowerCase().includes(search.toLowerCase()))
  );

  return (
    <div className="bg-[#FAF9FF] min-h-screen py-8 sm:py-12 md:py-16">
      <div className="max-w-[1440px] mx-auto px-4 md:px-8">
        <div className="max-w-3xl mb-6 sm:mb-8">
          <span className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[#673EE4] mb-2">
            <Gavel className="w-4 h-4" />
            <span>Startup Legal Starter Kit</span>
          </span>
          <h1 className="text-2xl sm:text-4xl lg:text-5xl font-extrabold text-[#171525] tracking-tight">
            21 Essential Legal Agreement Outlines for Indian Startups
          </h1>
          <p className="text-sm sm:text-base text-[#5A566E] mt-2.5 sm:mt-3">
            Download practical clause checklists covering Co-Founder splits, NDAs, HR offer letters, SaaS contracts, and investor term sheets — or request custom lawyer-reviewed drafting.
          </p>

          <div className="mt-6 flex flex-col sm:flex-row gap-3">
            <div className="relative flex-1">
              <Search className="w-4 h-4 text-[#5A566E] absolute left-3.5 top-1/2 -translate-y-1/2" />
              <input
                type="search"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Search agreements (NDA, Founders, Offer Letter, SHA)..."
                className="w-full pl-10 pr-4 py-2.5 rounded-xl bg-white border border-[#D4CCE8] text-sm text-[#171525]"
              />
            </div>
            <Link
              to="/services/legal-agreements"
              className="btn-tactile inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded-xl bg-[#673EE4] hover:bg-[#4F2BC0] text-white text-sm font-semibold shrink-0"
            >
              <span>Request Custom Lawyer Draft</span>
            </Link>
          </div>
        </div>

        <div className="flex overflow-x-auto sm:flex-wrap no-scrollbar gap-2 pb-1 mb-6 sm:mb-8">
          {categories.map((c) => (
            <button
              key={c}
              type="button"
              onClick={() => setCat(c)}
              className={`shrink-0 whitespace-nowrap px-3.5 py-2 rounded-full sm:rounded-lg text-xs font-semibold border cursor-pointer transition-colors ${
                cat === c
                  ? 'bg-[#673EE4] text-white border-[#673EE4]'
                  : 'bg-white text-[#171525] border-[#EAE6F3] hover:border-[#673EE4]'
              }`}
            >
              {c}
            </button>
          ))}
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
          {filtered.map((item) => (
            <article
              key={item.id}
              className="bg-white rounded-2xl border border-[#EAE6F3] p-5 flex flex-col justify-between gap-4 shadow-sm hover:border-[#673EE4] transition-colors"
            >
              <div>
                <div className="flex items-center justify-between text-xs mb-2">
                  <span className="font-bold text-[#673EE4]">{item.category}</span>
                  <span className="px-2 py-0.5 rounded-full bg-[#EEE9FF] text-[#4F2BC0] font-semibold">
                    #{String(item.id).padStart(2, '0')}
                  </span>
                </div>
                <h2 className="text-base font-bold text-[#171525] leading-snug flex items-start gap-2">
                  <FileText className="w-4 h-4 text-[#673EE4] shrink-0 mt-1" />
                  <span>{item.title}</span>
                </h2>
              </div>

              <div className="pt-3 border-t border-[#EAE6F3] flex items-center justify-between gap-2">
                <span className="inline-flex items-center gap-1 text-xs text-emerald-700 font-semibold">
                  <CheckCircle2 className="w-3.5 h-3.5" /> Free Outline
                </span>
                <button
                  type="button"
                  onClick={() => downloadAgreementOutline(item)}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-[#F7F5FF] hover:bg-[#673EE4] text-[#4F2BC0] hover:text-white text-xs font-semibold transition-colors cursor-pointer"
                >
                  <Download className="w-3.5 h-3.5" />
                  <span>Download</span>
                </button>
              </div>
            </article>
          ))}
        </div>
      </div>
    </div>
  );
}
