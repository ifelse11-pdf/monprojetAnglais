export const levels = [
  { code: 'debutant', label: 'Débutant' },
  { code: 'intermediaire', label: 'Intermédiaire' },
  { code: 'avance', label: 'Avancé' },
];

export const categories = [
  { code: 'premiers-mots', label: 'Premiers mots' },
  { code: 'vie-quotidienne', label: 'Vie quotidienne' },
  { code: 'voyage', label: 'Voyage' },
  { code: 'culture', label: 'Culture' },
];

export const levelLabel = (code) => levels.find((l) => l.code === code)?.label ?? code;
export const categoryLabel = (code) => categories.find((c) => c.code === code)?.label ?? code;

/** Minuscules sans accents, pour la recherche. */
export const fold = (text) =>
  (text ?? '').normalize('NFD').replace(/\p{M}/gu, '').toLowerCase();
