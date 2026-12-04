/*
 * Loads data for a storefront view and tracks the request state.
 * A changed query starts a fresh request after React commits the UI.
 * Cleanup prevents an older request from replacing a newer result.
 * Errors are available to the page for an accessible status message.
 */
import { useEffect, useState } from "react";

export function useCatalog(request) {
  const [result, setResult] = useState(null);

  useEffect(() => {
    let current = true;
    // Apply a result only while the request belongs to the active view.
    request().then(
      (data) => { if (current) setResult({ request, data }); },
      (error) => { if (current) setResult({ request, error }); },
    );
    return () => { current = false; };
  }, [request]);

  // Treat data from the previous view as pending until the current request resolves.
  return result?.request === request ? result : { loading: true };
}
