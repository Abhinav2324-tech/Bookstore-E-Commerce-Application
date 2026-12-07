/*
 * Calculates and updates the cart shown in the fixture-backed React demo.
 * A single line holds the quantity for each sample book.
 * Stock limits come from the same fixtures the storefront shows.
 * Functions return new arrays so React can render changes predictably.
 */
export function changeLine(items, book, quantity) {
  // Validate a whole positive quantity before changing the current cart.
  if (!Number.isSafeInteger(quantity) || quantity < 1) {
    throw new Error("Enter a positive whole quantity.");
  }
  if (quantity > book.availableStock) {
    throw new Error(`Only ${book.availableStock} copies are available.`);
  }

  const line = {
    id: book.id,
    title: book.title,
    price: book.price,
    availableStock: book.availableStock,
    quantity,
  };
  // Update in place by book ID while keeping every other row intact.
  if (items.some((item) => item.id === book.id)) {
    return items.map((item) => item.id === book.id ? line : item);
  }
  return [...items, line];
}

export function cartSummary(items) {
  // Add prices in minor currency units to avoid floating-point surprises.
  const minorTotal = items.reduce((sum, item) => sum + Math.round(item.price * 100) * item.quantity, 0);
  const count = items.reduce((sum, item) => sum + item.quantity, 0);
  return { count, total: minorTotal / 100 };
}
