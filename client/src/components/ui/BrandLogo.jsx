import React, { useRef, useState } from 'react';
import { Link } from 'react-router-dom';

/**
 * Official InstaTax.ai logo split into Icon Mark + Upright Wordmark:
 * - On hover, ONLY the chevron Icon Mark rotates 360° in 3D + zooms (1.24x) inside a
 *   360° Orbital View Arrow ring.
 * - The "InstaTax.ai" text wordmark NEVER rotates or mirrors — it stays crisp & upright.
 */
export default function BrandLogo({
  variant = 'purple-on-light',
  size = 'md',
  className = '',
  onClick,
}) {
  const isDarkBg = variant === 'white-on-dark' || variant === 'white-on-purple';
  const heightClass = size === 'sm' ? 'h-5 sm:h-7' : 'h-6 sm:h-8';
  const wrapRef = useRef(null);

  const [hovered, setHovered] = useState(false);
  const [tilt, setTilt] = useState({ rx: 0, ry: 0 });

  const canHoverPointer = () =>
    typeof window !== 'undefined' && window.matchMedia?.('(hover: hover) and (pointer: fine)').matches;

  const handlePointerMove = (e) => {
    if (e.pointerType && e.pointerType !== 'mouse') return;
    const el = wrapRef.current;
    if (!el) return;
    const rect = el.getBoundingClientRect();
    const px = (e.clientX - rect.left) / rect.width;
    const py = (e.clientY - rect.top) / rect.height;
    setTilt({
      rx: (0.5 - py) * 18,
      ry: (px - 0.5) * 22,
    });
  };

  const handleMouseLeave = () => {
    setHovered(false);
    setTilt({ rx: 0, ry: 0 });
  };

  const handleClick = (e) => {
    window.scrollTo({ top: 0, behavior: 'smooth' });
    if (onClick) onClick(e);
  };

  const iconTransform = hovered
    ? `perspective(420px) rotateY(${(360 + tilt.ry).toFixed(1)}deg) rotateX(${tilt.rx.toFixed(1)}deg) scale3d(1.24, 1.24, 1.24)`
    : 'perspective(420px) rotateY(0deg) rotateX(0deg) scale3d(1, 1, 1)';

  return (
    <Link
      ref={wrapRef}
      to="/"
      onClick={handleClick}
      onMouseEnter={() => { if (canHoverPointer()) setHovered(true); }}
      onMouseLeave={handleMouseLeave}
      onPointerMove={handlePointerMove}
      aria-label="InstaTax.ai Home"
      style={{ zIndex: hovered ? 40 : undefined }}
      className={`brand-logo-stage ${hovered ? 'is-hovered' : ''} relative inline-flex items-center gap-1.5 sm:gap-2 shrink-0 select-none rounded-xl px-1 sm:px-1.5 py-1 focus-visible:outline focus-visible:outline-2 focus-visible:outline-[#673EE4] ${className}`}
    >
      {/* Left: 360° 3D Rotating Chevron Icon + Orbital View Arrow Ring */}
      <span className="relative inline-flex items-center justify-center">
        {/* 360-Degree Orbital View Ring + Rotate Arrow SVG around ONLY the icon */}
        <svg
          viewBox="0 0 64 42"
          aria-hidden="true"
          className={`pointer-events-none absolute -bottom-2.5 left-1/2 -translate-x-1/2 w-[155%] h-6 transition-all duration-300 ${
            hovered ? 'opacity-100 scale-100' : 'opacity-0 scale-75'
          }`}
        >
          <defs>
            <linearGradient id="instataxIconOrbit" x1="0%" y1="0%" x2="100%" y2="0%">
              <stop offset="0%" stopColor={isDarkBg ? '#C4B5FD' : '#673EE4'} stopOpacity="0.25" />
              <stop offset="60%" stopColor={isDarkBg ? '#A78BFA' : '#7C3AED'} stopOpacity="0.95" />
              <stop offset="100%" stopColor="#22D3EE" stopOpacity="1" />
            </linearGradient>
          </defs>
          <path
            d="M 56 20 C 56 8, 8 8, 8 20"
            fill="none"
            stroke={isDarkBg ? 'rgba(196,181,253,0.35)' : 'rgba(103,62,228,0.28)'}
            strokeWidth="1.5"
            strokeDasharray="3 3"
          />
          <path
            d="M 8 21 C 8 35, 56 35, 56 21"
            fill="none"
            stroke="url(#instataxIconOrbit)"
            strokeWidth="2.1"
            strokeLinecap="round"
            className="brand-orbit-arc"
          />
          <g className="brand-orbit-arrow">
            <polygon
              points="51,17 60,20.5 52.5,25.5"
              fill={isDarkBg ? '#22D3EE' : '#673EE4'}
            />
          </g>
        </svg>

        {/* Icon Mark rotates 360° in 3D + zooms on hover */}
        <img
          src="/images/instatax-icon.png"
          alt=""
          aria-hidden="true"
          style={{
            transform: iconTransform,
            transition: hovered
              ? 'transform 720ms cubic-bezier(0.22, 1, 0.36, 1), filter 260ms ease'
              : 'transform 520ms cubic-bezier(0.22, 1, 0.36, 1), filter 260ms ease',
            filter: hovered
              ? `${isDarkBg ? 'brightness(0) invert(1) ' : ''}drop-shadow(0 8px 16px rgba(103, 62, 228, 0.45))`
              : isDarkBg
                ? 'brightness(0) invert(1)'
                : 'none',
          }}
          className={`${heightClass} w-auto object-contain will-change-transform`}
        />
      </span>

      {/* Right: Upright "InstaTax.ai" Wordmark — NEVER rotates or mirrors */}
      <span className="relative inline-flex items-center overflow-hidden rounded-md">
        <span
          aria-hidden="true"
          className="brand-logo-sheen-clip pointer-events-none absolute inset-0"
        />
        <img
          src="/images/instatax-wordmark.png"
          alt="InstaTax.ai"
          style={{
            transform: hovered ? 'scale(1.04)' : 'scale(1)',
            transition: 'transform 320ms cubic-bezier(0.22, 1, 0.36, 1)',
          }}
          className={`${heightClass} w-auto object-contain ${isDarkBg ? 'brightness-0 invert' : ''}`}
        />
      </span>
    </Link>
  );
}
