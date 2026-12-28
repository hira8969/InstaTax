import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { Briefcase, Calculator, Grid2x2, Home, User } from 'lucide-react';
import { useApp } from '../../context/AppContext';

export default function MobileBottomNav() {
  const { pathname } = useLocation();
  const { user } = useApp();

  const items = [
    { label: 'Home', to: '/', Icon: Home, active: pathname === '/' },
    {
      label: 'Categories',
      to: '/categories',
      Icon: Grid2x2,
      active: pathname === '/categories',
    },
    {
      label: 'Services',
      to: '/services',
      Icon: Briefcase,
      active: pathname.startsWith('/services'),
    },
    {
      label: 'Tools',
      to: '/tools',
      Icon: Calculator,
      active:
        pathname.startsWith('/tools') ||
        pathname.startsWith('/planner') ||
        pathname.startsWith('/entity-finder') ||
        pathname.startsWith('/compliance-calendar'),
    },
    {
      label: user ? 'Profile' : 'Portal',
      to: user ? '/profile' : '/dashboard',
      Icon: User,
      active:
        pathname.startsWith('/dashboard') ||
        pathname.startsWith('/profile') ||
        pathname.startsWith('/login'),
    },
  ];

  return (
    <nav
      aria-label="Mobile page navigation"
      className="md:hidden fixed bottom-0 inset-x-0 z-30 bg-white/95 backdrop-blur-md border-t border-[#EAE6F3] shadow-[0_-6px_20px_rgba(23,21,37,0.07)] pb-[env(safe-area-inset-bottom)]"
    >
      <div className="grid grid-cols-5 h-[60px] px-1">
        {items.map(({ label, to, Icon, active }) => (
          <Link
            key={label}
            to={to}
            className={`relative flex flex-col items-center justify-center gap-0.5 text-[10.5px] font-bold transition-all active:scale-90 ${
              active ? 'text-[#673EE4]' : 'text-[#5A566E]'
            }`}
          >
            {active && (
              <span
                aria-hidden="true"
                className="absolute top-0 w-8 h-0.5 rounded-full bg-[#673EE4]"
              />
            )}
            <span
              className={`px-3 py-1 rounded-full transition-colors ${
                active ? 'bg-[#EEE9FF]' : 'bg-transparent'
              }`}
            >
              <Icon className={`w-4 h-4 ${active ? 'stroke-[2.4]' : 'stroke-[1.9]'}`} />
            </span>
            <span className="leading-none">{label}</span>
          </Link>
        ))}
      </div>
    </nav>
  );
}

