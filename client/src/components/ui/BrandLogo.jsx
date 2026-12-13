import React, { useRef, useState } from 'react';
import { Link } from 'react-router-dom';

/**
 * Official InstaTax.ai logo with an interactive 180-degree 3D View Orbit Arrow animation +
 * dual-sided 180-degree 3D flip and zoom on hover.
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

  const [hovered, setHovered] = useState(false);
  const [tilt, setTilt] = useState({ rx: 0, ry: 0 });
  const [spot, setSpot] = useState({ x: 50, y: 50 });

  const handleMouseEnter = () => {
    setHovered(true);
  };

  const handleMouseLeave = () => {
    setHovered(false);
    setTilt({ rx: 0, ry: 0 });
  };

  const handlePointerMove = (e) => {
    const el = wrapRef.current;
    if (!el) return;
    const rect = el.getBoundingClientRect();
    const px = (e.clientX - rect.left) / rect.width;
    const py = (e.clientY - rect.top) / rect.height;
    setSpot({ x: px * 100, y: py * 100 });
    setTilt({
      rx: (0.5 - py) * 14,
      ry: (px - 0.5) * 18,
    });
  };

  const handleClick = (e) => {
    window.scrollTo({ top: 0, behavior: 'smooth' });
    if (onClick) onClick(e);
  };

  const coinTransform = hovered
    ? `perspective(760px) rotateY(${(180 + tilt.ry).toFixed(1)}deg) rotateX(${tilt.rx.toFixed(1)}deg) scale3d(1.2, 1.2, 1.2)`
    : undefined;

  return (
    <Link
      ref={wrapRef}
      to="/"
      onClick={handleClick}
      onMouseEnter={handleMouseEnter}
      onMouseLeave={handleMouseLeave}
      onPointerMove={handlePointerMove}
      aria-label="InstaTax.ai Home"
      style={{ zIndex: hovered ? 40 : undefined }}
      className={`brand-logo-stage ${hovered ? 'is-hovered' : ''} relative inline-flex items-center justify-center shrink-0 select-none rounded-xl px-2 py-1 focus-visible:outline focus-visible:outline-2 focus-visible:outline-[#673EE4] ${className}`}
    >
      {/* 180-Degree Orbital Rotate Arrow / View Ring Animation */}
      <svg
        viewBox="0 0 200 54"
        aria-hidden="true"
        className={`brand-orbit-svg pointer-events-none absolute -bottom-3 left-1/2 -translate-x-1/2 w-[118%] h-7 transition-all duration-300 ${
          hovered ? 'opacity-100 scale-100' : 'opacity-0 scale-90'
        }`}
      >
        <defs>
          <linearGradient id="instataxOrbitGrad" x1="0%" y1="0%" x2="100%" y2="0%">
            <stop offset="0%" stopColor={isDarkBg ? '#C4B5FD' : '#673EE4'} stopOpacity="0.15" />
            <stop offset="55%" stopColor={isDarkBg ? '#A78BFA' : '#7C3AED'} stopOpacity="0.95" />
            <stop offset="100%" stopColor="#22D3EE" stopOpacity="1" />
          </linearGradient>
        </defs>
        <path
          d="M 18 22 C 18 4, 182 4, 182 22"
          fill="none"
          stroke={isDarkBg ? 'rgba(196,181,253,0.22)' : 'rgba(103,62,228,0.18)'}
          strokeWidth="1.6"
          strokeDasharray="4 4"
        />
        <path
          d="M 18 24 C 18 46, 182 46, 182 24"
          fill="none"
          stroke="url(#instataxOrbitGrad)"
          strokeWidth="2.4"
          strokeLinecap="round"
          className="brand-orbit-arc"
        />
        <g className="brand-orbit-arrow">
          <polygon
            points="175,18 189,23 177,31"
            fill={isDarkBg ? '#22D3EE' : '#673EE4'}
          />
        </g>
      </svg>

      {/* 3D Dual-Sided Zooming & Rotating Coin Stage */}
      <span
        style={{
          transform: coinTransform,
          transition: hovered
            ? 'transform 620ms cubic-bezier(0.22, 1, 0.36, 1), filter 280ms ease'
            : 'transform 520ms cubic-bezier(0.22, 1, 0.36, 1), filter 280ms ease',
          animation: hovered ? 'none' : undefined,
        }}
        className={`brand-logo-wrap ${hovered ? 'brand-logo-hovered' : ''} relative inline-flex items-center rounded-xl px-1.5 py-0.5`}
      >
        {/* Front Face (0 deg) */}
        <span
          style={{ backfaceVisibility: 'hidden', transform: 'translateZ(6px)' }}
          className="relative inline-flex items-center"
        >
          <span
            aria-hidden="true"
            className="brand-logo-sheen-clip pointer-events-none absolute inset-0 rounded-xl overflow-hidden"
          />
          <img
            src="/images/instatax-logo-purple.png"
            alt="InstaTax.ai"
            className={`${heightClass} w-auto object-contain ${isDarkBg ? 'brightness-0 invert' : ''}`}
          />
        </span>

        {/* Rear Face (180 deg) */}
        <span
          aria-hidden="true"
          style={{
            backfaceVisibility: 'hidden',
            transform: 'rotateY(180deg) translateZ(10px)',
          }}
          className={`absolute inset-0 inline-flex items-center justify-center rounded-xl px-2 py-0.5 overflow-hidden ${
            isDarkBg
              ? 'bg-[#221B42]/95 border border-[#8F6EF2]/70 shadow-lg'
              : 'bg-gradient-to-r from-[#673EE4] to-[#4F2BC0] border border-[#8F6EF2]/60 shadow-lg'
          }`}
        >
          <span
            className="pointer-events-none absolute inset-0"
            style={{
              background: `radial-gradient(90px circle at ${(100 - spot.x).toFixed(0)}% ${spot.y.toFixed(0)}%, rgba(255,255,255,0.28), transparent 72%)`,
            }}
          />
          <img
            src="/images/instatax-logo-purple.png"
            alt=""
            className={`${heightClass} w-auto object-contain brightness-0 invert relative z-10`}
          />
        </span>
      </span>
    </Link>
  );
}
