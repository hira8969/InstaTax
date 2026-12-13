import React, { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';

/**
 * Official InstaTax.ai logo with an expensive 3D Round-Spin + Zoom entrance on hover,
 * live cursor-tracking 3D holographic tilt while hovered, 3D extruded parallax echo,
 * and glossy prismatic sheen.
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
  const spinTimerRef = useRef(null);

  const [hovered, setHovered] = useState(false);
  const [spinning, setSpinning] = useState(false);
  const [tilt, setTilt] = useState({ rx: 0, ry: 0, dx: 2, dy: 2 });
  const [spot, setSpot] = useState({ x: 50, y: 50 });

  useEffect(() => {
    return () => {
      if (spinTimerRef.current) window.clearTimeout(spinTimerRef.current);
    };
  }, []);

  const triggerSpin = () => {
    if (spinTimerRef.current) window.clearTimeout(spinTimerRef.current);
    setSpinning(true);
    spinTimerRef.current = window.setTimeout(() => {
      setSpinning(false);
    }, 760);
  };

  const handleMouseEnter = () => {
    setHovered(true);
    triggerSpin();
  };

  const handleMouseLeave = () => {
    if (spinTimerRef.current) window.clearTimeout(spinTimerRef.current);
    setHovered(false);
    setSpinning(false);
    setTilt({ rx: 0, ry: 0, dx: 2, dy: 2 });
  };

  const handlePointerMove = (e) => {
    const el = wrapRef.current;
    if (!el) return;
    const rect = el.getBoundingClientRect();
    const px = (e.clientX - rect.left) / rect.width;
    const py = (e.clientY - rect.top) / rect.height;
    setSpot({ x: px * 100, y: py * 100 });
    setTilt({
      rx: (0.5 - py) * 20,
      ry: (px - 0.5) * 28,
      dx: (px - 0.5) * -9,
      dy: (py - 0.5) * -6,
    });
  };

  const handleClick = (e) => {
    triggerSpin();
    window.scrollTo({ top: 0, behavior: 'smooth' });
    if (onClick) onClick(e);
  };

  const stageTransform = hovered
    ? spinning
      ? 'perspective(700px) rotateY(360deg) rotateX(6deg) scale3d(1.22, 1.22, 1.22)'
      : `perspective(700px) rotateY(${(360 + tilt.ry).toFixed(1)}deg) rotateX(${tilt.rx.toFixed(1)}deg) scale3d(1.18, 1.18, 1.18)`
    : undefined;

  const stageTransition = spinning
    ? 'transform 760ms cubic-bezier(0.22, 1, 0.36, 1), filter 300ms ease'
    : hovered
      ? 'transform 160ms ease-out, filter 240ms ease'
      : 'transform 420ms cubic-bezier(0.22, 1, 0.36, 1), filter 260ms ease';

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
        transition: stageTransition,
        animation: hovered ? 'none' : undefined,
        zIndex: hovered ? 40 : undefined,
      }}
      className={`brand-logo-wrap ${hovered ? 'brand-logo-hovered' : ''} inline-flex items-center shrink-0 select-none rounded-xl px-2 py-1 focus-visible:outline focus-visible:outline-2 focus-visible:outline-[#673EE4] ${className}`}
    >
      {/* Interactive holographic cursor aura behind logo on hover */}
      <span
        aria-hidden="true"
        className="pointer-events-none absolute -inset-2 rounded-2xl transition-opacity duration-300"
        style={{
          opacity: hovered ? 1 : 0,
          background: `radial-gradient(110px circle at ${spot.x}% ${spot.y}%, rgba(124, 92, 255, 0.36), rgba(34, 211, 238, 0.16) 52%, transparent 78%)`,
        }}
      />

      {/* Clipped inner sheen sweep so zoomed shadow/glow is never cut off */}
      <span
        aria-hidden="true"
        className="brand-logo-sheen-clip pointer-events-none absolute inset-0 rounded-xl overflow-hidden"
      />

      {/* 3D Extruded Parallax Depth Echo Layer */}
      <img
        src="/images/instatax-logo-purple.png"
        alt=""
        aria-hidden="true"
        style={{
          transform: hovered
            ? `translate3d(${tilt.dx.toFixed(1)}px, ${tilt.dy.toFixed(1)}px, -14px)`
            : 'translate3d(2px, 2px, -10px)',
        }}
        className={`brand-logo-depth ${heightClass} w-auto object-contain pointer-events-none select-none`}
      />

      {/* Primary Foreground Logo Layer */}
      <img
        src="/images/instatax-logo-purple.png"
        alt="InstaTax.ai"
        style={{ transform: 'translateZ(18px)' }}
        className={`relative z-10 ${heightClass} w-auto object-contain ${isDarkBg ? 'brightness-0 invert' : ''}`}
      />
    </Link>
  );
}
