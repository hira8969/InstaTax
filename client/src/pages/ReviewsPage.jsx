import React from 'react';
import { Link } from 'react-router-dom';
import { ShieldCheck, Star } from 'lucide-react';
import { FOUNDER_REVIEWS, WHY_INSTATAX_PILLARS } from '../data/fullServiceCatalog';

const EXTRA_REVIEWS = [
  {
    name: 'Prashant Mahajan',
    company: 'SolarGrid Infra Pvt. Ltd.',
    city: 'Pune',
    service: 'Annual ROC & Audit Retainer',
    rating: 5,
    quote:
      'Every AGM notice, AOC-4 balance sheet, and DIR-3 KYC for our three directors was scheduled and closed weeks before the statutory cutoff.',
  },
  {
    name: 'Divya Krishnan',
    company: 'PureLeaf Nutraceuticals',
    city: 'Kochi',
    service: 'Trademark & FSSAI State License',
    rating: 5,
    quote:
      'Our Class 5 brand registration faced a Section 11 query and the IP attorney drafted a thorough response that cleared publication without a hitch.',
  },
  {
    name: 'Arjun Sengupta',
    company: 'ByteCraft Studios OPC',
    city: 'Kolkata',
    service: 'OPC Incorporation & GSTIN',
    rating: 5,
    quote:
      'Started as a solo SaaS founder with zero paperwork confusion. My OPC certificate, PAN, TAN, and GSTIN were ready right on timeline.',
  },
];

export default function ReviewsPage() {
  const allReviews = [...FOUNDER_REVIEWS, ...EXTRA_REVIEWS];

  return (
    <div className="bg-white min-h-screen py-12 md:py-16">
      <div className="max-w-[1440px] mx-auto px-4 md:px-8 space-y-12">
        <div className="flex flex-col md:flex-row md:items-end justify-between gap-6 border-b border-[#EAE6F3] pb-8">
          <div className="max-w-2xl">
            <span className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[#673EE4] mb-2">
              <Star className="w-4 h-4 fill-amber-500 text-amber-500" />
              <span>Verified Client Outcomes</span>
            </span>
            <h1 className="text-3xl sm:text-5xl font-extrabold text-[#171525] tracking-tight">
              Trusted by Startups &amp; MSMEs Across India
            </h1>
            <p className="text-base text-[#5A566E] mt-3">
              Read how founders, exporters, and social enterprises experience digital compliance, incorporations, GST filings, and brand protection with InstaTax.ai.
            </p>
          </div>

          <div className="bg-[#F7F5FF] border border-[#EAE6F3] rounded-2xl px-6 py-4 flex items-center gap-4 shrink-0">
            <div>
              <p className="text-3xl font-extrabold text-[#171525] tabular-nums">4.8 / 5</p>
              <p className="text-xs font-semibold text-[#5A566E]">Verified Client Satisfaction</p>
            </div>
            <Link
              to="/quote"
              className="btn-tactile px-4 py-2.5 rounded-lg bg-[#673EE4] hover:bg-[#4F2BC0] text-white text-xs font-semibold"
            >
              Start Your Filing
            </Link>
          </div>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {allReviews.map((rev) => (
            <article
              key={`${rev.name}-${rev.city}`}
              className="rounded-2xl border border-[#EAE6F3] bg-[#FAF9FF] p-6 flex flex-col justify-between gap-5 shadow-sm"
            >
              <div>
                <div className="flex items-center justify-between text-xs mb-3">
                  <span className="inline-flex items-center gap-1 text-amber-600 font-bold">
                    <Star className="w-3.5 h-3.5 fill-amber-500 text-amber-500" />
                    <span>5.0 Rating</span>
                  </span>
                  <span className="inline-flex items-center gap-1 text-emerald-700 font-semibold">
                    <ShieldCheck className="w-3.5 h-3.5" /> Verified
                  </span>
                </div>
                <p className="text-sm text-[#171525] leading-relaxed">&ldquo;{rev.quote}&rdquo;</p>
              </div>
              <div className="pt-3 border-t border-[#EAE6F3]">
                <p className="text-sm font-bold text-[#171525]">{rev.name}</p>
                <p className="text-xs text-[#5A566E]">
                  {rev.company} · {rev.city}
                </p>
                <p className="text-[11px] font-semibold text-[#673EE4] mt-1">{rev.service}</p>
              </div>
            </article>
          ))}
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5 pt-4">
          {WHY_INSTATAX_PILLARS.map((pillar) => (
            <div key={pillar.title} className="p-5 rounded-xl bg-[#171525] text-white">
              <p className="text-xs font-bold uppercase tracking-wider text-[#B49DFF]">{pillar.metric}</p>
              <h2 className="text-base font-bold mt-1">{pillar.title}</h2>
              <p className="text-xs text-slate-300 mt-1.5 leading-relaxed">{pillar.description}</p>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
