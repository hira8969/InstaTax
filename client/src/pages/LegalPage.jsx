import React from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft, ShieldCheck } from 'lucide-react';
import { LEGAL_DOCUMENTS } from '../data/legalContent';

export default function LegalPage({ docKey }) {
  const doc = LEGAL_DOCUMENTS[docKey] || LEGAL_DOCUMENTS.privacy;

  return (
    <div className="bg-[#F7F5FF] min-h-screen py-12 md:py-16">
      <div className="max-w-4xl mx-auto px-4 md:px-8">
        <div className="mb-6">
          <Link
            to="/"
            className="inline-flex items-center gap-1.5 text-sm font-semibold text-[#5A566E] hover:text-[#171525]"
          >
            <ArrowLeft className="w-4 h-4" />
            <span>Back to Home</span>
          </Link>
        </div>

        <article className="bg-white rounded-2xl border border-[#EAE6F3] shadow-sm p-6 sm:p-10 md:p-12">
          <header className="pb-6 border-b border-[#EAE6F3] mb-8">
            <div className="inline-flex items-center gap-2 text-xs font-bold uppercase tracking-widest text-[#673EE4] mb-2">
              <ShieldCheck className="w-4 h-4" />
              <span>TSMTX Solutions Private Limited</span>
            </div>
            <h1 className="text-3xl sm:text-4xl font-extrabold text-[#171525] tracking-tight">
              {doc.title}
            </h1>
            <p className="text-sm font-medium text-[#5A566E] mt-2">{doc.subtitle}</p>
          </header>

          {docKey === 'disclaimer' && (
            <div className="mb-8 rounded-xl bg-[#F7F5FF] border border-[#D4CCE8] p-5 flex items-start gap-3">
              <ShieldCheck className="w-5 h-5 text-[#673EE4] shrink-0 mt-0.5" />
              <p className="text-sm text-[#171525] leading-relaxed">
                <strong className="font-bold">Platform Facilitation Notice:</strong> InstaTax.ai is a
                technology-enabled business facilitation platform connecting founders with independent
                qualified Chartered Accountants, Company Secretaries, and legal professionals. Not
                affiliated with any government authority.
              </p>
            </div>
          )}

          <nav className="policy-nav" aria-label="On this page">
            {doc.sections.map((sec, index) => <a key={sec.heading} href={'#section-' + (index + 1)}>{sec.heading}</a>)}
          </nav>
          <div className="flex flex-col gap-7">
            {doc.sections.map((sec, index) => (
              <section key={sec.heading} id={'section-' + (index + 1)}>
                <h2 className="text-lg font-bold text-[#171525] mb-2">{sec.heading}</h2>
                <p className="text-sm sm:text-base text-[#5A566E] leading-relaxed">{sec.body}</p>
              </section>
            ))}
          </div>
        </article>
      </div>
    </div>
  );
}

