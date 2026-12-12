import React from 'react';
import {
  Briefcase,
  UserPlus,
  Handshake,
  FileText,
  ShieldCheck,
  Award,
  Landmark,
  Calculator,
  Scale,
  Building2,
  TrendingUp,
  BadgeCheck,
  Users,
  MapPin,
  Home,
  IdCard,
  ClipboardCheck,
} from 'lucide-react';

const ICON_MAP = {
  business_center: Briefcase,
  person_add: UserPlus,
  handshake: Handshake,
  description: FileText,
  receipt_long: FileText,
  verified_user: ShieldCheck,
  shield_lock: ShieldCheck,
  workspace_premium: Award,
  account_balance: Landmark,
  calculate: Calculator,
  gavel: Scale,
  domain_add: Building2,
  trending_up: TrendingUp,
  verified: BadgeCheck,
  group: Users,
  person_pin_circle: MapPin,
  home_work: Home,
  badge: IdCard,
  apartment: Building2,
  fact_check: ClipboardCheck,
};

export default function ServiceIcon({ name, className = 'w-6 h-6', strokeWidth = 1.75 }) {
  const Icon = ICON_MAP[name] || Briefcase;
  return <Icon className={className} strokeWidth={strokeWidth} aria-hidden="true" />;
}

