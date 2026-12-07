/*
 * Manages saved delivery addresses and confirms the customer's live cart.
 * Address changes use the authenticated customer endpoints.
 * Order placement submits a saved address to the backend checkout endpoint.
 * Final prices and stock are confirmed by the order response, not the browser.
 */
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { customerCart } from "../api/bookstoreApi.js";
import { createAddress, deleteAddress, listAddresses, setDefaultAddress, updateAddress } from "../api/customer.js";
import { placeOrder } from "../api/orders.js";
import { useAuth } from "../components/AuthProvider.jsx";
import { useCart } from "../components/CartProvider.jsx";
import { formatPrice } from "../components/BookCard.jsx";

const blankAddress = {
  label: "Home", recipientName: "", phoneNumber: "", addressLine1: "", addressLine2: "",
  city: "", stateOrRegion: "", postalCode: "", country: "", deliveryInstructions: "", isDefault: false,
};

export function CheckoutPage() {
  const { token } = useAuth();
  const cartState = useCart();
  const navigate = useNavigate();
  const [addresses, setAddresses] = useState([]);
  const [cart, setCart] = useState(null);
  const [selectedId, setSelectedId] = useState("");
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(blankAddress);
  const [showForm, setShowForm] = useState(false);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  async function refresh() {
    // Fetch server-owned cart totals and saved destinations for this account.
    const [saved, currentCart] = await Promise.all([
      listAddresses(token), customerCart.read(token),
    ]);
    setAddresses(saved);
    setCart(currentCart);
    setSelectedId((current) => saved.some((address) => String(address.id) === current)
      ? current : String(saved.find((address) => address.isDefault)?.id ?? saved[0]?.id ?? ""));
  }

  useEffect(() => {
    let active = true;
    Promise.all([listAddresses(token), customerCart.read(token)])
      .then(([saved, currentCart]) => {
        if (!active) return;
        setAddresses(saved); setCart(currentCart);
        setSelectedId(String(saved.find((address) => address.isDefault)?.id ?? saved[0]?.id ?? ""));
      })
      .catch((failure) => { if (active) setError(failure.message); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [token]);

  function startEdit(address) {
    // Reuse the address form for edits while preserving optional blank fields.
    setEditingId(address.id);
    setForm({ ...blankAddress, ...address });
    setShowForm(true);
    setError("");
  }

  async function saveAddress(event) {
    event.preventDefault(); setBusy(true); setError("");
    try {
      const saved = editingId
        ? await updateAddress(token, editingId, form)
        : await createAddress(token, form);
      await refresh();
      setSelectedId(String(saved.id));
      setShowForm(false); setEditingId(null); setForm(blankAddress);
    } catch (failure) { setError(failure.message); }
    finally { setBusy(false); }
  }

  async function chooseDefault(id) {
    setBusy(true); setError("");
    try { await setDefaultAddress(token, id); await refresh(); setSelectedId(String(id)); }
    catch (failure) { setError(failure.message); }
    finally { setBusy(false); }
  }

  async function removeAddress(id) {
    setBusy(true); setError("");
    try { await deleteAddress(token, id); await refresh(); }
    catch (failure) { setError(failure.message); }
    finally { setBusy(false); }
  }

  async function checkout() {
    if (!selectedId) { setError("Add or select a shipping address to continue."); return; }
    setBusy(true); setError("");
    try {
      const order = await placeOrder(token, Number(selectedId));
      cartState.retry?.();
      navigate("/order-confirmation", { replace: true, state: { order } });
    } catch (failure) { setError(failure.message); await refresh().catch(() => {}); }
    finally { setBusy(false); }
  }

  return (
    <section className="catalog checkout-page">
      <h1>Checkout</h1>
      {error && <p className="form-error" role="alert">{error}</p>}
      {loading ? <p role="status">Loading checkout…</p> : (
        <div className="checkout-grid">
          <div>
            <div className="section-heading"><h2>Delivery address</h2>
              <button type="button" className="button secondary" onClick={() => {
                setEditingId(null); setForm(blankAddress); setShowForm(!showForm); setError("");
              }}>{showForm ? "Close form" : "Add address"}</button>
            </div>
            {addresses.length === 0 && !showForm && <p className="status">Add a delivery address to continue.</p>}
            <ul className="address-list">
              {addresses.map((address) => (
                <li className={`address-card${String(address.id) === selectedId ? " selected" : ""}`} key={address.id}>
                  <label className="address-choice">
                    <input type="radio" name="shipping-address" value={address.id}
                      checked={String(address.id) === selectedId} onChange={() => setSelectedId(String(address.id))} />
                    <span><strong>{address.label}</strong>{address.isDefault && <em>Default</em>}</span>
                  </label>
                  <p>{address.recipientName} · {address.phoneNumber}<br />
                    {address.addressLine1}{address.addressLine2 ? `, ${address.addressLine2}` : ""}<br />
                    {address.city}, {address.stateOrRegion} {address.postalCode}<br />{address.country}</p>
                  <div className="address-actions">
                    <button className="button secondary" type="button" onClick={() => startEdit(address)}>Edit</button>
                    {!address.isDefault && <button className="button secondary" type="button" disabled={busy}
                      onClick={() => chooseDefault(address.id)}>Set default</button>}
                    <button className="button secondary" type="button" disabled={busy}
                      onClick={() => removeAddress(address.id)}>Remove</button>
                  </div>
                </li>
              ))}
            </ul>
            {showForm && (
              <form className="address-form" onSubmit={saveAddress}>
                <h3>{editingId ? "Edit address" : "New address"}</h3>
                <div className="address-fields">
                  <label>Label<input required maxLength={60} value={form.label} onChange={(e) => setForm({ ...form, label: e.target.value })} /></label>
                  <label>Recipient name<input required maxLength={100} autoComplete="name" value={form.recipientName} onChange={(e) => setForm({ ...form, recipientName: e.target.value })} /></label>
                  <label>Phone<input required maxLength={20} type="tel" autoComplete="tel" pattern="[+0-9() .-]{7,20}" value={form.phoneNumber} onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })} /></label>
                  <label>Address line 1<input required maxLength={200} autoComplete="address-line1" value={form.addressLine1} onChange={(e) => setForm({ ...form, addressLine1: e.target.value })} /></label>
                  <label>Address line 2<input maxLength={200} autoComplete="address-line2" value={form.addressLine2 ?? ""} onChange={(e) => setForm({ ...form, addressLine2: e.target.value })} /></label>
                  <label>City<input required maxLength={100} autoComplete="address-level2" value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} /></label>
                  <label>State or region<input required maxLength={100} autoComplete="address-level1" value={form.stateOrRegion} onChange={(e) => setForm({ ...form, stateOrRegion: e.target.value })} /></label>
                  <label>Postal code<input required maxLength={20} autoComplete="postal-code" value={form.postalCode} onChange={(e) => setForm({ ...form, postalCode: e.target.value })} /></label>
                  <label>Country<input required maxLength={100} autoComplete="country-name" value={form.country} onChange={(e) => setForm({ ...form, country: e.target.value })} /></label>
                  <label className="address-wide">Delivery instructions<textarea maxLength={300} value={form.deliveryInstructions ?? ""} onChange={(e) => setForm({ ...form, deliveryInstructions: e.target.value })} /></label>
                  <label className="check-label"><input type="checkbox" checked={Boolean(form.isDefault)}
                    disabled={Boolean(editingId && addresses.find((address) => address.id === editingId)?.isDefault)}
                    onChange={(e) => setForm({ ...form, isDefault: e.target.checked })} /> Make this my default address</label>
                </div>
                <button className="button" disabled={busy}>{busy ? "Saving…" : "Save address"}</button>
              </form>
            )}
          </div>
          <aside className="checkout-summary">
            <h2>Order summary</h2>
            {!cart || cart.items.length === 0 ? (
              <p>{cartState.demo && cartState.items.length > 0
                ? "Your current cart uses sample books and is not connected to live checkout yet. Checkout requires items in your signed-in backend cart."
                : "Your live cart is empty. Add books before checkout."}</p>
            ) : (
              <>
                <ul className="summary-lines">
                  {cart.items.map((item) => <li key={item.productId}><span>{item.title} × {item.quantity}</span><strong>{formatPrice(Number(item.unitPrice) * item.quantity)}</strong></li>)}
                </ul>
                <p className="summary-total"><span>{cart.itemCount} items</span><strong>{formatPrice(Number(cart.total))}</strong></p>
                <button type="button" className="button" disabled={busy || !selectedId} onClick={checkout}>
                  {busy ? "Placing order…" : "Place order"}
                </button>
              </>
            )}
          </aside>
        </div>
      )}
    </section>
  );
}
