/*
 * Provides the storefront's catalog operations through one module.
 * These original sample books let the screens work during API development.
 * The asynchronous functions match the shape a remote adapter will need.
 * The React pages can keep their loading and error states when the source changes.
 */
const books = [
  { id: "ink-and-tide", title: "Ink and Tide", author: "Maya Sen", category: "Fiction", price: 549, availableStock: 8, theme: "tide",
    description: "Letters from a coastal town lead a young archivist into the mystery of a missing lighthouse keeper." },
  { id: "the-field-notes", title: "The Field Notes", author: "Aarav Bose", category: "Nature", price: 429, availableStock: 5, theme: "field",
    description: "A beginner’s journal for noticing the birds, trees, and quiet details on an everyday walk." },
  { id: "the-late-train", title: "The Late Train", author: "Nila Varma", category: "Mystery", price: 479, availableStock: 6, theme: "train",
    description: "A forgotten suitcase sends a station clerk searching for a passenger who was never on the manifest." },
  { id: "making-room", title: "Making Room", author: "Leena Das", category: "Design", price: 599, availableStock: 4, theme: "room",
    description: "Practical ways to arrange a home around the things and routines that matter most." },
  { id: "a-map-of-rain", title: "A Map of Rain", author: "Maya Sen", category: "Fiction", price: 499, availableStock: 3, theme: "rain",
    description: "Two siblings follow a hand-drawn map through the city where their mother grew up." },
  { id: "quiet-orbits", title: "Quiet Orbits", author: "Dev Raman", category: "Science", price: 649, availableStock: 2, theme: "orbit",
    description: "An illustrated introduction to the paths of planets, moons, and the machines sent to study them." },
];

export async function listBooks({ query = "", category = "" } = {}) {
  // Treat empty search text and an empty category as unfiltered choices.
  const term = query.trim().toLowerCase();
  return books.filter((book) => {
    // Combine title and author matching with an optional exact category match.
    const matchesText = [book.title, book.author].some((field) => field.toLowerCase().includes(term));
    return matchesText && (!category || book.category === category);
  });
}

export async function listCategories() {
  // Return a stable alphabetical list without duplicate categories.
  return [...new Set(books.map((book) => book.category))].sort();
}

export async function getBook(id) {
  // An unknown ID returns null so the book page can show a clear missing state.
  return books.find((book) => book.id === id) ?? null;
}
