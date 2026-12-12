import React, { useRef, useState } from 'react';
import { Link } from 'react-router-dom';

/**
 * Official InstaTax.ai logo with continuous subtle 3D perspective animation,
 * interactive cursor-tracking 3D tilt on hover, and glossy light sheen.
 */
export default function BrandLogo({
  variant = 'purple-on-light',
  size = 'md',
  className = '',
  onClick,
}) {
  const isDarkBg = variant === 'white-on-dark' || variant === 'white-on-purple';
  const heightClass = size === 'sm' ? 'h-7' : 'h-8 sm:h-9';
  const wrapRef = useRef(null);
  const [hoverTransform, setHoverTransform] = useState(null);

  const handleClick = (e) => {
    window.scrollTo({ top: 0, behavior: 'smooth' });
    if (onClick) onClick(e);
  };

  const handlePointerMove = (e) => {
    const el = wrapRef.current;
    if (!el) return;
    const rect = el.getBoundingClientRect();
    const px = (e.clientX - rect.left) / rect.width;
    const py = (e.clientY - rect.top) / rect.height;
    const rotateY = (px - 0.5) * 26; // crisp 3D horizontal tilt
    const rotateX = (0.5 - py) * 18; // crisp 3D vertical tilt
    setHoverTransform(
      `perspective(520px) rotateX(${rotateX.toFixed(1)}deg) rotateY(${rotateY.toFixed(1)}deg) translateZ(8px) scale3d(1.08, 1.08, 1.08)`
    );
  };

  const handlePointerLeave = () => {
    setHoverTransform(null);
  };

  return (
    <Link
      ref={wrapRef}
      to="/"
      onClick={handleClick}
      onPointerMove={handlePointerMove}
      onPointerLeave={handlePointerLeave}
      aria-label="InstaTax.ai Home"
      style={hoverTransform ? { transform: hoverTransform, animation: 'none' } : undefined}
      className={`brand-logo-wrap ${hoverTransform ? 'brand-logo-hovered' : ''} inline-flex items-center shrink-0 select-none rounded-lg px-1.5 py-1 focus-visible:outline focus-visible:outline-2 focus-visible:outline-[#673EE4] ${className}`}
    >
      <img
        src="/images/instatax-logo-purple.png"
        alt="InstaTax.ai"
        className={`${heightClass} w-auto object-contain ${isDarkBg ? 'brightness-0 invert' : ''}`}
      />
    </Link>
  );
}
