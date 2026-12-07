/*
 * Provides shared previous and next controls for paginated storefront lists.
 * The caller owns the current page and decides when to fetch again.
 * A supplied last-page flag prevents navigation beyond available records.
 * The page label uses one-based numbering for readability.
 */
export function PageControls({ page, hasNext, onChange, label }) {
  if (page === 0 && !hasNext) return null;
  return (
    <nav className="page-actions pagination" aria-label={label}>
      <button type="button" className="button secondary" disabled={page === 0}
        onClick={() => onChange(page - 1)}>Previous</button>
      <span>Page {page + 1}</span>
      <button type="button" className="button secondary" disabled={!hasNext}
        onClick={() => onChange(page + 1)}>Next</button>
    </nav>
  );
}
