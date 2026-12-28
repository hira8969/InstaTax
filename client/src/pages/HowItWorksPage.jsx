import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { Check, ChevronDown, ClipboardList, FileCheck2, Headphones, X } from 'lucide-react';
import { useApp } from '../context/AppContext';

const STEPS = [
  {
    num: '01',
    title: 'Choose a Service',
    desc: 'Browse clear scope, starting facilitation fee, and required KYC records.',
  },
  {
    num: '02',
    title: 'Get Itemized Quote',
    desc: 'Confirm professional fee and actual government challan / stamp duty upfront.',
  },
  {
    num: '03',
    title: 'Upload Documents Online',
    desc: 'Submit PAN, Aadhaar, and address proof in your encrypted client vault.',
  },
  {
    num: '04',
    title: 'Track Live Milestones',
    desc: 'Follow SRN / ARN stages online until your final certificate is delivered.',
  },
];

const FAQS = [
  {
    q: 'How do I choose between Private Limited, LLP, and OPC?',
    a: 'Use our Smart Entity Finder page to match founder count, funding plans, and liability needs in 30 seconds, or book a free CA/CS discovery call.',
  },
  {
    q: 'What does my quote include?',
    a: 'Every quote clearly separates InstaTax professional facilitation fees from statutory government fees and state stamp duties — zero surprise add-ons.',
  },
  {
    q: 'Do I have to visit any government office?',
    a: 'No. Digital signatures, document verification, form drafting, and portal submissions happen 100% online across India.',
  },
  {
    q: 'How do I track my order after submitting?',
    a: 'Use your Reference ID (e.g., ITX-2026-8492) on the Track Status portal to see completed stages and upload pending documents.',
  },
];

export default function HowItWorksPage() {
  const { openQuoteModal } = useApp();
  const [activeTab, setActiveTab] = useState('steps'); // 'steps' | 'compare' | 'faqs'
  const [openFaq, setOpenFaq] = useState(0);

  return (
    <div className="bg-[#F7F5FF] min-h-screen py-6 sm:py-12 pb-24 md:pb-16">
      <div className="max-w-[1080px] mx-auto px-4 md:px-8 space-y-5 sm:space-y-6">
        <div>
          <span className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[#673EE4] mb-1.5">
            <ClipboardList className="w-3.5 h-3.5" />
            <span>Process &amp; FAQs</span>
          </span>
          <h1 className="text-2xl sm:text-4xl font-extrabold text-[#171525] tracking-tight">
            How InstaTax.ai Works
          </h1>
          <p className="text-xs sm:text-sm text-[#5A566E] mt-1">
            Simple 4-step online execution, transparent pricing, and real-time tracking.
          </p>
        </div>

        {/* Clean Segmented Tab Switcher (fits 100% cleanly on mobile without scroll) */}
        <div role="tablist" aria-label="How it works sections" className="grid grid-cols-3 gap-1 p-1 rounded-2xl bg-white border border-[#EAE6F3] shadow-[0_2px_10px_rgba(23,21,37,0.03)] sm:inline-grid sm:w-auto">
          {[
            { id: 'steps', label: '4 Steps' },
            { id: 'compare', label: 'Why Us' },
            { id: 'faqs', label: 'FAQs' },
          ].map((tab) => (
            <button
              key={tab.id}
              type="button"
              role="tab"
              aria-selected={activeTab === tab.id}
              onClick={() => setActiveTab(tab.id)}
              className={`px-3 sm:px-5 py-2.5 rounded-xl text-xs sm:text-sm font-bold transition-all active:scale-95 cursor-pointer ${
                activeTab === tab.id
                  ? 'bg-[#673EE4] text-white shadow-[0_4px_12px_rgba(103,62,228,0.28)]'
                  : 'text-[#5A566E] hover:text-[#171525]'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>

        {/* Tab 1: 4-Step Process */}
        {activeTab === 'steps' && (
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3.5 sm:gap-5">
            {STEPS.map((s) => (
              <div
                key={s.num}
                className="bg-white rounded-2xl border border-[#EAE6F3] border-t-2 border-t-[#673EE4] p-5 flex items-start gap-3.5 shadow-[0_3px_12px_rgba(23,21,37,0.03)] hover:border-[#C4B5FD] hover:border-t-[#673EE4] hover:-translate-y-0.5 hover:shadow-[0_12px_28px_rgba(103,62,228,0.09)] transition-all"
              >
                <span className="w-9 h-9 rounded-xl bg-[#EEE9FF] text-[#673EE4] font-extrabold text-sm flex items-center justify-center shrink-0">
                  {s.num}
                </span>
                <div>
                  <h2 className="text-base font-bold text-[#171525]">{s.title}</h2>
                  <p className="text-xs sm:text-sm text-[#5A566E] mt-1 leading-relaxed">{s.desc}</p>
                </div>
              </div>
            ))}
          </div>
        )}

        {/* Tab 2: InstaTax vs Traditional */}
        {activeTab === 'compare' && (
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="rounded-2xl bg-white border-2 border-[#673EE4] p-5 space-y-2.5 shadow-[0_10px_28px_rgba(103,62,228,0.1)]">
              <p className="text-xs font-extrabold uppercase tracking-wider text-[#673EE4]">
                InstaTax.ai Digital Desk
              </p>
              {[
                'Itemized government & professional fees upfront',
                'Dedicated CA, CS or IP Attorney coordinator',
                'Live SRN / ARN milestone tracker & vault',
                'DPDPA 2023 compliant encrypted records',
              ].map((pt) => (
                <div key={pt} className="flex items-start gap-2 text-xs sm:text-sm text-[#171525]">
                  <Check className="w-4 h-4 text-[#16A36A] shrink-0 mt-0.5" />
                  <span>{pt}</span>
                </div>
              ))}
            </div>

            <div className="rounded-2xl bg-white border border-[#EAE6F3] p-5 space-y-2.5">
              <p className="text-xs font-extrabold uppercase tracking-wider text-slate-500">
                Offline Agencies
              </p>
              {[
                'Hidden add-on charges mid-application',
                'Fragmented follow-ups over calls & paper',
                'No live milestone or pending-doc visibility',
                'No automated statutory due-date calendar',
              ].map((pt) => (
                <div key={pt} className="flex items-start gap-2 text-xs sm:text-sm text-[#5A566E]">
                  <X className="w-4 h-4 text-rose-500 shrink-0 mt-0.5" />
                  <span>{pt}</span>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Tab 3: Common FAQs */}
        {activeTab === 'faqs' && (
          <div className="space-y-2.5">
            {FAQS.map((item, idx) => {
              const open = openFaq === idx;
              return (
                <div
                  key={item.q}
                  className={`bg-white rounded-2xl border overflow-hidden transition-colors ${
                    open ? 'border-[#C4B5FD] shadow-[0_8px_22px_rgba(103,62,228,0.08)]' : 'border-[#EAE6F3]'
                  }`}
                >
                  <button
                    type="button"
                    aria-expanded={open}
                    onClick={() => setOpenFaq(open ? -1 : idx)}
                    className="w-full px-4 py-3.5 text-left flex items-center justify-between gap-3 cursor-pointer"
                  >
                    <span className="text-xs sm:text-sm font-bold text-[#171525]">{item.q}</span>
                    <ChevronDown
                      className={`w-4 h-4 text-[#673EE4] shrink-0 transition-transform ${
                        open ? 'rotate-180' : ''
                      }`}
                    />
                  </button>
                  {open && (
                    <p className="px-4 pb-4 text-xs sm:text-sm text-[#5A566E] leading-relaxed border-t border-[#EAE6F3] pt-2.5">
                      {item.a}
                    </p>
                  )}
                </div>
              );
            })}
          </div>
        )}

        {/* Next Page Actions */}
        <div className="grid grid-cols-2 gap-3 pt-1">
          <Link
            to="/dashboard?ref=ITX-2026-8492"
            className="py-3 px-4 rounded-xl bg-[#171525] text-white text-xs sm:text-sm font-bold inline-flex items-center justify-center gap-2 active:scale-95 transition-transform shadow-[0_8px_20px_rgba(23,21,37,0.16)]"
          >
            <FileCheck2 className="w-4 h-4 text-[#C4B5FD]" />
            <span>Live Tracker</span>
          </Link>
          <button
            type="button"
            onClick={() => openQuoteModal('private-limited-company')}
            className="py-3 px-4 rounded-xl bg-[#673EE4] hover:bg-[#4F2BC0] text-white text-xs sm:text-sm font-bold inline-flex items-center justify-center gap-2 active:scale-95 transition-all shadow-[0_8px_20px_rgba(103,62,228,0.28)] cursor-pointer"
          >
            <Headphones className="w-4 h-4" />
            <span>Book Free Call</span>
          </button>
        </div>
      </div>
    </div>
  );
}

