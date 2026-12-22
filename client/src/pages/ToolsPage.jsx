import React, { useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import {
  Calculator,
  Percent,
  FileSpreadsheet,
  Search,
  CheckCircle2,
  AlertCircle,
  Building2,
  Clock,
  Landmark,
} from 'lucide-react';
import { useApp } from '../context/AppContext';

const TDS_SECTIONS = [
  { code: '194C', label: '194C — Contractor (Individual / HUF)', rate: 1 },
  { code: '194C_CO', label: '194C — Contractor (Company / Firm)', rate: 2 },
  { code: '194J_TECH', label: '194J(a) — Technical Services / Call Centre', rate: 2 },
  { code: '194J_PROF', label: '194J(b) — Professional / CA / Legal Fees', rate: 10 },
  { code: '194I_RENT', label: '194I(b) — Rent (Land / Building / Office)', rate: 10 },
  { code: '194H', label: '194H — Commission or Brokerage', rate: 2 },
];

const NIC_SAMPLES = [
  { code: '62011', title: 'Writing, modifying, testing of computer program (SaaS / Software)' },
  { code: '62020', title: 'Computer consultancy and IT facilities management' },
  { code: '47912', title: 'Retail sale via e-commerce / internet marketplaces' },
  { code: '70200', title: 'Business and management consultancy activities' },
  { code: '56101', title: 'Restaurants, cafes, and cloud kitchen food service' },
  { code: '46909', title: 'Wholesale trading and import/export distribution' },
  { code: '73100', title: 'Advertising, digital marketing, and media agencies' },
  { code: '85499', title: 'EdTech, online coaching, and skill training services' },
];

const RESTRICTED_WORDS = ['bank', 'insurance', 'national', 'india', 'reserve', 'government', 'sebi', 'bharat'];

const STATE_STAMP_DUTY = {
  Maharashtra: { moa: 1000, aoaBase: 1000, perLakh: 500, spice: 500 },
  'Delhi NCR': { moa: 200, aoaBase: 150, perLakh: 0, spice: 10 },
  Karnataka: { moa: 1000, aoaBase: 1000, perLakh: 500, spice: 20 },
  Odisha: { moa: 300, aoaBase: 300, perLakh: 150, spice: 10 },
  Gujarat: { moa: 100, aoaBase: 500, perLakh: 500, spice: 20 },
  'Tamil Nadu': { moa: 200, aoaBase: 300, perLakh: 300, spice: 20 },
  Telangana: { moa: 500, aoaBase: 1000, perLakh: 150, spice: 20 },
  'Uttar Pradesh': { moa: 500, aoaBase: 500, perLakh: 0, spice: 10 },
};

const formatINR = (num) =>
  new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 0,
  }).format(Number.isFinite(num) ? num : 0);

export default function ToolsPage() {
  const { openQuoteModal } = useApp();
  const [params, setParams] = useSearchParams();
  const requestedTool = params.get('tool');
  const activeTool = [
    'itr',
    'tds',
    'name',
    'cost',
    'gst-interest',
    'hsn',
    'trademark-search',
    'company-details',
  ].includes(requestedTool)
    ? requestedTool
    : 'gst';

  const [hsnQuery, setHsnQuery] = useState('');
  const [tmQuery, setTmQuery] = useState('');
  const [cinQuery, setCinQuery] = useState('');

  // GST State
  const [gstAmount, setGstAmount] = useState('10000');
  const [gstRate, setGstRate] = useState(18);
  const [gstType, setGstType] = useState('exclusive');
  const [supplyType, setSupplyType] = useState('intrastate');

  // Income Tax State (New Regime FY 2024-25 / AY 2025-26)
  const [annualIncome, setAnnualIncome] = useState('1200000');
  const [salaried, setSalaried] = useState(true);

  // TDS State
  const [tdsAmount, setTdsAmount] = useState('50000');
  const [tdsSection, setTdsSection] = useState(TDS_SECTIONS[3].code);

  // Name & NIC Check
  const [companyName, setCompanyName] = useState('');
  const [nicQuery, setNicQuery] = useState('');

  // Incorporation Stamp Duty & ROC Cost State
  const [incState, setIncState] = useState('Maharashtra');
  const [authCapital, setAuthCapital] = useState(100000);
  const [directorsCount, setDirectorsCount] = useState(2);

  // GST Interest Sec 50(1) State
  const [gstLateCgst, setGstLateCgst] = useState('15000');
  const [gstLateSgst, setGstLateSgst] = useState('15000');
  const [gstLateIgst, setGstLateIgst] = useState('0');
  const [gstDaysLate, setGstDaysLate] = useState('15');

  // GST Calculation
  const rawGstAmt = Math.max(0, Number(gstAmount) || 0);
  const netPrice =
    gstType === 'exclusive' ? rawGstAmt : rawGstAmt / (1 + gstRate / 100);
  const totalGst =
    gstType === 'exclusive' ? (rawGstAmt * gstRate) / 100 : rawGstAmt - netPrice;
  const grossPrice = gstType === 'exclusive' ? rawGstAmt + totalGst : rawGstAmt;

  // Income Tax Calculation (New Regime Slabs FY 2024-25)
  const grossInc = Math.max(0, Number(annualIncome) || 0);
  const stdDeduction = salaried ? Math.min(75000, grossInc) : 0;
  const taxableInc = Math.max(0, grossInc - stdDeduction);

  const calcNewRegimeTax = (inc) => {
    if (inc <= 700000) return 0; // Section 87A rebate up to 7L
    let tax = 0;
    const slabs = [
      [300000, 0],
      [400000, 0.05],
      [300000, 0.1],
      [200000, 0.15],
      [300000, 0.2],
      [Infinity, 0.3],
    ];
    let remaining = inc;
    for (const [limit, rate] of slabs) {
      if (remaining <= 0) break;
      const chunk = Math.min(remaining, limit);
      tax += chunk * rate;
      remaining -= chunk;
    }
    return tax;
  };
  const baseTax = calcNewRegimeTax(taxableInc);
  const cess = baseTax * 0.04;
  const totalTax = baseTax + cess;

  // TDS Calculation
  const selectedTds = TDS_SECTIONS.find((s) => s.code === tdsSection) || TDS_SECTIONS[0];
  const rawTdsAmt = Math.max(0, Number(tdsAmount) || 0);
  const tdsDeducted = (rawTdsAmt * selectedTds.rate) / 100;
  const netPayable = rawTdsAmt - tdsDeducted;

  // Company Name Quick Check
  const cleanedName = companyName.trim();
  const flaggedWord = RESTRICTED_WORDS.find((w) =>
    cleanedName.toLowerCase().split(/\s+/).includes(w)
  );

  // NIC Search
  const filteredNic = NIC_SAMPLES.filter(
    (n) =>
      n.code.includes(nicQuery.trim()) ||
      n.title.toLowerCase().includes(nicQuery.trim().toLowerCase())
  );

  // Incorporation Cost Calculation
  const dutyCfg = STATE_STAMP_DUTY[incState] || STATE_STAMP_DUTY.Maharashtra;
  const extraLakhs = Math.max(0, Math.ceil((authCapital - 100000) / 100000));
  const stateStampDuty = dutyCfg.moa + dutyCfg.aoaBase + dutyCfg.spice + extraLakhs * dutyCfg.perLakh;
  const rocFilingFee = authCapital <= 1500000 ? 0 : 2000 + Math.ceil((authCapital - 1500000) / 100000) * 400;
  const panTanRunFee = 1131; // RUN + PAN + TAN statutory charges
  const dscTokenCost = directorsCount * 1500;
  const totalStatutoryCost = stateStampDuty + rocFilingFee + panTanRunFee + dscTokenCost;

  // GST Sec 50(1) Interest Calculation (18% p.a.)
  const lateDays = Math.max(0, Number(gstDaysLate) || 0);
  const cVal = Math.max(0, Number(gstLateCgst) || 0);
  const sVal = Math.max(0, Number(gstLateSgst) || 0);
  const iVal = Math.max(0, Number(gstLateIgst) || 0);
  const totalLateTax = cVal + sVal + iVal;
  const calcInt = (amt) => Math.round((amt * 0.18 * lateDays) / 365);
  const intCgst = calcInt(cVal);
  const intSgst = calcInt(sVal);
  const intIgst = calcInt(iVal);
  const totalGstInterest = intCgst + intSgst + intIgst;

  return (
    <div className="bg-slate-50 min-h-screen">
      {/* Header */}
      <section className="bg-white border-b border-slate-200 py-7 sm:py-10">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8 flex flex-col md:flex-row md:items-end justify-between gap-4 sm:gap-6">
          <div>
            <span className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[#673EE4] mb-2">
              <Calculator className="w-4 h-4" />
              <span>Free Business Tools &amp; Calculators</span>
            </span>
            <h1 className="text-2xl sm:text-3xl md:text-4xl font-extrabold text-[#171525] tracking-tight">
              Tax, GST, TDS &amp; Incorporation Tools
            </h1>
            <p className="text-xs sm:text-sm md:text-base text-[#5A566E] mt-2 max-w-2xl">
              Instant Indian compliance calculators for GST billing, Income Tax (New Regime), TDS
              deductions, Company Name screening, and NIC 2008 business codes.
            </p>
          </div>
          <Link
            to="/compliance-calendar"
            className="w-full sm:w-fit justify-center inline-flex items-center gap-2 px-4 py-2.5 rounded-lg bg-[#EEE9FF] text-[#673EE4] hover:bg-[#673EE4] hover:text-white text-xs sm:text-sm font-semibold transition-colors shrink-0"
          >
            <span>View Compliance Calendar</span>
          </Link>
        </div>
      </section>

      {/* Main Tool Workspace */}
      <section className="max-w-[1440px] mx-auto px-4 md:px-8 py-6 sm:py-10">
        {/* Tool Switcher — Horizontal Swipe Rail on Phones, Wrapped Pills on Desktop */}
        <div className="flex overflow-x-auto md:flex-wrap no-scrollbar gap-2 pb-1 mb-6 sm:mb-8">
          {[
            { id: 'gst', label: 'GST Calculator', icon: Percent },
            { id: 'gst-interest', label: 'GST Interest (Sec 50)', icon: Clock },
            { id: 'cost', label: 'Stamp Duty & ROC Cost', icon: Landmark },
            { id: 'itr', label: 'Income Tax Estimator', icon: Calculator },
            { id: 'tds', label: 'TDS Calculator', icon: FileSpreadsheet },
            { id: 'name', label: 'Name & NIC Lookup', icon: Search },
            { id: 'hsn', label: 'HSN / SAC Finder', icon: Search },
            { id: 'trademark-search', label: 'Trademark Search', icon: Building2 },
            { id: 'company-details', label: 'MCA Company Check', icon: Building2 },
          ].map((tab) => {
            const Icon = tab.icon;
            const active = activeTool === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                aria-pressed={active}
                ref={(el) => {
                  if (active && el) {
                    el.scrollIntoView({ behavior: 'smooth', inline: 'center', block: 'nearest' });
                  }
                }}
                onClick={() => setParams({ tool: tab.id }, { preventScrollReset: true })}
                className={`shrink-0 whitespace-nowrap inline-flex items-center gap-2 px-3.5 sm:px-4 py-2 sm:py-2.5 rounded-full md:rounded-lg text-xs sm:text-sm font-semibold border transition-colors cursor-pointer ${
                  active
                    ? 'bg-[#673EE4] text-white border-[#673EE4]'
                    : 'bg-white text-[#171525] border-slate-200 hover:border-[#673EE4]'
                }`}
              >
                <Icon className="w-3.5 h-3.5 sm:w-4 sm:h-4 shrink-0" />
                <span>{tab.label}</span>
              </button>
            );
          })}
        </div>

        {/* GST Calculator */}
        {activeTool === 'gst' && (
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
            <div className="lg:col-span-7 bg-white rounded-xl border border-slate-200 p-6 space-y-5">
              <h2 className="text-xl font-bold text-[#171525]">GST Invoice Calculator</h2>
              <div>
                <label className="block text-xs font-semibold text-[#171525] mb-1.5">
                  Amount (₹)
                </label>
                <input
                  type="number"
                  min="0"
                  value={gstAmount}
                  onChange={(e) => setGstAmount(e.target.value)}
                  className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525] focus:outline-none focus:border-[#673EE4]"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-[#171525] mb-1.5">
                  GST Slab (%)
                </label>
                <div className="grid grid-cols-4 gap-2">
                  {[5, 12, 18, 28].map((rate) => (
                    <button
                      key={rate}
                      type="button"
                      onClick={() => setGstRate(rate)}
                      className={`py-2 rounded-lg text-sm font-semibold border cursor-pointer ${
                        gstRate === rate
                          ? 'bg-[#EEE9FF] border-[#673EE4] text-[#673EE4]'
                          : 'bg-white border-slate-200 text-[#5A566E]'
                      }`}
                    >
                      {rate}%
                    </button>
                  ))}
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                  <label className="block text-xs font-semibold text-[#171525] mb-1.5">
                    Calculation Mode
                  </label>
                  <select
                    value={gstType}
                    onChange={(e) => setGstType(e.target.value)}
                    className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525] bg-white focus:outline-none focus:border-[#673EE4]"
                  >
                    <option value="exclusive">Add GST (Exclusive)</option>
                    <option value="inclusive">Extract GST (Inclusive)</option>
                  </select>
                </div>
                <div>
                  <label className="block text-xs font-semibold text-[#171525] mb-1.5">
                    Supply Type
                  </label>
                  <select
                    value={supplyType}
                    onChange={(e) => setSupplyType(e.target.value)}
                    className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525] bg-white focus:outline-none focus:border-[#673EE4]"
                  >
                    <option value="intrastate">Intra-State (CGST + SGST)</option>
                    <option value="interstate">Inter-State (IGST)</option>
                  </select>
                </div>
              </div>
            </div>

            <div className="lg:col-span-5 bg-[#171525] text-white rounded-xl p-6 flex flex-col justify-between">
              <div className="space-y-4">
                <h3 className="text-base font-bold text-white">GST Summary</h3>
                <div className="flex justify-between text-sm py-2 border-b border-white/10">
                  <span className="text-slate-300">Taxable Value</span>
                  <span className="font-semibold tabular-nums">{formatINR(netPrice)}</span>
                </div>
                {supplyType === 'intrastate' ? (
                  <>
                    <div className="flex justify-between text-sm py-2 border-b border-white/10">
                      <span className="text-slate-300">CGST ({gstRate / 2}%)</span>
                      <span className="font-semibold tabular-nums">{formatINR(totalGst / 2)}</span>
                    </div>
                    <div className="flex justify-between text-sm py-2 border-b border-white/10">
                      <span className="text-slate-300">SGST ({gstRate / 2}%)</span>
                      <span className="font-semibold tabular-nums">{formatINR(totalGst / 2)}</span>
                    </div>
                  </>
                ) : (
                  <div className="flex justify-between text-sm py-2 border-b border-white/10">
                    <span className="text-slate-300">IGST ({gstRate}%)</span>
                    <span className="font-semibold tabular-nums">{formatINR(totalGst)}</span>
                  </div>
                )}
                <div className="flex justify-between text-base pt-2">
                  <span className="font-bold">Total Invoice Value</span>
                  <span className="text-xl font-extrabold text-[#B49DFF] tabular-nums">
                    {formatINR(grossPrice)}
                  </span>
                </div>
              </div>

              <button
                type="button"
                onClick={() => openQuoteModal('GST Registration & Monthly Return Filing')}
                className="mt-6 w-full py-2.5 rounded-lg bg-[#673EE4] hover:bg-[#5730CE] text-white text-sm font-semibold transition-colors cursor-pointer"
              >
                Get GST Registration / Filing Help
              </button>
            </div>
          </div>
        )}

        {/* Income Tax Calculator */}
        {activeTool === 'itr' && (
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
            <div className="lg:col-span-7 bg-white rounded-xl border border-slate-200 p-6 space-y-5">
              <h2 className="text-xl font-bold text-[#171525]">
                Income Tax Estimator (New Regime FY 2024–25)
              </h2>
              <div>
                <label className="block text-xs font-semibold text-[#171525] mb-1.5">
                  Gross Annual Income (₹)
                </label>
                <input
                  type="number"
                  min="0"
                  value={annualIncome}
                  onChange={(e) => setAnnualIncome(e.target.value)}
                  className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525] focus:outline-none focus:border-[#673EE4]"
                />
              </div>
              <label className="inline-flex items-center gap-2.5 text-sm text-[#171525] cursor-pointer">
                <input
                  type="checkbox"
                  checked={salaried}
                  onChange={(e) => setSalaried(e.target.checked)}
                  className="w-4 h-4 accent-[#673EE4]"
                />
                <span>Salaried / Pensioner (₹75,000 Standard Deduction)</span>
              </label>
              <p className="text-xs text-[#5A566E] leading-relaxed">
                Includes Section 87A rebate for taxable income up to ₹7,00,000 and 4% Health &amp;
                Education Cess.
              </p>
            </div>

            <div className="lg:col-span-5 bg-[#171525] text-white rounded-xl p-6 flex flex-col justify-between">
              <div className="space-y-3.5">
                <h3 className="text-base font-bold">Estimated Tax Liability</h3>
                <div className="flex justify-between text-sm py-2 border-b border-white/10">
                  <span className="text-slate-300">Standard Deduction</span>
                  <span className="font-semibold tabular-nums">{formatINR(stdDeduction)}</span>
                </div>
                <div className="flex justify-between text-sm py-2 border-b border-white/10">
                  <span className="text-slate-300">Net Taxable Income</span>
                  <span className="font-semibold tabular-nums">{formatINR(taxableInc)}</span>
                </div>
                <div className="flex justify-between text-sm py-2 border-b border-white/10">
                  <span className="text-slate-300">Base Slab Tax + 4% Cess</span>
                  <span className="font-semibold tabular-nums">
                    {formatINR(baseTax)} + {formatINR(cess)}
                  </span>
                </div>
                <div className="flex justify-between text-base pt-2">
                  <span className="font-bold">Total Tax Payable</span>
                  <span className="text-xl font-extrabold text-[#B49DFF] tabular-nums">
                    {formatINR(totalTax)}
                  </span>
                </div>
              </div>

              <button
                type="button"
                onClick={() => openQuoteModal('Assisted Income Tax Return (ITR)')}
                className="mt-6 w-full py-2.5 rounded-lg bg-[#673EE4] hover:bg-[#5730CE] text-white text-sm font-semibold transition-colors cursor-pointer"
              >
                File ITR with a CA
              </button>
            </div>
          </div>
        )}

        {/* TDS Calculator */}
        {activeTool === 'tds' && (
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
            <div className="lg:col-span-7 bg-white rounded-xl border border-slate-200 p-6 space-y-5">
              <h2 className="text-xl font-bold text-[#171525]">TDS Deduction Calculator</h2>
              <div>
                <label className="block text-xs font-semibold text-[#171525] mb-1.5">
                  Payment Section
                </label>
                <select
                  value={tdsSection}
                  onChange={(e) => setTdsSection(e.target.value)}
                  className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525] bg-white focus:outline-none focus:border-[#673EE4]"
                >
                  {TDS_SECTIONS.map((sec) => (
                    <option key={sec.code} value={sec.code}>
                      {sec.label} ({sec.rate}%)
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <label className="block text-xs font-semibold text-[#171525] mb-1.5">
                  Gross Invoice / Payment Amount (₹)
                </label>
                <input
                  type="number"
                  min="0"
                  value={tdsAmount}
                  onChange={(e) => setTdsAmount(e.target.value)}
                  className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525] focus:outline-none focus:border-[#673EE4]"
                />
              </div>
            </div>

            <div className="lg:col-span-5 bg-[#171525] text-white rounded-xl p-6 flex flex-col justify-between">
              <div className="space-y-3.5">
                <h3 className="text-base font-bold">TDS Breakdown</h3>
                <div className="flex justify-between text-sm py-2 border-b border-white/10">
                  <span className="text-slate-300">Applicable TDS Rate</span>
                  <span className="font-semibold">{selectedTds.rate}%</span>
                </div>
                <div className="flex justify-between text-sm py-2 border-b border-white/10">
                  <span className="text-slate-300">TDS to Deduct &amp; Deposit</span>
                  <span className="font-semibold text-amber-300 tabular-nums">
                    {formatINR(tdsDeducted)}
                  </span>
                </div>
                <div className="flex justify-between text-base pt-2">
                  <span className="font-bold">Net Payable to Vendor</span>
                  <span className="text-xl font-extrabold text-[#B49DFF] tabular-nums">
                    {formatINR(netPayable)}
                  </span>
                </div>
              </div>

              <button
                type="button"
                onClick={() => openQuoteModal('TDS Return Filing (24Q / 26Q)')}
                className="mt-6 w-full py-2.5 rounded-lg bg-[#673EE4] hover:bg-[#5730CE] text-white text-sm font-semibold transition-colors cursor-pointer"
              >
                Book Quarterly TDS Filing
              </button>
            </div>
          </div>
        )}

        {/* Company Name & NIC Lookup */}
        {activeTool === 'name' && (
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <div className="bg-white rounded-xl border border-slate-200 p-6 space-y-4">
              <div className="flex items-center gap-2">
                <Building2 className="w-5 h-5 text-[#673EE4]" />
                <h2 className="text-lg font-bold text-[#171525]">
                  MCA Company Name Guidelines Check
                </h2>
              </div>
              <input
                type="text"
                value={companyName}
                onChange={(e) => setCompanyName(e.target.value)}
                placeholder="Type proposed name (e.g., NovaTech Labs)"
                className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525] focus:outline-none focus:border-[#673EE4]"
              />
              {cleanedName && (
                <div
                  className={`p-3.5 rounded-lg border text-xs leading-relaxed flex items-start gap-2.5 ${
                    flaggedWord
                      ? 'bg-amber-50 border-amber-200 text-amber-900'
                      : 'bg-emerald-50 border-emerald-200 text-emerald-900'
                  }`}
                >
                  {flaggedWord ? (
                    <>
                      <AlertCircle className="w-4 h-4 shrink-0 mt-0.5 text-amber-600" />
                      <span>
                        Contains restricted/regulated keyword <strong>&ldquo;{flaggedWord}&rdquo;</strong>.
                        MCA RUN approval may require central government or sectoral NOC.
                      </span>
                    </>
                  ) : (
                    <>
                      <CheckCircle2 className="w-4 h-4 shrink-0 mt-0.5 text-emerald-600" />
                      <span>
                        Format looks clean for <strong>{cleanedName} Private Limited</strong>. Let
                        our CS verify exact MCA &amp; Trademark conflicts before SPICe+ filing.
                      </span>
                    </>
                  )}
                </div>
              )}
              <button
                type="button"
                onClick={() =>
                  openQuoteModal(`Company Name Check: ${cleanedName || 'New Entity'}`)
                }
                className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-[#673EE4] text-white text-xs font-semibold hover:bg-[#5730CE] cursor-pointer"
              >
                <span>Request Official MCA + TM Name Search</span>
              </button>
            </div>

            <div className="bg-white rounded-xl border border-slate-200 p-6 space-y-4">
              <div className="flex items-center gap-2">
                <Search className="w-5 h-5 text-[#673EE4]" />
                <h2 className="text-lg font-bold text-[#171525]">NIC 2008 Business Activity Codes</h2>
              </div>
              <input
                type="text"
                value={nicQuery}
                onChange={(e) => setNicQuery(e.target.value)}
                placeholder="Search by code or activity (e.g., SaaS, restaurant, 62011)"
                className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525] focus:outline-none focus:border-[#673EE4]"
              />
              <div className="divide-y divide-slate-100 max-h-60 overflow-y-auto">
                {filteredNic.map((nic) => (
                  <div key={nic.code} className="py-2.5 flex items-start gap-3">
                    <span className="px-2 py-0.5 rounded bg-[#EEE9FF] text-[#673EE4] text-xs font-bold tabular-nums shrink-0">
                      {nic.code}
                    </span>
                    <span className="text-xs text-[#5A566E] leading-relaxed">{nic.title}</span>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}

        {/* GST Interest Sec 50(1) Calculator */}
        {activeTool === 'gst-interest' && (
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
            <div className="lg:col-span-7 bg-white rounded-xl border border-slate-200 p-6 space-y-5">
              <div>
                <h2 className="text-xl font-bold text-[#171525]">
                  GST Late Payment Interest Calculator (Sec 50(1) · 18% p.a.)
                </h2>
                <p className="text-xs text-[#5A566E] mt-1">
                  Under Rule 88B, interest applies only on the net tax liability paid in cash via
                  Electronic Cash Ledger.
                </p>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
                <div>
                  <label className="block text-xs font-semibold text-[#171525] mb-1.5">
                    CGST Paid in Cash (₹)
                  </label>
                  <input
                    type="number"
                    min="0"
                    value={gstLateCgst}
                    onChange={(e) => setGstLateCgst(e.target.value)}
                    className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525] focus:outline-none focus:border-[#673EE4]"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-[#171525] mb-1.5">
                    SGST Paid in Cash (₹)
                  </label>
                  <input
                    type="number"
                    min="0"
                    value={gstLateSgst}
                    onChange={(e) => setGstLateSgst(e.target.value)}
                    className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525] focus:outline-none focus:border-[#673EE4]"
                  />
                </div>
                <div>
                  <label className="block text-xs font-semibold text-[#171525] mb-1.5">
                    IGST Paid in Cash (₹)
                  </label>
                  <input
                    type="number"
                    min="0"
                    value={gstLateIgst}
                    onChange={(e) => setGstLateIgst(e.target.value)}
                    className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525] focus:outline-none focus:border-[#673EE4]"
                  />
                </div>
              </div>
              <div>
                <label className="block text-xs font-semibold text-[#171525] mb-1.5">
                  Number of Days Delayed (After Due Date)
                </label>
                <input
                  type="number"
                  min="0"
                  value={gstDaysLate}
                  onChange={(e) => setGstDaysLate(e.target.value)}
                  className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525] focus:outline-none focus:border-[#673EE4]"
                />
              </div>
            </div>

            <div className="lg:col-span-5 bg-[#171525] text-white rounded-xl p-6 flex flex-col justify-between">
              <div className="space-y-3.5">
                <h3 className="text-base font-bold">
                  Section 50(1) Interest Summary ({lateDays} days @ 18% p.a.)
                </h3>
                <div className="flex justify-between text-sm py-2 border-b border-white/10">
                  <span className="text-slate-300">CGST Interest</span>
                  <span className="font-semibold tabular-nums">{formatINR(intCgst)}</span>
                </div>
                <div className="flex justify-between text-sm py-2 border-b border-white/10">
                  <span className="text-slate-300">SGST Interest</span>
                  <span className="font-semibold tabular-nums">{formatINR(intSgst)}</span>
                </div>
                <div className="flex justify-between text-sm py-2 border-b border-white/10">
                  <span className="text-slate-300">IGST Interest</span>
                  <span className="font-semibold tabular-nums">{formatINR(intIgst)}</span>
                </div>
                <div className="flex flex-col sm:flex-row sm:items-baseline sm:justify-between gap-1 text-base pt-2">
                  <span className="font-bold">Total Interest + Tax Payable</span>
                  <span className="text-lg sm:text-xl font-extrabold text-[#B49DFF] tabular-nums">
                    {formatINR(totalGstInterest)} ({formatINR(totalLateTax + totalGstInterest)} total)
                  </span>
                </div>
              </div>

              <button
                type="button"
                onClick={() => openQuoteModal('gst-return-filing')}
                className="mt-6 w-full py-2.5 rounded-lg bg-[#673EE4] hover:bg-[#5730CE] text-white text-sm font-semibold transition-colors cursor-pointer"
              >
                File Pending GSTR-3B Now
              </button>
            </div>
          </div>
        )}

        {/* State-Wise Company Stamp Duty & ROC Cost Estimator */}
        {activeTool === 'cost' && (
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
            <div className="lg:col-span-7 bg-white rounded-xl border border-slate-200 p-6 space-y-5">
              <div>
                <h2 className="text-xl font-bold text-[#171525]">
                  State-Wise Pvt Ltd Registration Cost &amp; Stamp Duty
                </h2>
                <p className="text-xs text-[#5A566E] mt-1">
                  Instant itemized estimate combining MCA SPICe+ filing fee, state stamp duty, DSC
                  tokens, and professional facilitation fee.
                </p>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                  <label className="block text-xs font-semibold text-[#171525] mb-1.5">
                    Registered Office State
                  </label>
                  <select
                    value={incState}
                    onChange={(e) => setIncState(e.target.value)}
                    className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525] bg-white focus:outline-none focus:border-[#673EE4]"
                  >
                    {Object.keys(STATE_STAMP_DUTY).map((st) => (
                      <option key={st} value={st}>
                        {st}
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-xs font-semibold text-[#171525] mb-1.5">
                    Authorized Share Capital
                  </label>
                  <select
                    value={authCapital}
                    onChange={(e) => setAuthCapital(Number(e.target.value))}
                    className="w-full px-3.5 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525] bg-white focus:outline-none focus:border-[#673EE4]"
                  >
                    <option value={100000}>₹1,00,000 (Standard)</option>
                    <option value={500000}>₹5,00,000</option>
                    <option value={1000000}>₹10,00,000</option>
                    <option value={1500000}>₹15,00,000 (Zero ROC Fee Cap)</option>
                    <option value={2500000}>₹25,00,000</option>
                  </select>
                </div>
              </div>
              <div>
                <label className="block text-xs font-semibold text-[#171525] mb-1.5">
                  Number of Directors (Class-3 DSC + Token)
                </label>
                <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
                  {[2, 3, 4, 5].map((d) => (
                    <button
                      key={d}
                      type="button"
                      onClick={() => setDirectorsCount(d)}
                      className={`py-2 rounded-lg text-xs sm:text-sm font-semibold border cursor-pointer ${
                        directorsCount === d
                          ? 'bg-[#EEE9FF] border-[#673EE4] text-[#673EE4]'
                          : 'bg-white border-slate-200 text-[#5A566E]'
                      }`}
                    >
                      {d} Directors
                    </button>
                  ))}
                </div>
              </div>
            </div>

            <div className="lg:col-span-5 bg-[#171525] text-white rounded-xl p-6 flex flex-col justify-between">
              <div className="space-y-3">
                <h3 className="text-base font-bold">Itemized Incorporation Estimate ({incState})</h3>
                <div className="flex justify-between text-sm py-1.5 border-b border-white/10">
                  <span className="text-slate-300">State Stamp Duty (MOA + AOA + SPICe+)</span>
                  <span className="font-semibold tabular-nums">{formatINR(stateStampDuty)}</span>
                </div>
                <div className="flex justify-between text-sm py-1.5 border-b border-white/10">
                  <span className="text-slate-300">MCA ROC Capital Fee</span>
                  <span className="font-semibold tabular-nums">
                    {rocFilingFee === 0 ? '₹0 (Exempt ≤ ₹15L)' : formatINR(rocFilingFee)}
                  </span>
                </div>
                <div className="flex justify-between text-sm py-1.5 border-b border-white/10">
                  <span className="text-slate-300">RUN Name + PAN + TAN Statutory</span>
                  <span className="font-semibold tabular-nums">{formatINR(panTanRunFee)}</span>
                </div>
                <div className="flex justify-between text-sm py-1.5 border-b border-white/10">
                  <span className="text-slate-300">{directorsCount}× Class-3 DSC &amp; Token</span>
                  <span className="font-semibold tabular-nums">{formatINR(dscTokenCost)}</span>
                </div>
                <div className="flex justify-between text-base pt-2">
                  <span className="font-bold">Estimated Statutory Total</span>
                  <span className="text-xl font-extrabold text-[#B49DFF] tabular-nums">
                    {formatINR(totalStatutoryCost)}
                  </span>
                </div>
                <p className="text-[11px] text-slate-300">
                  Covers statutory MCA, stamp duty, and DSC charges. Request a custom quote for end-to-end assisted filing.
                </p>
              </div>

              <button
                type="button"
                onClick={() => openQuoteModal('private-limited-company')}
                className="mt-6 w-full py-2.5 rounded-lg bg-[#673EE4] hover:bg-[#5730CE] text-white text-sm font-semibold transition-colors cursor-pointer"
              >
                Lock This Estimate &amp; Start Incorporation
              </button>
            </div>
          </div>
        )}

        {/* HSN & SAC Code Finder */}
        {activeTool === 'hsn' && (
          <div className="bg-white rounded-xl border border-slate-200 p-6 space-y-5">
            <div>
              <h2 className="text-xl font-bold text-[#171525]">GST HSN &amp; SAC Code Finder</h2>
              <p className="text-xs text-[#5A566E] mt-1">
                Look up common GST goods HSN codes and services SAC codes alongside standard tax rates.
              </p>
            </div>
            <input
              type="search"
              value={hsnQuery}
              onChange={(e) => setHsnQuery(e.target.value)}
              placeholder="Filter by product, service, or code (e.g. SaaS, 9983, consulting, food, apparel)..."
              className="w-full px-4 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525]"
            />
            <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
              {[
                { code: 'SAC 998314', gst: '18%', title: 'IT Design, SaaS Software & Web Application Development' },
                { code: 'SAC 998311', gst: '18%', title: 'Management Consulting & Business Strategy Advisory' },
                { code: 'SAC 998221', gst: '18%', title: 'Accounting, Audit, Bookkeeping & Tax Return Services' },
                { code: 'SAC 998361', gst: '18%', title: 'Digital Marketing, Branding & Advertising Agency Services' },
                { code: 'SAC 996331', gst: '5%', title: 'Restaurants, Cloud Kitchens & Takeaway Food Services' },
                { code: 'HSN 6109', gst: '5% / 12%', title: 'Knitted T-Shirts & Casual Apparel D2C Retail' },
                { code: 'HSN 2106', gst: '18%', title: 'Nutraceuticals, Health Supplements & Packaged Food Mixes' },
                { code: 'HSN 8517', gst: '18%', title: 'Electronic Communication & Smart Consumer Devices' },
              ]
                .filter(
                  (row) =>
                    row.code.toLowerCase().includes(hsnQuery.toLowerCase()) ||
                    row.title.toLowerCase().includes(hsnQuery.toLowerCase())
                )
                .map((row) => (
                  <div key={row.code} className="p-4 rounded-xl border border-slate-200 bg-slate-50/70 flex justify-between gap-4">
                    <div>
                      <p className="text-xs font-mono font-bold text-[#673EE4]">{row.code}</p>
                      <p className="text-sm font-medium text-[#171525] mt-1">{row.title}</p>
                    </div>
                    <span className="shrink-0 h-fit px-2.5 py-1 rounded-full bg-[#EEE9FF] text-[#4F2BC0] text-xs font-bold">
                      GST {row.gst}
                    </span>
                  </div>
                ))}
            </div>
          </div>
        )}

        {/* Trademark Search & Nice Class Guide */}
        {activeTool === 'trademark-search' && (
          <div className="bg-white rounded-xl border border-slate-200 p-6 space-y-5">
            <div>
              <h2 className="text-xl font-bold text-[#171525]">Trademark Class &amp; Conflict Readiness Check</h2>
              <p className="text-xs text-[#5A566E] mt-1">
                Identify the right Nice Trademark Classes before requesting an IP India public search &amp; TM-A filing.
              </p>
            </div>
            <input
              type="text"
              value={tmQuery}
              onChange={(e) => setTmQuery(e.target.value)}
              placeholder="Enter brand name or industry (e.g. FinSpark, clothing, software, food)..."
              className="w-full px-4 py-2.5 rounded-lg border border-slate-300 text-sm text-[#171525]"
            />
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              {[
                { cls: 'Class 9 & 42', desc: 'Mobile apps, SaaS platforms, AI software, electronics & cloud APIs' },
                { cls: 'Class 35', desc: 'E-commerce marketplaces, retail stores, B2B trading & marketing agencies' },
                { cls: 'Class 25', desc: 'Apparel, footwear, D2C fashion labels & sportswear merchandise' },
                { cls: 'Class 30 & 43', desc: 'Packaged foods, snacks, spices, restaurants, cafes & cloud kitchens' },
                { cls: 'Class 5 & 44', desc: 'Pharmaceuticals, Ayurveda, cosmetics & healthcare/telemedicine clinics' },
                { cls: 'Class 36 & 41', desc: 'Fintech, NBFC finance, EdTech courses, coaching & media publications' },
              ].map((item) => (
                <div key={item.cls} className="p-4 rounded-xl border border-slate-200 bg-[#F7F5FF]">
                  <p className="text-sm font-bold text-[#673EE4]">{item.cls}</p>
                  <p className="text-xs text-[#5A566E] mt-1.5 leading-relaxed">{item.desc}</p>
                </div>
              ))}
            </div>
            <Link
              to="/services/trademark-registration"
              className="inline-flex items-center gap-2 px-5 py-2.5 rounded-lg bg-[#673EE4] text-white text-sm font-semibold"
            >
              <span>Request Official Public Clearance Search</span>
            </Link>
          </div>
        )}

        {/* Registered Company / CIN Lookup Checklist */}
        {activeTool === 'company-details' && (
          <div className="bg-white rounded-xl border border-slate-200 p-6 space-y-5">
            <div>
              <h2 className="text-xl font-bold text-[#171525]">MCA Registered Company &amp; CIN Format Validator</h2>
              <p className="text-xs text-[#5A566E] mt-1">
                Validate a 21-character Indian Corporate Identification Number (CIN) or request full MCA master-data &amp; charge verification.
              </p>
            </div>
            <input
              type="text"
              value={cinQuery}
              onChange={(e) => setCinQuery(e.target.value.toUpperCase())}
              placeholder="Paste 21-char CIN (e.g. U72900OR2024PTC045123) or Company Name..."
              className="w-full px-4 py-2.5 rounded-lg border border-slate-300 text-sm font-mono text-[#171525]"
            />
            {cinQuery.trim().length > 0 && (
              <div className="p-4 rounded-xl border border-slate-200 bg-slate-50 text-sm">
                {/^[LU]\d{5}[A-Z]{2}\d{4}(PTC|PLC|OPC|NPL|FTC)\d{6}$/.test(cinQuery.trim()) ? (
                  <p className="text-emerald-700 font-semibold flex items-center gap-2">
                    <CheckCircle2 className="w-4 h-4" />
                    <span>
                      Valid MCA CIN structure detected (Listing: {cinQuery[0] === 'L' ? 'Listed' : 'Unlisted'}, State: {cinQuery.slice(6, 8)}, Year: {cinQuery.slice(8, 12)}, Type: {cinQuery.slice(12, 15)}).
                    </span>
                  </p>
                ) : (
                  <p className="text-amber-700 font-semibold flex items-center gap-2">
                    <AlertCircle className="w-4 h-4" />
                    <span>Enter a 21-character CIN or submit the company name below for full ROC master data &amp; compliance report.</span>
                  </p>
                )}
              </div>
            )}
            <button
              type="button"
              onClick={() => openQuoteModal('annual-roc-tax-compliance')}
              className="px-5 py-2.5 rounded-lg bg-[#673EE4] text-white text-sm font-semibold cursor-pointer"
            >
              Request MCA Due-Diligence &amp; Director Report
            </button>
          </div>
        )}
      </section>
    </div>
  );
}

