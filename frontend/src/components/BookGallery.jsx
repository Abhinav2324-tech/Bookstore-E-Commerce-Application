/*
 * Shows a book's front cover, back cover and reading preview in order.
 * Keyboard controls, thumbnails and touch swipes share the same slide index.
 * Existing books can still use a single cover or the title-based fallback.
 * Alternate text identifies the displayed side without duplicating the caption.
 */
import { useRef, useState } from "react";
import { BookCover } from "./BookCard.jsx";

export function BookGallery({ book }) {
  const [active, setActive] = useState(0);
  const [failed, setFailed] = useState([]);
  const touchStart = useRef(null);
  const slides = [
    { label: "Front cover", url: book.imageUrl },
    { label: "Back cover", url: book.backImageUrl },
    { label: "Preview page", url: book.previewImageUrl },
  ].filter((slide) => slide.url);
  const current = slides[active];

  function step(direction) {
    // Wrap from the last asset to the first without leaving the gallery.
    setActive((index) => (index + direction + slides.length) % slides.length);
  }

  function swipe(event) {
    const end = event.changedTouches[0];
    const start = touchStart.current;
    touchStart.current = null;
    if (!start || slides.length < 2) return;
    // Vertical scrolling takes priority over horizontal gestures.
    const horizontal = end.clientX - start.clientX;
    if (Math.abs(horizontal) > 48 && Math.abs(horizontal) > Math.abs(end.clientY - start.clientY)) {
      step(horizontal < 0 ? 1 : -1);
    }
  }

  return (
    <section className="book-gallery" aria-label="Book images" onKeyDown={(event) => {
      if (slides.length > 1 && ["ArrowLeft", "ArrowRight"].includes(event.key)) {
        event.preventDefault();
        step(event.key === "ArrowLeft" ? -1 : 1);
      }
    }}>
      <div className="gallery-stage" onTouchStart={(event) => { touchStart.current = event.touches[0]; }}
        onTouchEnd={swipe} onTouchCancel={() => { touchStart.current = null; }}>
        {current && !failed.includes(current.url) ? (
          <img key={current.url} className="gallery-image" src={current.url}
            alt={current.label + " of " + book.title} referrerPolicy="no-referrer"
            onError={() => setFailed((images) => [...images, current.url])} />
        ) : <BookCover book={{ ...book, imageUrl: null }} />}
        {slides.length > 1 && <>
          <button type="button" className="gallery-arrow previous" aria-label="Previous image" onClick={() => step(-1)}>‹</button>
          <button type="button" className="gallery-arrow next" aria-label="Next image" onClick={() => step(1)}>›</button>
          <span className="gallery-position" aria-hidden="true">{active + 1} / {slides.length}</span>
        </>}
      </div>
      {slides.length > 1 && (
        <div className="gallery-thumbs" aria-label="Choose a book image">
          {slides.map((slide, index) => (
            <button key={slide.label} type="button" aria-pressed={active === index} onClick={() => setActive(index)}>
              {!failed.includes(slide.url) && <img src={slide.url} alt="" referrerPolicy="no-referrer" />}
              <span>{slide.label}</span>
            </button>
          ))}
        </div>
      )}
      {current && <span className="sr-only" role="status">{current.label}, image {active + 1} of {slides.length}</span>}
    </section>
  );
}
