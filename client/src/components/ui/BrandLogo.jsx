import React, { useRef, useState } from 'react';
import { Link } from 'react-router-dom';

/**
 * Official InstaTax.ai logo with an interactive 180-degree 3D flip + zoom on hover.
 * Uses true dual-sided 3D faces (`backface-visibility: hidden`) so at 180° the zoomed
 * rear face displays cleanly with glowing 3D depth and is never mirrored.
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
      rx: (0.5 - py) * 16,
      ry: (px - 0.5) * 20,
    });
  };

  const handleClick = (e) => {
    window.scrollTo({ top: 0, behavior: 'smooth' });
    if (onClick) onClick(e);
  };

  const stageTransform = hovered
    ? `perspective(720px) rotateY(${(180 + tilt.ry).toFixed(1)}deg) rotateX(${tilt.rx.toFixed(1)}deg) scale3d(1.22, 1.22, 1.22)`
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
      style={{
        transform: stageTransform,
        transition: hovered
          ? 'transform 560ms cubic-bezier(0.22, 1, 0.36, 1), filter 280ms ease'
          : 'transform 520ms cubic-bezier(0.22, 1, 0.36, 1), filter 280ms ease',
        animation: hovered ? 'none' : undefined,
        zIndex: hovered ? 40 : undefined,
      }}
      className={`brand-logo-wrap ${hovered ? 'brand-logo-hovered' : ''} inline-flex items-center shrink-0 select-none rounded-xl px-2 py-1 focus-visible:outline focus-visible:outline-2 focus-visible:outline-[#673EE4] ${className}`}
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

      {/* Rear Face (rotated 180 deg so text stays sharp & un-mirrored at 180 deg hover) */}
      <span
        aria-hidden="true"
        style={{
          backfaceVisibility: 'hidden',
          transform: 'rotateY(180deg) translateZ(10px)',
        }}
        className={`absolute inset-0 inline-flex items-center justify-center rounded-xl px-2 py-1 overflow-hidden ${
          isDarkBg
            ? 'bg-[#221B42]/95 border border-[#8F6EF2]/60 shadow-lg'
            : 'bg-gradient-to-r from-[#673EE4] to-[#4F2BC0] border border-[#8F6EF2]/50 shadow-lg'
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
    </Link>
  );
}
