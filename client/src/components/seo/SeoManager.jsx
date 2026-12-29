import { useEffect } from 'react';
import { useLocation } from 'react-router-dom';
import { applyHeadSeo, ROUTE_SEO_MAP } from '../../lib/seo';

export default function SeoManager() {
  const { pathname } = useLocation();

  useEffect(() => {
    const cleanPath = pathname.length > 1 ? pathname.replace(/\/+$/, '') : '/';
    const routeConfig = ROUTE_SEO_MAP[cleanPath];
    if (routeConfig) {
      applyHeadSeo({ ...routeConfig, canonicalPath: cleanPath });
    } else if (!cleanPath.startsWith('/services/') && !cleanPath.startsWith('/locations/')) {
      applyHeadSeo({ canonicalPath: cleanPath });
    }
  }, [pathname]);

  return null;
}
