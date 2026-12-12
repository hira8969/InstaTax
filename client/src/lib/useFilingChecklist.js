import { useState } from 'react';

export function useFilingChecklist(slug) {
  const storageKey = 'instatax:preparation:' + slug;
  const [marked, setMarked] = useState(() => {
    try {
      const saved = JSON.parse(localStorage.getItem(storageKey));
      return Array.isArray(saved) ? saved : [];
    } catch { return []; }
  });

  function toggle(item) {
    const next = marked.includes(item) ? marked.filter(label => label !== item) : [...marked, item];
    setMarked(next);
    try { localStorage.setItem(storageKey, JSON.stringify(next)); } catch { /* Keep the current session usable if storage is disabled. */ }
  }
  return { marked, toggle };
}
