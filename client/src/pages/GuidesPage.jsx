import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { BookOpen, ChevronRight, FileText, Search } from 'lucide-react';

const GUIDES = [
  {
    slug: 'private-limited-vs-llp-india',
    category: 'Incorporation',
    readTime: '6 min read',
    title: 'Private Limited vs LLP vs OPC: Choosing the Right Entity in 2026',
    summary:
      'Break down liability rules, MCA annual filings, angel/VC fundability, dividend taxation, and stamp duty differences before committing your structure.',
    ctaTo: '/services/private-limited-company',
    ctaLabel: 'Explore Pvt Ltd Setup',
  },
  {
    slug: 'gst-registration-checklist',
    category: 'GST & Indirect Tax',
    readTime: '5 min read',
    title: 'GST Registration & Input Tax Credit Readiness for D2C & SaaS Startups',
    summary:
      'Verify threshold rules, virtual office NOC acceptance, HSN/SAC codes, and monthly GSTR-1 vs GSTR-3B reconciliation essentials.',
    ctaTo: '/services/gst-registration',
    ctaLabel: 'Start GST Registration',
  },
  {
    slug: 'trademark-classes-india',
    category: 'IPR & Brand Protection',
    readTime: '7 min read',
    title: 'Trademark Classification & Section 9 / 11 Examination Guide',
    summary:
      'Understand Nice Classes 9, 35, 41 & 42, how IP India examines distinctiveness, and what user-affidavit proofs defeat objections.',
    ctaTo: '/services/trademark-registration',
    ctaLabel: 'File Trademark Application',
  },
  {
    slug: 'ngo-section8-12a-80g',
    category: 'Non-Profit & CSR',
    readTime: '6 min read',
    title: 'Section 8 NGO Compliance Roadmap: Darpan, 12AB, 80G & CSR-1',
    summary:
      'Step-by-step guidance for non-profits unlocking corporate CSR grants and donor tax deductions without compliance bottlenecks.',
    ctaTo: '/services/section-8-company',
    ctaLabel: 'Explore Section 8 Setup',
  },
  {
    slug: 'import-export-iec-ad-code',
    category: 'Global Trade',
    readTime: '5 min read',
    title: 'Exporter Checklist: DGFT IEC, ICEGATE AD Code & APEDA / RCMC',
    summary:
      'Connect your bank AD Code to port customs, avoid IEC deactivation under annual April–June e-KYC, and claim RoDTEP benefits.',
    ctaTo: '/services/import-export-code',
    ctaLabel: 'Apply for IEC',
  },
  {
    slug: 'annual-roc-audit-calendar',
    category: 'ROC & Statutory',
    readTime: '4 min read',
    title: 'Post-Incorporation 180-Day & Annual ROC Checklist for Indian Companies',
    summary:
      'Track INC-20A commencement, ADT-1 auditor appointment, DIR-3 KYC, DPT-3, AOC-4, and MGT-7 deadlines penalty-free.',
    ctaTo: '/compliance-calendar',
    ctaLabel: 'Open Compliance Calendar',
  },
];

export default function GuidesPage() {
  const [query, setQuery] = useState('');
  const filtered = GUIDES.filter(
    (g) =>
      g.title.toLowerCase().includes(query.toLowerCase()) ||
      g.category.toLowerCase().includes(query.toLowerCase()) ||
      g.summary.toLowerCase().includes(query.toLowerCase())
  );

  return (
    <div className="bg-[#FAF9FF] min-h-screen py-12 md:py-16">
      <div className="max-w-[1440px] mx-auto px-4 md:px-8">
        <div className="max-w-3xl mb-10">
          <span className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[#673EE4] mb-2">
            <BookOpen className="w-4 h-4" />
            <span>InstaTax.ai Knowledge Hub</span>
          </span>
          <h1 className="text-3xl sm:text-5xl font-extrabold text-[#171525] tracking-tight">
            Compliance, Registration &amp; Tax Guides
          </h1>
          <p className="text-base text-[#5A566E] mt-3">
            Clear playbooks written by practising CAs and Company Secretaries covering incorporations, GST, trademarks, NGOs, and export licensing.
          </p>

          <div className="relative mt-6 max-w-md">
            <Search className="w-4 h-4 text-[#5A566E] absolute left-3.5 top-1/2 -translate-y-1/2" />
            <input
              type="search"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Filter guides (GST, Pvt Ltd, Trademark, NGO)..."
              className="w-full pl-10 pr-4 py-2.5 rounded-xl bg-white border border-[#D4CCE8] text-sm text-[#171525] focus:outline-none focus:ring-2 focus:ring-[#673EE4]"
            />
          </div>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {filtered.map((guide) => (
            <article
              key={guide.slug}
              className="bg-white rounded-2xl border border-[#EAE6F3] p-6 flex flex-col justify-between gap-5 shadow-sm hover:border-[#673EE4] transition-colors"
            >
              <div>
                <div className="flex items-center justify-between text-xs font-bold text-[#673EE4] mb-3">
                  <span>{guide.category}</span>
                  <span className="text-[#5A566E] font-medium">{guide.readTime}</span>
                </div>
                <h2 className="text-lg font-bold text-[#171525] leading-snug mb-2">{guide.title}</h2>
                <p className="text-sm text-[#5A566E] leading-relaxed">{guide.summary}</p>
              </div>
              <Link
                to={guide.ctaTo}
                className="inline-flex items-center gap-1.5 text-sm font-semibold text-[#673EE4] hover:text-[#4F2BC0]"
              >
                <FileText className="w-4 h-4" />
                <span>{guide.ctaLabel}</span>
                <ChevronRight className="w-4 h-4" />
              </Link>
            </article>
          ))}
        </div>
      </div>
    </div>
  );
}
