import React from 'react';
import { useSearchParams } from 'react-router-dom';
import { Calendar, CheckCircle2, Download, AlertTriangle } from 'lucide-react';
import { useApp } from '../context/AppContext';

const CALENDAR_ITEMS = [
  {
    category: 'GST',
    due: '10th of Next Month',
    form: 'GSTR-7 / GSTR-8',
    applicability: 'TDS/TCS Deductors & E-Commerce Operators',
    frequency: 'Monthly',
  },
  {
    category: 'GST',
    due: '11th of Next Month',
    form: 'GSTR-1 (Monthly)',
    applicability: 'Regular GST taxpayers (turnover > ₹5 Cr or opted monthly)',
    frequency: 'Monthly',
  },
  {
    category: 'GST',
    due: '13th of Month after Quarter',
    form: 'GSTR-1 (QRMP)',
    applicability: 'Quarterly Return Monthly Payment (QRMP) taxpayers',
    frequency: 'Quarterly',
  },
  {
    category: 'GST',
    due: '20th of Next Month',
    form: 'GSTR-3B (Monthly)',
    applicability: 'Summary return & net GST tax liability payment',
    frequency: 'Monthly',
  },
  {
    category: 'GST',
    due: '31st December',
    form: 'GSTR-9 & GSTR-9C',
    applicability: 'Annual GST Return & Reconciliation Statement',
    frequency: 'Annual',
  },
  {
    category: 'TDS / Payroll',
    due: '7th of Next Month',
    form: 'TDS / TCS Challan Payment',
    applicability: 'Deposit deducted TDS/TCS for previous month',
    frequency: 'Monthly',
  },
  {
    category: 'TDS / Payroll',
    due: '15th of Next Month',
    form: 'EPF ECR & ESIC Payment',
    applicability: 'Monthly Provident Fund & ESIC employer/employee contribution',
    frequency: 'Monthly',
  },
  {
    category: 'TDS / Payroll',
    due: '31 Jul / 31 Oct / 31 Jan / 31 May',
    form: 'Form 24Q & Form 26Q',
    applicability: 'Quarterly TDS returns for Salary & Vendor payments',
    frequency: 'Quarterly',
  },
  {
    category: 'ROC / MCA',
    due: '30th May',
    form: 'LLP Form 11',
    applicability: 'Annual Return of Limited Liability Partnership',
    frequency: 'Annual',
  },
  {
    category: 'ROC / MCA',
    due: '30th September',
    form: 'DIR-3 KYC / DPT-3',
    applicability: 'Annual KYC for all DIN holders & Return of Deposits',
    frequency: 'Annual',
  },
  {
    category: 'ROC / MCA',
    due: '30th October',
    form: 'AOC-4 & LLP Form 8',
    applicability: 'Financial Statements for Pvt Ltd / OPC & Statement of Accounts for LLP',
    frequency: 'Annual',
  },
  {
    category: 'ROC / MCA',
    due: '29th November',
    form: 'MGT-7 / MGT-7A',
    applicability: 'Annual Return for Private Limited & One Person Companies',
    frequency: 'Annual',
  },
  {
    category: 'Income Tax',
    due: '15 Jun / 15 Sep / 15 Dec / 15 Mar',
    form: 'Advance Tax Installments',
    applicability: 'Taxpayers with net tax liability exceeding ₹10,000',
    frequency: 'Quarterly',
  },
  {
    category: 'Income Tax',
    due: '31st July',
    form: 'ITR-1 / ITR-2 / ITR-4',
    applicability: 'Non-audit Individuals, Salaried, HUFs & Presumptive Businesses',
    frequency: 'Annual',
  },
  {
    category: 'Income Tax',
    due: '30th Sep / 31st Oct',
    form: 'Tax Audit (3CA/3CB) & ITR-3/6',
    applicability: 'Companies & Tax-Audit applicable businesses',
    frequency: 'Annual',
  },
];

const FILTERS = ['All', 'GST', 'ROC / MCA', 'TDS / Payroll', 'Income Tax'];

function calendarService(item) {
  if (item.category === 'TDS / Payroll') return item.form.startsWith('EPF') ? 'accounting-payroll' : 'tds-return-filing';
  return { GST: 'gst-return-filing', 'ROC / MCA': 'annual-roc-tax-compliance', 'Income Tax': 'income-tax-return' }[item.category];
}

const PENALTY_MAP = {
  'GSTR-7 / GSTR-8': '₹200/day late fee + 18% p.a. interest',
  'GSTR-1 (Monthly)': '₹50/day (₹20/day for Nil) + ITC block for buyers',
  'GSTR-1 (QRMP)': '₹50/day (₹20/day for Nil) late fee',
  'GSTR-3B (Monthly)': '₹50/day late fee + 18% p.a. interest u/s 50(1)',
  'GSTR-9 & GSTR-9C': '0.25% of turnover / ₹200/day capped',
  'TDS / TCS Challan Payment': '1.5% per month interest u/s 201(1A)',
  'EPF ECR & ESIC Payment': '12% p.a. interest + up to 25% damages',
  'Form 24Q & Form 26Q': '₹200/day late fee u/s 234E',
  'LLP Form 11': '₹100/day per form (no upper cap)',
  'DIR-3 KYC / DPT-3': '₹5,000 DIN reactivation fee / DIN deactivation',
  'AOC-4 & LLP Form 8': '₹100/day per form (no upper cap)',
  'MGT-7 / MGT-7A': '₹100/day per form (no upper cap)',
  'Advance Tax Installments': '1% per month interest u/s 234B & 234C',
  'ITR-1 / ITR-2 / ITR-4': 'Up to ₹5,000 late fee u/s 234F + 1% p.m. interest',
  'Tax Audit (3CA/3CB) & ITR-3/6': '0.5% of turnover (max ₹1.5 Lakh) u/s 271B',
};

function downloadIcs(item) {
  const dt = new Date();
  dt.setDate(dt.getDate() + 7);
  const stamp = dt.toISOString().replace(/[-:]/g, '').split('.')[0] + 'Z';
  const ics = [
    'BEGIN:VCALENDAR',
    'VERSION:2.0',
    'PRODID:-//InstaTax.ai//Compliance Calendar//EN',
    'BEGIN:VEVENT',
    `UID:${item.form.replace(/\W+/g, '')}@instatax.ai`,
    `DTSTAMP:${stamp}`,
    `DTSTART:${stamp}`,
    `SUMMARY:InstaTax.ai Due: ${item.form} (${item.due})`,
    `DESCRIPTION:${item.applicability} | If missed: ${PENALTY_MAP[item.form] || 'Statutory late fee applies'}`,
    'END:VEVENT',
    'END:VCALENDAR',
  ].join('\r\n');
  const blob = new Blob([ics], { type: 'text/calendar;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = `${item.form.replace(/\W+/g, '-').toLowerCase()}.ics`;
  a.click();
  URL.revokeObjectURL(url);
}

export default function ComplianceCalendarPage() {
  const { openQuoteModal } = useApp();
  const [params, setParams] = useSearchParams();
  const filter = FILTERS.includes(params.get('category')) ? params.get('category') : 'All';

  const visibleItems =
    filter === 'All'
      ? CALENDAR_ITEMS
      : CALENDAR_ITEMS.filter((item) => item.category === filter);

  return (
    <div className="bg-slate-50 min-h-screen">
      <section className="bg-white border-b border-slate-200 py-7 sm:py-10">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8 flex flex-col md:flex-row md:items-end justify-between gap-4 sm:gap-6">
          <div>
            <span className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[#673EE4] mb-2">
              <Calendar className="w-4 h-4" />
              <span>Business Compliance Calendar</span>
            </span>
            <h1 className="text-2xl sm:text-3xl md:text-4xl font-extrabold text-[#171525] tracking-tight">
              Statutory Due Dates for Indian Businesses
            </h1>
            <p className="text-xs sm:text-sm md:text-base text-[#5A566E] mt-2 max-w-2xl">
              Track monthly, quarterly, and annual statutory deadlines across GST, MCA/ROC, TDS,
              EPF/ESIC, and Income Tax to avoid late penalties.
            </p>
          </div>
          <button
            type="button"
            onClick={() => openQuoteModal('annual-roc-tax-compliance')}
            className="w-full sm:w-fit justify-center inline-flex items-center gap-2 px-5 py-2.5 rounded-lg bg-[#673EE4] text-white hover:bg-[#5730CE] text-sm font-semibold transition-colors shrink-0 cursor-pointer"
          >
            <span>Automate My Compliance</span>
          </button>
        </div>
      </section>

      <section className="max-w-[1440px] mx-auto px-4 md:px-8 py-6 sm:py-10">
        <div className="flex overflow-x-auto sm:flex-wrap no-scrollbar gap-2 pb-1 mb-5 sm:mb-6">
          {FILTERS.map((f) => (
            <button
              key={f}
              type="button"
              aria-pressed={filter === f}
              onClick={() => setParams(f === 'All' ? {} : { category: f }, { preventScrollReset: true })}
              className={`shrink-0 whitespace-nowrap px-4 py-2 rounded-full sm:rounded-lg text-xs sm:text-sm font-semibold border transition-colors cursor-pointer ${
                filter === f
                  ? 'bg-[#673EE4] text-white border-[#673EE4]'
                  : 'bg-white text-[#171525] border-slate-200 hover:border-[#673EE4]'
              }`}
            >
              {f}
            </button>
          ))}
        </div>

        {/* Mobile-First Compliance Cards on Phone Screens */}
        <div className="md:hidden grid grid-cols-1 gap-3.5">
          {visibleItems.map((item) => (
            <article
              key={`mob-${item.category}-${item.form}`}
              className="bg-white rounded-xl border border-slate-200 p-4 space-y-2.5 shadow-xs"
            >
              <div className="flex items-center justify-between gap-2">
                <span className="px-2.5 py-0.5 rounded-md bg-[#EEE9FF] text-[#673EE4] text-[11px] font-bold">
                  {item.category} · {item.frequency}
                </span>
                <span className="text-xs font-bold text-[#171525]">
                  Due: {item.due}
                </span>
              </div>
              <h2 className="text-base font-bold text-[#171525]">{item.form}</h2>
              <p className="text-xs text-[#5A566E] leading-relaxed">{item.applicability}</p>
              <div className="text-xs text-rose-700 font-medium flex items-start gap-1.5 bg-rose-50/70 rounded-lg px-2.5 py-1.5">
                <AlertTriangle className="w-3.5 h-3.5 shrink-0 mt-0.5 text-rose-500" />
                <span>{PENALTY_MAP[item.form] || 'Late fee & interest'}</span>
              </div>
              <div className="pt-2 border-t border-slate-100 flex items-center justify-between gap-3">
                <button
                  type="button"
                  onClick={() => downloadIcs(item)}
                  className="inline-flex items-center gap-1 text-xs font-semibold text-[#5A566E] hover:text-[#171525]"
                >
                  <Download className="w-3.5 h-3.5" />
                  <span>Add Calendar (.ics)</span>
                </button>
                <button
                  type="button"
                  onClick={() => openQuoteModal(calendarService(item))}
                  className="inline-flex items-center gap-1 px-3 py-1.5 rounded-lg bg-[#673EE4] text-white text-xs font-semibold"
                >
                  <CheckCircle2 className="w-3.5 h-3.5" />
                  <span>File Now</span>
                </button>
              </div>
            </article>
          ))}
        </div>

        {/* Desktop Table */}
        <div className="hidden md:block bg-white rounded-xl border border-slate-200 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="bg-slate-50 border-b border-slate-200 text-xs font-bold uppercase tracking-wider text-[#5A566E]">
                  <th className="py-3.5 px-5">Category</th>
                  <th className="py-3.5 px-5">Form / Filing</th>
                  <th className="py-3.5 px-5">Frequency</th>
                  <th className="py-3.5 px-5">Due Date</th>
                  <th className="py-3.5 px-5">Applicability</th>
                  <th className="py-3.5 px-5">If Missed (Penalty)</th>
                  <th className="py-3.5 px-5 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 text-sm">
                {visibleItems.map((item) => (
                  <tr key={`${item.category}-${item.form}`} className="hover:bg-slate-50/70">
                    <td className="py-4 px-5">
                      <span className="px-2.5 py-1 rounded-md bg-[#EEE9FF] text-[#673EE4] text-xs font-bold">
                        {item.category}
                      </span>
                    </td>
                    <td className="py-4 px-5 font-bold text-[#171525]">{item.form}</td>
                    <td className="py-4 px-5 text-xs font-medium text-[#5A566E]">
                      {item.frequency}
                    </td>
                    <td className="py-4 px-5 font-semibold text-[#171525] whitespace-nowrap">
                      {item.due}
                    </td>
                    <td className="py-4 px-5 text-xs text-[#5A566E] max-w-md">
                      {item.applicability}
                    </td>
                    <td className="py-4 px-5 text-xs text-rose-700 font-medium max-w-xs">
                      <span className="inline-flex items-start gap-1">
                        <AlertTriangle className="w-3.5 h-3.5 shrink-0 mt-0.5 text-rose-500" />
                        <span>{PENALTY_MAP[item.form] || 'Late fee & interest'}</span>
                      </span>
                    </td>
                    <td className="py-4 px-5 text-right whitespace-nowrap">
                      <div className="inline-flex items-center gap-3">
                        <button
                          type="button"
                          onClick={() => downloadIcs(item)}
                          title="Add to Google / Outlook Calendar (.ics)"
                          className="inline-flex items-center gap-1 text-xs font-semibold text-[#5A566E] hover:text-[#171525] cursor-pointer"
                        >
                          <Download className="w-3.5 h-3.5" />
                          <span>.ics</span>
                        </button>
                        <button
                          type="button"
                          onClick={() => openQuoteModal(calendarService(item))}
                          className="inline-flex items-center gap-1 text-xs font-semibold text-[#673EE4] hover:underline cursor-pointer"
                        >
                          <CheckCircle2 className="w-3.5 h-3.5" />
                          <span>File Now</span>
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </section>
    </div>
  );
}

