import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Scale, ShieldCheck, Sparkles } from 'lucide-react';

const ENTITY_ROWS = [
  ['Governing Act', 'Companies Act, 2013', 'Companies Act, 2013', 'LLP Act, 2008', 'Partnership Act', 'No separate Act'],
  ['Min. Members', '2 Directors / 2 Owners', '1 Director + Nominee', '2 Partners', '2 Partners', '1 Proprietor'],
  ['Liability', 'Limited to Shares', 'Limited to Shares', 'Limited', 'Unlimited', 'Unlimited'],
  ['VC / Equity Funding', 'Highly Preferred', 'Limited', 'Rare', 'Not Eligible', 'Not Eligible'],
  ['Annual ROC Filing', 'AOC-4 & MGT-7', 'AOC-4 & MGT-7A', 'Form 8 & 11', 'Not Required', 'Not Required'],
];

export default function EntityFinderPage() {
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

  return (
    <div className="bg-[#FAF9FF] min-h-screen py-7 sm:py-12 pb-24 md:pb-16">
      <div className="max-w-[1160px] mx-auto px-4 md:px-8 space-y-6 sm:space-y-8">
        <div>
          <span className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[#673EE4] mb-1.5">
            <Sparkles className="w-3.5 h-3.5" />
            <span>Smart Entity Finder</span>
          </span>
          <h1 className="text-2xl sm:text-4xl font-extrabold text-[#171525] tracking-tight">
            Find the Right Business Structure
          </h1>
          <p className="text-xs sm:text-sm text-[#5A566E] mt-1 max-w-xl">
            Answer 3 quick questions to match your goals with the right Indian legal entity.
          </p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 sm:gap-8 items-start">
          {/* 3 Quick Questions */}
          <div className="lg:col-span-6 bg-white rounded-2xl border border-[#EAE6F3] p-5 sm:p-6 space-y-4 shadow-xs">
            <div>
              <p className="text-xs font-bold text-[#171525] mb-2">1. How many founders?</p>
              <div className="grid grid-cols-2 gap-2">
                {[
                  { id: 'solo', label: 'Solo Founder (1)' },
                  { id: 'team', label: 'Co-Founders (2+)' },
                ].map((opt) => (
                  <button
                    key={opt.id}
                    type="button"
                    onClick={() => setRecFounders(opt.id)}
                    className={`py-2.5 px-3 rounded-xl text-xs font-semibold border cursor-pointer transition-colors ${
                      recFounders === opt.id
                        ? 'bg-[#673EE4] text-white border-[#673EE4]'
                        : 'bg-[#FAF9FF] text-[#171525] border-[#EAE6F3] hover:border-[#673EE4]'
                    }`}
                  >
                    {opt.label}
                  </button>
                ))}
              </div>
            </div>

            <div>
              <p className="text-xs font-bold text-[#171525] mb-2">2. Funding plans?</p>
              <div className="grid grid-cols-2 gap-2">
                {[
                  { id: 'vc', label: 'Angel / VC Equity' },
                  { id: 'bootstrapped', label: 'Self / Revenue' },
                ].map((opt) => (
                  <button
                    key={opt.id}
                    type="button"
                    onClick={() => setRecFunding(opt.id)}
                    className={`py-2.5 px-3 rounded-xl text-xs font-semibold border cursor-pointer transition-colors ${
                      recFunding === opt.id
                        ? 'bg-[#673EE4] text-white border-[#673EE4]'
                        : 'bg-[#FAF9FF] text-[#171525] border-[#EAE6F3] hover:border-[#673EE4]'
                    }`}
                  >
                    {opt.label}
                  </button>
                ))}
              </div>
            </div>

            <div>
              <p className="text-xs font-bold text-[#171525] mb-2">3. Top priority?</p>
              <div className="grid grid-cols-2 gap-2">
                {[
                  { id: 'limited', label: 'Limited Liability' },
                  { id: 'simple', label: 'Minimal Compliance' },
                ].map((opt) => (
                  <button
                    key={opt.id}
                    type="button"
                    onClick={() => setRecLiability(opt.id)}
                    className={`py-2.5 px-3 rounded-xl text-xs font-semibold border cursor-pointer transition-colors ${
                      recLiability === opt.id
                        ? 'bg-[#673EE4] text-white border-[#673EE4]'
                        : 'bg-[#FAF9FF] text-[#171525] border-[#EAE6F3] hover:border-[#673EE4]'
                    }`}
                  >
                    {opt.label}
                  </button>
                ))}
              </div>
            </div>
          </div>

          {/* Recommendation Result Card */}
          <div className="lg:col-span-6 bg-[#171525] text-white rounded-2xl p-5 sm:p-7 flex flex-col justify-between gap-5 shadow-md">
            <div>
              <div className="flex items-center justify-between gap-2">
                <span className="inline-flex items-center gap-1.5 text-[11px] font-bold uppercase tracking-wider text-[#B49DFF]">
                  <ShieldCheck className="w-4 h-4" /> Recommended Match
                </span>
                <span className="px-2.5 py-1 rounded-full bg-[#673EE4]/30 border border-[#8F6EF2]/40 text-xs font-bold text-[#E2F1A8]">
                  Starts {recommendation.fee}
                </span>
              </div>
              <h2 className="text-xl sm:text-2xl font-extrabold text-white mt-2">{recommendation.name}</h2>
              <p className="text-xs sm:text-sm text-slate-300 mt-1.5 leading-relaxed">{recommendation.reason}</p>
              <div className="mt-4 rounded-xl bg-white/[0.06] border border-white/10 px-3.5 py-2.5 text-xs text-slate-200">
                <span className="text-slate-400 block mb-0.5">Filings &amp; Governance</span>
                <strong>{recommendation.filings}</strong>
              </div>
            </div>

            <div className="flex flex-col sm:flex-row gap-2.5">
              <Link
                to={`/services/${recommendation.slug}`}
                className="flex-1 justify-center px-5 py-3 rounded-xl bg-[#673EE4] hover:bg-[#5730CE] text-white text-xs sm:text-sm font-bold inline-flex items-center gap-1.5"
              >
                <span>View {recommendation.name}</span>
                <ArrowRight className="w-4 h-4" />
              </Link>
              <Link
                to="/tools?tool=cost"
                className="justify-center px-4 py-3 rounded-xl bg-white/10 hover:bg-white/20 text-white text-xs sm:text-sm font-semibold inline-flex items-center"
              >
                Check Stamp Duty
              </Link>
            </div>
          </div>
        </div>

        {/* Toggleable Comparison Matrix so Phone View stays Short by Default */}
        <div className="bg-white rounded-2xl border border-[#EAE6F3] p-4 sm:p-6">
          <div className="flex items-center justify-between gap-3">
            <div className="flex items-center gap-2">
              <Scale className="w-4 h-4 text-[#673EE4]" />
              <h2 className="text-sm sm:text-lg font-bold text-[#171525]">
                5-Entity Side-by-Side Comparison
              </h2>
            </div>
            <button
              type="button"
              onClick={() => setShowMatrix((v) => !v)}
              className="px-3 py-1.5 rounded-lg bg-[#F7F5FF] text-[#673EE4] text-xs font-bold cursor-pointer"
            >
              {showMatrix ? 'Hide Table' : 'Compare All 5'}
            </button>
          </div>

          {showMatrix && (
            <div className="mt-4 overflow-x-auto border border-slate-200 rounded-xl">
              <table className="w-full min-w-[600px] text-left border-collapse text-xs">
                <thead>
                  <tr className="bg-[#171525] text-white whitespace-nowrap">
                    <th className="py-3 px-3.5 font-bold">Parameter</th>
                    <th className="py-3 px-3.5 font-bold">Pvt Ltd</th>
                    <th className="py-3 px-3.5 font-bold">OPC</th>
                    <th className="py-3 px-3.5 font-bold">LLP</th>
                    <th className="py-3 px-3.5 font-bold">Partnership</th>
                    <th className="py-3 px-3.5 font-bold">Proprietorship</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {ENTITY_ROWS.map((row) => (
                    <tr key={row[0]}>
                      <td className="py-2.5 px-3.5 font-bold text-[#171525] bg-slate-50">{row[0]}</td>
                      <td className="py-2.5 px-3.5 text-[#5A566E]">{row[1]}</td>
                      <td className="py-2.5 px-3.5 text-[#5A566E]">{row[2]}</td>
                      <td className="py-2.5 px-3.5 text-[#5A566E]">{row[3]}</td>
                      <td className="py-2.5 px-3.5 text-[#5A566E]">{row[4]}</td>
                      <td className="py-2.5 px-3.5 text-[#5A566E]">{row[5]}</td>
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

