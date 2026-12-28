import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Headphones, RotateCcw, Scale, ShieldCheck, Sparkles } from 'lucide-react';
import { useApp } from '../context/AppContext';

const ENTITY_COLS = [
  { slug: 'private-limited-company', label: 'Pvt Ltd' },
  { slug: 'one-person-company', label: 'OPC' },
  { slug: 'llp-registration', label: 'LLP' },
  { slug: 'partnership-firm', label: 'Partnership' },
  { slug: 'sole-proprietorship', label: 'Proprietorship' },
];

const ENTITY_ROWS = [
  ['Governing Act', 'Companies Act, 2013', 'Companies Act, 2013', 'LLP Act, 2008', 'Partnership Act', 'No separate Act'],
  ['Min. Members', '2 Directors / 2 Owners', '1 Director + Nominee', '2 Partners', '2 Partners', '1 Proprietor'],
  ['Liability', 'Limited to Shares', 'Limited to Shares', 'Limited', 'Unlimited', 'Unlimited'],
  ['VC / Equity Funding', 'Highly Preferred', 'Limited', 'Rare', 'Not Eligible', 'Not Eligible'],
  ['Annual ROC Filing', 'AOC-4 & MGT-7', 'AOC-4 & MGT-7A', 'Form 8 & 11', 'Not Required', 'Not Required'],
];

export default function EntityFinderPage() {
  const { openQuoteModal } = useApp();
  const [recFounders, setRecFounders] = useState('team');
  const [recFunding, setRecFunding] = useState('vc');
  const [recLiability, setRecLiability] = useState('limited');
  const [showMatrix, setShowMatrix] = useState(false);

  const recommendation = (() => {
    if (recFunding === 'vc') {
      return {
        name: 'Private Limited Company',
        slug: 'private-limited-company',
        fee: '₹1,499*',
        reason: 'Best for raising angel/VC equity, issuing ESOPs, and scaling with limited liability.',
        filings: 'MCA SPICe+ · AOC-4 & MGT-7 · Statutory Audit',
      };
    }
    if (recFounders === 'solo') {
      return recLiability === 'limited'
        ? {
            name: 'One Person Company (OPC)',
            slug: 'one-person-company',
            fee: '₹2,499*',
            reason: '100% single-owner control with separate corporate identity and limited liability.',
            filings: 'MCA SPICe+ · 1 Director + 1 Nominee · AOC-4 & MGT-7A',
          }
        : {
            name: 'Sole Proprietorship',
            slug: 'sole-proprietorship',
            fee: '₹999*',
            reason: 'Fastest, lowest-cost setup for solo freelancers, traders, and local shops.',
            filings: 'MSME Udyam / GST / Shop Act · ITR-3 or ITR-4',
          };
    }
    return recLiability === 'limited'
      ? {
          name: 'Limited Liability Partnership (LLP)',
          slug: 'llp-registration',
          fee: '₹2,499*',
          reason: 'Ideal for co-founders, agencies, and consultants wanting limited liability with lighter ROC rules.',
          filings: 'FiLLiP Incorporation · LLP Form 8 & Form 11',
        }
      : {
          name: 'Partnership Firm',
          slug: 'partnership-firm',
          fee: '₹2,499*',
          reason: 'Simple deed-based structure for family businesses and traditional co-owned ventures.',
          filings: 'Partnership Deed · Firm PAN · ITR-5',
        };
  })();

  const resetFinder = () => {
    setRecFounders('team');
    setRecFunding('vc');
    setRecLiability('limited');
  };

  return (
    <div className="bg-[#F7F5FF] min-h-screen py-6 sm:py-12 pb-24 md:pb-16">
      <div className="max-w-[1160px] mx-auto px-4 md:px-8 space-y-5 sm:space-y-8">
        <div className="flex items-end justify-between gap-3">
          <div>
            <span className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[#673EE4] mb-1.5">
              <Sparkles className="w-3.5 h-3.5" />
              <span>Smart Entity Finder</span>
            </span>
            <h1 className="text-2xl sm:text-4xl font-extrabold text-[#171525] tracking-tight">
              Find the Right Business Structure
            </h1>
            <p className="text-xs sm:text-sm text-[#5A566E] mt-1 max-w-xl">
              Answer 3 quick questions — your match updates instantly.
            </p>
          </div>
          <button
            type="button"
            onClick={resetFinder}
            className="shrink-0 inline-flex items-center gap-1 px-3 py-1.5 rounded-xl bg-white border border-[#EAE6F3] text-xs font-bold text-[#5A566E] hover:text-[#673EE4] hover:border-[#C4B5FD] active:scale-95 transition-all cursor-pointer"
          >
            <RotateCcw className="w-3.5 h-3.5" />
            <span>Reset</span>
          </button>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-12 gap-4 sm:gap-8 items-start">
          {/* 3 Quick Questions */}
          <div className="lg:col-span-6 bg-white rounded-2xl border border-[#EAE6F3] p-5 sm:p-6 space-y-4 shadow-[0_3px_14px_rgba(23,21,37,0.03)]">
            <div>
              <p className="text-xs font-bold text-[#171525] mb-2 flex items-center gap-2">
                <span className="w-5 h-5 rounded-full bg-[#EEE9FF] text-[#673EE4] text-[10px] font-extrabold inline-flex items-center justify-center">1</span>
                <span>How many founders?</span>
              </p>
              <div className="grid grid-cols-2 gap-2">
                {[
                  { id: 'solo', label: 'Solo Founder (1)' },
                  { id: 'team', label: 'Co-Founders (2+)' },
                ].map((opt) => (
                  <button
                    key={opt.id}
                    type="button"
                    onClick={() => setRecFounders(opt.id)}
                    className={`py-2.5 px-3 rounded-xl text-xs font-bold border cursor-pointer active:scale-95 transition-all ${
                      recFounders === opt.id
                        ? 'bg-[#673EE4] text-white border-[#673EE4] shadow-[0_4px_12px_rgba(103,62,228,0.28)]'
                        : 'bg-[#F7F5FF] text-[#171525] border-[#EAE6F3] hover:border-[#C4B5FD]'
                    }`}
                  >
                    {opt.label}
                  </button>
                ))}
              </div>
            </div>

            <div>
              <p className="text-xs font-bold text-[#171525] mb-2 flex items-center gap-2">
                <span className="w-5 h-5 rounded-full bg-[#EEE9FF] text-[#673EE4] text-[10px] font-extrabold inline-flex items-center justify-center">2</span>
                <span>Funding plans?</span>
              </p>
              <div className="grid grid-cols-2 gap-2">
                {[
                  { id: 'vc', label: 'Angel / VC Equity' },
                  { id: 'bootstrapped', label: 'Self / Revenue' },
                ].map((opt) => (
                  <button
                    key={opt.id}
                    type="button"
                    onClick={() => setRecFunding(opt.id)}
                    className={`py-2.5 px-3 rounded-xl text-xs font-bold border cursor-pointer active:scale-95 transition-all ${
                      recFunding === opt.id
                        ? 'bg-[#673EE4] text-white border-[#673EE4] shadow-[0_4px_12px_rgba(103,62,228,0.28)]'
                        : 'bg-[#F7F5FF] text-[#171525] border-[#EAE6F3] hover:border-[#C4B5FD]'
                    }`}
                  >
                    {opt.label}
                  </button>
                ))}
              </div>
            </div>

            <div>
              <p className="text-xs font-bold text-[#171525] mb-2 flex items-center gap-2">
                <span className="w-5 h-5 rounded-full bg-[#EEE9FF] text-[#673EE4] text-[10px] font-extrabold inline-flex items-center justify-center">3</span>
                <span>Top priority?</span>
              </p>
              <div className="grid grid-cols-2 gap-2">
                {[
                  { id: 'limited', label: 'Limited Liability' },
                  { id: 'simple', label: 'Minimal Compliance' },
                ].map((opt) => (
                  <button
                    key={opt.id}
                    type="button"
                    onClick={() => setRecLiability(opt.id)}
                    className={`py-2.5 px-3 rounded-xl text-xs font-bold border cursor-pointer active:scale-95 transition-all ${
                      recLiability === opt.id
                        ? 'bg-[#673EE4] text-white border-[#673EE4] shadow-[0_4px_12px_rgba(103,62,228,0.28)]'
                        : 'bg-[#F7F5FF] text-[#171525] border-[#EAE6F3] hover:border-[#C4B5FD]'
                    }`}
                  >
                    {opt.label}
                  </button>
                ))}
              </div>
            </div>
          </div>

          {/* Recommendation Result Card */}
          <div className="lg:col-span-6 bg-[#171525] text-white rounded-2xl p-5 sm:p-7 flex flex-col justify-between gap-5 relative overflow-hidden shadow-[0_18px_40px_rgba(23,21,37,0.25)]">
            <div aria-hidden="true" className="pointer-events-none absolute -top-12 -right-12 w-44 h-44 rounded-full bg-[#673EE4]/35 blur-3xl" />
            <div className="relative">
              <div className="flex items-center justify-between gap-2">
                <span className="inline-flex items-center gap-1.5 text-[11px] font-bold uppercase tracking-wider text-[#C4B5FD]">
                  <ShieldCheck className="w-4 h-4" /> Recommended Match
                </span>
                <span className="px-2.5 py-1 rounded-full bg-[#673EE4]/35 border border-[#9F85F7]/50 text-xs font-bold text-[#EDE9FE]">
                  Starts {recommendation.fee}
                </span>
              </div>
              <h2 className="text-xl sm:text-2xl font-extrabold text-white mt-2">{recommendation.name}</h2>
              <p className="text-xs sm:text-sm text-slate-300 mt-1.5 leading-relaxed">{recommendation.reason}</p>
              <div className="mt-4 rounded-xl bg-white/[0.06] border border-white/10 px-3.5 py-2.5 text-xs text-slate-200">
                <span className="text-[#C4B5FD] font-semibold block mb-0.5">Filings &amp; Governance</span>
                <strong>{recommendation.filings}</strong>
              </div>
            </div>

            <div className="relative flex flex-col sm:flex-row gap-2.5">
              <Link
                to={`/services/${recommendation.slug}`}
                className="flex-1 justify-center px-5 py-3 rounded-xl bg-[#673EE4] hover:bg-[#5730CE] text-white text-xs sm:text-sm font-bold inline-flex items-center gap-1.5 active:scale-95 transition-all"
              >
                <span>Explore {recommendation.name}</span>
                <ArrowRight className="w-4 h-4" />
              </Link>
              <button
                type="button"
                onClick={() => openQuoteModal(recommendation.slug)}
                className="justify-center px-4 py-3 rounded-xl bg-white/10 hover:bg-white/20 text-white text-xs sm:text-sm font-semibold inline-flex items-center gap-1.5 active:scale-95 transition-all cursor-pointer"
              >
                <Headphones className="w-4 h-4 text-[#C4B5FD]" />
                <span>Free Call</span>
              </button>
            </div>
          </div>
        </div>

        {/* Toggleable Comparison Matrix with Live Match Highlight */}
        <div className="bg-white rounded-2xl border border-[#EAE6F3] p-4 sm:p-6 shadow-[0_3px_12px_rgba(23,21,37,0.03)]">
          <div className="flex items-center justify-between gap-3">
            <div className="flex items-center gap-2">
              <span className="w-8 h-8 rounded-xl bg-[#EEE9FF] text-[#673EE4] inline-flex items-center justify-center shrink-0">
                <Scale className="w-4 h-4" />
              </span>
              <h2 className="text-sm sm:text-lg font-bold text-[#171525]">
                5-Entity Side-by-Side Comparison
              </h2>
            </div>
            <button
              type="button"
              onClick={() => setShowMatrix((v) => !v)}
              className={`px-3.5 py-1.5 rounded-xl text-xs font-bold cursor-pointer active:scale-95 transition-all ${
                showMatrix ? 'bg-[#673EE4] text-white' : 'bg-[#EEE9FF] text-[#4F2BC0]'
              }`}
            >
              {showMatrix ? 'Hide Table' : 'Compare All 5'}
            </button>
          </div>

          {showMatrix && (
            <div className="mt-4 overflow-x-auto border border-[#EAE6F3] rounded-xl">
              <table className="w-full min-w-[600px] text-left border-collapse text-xs">
                <thead>
                  <tr className="bg-[#171525] text-white whitespace-nowrap">
                    <th className="py-3 px-3.5 font-bold">Parameter</th>
                    {ENTITY_COLS.map((col) => {
                      const isMatch = col.slug === recommendation.slug;
                      return (
                        <th
                          key={col.slug}
                          className={`py-3 px-3.5 font-bold ${isMatch ? 'bg-[#673EE4] text-white' : ''}`}
                        >
                          <span>{col.label}</span>
                          {isMatch && (
                            <span className="ml-1.5 px-1.5 py-0.5 rounded bg-white/20 text-[9px] uppercase tracking-wider">
                              Match
                            </span>
                          )}
                        </th>
                      );
                    })}
                  </tr>
                </thead>
                <tbody className="divide-y divide-[#EAE6F3]">
                  {ENTITY_ROWS.map((row) => (
                    <tr key={row[0]}>
                      <td className="py-2.5 px-3.5 font-bold text-[#171525] bg-[#F7F5FF]">{row[0]}</td>
                      {ENTITY_COLS.map((col, idx) => {
                        const isMatch = col.slug === recommendation.slug;
                        return (
                          <td
                            key={col.slug}
                            className={`py-2.5 px-3.5 ${
                              isMatch ? 'bg-[#EEE9FF]/60 font-semibold text-[#171525]' : 'text-[#5A566E]'
                            }`}
                          >
                            {row[idx + 1]}
                          </td>
                        );
                      })}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

