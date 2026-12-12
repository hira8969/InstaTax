import React, { useRef, useState } from 'react';
import { Link } from 'react-router-dom';

/**
 * Official InstaTax.ai logo with multi-layer 3D extruded depth, continuous 3D perspective glide,
 * cursor-tracking 3D holographic tilt + spotlight on hover, and 360° 3D click flip.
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

  const [tilt, setTilt] = useState(null);
  const [spot, setSpot] = useState({ x: 50, y: 50 });
  const [flipping, setFlipping] = useState(false);

  const handleClick = (e) => {
    setFlipping(true);
    window.setTimeout(() => setFlipping(false), 680);
    window.scrollTo({ top: 0, behavior: 'smooth' });
    if (onClick) onClick(e);
  };

  const handlePointerMove = (e) => {
    const el = wrapRef.current;
    if (!el) return;
    const rect = el.getBoundingClientRect();
    const px = (e.clientX - rect.left) / rect.width;
    const py = (e.clientY - rect.top) / rect.height;
    const rotateY = (px - 0.5) * 34;
    const rotateX = (0.5 - py) * 24;
    setSpot({ x: px * 100, y: py * 100 });
    setTilt({
      rx: rotateX,
      ry: rotateY,
      dx: (px - 0.5) * -8,
      dy: (py - 0.5) * -5,
    });
  };

  const handlePointerLeave = () => {
    setTilt(null);
  };

  const activeTransform = flipping
    ? 'perspective(650px) rotateY(360deg) scale3d(1.06, 1.06, 1.06)'
    : tilt
      ? `perspective(560px) rotateX(${tilt.rx.toFixed(1)}deg) rotateY(${tilt.ry.toFixed(1)}deg) scale3d(1.09, 1.09, 1.09)`
      : undefined;

  return (
    <Link
      ref={wrapRef}
      to="/"
      onClick={handleClick}
      onPointerMove={handlePointerMove}
      onPointerLeave={handlePointerLeave}
      aria-label="InstaTax.ai Home"
      style={
        activeTransform
          ? {
              transform: activeTransform,
              animation: 'none',
              transition: flipping
                ? 'transform 650ms cubic-bezier(0.22, 1, 0.36, 1)'
                : 'transform 130ms ease-out, filter 220ms ease',
            }
          : undefined
      }
      className={`brand-logo-wrap ${tilt ? 'brand-logo-hovered' : ''} inline-flex items-center shrink-0 select-none rounded-xl px-2 py-1 focus-visible:outline focus-visible:outline-2 focus-visible:outline-[#673EE4] ${className}`}
    >
      {/* Interactive holographic cursor aura behind logo on hover */}
      <span
        aria-hidden="true"
        className="pointer-events-none absolute inset-0 rounded-xl transition-opacity duration-200"
        style={{
          opacity: tilt ? 1 : 0,
          background: `radial-gradient(95px circle at ${spot.x}% ${spot.y}%, rgba(124, 92, 255, 0.32), rgba(34, 211, 238, 0.14) 55%, transparent 78%)`,
        }}
      />

      {/* 3D Extruded Parallax Depth Echo Layer */}
      <img
        src="/images/instatax-logo-purple.png"
        alt=""
        aria-hidden="true"
        style={{
          transform: tilt
            ? `translate3d(${tilt.dx.toFixed(1)}px, ${tilt.dy.toFixed(1)}px, -10px)`
            : 'translate3d(2px, 2px, -10px)',
        }}
        className={`brand-logo-depth ${heightClass} w-auto object-contain pointer-events-none select-none`}
      />

      {/* Primary Foreground Logo Layer */}
      <img
        src="/images/instatax-logo-purple.png"
        alt="InstaTax.ai"
        style={{ transform: 'translateZ(14px)' }}
        className={`relative z-10 ${heightClass} w-auto object-contain ${isDarkBg ? 'brightness-0 invert' : ''}`}
      />
    </Link>
  );
}
