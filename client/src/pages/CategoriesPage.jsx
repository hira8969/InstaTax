import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, ChevronRight, Grid2x2, HelpCircle, Search, Sparkles, X } from 'lucide-react';
import ServiceIcon from '../components/ui/ServiceIcon';
import { directoryUrl, serviceGroups } from '../data/serviceDirectory';

export default function CategoriesPage() {
  const [filterText, setFilterText] = useState('');
  const needle = filterText.trim().toLowerCase();

  const visibleGroups = needle
    ? serviceGroups.filter(
        (g) =>
          g.title.toLowerCase().includes(needle) ||
          g.description.toLowerCase().includes(needle) ||
          g.links.some(([label]) => label.toLowerCase().includes(needle))
      )
    : serviceGroups;

  return (
    <div className="bg-[#F7F5FF] min-h-screen py-6 sm:py-12 pb-24 md:pb-16">
      <div className="max-w-[1240px] mx-auto px-4 md:px-8 space-y-5 sm:space-y-8">
        {/* Compact Header + Live Category Filter */}
        <div className="flex flex-col md:flex-row md:items-end justify-between gap-4 border-b border-[#EAE6F3] pb-5">
          <div>
            <span className="inline-flex items-center gap-1.5 text-xs font-bold uppercase tracking-wider text-[#673EE4] mb-1.5">
              <Grid2x2 className="w-3.5 h-3.5" />
              <span>Service Categories</span>
            </span>
            <h1 className="text-2xl sm:text-4xl font-extrabold text-[#171525] tracking-tight">
              Explore by Business Need
            </h1>
            <p className="text-xs sm:text-sm text-[#5A566E] mt-1">
              Filter or pick a category to jump straight to popular filings.
            </p>
          </div>
          <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-2.5 w-full md:w-auto">
            <label className="flex items-center gap-2 rounded-xl bg-white border border-[#EAE6F3] focus-within:border-[#673EE4] focus-within:ring-2 focus-within:ring-[#673EE4]/15 px-3.5 py-2.5 md:w-64 shadow-[0_2px_10px_rgba(23,21,37,0.03)]">
              <Search className="w-4 h-4 text-[#673EE4] shrink-0" />
              <input
                type="search"
                value={filterText}
                onChange={(e) => setFilterText(e.target.value)}
                placeholder="Filter categories (e.g. GST)…"
                aria-label="Filter categories"
                className="flex-1 min-w-0 text-xs sm:text-sm text-[#171525] outline-none bg-transparent"
              />
              {filterText && (
                <button
                  type="button"
                  aria-label="Clear filter"
                  onClick={() => setFilterText('')}
                  className="w-5 h-5 rounded-full bg-[#EEE9FF] text-[#4F2BC0] flex items-center justify-center shrink-0 cursor-pointer"
                >
                  <X className="w-3 h-3" />
                </button>
              )}
            </label>
            <Link
              to="/services"
              className="inline-flex items-center justify-center gap-1.5 px-4 py-2.5 rounded-xl bg-[#673EE4] hover:bg-[#4F2BC0] text-white text-xs font-bold shrink-0 active:scale-95 transition-all"
            >
              <span>All Services</span>
              <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>
        </div>

        {/* All 8 Categories Grid */}
        {visibleGroups.length > 0 ? (
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3.5 sm:gap-5">
            {visibleGroups.map((group) => (
              <article
                key={group.category}
                className="group bg-white rounded-2xl border border-[#EAE6F3] p-4 sm:p-5 flex flex-col justify-between gap-3.5 shadow-[0_3px_12px_rgba(23,21,37,0.03)] hover:border-[#C4B5FD] hover:-translate-y-0.5 hover:shadow-[0_14px_30px_rgba(103,62,228,0.1)] transition-all duration-200"
              >
                <div>
                  <div className="flex items-center justify-between gap-2 mb-3">
                    <span className="w-10 h-10 rounded-xl bg-[#EEE9FF] group-hover:bg-[#673EE4] text-[#673EE4] group-hover:text-white inline-flex items-center justify-center shrink-0 transition-colors">
                      <ServiceIcon name={group.icon} className="w-5 h-5" />
                    </span>
                    <Link
                      to={directoryUrl({ category: group.category })}
                      className="px-2.5 py-1 rounded-full bg-[#F7F5FF] text-xs font-bold text-[#673EE4] hover:bg-[#EEE9FF] inline-flex items-center gap-0.5 transition-colors"
                    >
                      <span>{group.links.length} top</span>
                      <ChevronRight className="w-3.5 h-3.5" />
                    </Link>
                  </div>

                  <h2 className="text-base sm:text-lg font-bold text-[#171525]">
                    <Link to={directoryUrl({ category: group.category })} className="group-hover:text-[#673EE4] transition-colors">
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
                        className="py-2 flex items-center justify-between text-xs font-semibold text-[#171525] hover:text-[#673EE4] active:translate-x-0.5 transition-all"
                      >
                        <span>{label}</span>
                        <ChevronRight className="w-3.5 h-3.5 text-[#9F85F7] shrink-0" />
                      </Link>
                    </li>
                  ))}
                </ul>
              </article>
            ))}
          </div>
        ) : (
          <div className="bg-white rounded-2xl border border-[#EAE6F3] p-8 text-center space-y-2.5">
            <p className="text-sm font-bold text-[#171525]">No categories match “{filterText}”</p>
            <button
              type="button"
              onClick={() => setFilterText('')}
              className="px-4 py-2 rounded-xl bg-[#673EE4] text-white text-xs font-bold cursor-pointer"
            >
              Show All 8 Categories
            </button>
          </div>
        )}

        {/* Helpful Multi-Page Shortcuts */}
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3.5 pt-1">
          <Link
            to="/entity-finder"
            className="rounded-2xl bg-[#171525] text-white p-4 sm:p-5 flex items-center justify-between gap-3 relative overflow-hidden active:scale-[0.99] transition-transform shadow-[0_10px_24px_rgba(23,21,37,0.18)]"
          >
            <div aria-hidden="true" className="pointer-events-none absolute -top-10 -right-10 w-32 h-32 rounded-full bg-[#673EE4]/35 blur-2xl" />
            <div className="relative flex items-center gap-3">
              <span className="w-10 h-10 rounded-xl bg-[#673EE4] flex items-center justify-center shrink-0">
                <Sparkles className="w-5 h-5 text-white" />
              </span>
              <div>
                <p className="text-sm font-bold text-white">Not sure which entity fits?</p>
                <p className="text-xs text-slate-300">Try our 3-question Structure Finder</p>
              </div>
            </div>
            <ChevronRight className="relative w-5 h-5 text-[#C4B5FD] shrink-0" />
          </Link>

          <Link
            to="/how-it-works"
            className="rounded-2xl bg-white border border-[#EAE6F3] p-4 sm:p-5 flex items-center justify-between gap-3 hover:border-[#C4B5FD] active:scale-[0.99] transition-all shadow-[0_3px_12px_rgba(23,21,37,0.03)]"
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

