import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { CITY_DIRECTORY, FULL_SERVICE_LIST } from '../src/data/fullServiceCatalog.js';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const SITE_URL = (process.env.VITE_SITE_URL || 'https://instatax.tsmtx.in').replace(/\/+$/, '');
const today = new Date().toISOString().slice(0, 10);

const STATIC_ROUTES = [
  { path: '/', changefreq: 'daily', priority: '1.0' },
  { path: '/categories', changefreq: 'weekly', priority: '0.9' },
  { path: '/services', changefreq: 'daily', priority: '0.9' },
  { path: '/entity-finder', changefreq: 'weekly', priority: '0.8' },
  { path: '/how-it-works', changefreq: 'weekly', priority: '0.8' },
  { path: '/tools', changefreq: 'weekly', priority: '0.8' },
  { path: '/planner', changefreq: 'weekly', priority: '0.8' },
  { path: '/compliance-calendar', changefreq: 'weekly', priority: '0.8' },
  { path: '/legal-agreements-library', changefreq: 'weekly', priority: '0.8' },
  { path: '/guides', changefreq: 'weekly', priority: '0.8' },
  { path: '/consultation', changefreq: 'weekly', priority: '0.8' },
  { path: '/reviews', changefreq: 'weekly', priority: '0.7' },
  { path: '/about', changefreq: 'monthly', priority: '0.7' },
  { path: '/careers', changefreq: 'monthly', priority: '0.5' },
  { path: '/privacy', changefreq: 'yearly', priority: '0.3' },
  { path: '/terms', changefreq: 'yearly', priority: '0.3' },
  { path: '/refund', changefreq: 'yearly', priority: '0.3' },
  { path: '/disclaimer', changefreq: 'yearly', priority: '0.3' },
];

const serviceRoutes = FULL_SERVICE_LIST.map((svc) => ({
  path: `/services/${svc.slug}`,
  changefreq: 'weekly',
  priority: '0.85',
}));

const cityPrefixes = ['company-registration-', 'virtual-office-', 'ca-services-'];
const locationRoutes = Object.keys(CITY_DIRECTORY).flatMap((cityKey) =>
  cityPrefixes.map((prefix) => ({
    path: `/locations/${prefix}${cityKey}`,
    changefreq: 'monthly',
    priority: '0.75',
  }))
);

const allRoutes = [...STATIC_ROUTES, ...serviceRoutes, ...locationRoutes];

const xml = [
  '<?xml version="1.0" encoding="UTF-8"?>',
  '<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">',
  ...allRoutes.map(
    (entry) =>
      `  <url>\n    <loc>${SITE_URL}${entry.path}</loc>\n    <lastmod>${today}</lastmod>\n    <changefreq>${entry.changefreq}</changefreq>\n    <priority>${entry.priority}</priority>\n  </url>`
  ),
  '</urlset>',
  '',
].join('\n');

const outPath = path.resolve(__dirname, '../public/sitemap.xml');
fs.writeFileSync(outPath, xml, 'utf8');
console.log(`Generated sitemap.xml with ${allRoutes.length} URLs at ${outPath}`);
