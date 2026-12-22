import React from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, ChevronRight, Grid2x2, HelpCircle, Sparkles } from 'lucide-react';
import ServiceIcon from '../components/ui/ServiceIcon';
import { directoryUrl, serviceGroups } from '../data/serviceDirectory';

export default function CategoriesPage() {
  return (
    <div className="bg-[#FAF9FF] min-h-screen py-7 sm:py-12 pb-24 md:pb-16">
      <div className="max-w-[1240px] mx-auto px-4 md:px-8 space-y-6 sm:space-y-8">
        {/* Compact Header */}
        <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-3 border-b border-[#EAE6F3] pb-5">
          <div>
            <span className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[#673EE4] mb-1.5">
              <Grid2x2 className="w-3.5 h-3.5" />
              <span>Service Categories</span>
            </span>
            <h1 className="text-2xl sm:text-4xl font-extrabold text-[#171525] tracking-tight">
              Explore by Business Need
            </h1>
            <p className="text-xs sm:text-sm text-[#5A566E] mt-1">
              Pick a category to browse focused services or jump straight to popular filings.
            </p>
          </div>
          <Link
            to="/services"
            className="inline-flex items-center gap-1.5 text-xs sm:text-sm font-bold text-[#673EE4] hover:underline shrink-0"
          >
            <span>View Full Directory</span>
            <ArrowRight className="w-4 h-4" />
          </Link>
        </div>

        {/* All 8 Categories Grid */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3.5 sm:gap-5">
          {serviceGroups.map((group) => (
            <article
              key={group.category}
              className="bg-white rounded-2xl border border-[#EAE6F3] p-4 sm:p-5 flex flex-col justify-between gap-3.5 shadow-xs hover:border-[#673EE4] transition-colors"
            >
              <div>
                <div className="flex items-center justify-between gap-2 mb-3">
                  <span className="w-10 h-10 rounded-xl bg-[#EEE9FF] text-[#673EE4] inline-flex items-center justify-center shrink-0">
                    <ServiceIcon name={group.icon} className="w-5 h-5" />
                  </span>
                  <Link
                    to={directoryUrl({ category: group.category })}
                    className="text-xs font-bold text-[#673EE4] hover:underline inline-flex items-center gap-0.5"
                  >
                    <span>See all</span>
                    <ChevronRight className="w-3.5 h-3.5" />
                  </Link>
                </div>

                <h2 className="text-base sm:text-lg font-bold text-[#171525]">
                  <Link to={directoryUrl({ category: group.category })} className="hover:text-[#673EE4]">
                    {group.title}
                  </Link>
                </h2>
                <p className="text-xs text-[#5A566E] mt-1 leading-relaxed line-clamp-2">
                  {group.description}
                </p>
              </div>

              <ul className="divide-y divide-[#EAE6F3] border-t border-[#EAE6F3] pt-1">
                {group.links.map(([label, slug]) => (
                  <li key={slug}>
                    <Link
                      to={`/services/${slug}`}
                      className="py-2 flex items-center justify-between text-xs font-semibold text-[#171525] hover:text-[#673EE4]"
                    >
                      <span>{label}</span>
                      <ChevronRight className="w-3.5 h-3.5 text-[#673EE4]/70 shrink-0" />
                    </Link>
                  </li>
                ))}
              </ul>
            </article>
          ))}
        </div>

        {/* Helpful Multi-Page Shortcuts */}
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3.5 pt-2">
          <Link
            to="/entity-finder"
            className="rounded-2xl bg-[#171525] text-white p-4 sm:p-5 flex items-center justify-between gap-3"
          >
            <div className="flex items-center gap-3">
              <span className="w-10 h-10 rounded-xl bg-[#673EE4] flex items-center justify-center shrink-0">
                <Sparkles className="w-5 h-5 text-white" />
              </span>
              <div>
                <p className="text-sm font-bold text-white">Not sure which entity fits?</p>
                <p className="text-xs text-slate-300">Try our 3-question Structure Finder</p>
              </div>
            </div>
            <ChevronRight className="w-5 h-5 text-[#B49DFF] shrink-0" />
          </Link>

          <Link
            to="/how-it-works"
            className="rounded-2xl bg-white border border-[#EAE6F3] p-4 sm:p-5 flex items-center justify-between gap-3 hover:border-[#673EE4]"
          >
            <div className="flex items-center gap-3">
              <span className="w-10 h-10 rounded-xl bg-[#EEE9FF] text-[#673EE4] flex items-center justify-center shrink-0">
                <HelpCircle className="w-5 h-5" />
              </span>
              <div>
                <p className="text-sm font-bold text-[#171525]">How Filing Works &amp; FAQs</p>
                <p className="text-xs text-[#5A566E]">4-step online process &amp; fee clarity</p>
              </div>
            </div>
            <ChevronRight className="w-5 h-5 text-[#673EE4] shrink-0" />
          </Link>
        </div>
      </div>
    </div>
  );
}

