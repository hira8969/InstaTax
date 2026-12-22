import React from 'react';
import { Link } from 'react-router-dom';
import {
  Award,
  CheckCircle2,
  Clock,
  Mail,
  ShieldCheck,
  Users,
} from 'lucide-react';

const VALUES = [
  {
    icon: ShieldCheck,
    title: 'Trust & Transparency',
    desc: 'Every filing tracked, every document secured. Full visibility into your compliance journey.',
  },
  {
    icon: Users,
    title: 'Expert Team',
    desc: '50+ qualified CAs, CSs, and legal professionals with decades of combined experience.',
  },
  {
    icon: Clock,
    title: 'On-Time Delivery',
    desc: '98% of our filings are completed before the deadline. We respect your time.',
  },
  {
    icon: CheckCircle2,
    title: '100% Compliance',
    desc: 'Zero penalties across 15,000+ filings. Your compliance is our reputation.',
  },
];

const STATS = [
  { value: '5,000+', label: 'Businesses Served' },
  { value: '15,000+', label: 'Filings Done' },
  { value: '98%', label: 'Satisfaction' },
  { value: '50+', label: 'Expert Team' },
];

export default function AboutPage() {
  return (
    <div className="bg-white">
      {/* Hero */}
      <section className="bg-[#171525] text-white py-9 md:py-20 border-b border-white/10">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8 grid grid-cols-1 lg:grid-cols-12 gap-8 lg:gap-10 items-center">
          <div className="lg:col-span-7 flex flex-col gap-3.5 sm:gap-5">
            <span className="inline-flex items-center gap-2.5 text-xs font-bold uppercase tracking-widest text-[#C4B5FD]">
              <span className="w-5 h-0.5 bg-[#673EE4] rounded-full" aria-hidden="true" />
              <span>About Us</span>
            </span>
            <h1 className="text-2xl sm:text-5xl font-extrabold text-white leading-[1.16] tracking-tight">
              India&apos;s Trusted Partner for Business Compliance
            </h1>
            <p className="text-sm sm:text-lg text-[#EEE9FF]/85 max-w-2xl leading-relaxed">
              We simplify registrations, tax filings, and legal compliance so you can focus on growing your business.
            </p>
            <div className="flex flex-wrap items-center gap-2.5 sm:gap-3.5 pt-1">
              <Link
                to="/quote"
                className="btn-tactile inline-flex items-center gap-2 px-5 py-2.5 sm:px-6 sm:py-3 rounded-lg bg-[#673EE4] text-white hover:bg-[#4F2BC0] text-xs sm:text-sm font-semibold"
              >
                <span>Get Started</span>
              </Link>
              <Link
                to="/categories"
                className="btn-tactile inline-flex items-center gap-2 px-5 py-2.5 sm:px-6 sm:py-3 rounded-lg bg-white text-[#171525] hover:bg-[#EEE9FF] text-xs sm:text-sm font-semibold"
              >
                <span>Explore Categories</span>
              </Link>
            </div>
          </div>

          <div className="hidden md:block lg:col-span-5">
            <div className="rounded-2xl overflow-hidden border border-white/15 shadow-2xl">
              <img
                src="/images/about_office.jpg"
                alt="InstaTax.ai team at TSMTX Solutions Private Limited"
                className="w-full h-72 sm:h-80 object-cover"
              />
            </div>
          </div>
        </div>
      </section>

      {/* Overview & Mission */}
      <section className="py-8 md:py-20 bg-white border-b border-[#EAE6F3]">
        <div className="max-w-4xl mx-auto px-4 md:px-8 flex flex-col gap-6 md:gap-10">
          <div>
            <h2 className="text-xl md:text-3xl font-bold text-[#171525] mb-2.5 md:mb-4">Overview</h2>
            <p className="text-sm md:text-base text-[#5A566E] leading-relaxed">
              InstaTax.ai is an initiative of <strong className="text-[#171525]">TSMTX Solutions Private Limited</strong>, created to simplify legal, taxation, and compliance processes for individuals, startups, and businesses across India — all in one digital platform.
            </p>
          </div>

          <div>
            <h2 className="text-xl md:text-3xl font-bold text-[#171525] mb-2.5 md:mb-4">Our Mission</h2>
            <div className="flex flex-col gap-4 text-sm md:text-base text-[#5A566E] leading-relaxed">
              <p>
                Our mission is to make professional services accessible, affordable, and intelligent through automation and expert guidance — connecting you with qualified CAs, CSs, and lawyers for 100% paperless filings.
              </p>
              <div className="hidden md:flex flex-col gap-4">
                <p>
                  We understand that entrepreneurs and professionals often struggle with multiple legal, financial, and administrative obligations. InstaTax.ai bridges this gap by offering an integrated ecosystem where users can manage their entire business lifecycle — from incorporation to compliance — without visiting a single government office. Every process is streamlined, secure, and compliant with Indian laws and regulatory standards.
                </p>
                <p>
                  Our team consists of seasoned Chartered Accountants, Company Secretaries, Lawyers, Tax Experts, and IT Professionals, all working together to ensure that every client receives accurate, trustworthy, and result-oriented service. Backed by technology and guided by human expertise, we are redefining how businesses handle their legal and financial obligations.
                </p>
                <p>
                  Security and confidentiality are central to everything we do. InstaTax.ai follows industry-standard data protection practices and complies with the Information Technology Act, 2000, and the Digital Personal Data Protection Act, 2023. We ensure your data and transactions are always protected.
                </p>
                <p>
                  Beyond compliance and filings, InstaTax.ai aims to empower businesses to grow. Our goal is not just to complete tasks but to create lasting partnerships built on trust, transparency, and transformation. We believe every entrepreneur deserves access to reliable support and expert advice, without unnecessary complexity or cost. At InstaTax.ai, innovation meets integrity. We&apos;re building more than just a service platform — we&apos;re building India&apos;s digital infrastructure for legal, financial, and technological empowerment.
                </p>
              </div>
            </div>
          </div>

          {/* Mobile Multi-Page Links */}
          <div className="grid md:hidden grid-cols-2 gap-2.5">
            <Link
              to="/how-it-works"
              className="rounded-xl bg-[#F7F5FF] border border-[#EAE6F3] px-3.5 py-3 text-center text-xs font-bold text-[#4F2BC0]"
            >
              How It Works →
            </Link>
            <Link
              to="/reviews"
              className="rounded-xl bg-[#F7F5FF] border border-[#EAE6F3] px-3.5 py-3 text-center text-xs font-bold text-[#4F2BC0]"
            >
              Client Reviews →
            </Link>
          </div>

          <div className="p-6 rounded-2xl bg-[#F7F5FF] border border-[#EAE6F3] flex flex-col sm:flex-row sm:items-center justify-between gap-4">
            <div>
              <h3 className="text-lg font-bold text-[#171525]">Contact</h3>
              <p className="text-sm text-[#5A566E] mt-1">
                For partnerships, collaborations, or service-related queries, reach us at{' '}
                <a href="mailto:careers@instatax.ai" className="font-semibold text-[#673EE4] hover:underline">
                  careers@instatax.ai
                </a>
                .
              </p>
            </div>
            <a
              href="mailto:careers@instatax.ai"
              className="btn-tactile inline-flex items-center gap-2 px-5 py-2.5 rounded-lg bg-[#673EE4] text-white hover:bg-[#4F2BC0] text-sm font-semibold shrink-0 w-fit"
            >
              <Mail className="w-4 h-4" />
              <span>Email Us</span>
            </a>
          </div>
        </div>
      </section>

      {/* Our Values */}
      <section className="py-8 md:py-20 bg-[#F7F5FF]">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8">
          <div className="text-center max-w-2xl mx-auto mb-6 md:mb-12 flex flex-col items-center gap-2">
            <span className="inline-flex items-center gap-2.5 text-xs font-bold uppercase tracking-widest text-[#673EE4]">
              <span className="w-5 h-0.5 bg-[#673EE4] rounded-full" aria-hidden="true" />
              <span>Our Values</span>
            </span>
            <h2 className="text-2xl md:text-4xl font-bold text-[#171525]">What We Stand For</h2>
          </div>

          <div className="grid grid-cols-2 lg:grid-cols-4 gap-3 sm:gap-6">
            {VALUES.map((v) => {
              const Icon = v.icon;
              return (
                <div
                  key={v.title}
                  className="bg-white rounded-2xl border border-[#EAE6F3] p-4 sm:p-6 shadow-sm flex flex-col gap-3 sm:gap-4"
                >
                  <div className="w-10 h-10 sm:w-12 sm:h-12 rounded-xl bg-[#EEE9FF] text-[#673EE4] flex items-center justify-center">
                    <Icon className="w-5 h-5 sm:w-6 sm:h-6" />
                  </div>
                  <div>
                    <h3 className="text-sm sm:text-lg font-bold text-[#171525]">{v.title}</h3>
                    <p className="hidden sm:block text-sm text-[#5A566E] mt-1.5 leading-relaxed">{v.desc}</p>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* Stats */}
      <section className="py-8 md:py-14 bg-[#171525] text-white">
        <div className="max-w-[1440px] mx-auto px-4 md:px-8 grid grid-cols-2 lg:grid-cols-4 gap-3 sm:gap-6 text-center">
          {STATS.map((s) => (
            <div key={s.label} className="p-4 sm:p-6 rounded-2xl border border-white/15 bg-black/30">
              <p className="text-2xl md:text-4xl font-extrabold text-[#9F85F7] tabular-nums">
                {s.value}
              </p>
              <p className="text-xs sm:text-sm font-medium text-[#EEE9FF]/85 mt-1">{s.label}</p>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}

