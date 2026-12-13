import React from 'react';
import { Briefcase, Mail, MapPin } from 'lucide-react';

const ROLES = [
  {
    title: 'Qualified Chartered Accountant (Direct & GST Practice)',
    location: 'Bhubaneswar / Hybrid',
    type: 'Full-Time',
    summary: 'Lead income tax computation, tax audits, GST reconciliations, and Virtual CFO advisory for Indian startups and MSMEs.',
  },
  {
    title: 'Company Secretary (MCA V3 & Secretarial Compliance)',
    location: 'Bhubaneswar / Remote',
    type: 'Full-Time',
    summary: 'Manage SPICe+ incorporations, annual AOC-4/MGT-7 filings, share transfers (SH-4), FEMA/FC-GPR, and board governance.',
  },
  {
    title: 'IPR Associate / Trademark Attorney',
    location: 'Remote / Pan-India',
    type: 'Full-Time',
    summary: 'Conduct clearance searches, file TM-A marks across Nice classes, and draft Section 9/11 objection & opposition replies.',
  },
  {
    title: 'Founder Compliance Coordinator',
    location: 'Bhubaneswar, Odisha',
    type: 'Full-Time',
    summary: 'Guide new founders from onboarding KYC through live ARN/SRN milestones with clear, empathetic communication.',
  },
];

export default function CareersPage() {
  return (
    <div className="bg-[#FAF9FF] min-h-screen py-12 md:py-16">
      <div className="max-w-5xl mx-auto px-4 md:px-8 space-y-10">
        <div className="space-y-3">
          <span className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[#673EE4]">
            <Briefcase className="w-4 h-4" />
            <span>Careers at TSMTX Solutions / InstaTax.ai</span>
          </span>
          <h1 className="text-3xl sm:text-5xl font-extrabold text-[#171525] tracking-tight">
            Build India&apos;s Simplest Compliance Infrastructure
          </h1>
          <p className="text-base text-[#5A566E] max-w-2xl">
            Join qualified CAs, Company Secretaries, legal specialists, and technologists transforming how Indian businesses incorporate and stay compliant.
          </p>
        </div>

        <div className="space-y-4">
          {ROLES.map((role) => (
            <article
              key={role.title}
              className="bg-white rounded-2xl border border-[#EAE6F3] p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4 shadow-sm"
            >
              <div className="space-y-1.5 max-w-2xl">
                <div className="flex flex-wrap items-center gap-2 text-xs font-semibold text-[#673EE4]">
                  <span>{role.type}</span>
                  <span>·</span>
                  <span className="inline-flex items-center gap-1 text-[#5A566E]">
                    <MapPin className="w-3.5 h-3.5" /> {role.location}
                  </span>
                </div>
                <h2 className="text-lg font-bold text-[#171525]">{role.title}</h2>
                <p className="text-sm text-[#5A566E]">{role.summary}</p>
              </div>
              <a
                href={`mailto:careers@instatax.ai?subject=${encodeURIComponent(`Application: ${role.title}`)}`}
                className="btn-tactile shrink-0 inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#673EE4] hover:bg-[#4F2BC0] text-white text-xs font-semibold"
              >
                <Mail className="w-3.5 h-3.5" />
                <span>Apply via Email</span>
              </a>
            </article>
          ))}
        </div>

        <div className="rounded-2xl bg-[#171525] text-white p-6 sm:p-8 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div>
            <h2 className="text-xl font-bold">Don&apos;t see your exact specialty?</h2>
            <p className="text-xs sm:text-sm text-slate-300 mt-1">
              Share your CV or practicing firm profile directly with our HR desk at careers@instatax.ai.
            </p>
          </div>
          <a
            href="mailto:careers@instatax.ai"
            className="shrink-0 px-5 py-2.5 rounded-xl bg-white text-[#171525] text-xs font-bold hover:bg-[#EEE9FF]"
          >
            careers@instatax.ai
          </a>
        </div>
      </div>
    </div>
  );
}
