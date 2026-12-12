import React from 'react';
import { Link } from 'react-router-dom';

/**
 * Official InstaTax.ai logo fetched from https://instatax.ai/logo-purple.png.
 * Uses CSS invert on dark backgrounds so both light and dark themes stay crisp.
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
      className={`inline-flex items-center shrink-0 select-none rounded-md focus-visible:outline focus-visible:outline-2 focus-visible:outline-[#673EE4] hover:opacity-90 transition-opacity ${className}`}
    >
      <img
        src="/images/instatax-logo-purple.png"
        alt="InstaTax.ai"
        className={`${heightClass} w-auto object-contain ${isDarkBg ? 'brightness-0 invert' : ''}`}
      />
    </Link>
  );
}
