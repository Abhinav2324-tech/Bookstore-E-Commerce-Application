/*
 * Gives administrators book and category lists with create, edit, and delete controls.
 * Read operations use the existing public catalog endpoints.
 * Write operations keep their backend contract at the API boundary.
 * The view reports server errors and refreshes lists only after successful changes.
 */
import { useCallback, useState } from "react";
import { catalogCategories, catalogPage, catalogWrite } from "../api/bookstoreApi.js";
import { useAuth } from "../components/AuthProvider.jsx";
import { useCatalog } from "../api/useCatalog.js";
import { formatPrice } from "../components/BookCard.jsx";
import { PageControls } from "../components/PageControls.jsx";

export function AdminCatalogPage() {
  const { token, user } = useAuth();
  const [type, setType] = useState("books");
  return (
    <section className="catalog">
      <h1>Manage catalog</h1>
      {user?.role !== "ADMIN" ? <p>Sign in with an administrator account to manage the catalog.</p> : (
        <>
          <div className="page-actions" aria-label="Catalog sections">
            <button type="button" className="button secondary" aria-pressed={type === "books"}
              onClick={() => setType("books")}>Books</button>
            <button type="button" className="button secondary" aria-pressed={type === "categories"}
              onClick={() => setType("categories")}>Categories</button>
          </div>
          <CatalogEditor key={`${user.id}:${type}`} type={type} token={token} />
        </>
      )}
    </section>
  );
}

function CatalogEditor({ type, token }) {
  const books = type === "books";
  const entity = books ? "book" : "category";
  const [page, setPage] = useState(0);
  const [revision, setRevision] = useState(0);
  const [editing, setEditing] = useState(null);
  const [deleting, setDeleting] = useState(null);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState(null);
  const loadCategories = useCallback(() => catalogCategories(), [revision]);
  const loadRecords = useCallback(async () => books ? catalogPage({ page }) : { items: await catalogCategories() },
    [books, page, revision]);
  const categories = useCatalog(loadCategories);
  const result = useCatalog(loadRecords);

  async function write(method, id, body) {
    setBusy(true);
    setNotice(null);
    try {
      await catalogWrite(token, type, method, id, body);
      setEditing(null);
      setDeleting(null);
      if (method === "DELETE" && page > 0 && result.data?.items.length === 1) setPage(page - 1);
      setRevision((value) => value + 1);
      setNotice({ message: method === "DELETE" ? "Record removed." : "Changes saved." });
    } catch (error) {
      // A rejected write must never appear as a completed catalog change.
      const unavailable = [404, 405, 501].includes(error.status);
      setNotice({ error: true, message: unavailable ? "This catalog write is unavailable on the server." : error.message });
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="admin-section">
      <h2>{books ? "Books" : "Categories"}</h2>
      <button type="button" className="button" disabled={busy || Boolean(editing)}
        onClick={() => { setEditing({}); setDeleting(null); setNotice(null); }}>Add {entity}</button>
      {editing && (
        <CatalogForm key={editing.id ?? "new"} book={books} item={editing} categories={categories.data ?? []}
          busy={busy} onDismiss={() => setEditing(null)}
          onSubmit={(body) => write(editing.id == null ? "POST" : "PUT", editing.id, body)} />
      )}
      {notice && <p role={notice.error ? "alert" : "status"}>{notice.message}</p>}
      {result.loading && <p role="status">Loading {type}…</p>}
      {result.error && <p role="alert">{result.error.message}</p>}
      {result.data?.items.length === 0 && <p>No {type} on this page.</p>}
      {result.data && (
        <>
          <ul className="record-list">
            {result.data.items.map((item) => (
              <li key={item.id} className="record-row">
                <div><strong>{books ? item.title : item.name}</strong>
                  {books && <p>{item.author} · {formatPrice(item.price)} · Stock {item.availableStock}</p>}</div>
                <div className="page-actions">
                  {deleting === item.id ? (
                    <>
                      <button type="button" className="button" disabled={busy}
                        onClick={() => write("DELETE", item.id)}>Confirm deletion</button>
                      <button type="button" className="button secondary" disabled={busy}
                        onClick={() => setDeleting(null)}>Keep {entity}</button>
                    </>
                  ) : (
                    <>
                      <button type="button" className="button secondary" disabled={busy}
                        onClick={() => { setEditing(item); setDeleting(null); setNotice(null); }}>Edit</button>
                      <button type="button" className="button secondary" disabled={busy}
                        onClick={() => { setDeleting(item.id); setEditing(null); setNotice(null); }}>Delete</button>
                    </>
                  )}
                </div>
              </li>
            ))}
          </ul>
          {books && <PageControls page={page} hasNext={page + 1 < result.data.pages}
            label="Admin catalog pages" onChange={setPage} />}
        </>
      )}
    </section>
  );
}

/*
 * Builds a validated form for the selected catalog record.
 * Numeric fields are converted before sending JSON to the server.
 * A blank image URL is sent as null so it can clear an existing image.
 * Category choices come from the server's current category list.
 */
function CatalogForm({ item, book, categories, busy, onSubmit, onDismiss }) {
  function save(event) {
    event.preventDefault();
    const fields = Object.fromEntries(new FormData(event.currentTarget));
    onSubmit(book ? {
      title: fields.title.trim(), author: fields.author.trim(), isbn: fields.isbn.trim(),
      price: Number(fields.price), stockQuantity: Number(fields.stockQuantity),
      categoryId: Number(fields.categoryId), imageUrl: fields.imageUrl.trim() || null,
      description: fields.description.trim(), backImageUrl: fields.backImageUrl.trim(),
      previewImageUrl: fields.previewImageUrl.trim(),
    } : { name: fields.name.trim() });
  }

  return (
    <form className="catalog-form cart-summary" onSubmit={save}>
      <h3>{item.id == null ? "New" : "Edit"} {book ? "book" : "category"}</h3>
      {book ? (
        <div className="form-grid">
          <label>Title<input name="title" defaultValue={item.title} required maxLength={255} /></label>
          <label>Author<input name="author" defaultValue={item.author} required maxLength={160} /></label>
          <label>ISBN<input name="isbn" defaultValue={item.isbn} required maxLength={20} /></label>
          <label>Price<input name="price" type="number" min="0" step=".01" defaultValue={item.price} required /></label>
          <label>Stock<input name="stockQuantity" type="number" min="0" step="1" defaultValue={item.availableStock} required /></label>
          <label>Category<select name="categoryId" defaultValue={item.categoryId ?? ""} required>
            <option value="">Select a category</option>
            {categories.map((category) => <option key={category.id} value={category.id}>{category.name}</option>)}
          </select></label>
          <label>Front cover URL<input name="imageUrl" maxLength={2048} defaultValue={item.imageUrl} /></label>
          <label>Back cover URL<input name="backImageUrl" maxLength={2048} defaultValue={item.backImageUrl} /></label>
          <label>Preview page URL<input name="previewImageUrl" maxLength={2048} defaultValue={item.previewImageUrl} /></label>
          <label className="catalog-description">Description<textarea name="description" rows={8}
            maxLength={6000} defaultValue={item.description} /></label>
        </div>
      ) : <label>Name<input name="name" defaultValue={item.name} required maxLength={120} /></label>}
      {book && categories.length === 0 && <p>At least one category is needed to save a book.</p>}
      <div className="page-actions">
        <button type="submit" className="button" disabled={busy || (book && categories.length === 0)}>Save</button>
        <button type="button" className="button secondary" disabled={busy} onClick={onDismiss}>Cancel</button>
      </div>
    </form>
  );
}
