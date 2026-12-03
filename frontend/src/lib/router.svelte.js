// Petit routeur base sur le hash (#/lecons/salutations) : aucun serveur special requis.
function readPath() {
  const raw = window.location.hash.replace(/^#/, '') || '/';
  return raw.split('?')[0] || '/';
}

let path = $state(readPath());

window.addEventListener('hashchange', () => {
  path = readPath();
  window.scrollTo({ top: 0 });
});

export const router = {
  get path() {
    return path;
  },
};

export function navigate(to) {
  window.location.hash = to;
}

/** Retourne { route, params } pour la premiere route qui correspond, sinon null. */
export function resolve(routes, currentPath) {
  const segments = currentPath.split('/').filter(Boolean);
  for (const route of routes) {
    const pattern = route.pattern.split('/').filter(Boolean);
    if (pattern.length !== segments.length) continue;
    const params = {};
    const ok = pattern.every((part, i) => {
      if (part.startsWith(':')) {
        params[part.slice(1)] = decodeURIComponent(segments[i]);
        return true;
      }
      return part === segments[i];
    });
    if (ok) return { route, params };
  }
  return null;
}
