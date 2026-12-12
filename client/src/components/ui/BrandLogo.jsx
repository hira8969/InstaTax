import React from 'react';
import { Link } from 'react-router-dom';

/**
 * Official InstaTax.ai logo with subtle animated sheen, gentle breath motion,
 * and tactile hover spring. Uses CSS invert on dark backgrounds.
 */
export default function BrandLogo({
  variant = 'purple-on-light',
  size = 'md',
  className = '',
  onClick,
}) {
  const isDarkBg = variant === 'white-on-dark' || variant === 'white-on-purple';
  const heightClass = size === 'sm' ? 'h-7' : 'h-8 sm:h-9';

  const handleClick = (e) => {
    window.scrollTo({ top: 0, behavior: 'smooth' });
    if (onClick) onClick(e);
  };

  return (
    <Link
      to="/"
      onClick={handleClick}
      aria-label="InstaTax.ai Home"
      className={`brand-logo-wrap inline-flex items-center shrink-0 select-none rounded-md px-1 py-0.5 focus-visible:outline focus-visible:outline-2 focus-visible:outline-[#673EE4] ${className}`}
    >
      <img
        src="/images/instatax-logo-purple.png"
        alt="InstaTax.ai"
        className={`${heightClass} w-auto object-contain transition-transform duration-300 ${isDarkBg ? 'brightness-0 invert' : ''}`}
      />
    </Link>
  );
}
