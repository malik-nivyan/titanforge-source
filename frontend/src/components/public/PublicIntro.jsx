import { useCallback, useEffect, useRef, useState } from "react";
import BrandWordmark from "./BrandWordmark";

const KEY = "tf_intro_seen_v1";
let seenInMemory = false;
function shouldShowIntro() {
  if (
    seenInMemory ||
    window.matchMedia("(prefers-reduced-motion: reduce)").matches
  )
    return false;
  try {
    return sessionStorage.getItem(KEY) !== "1";
  } catch {
    return true;
  }
}

// Homepage only. Never delays deep-linked login or account routes or API loading.
export default function PublicIntro({ children }) {
  const [visible, setVisible] = useState(shouldShowIntro);
  const [leaving, setLeaving] = useState(false);
  const skip = useRef(null);
  const dismiss = useCallback(() => {
    setVisible(false);
    requestAnimationFrame(() =>
      document.getElementById("public-content")?.focus({ preventScroll: true }),
    );
  }, []);
  useEffect(() => {
    seenInMemory = true;
    try {
      sessionStorage.setItem(KEY, "1");
    } catch {
      /* Private storage may be unavailable; memory still prevents repeats. */
    }
    if (!visible) return;
    const previous = document.documentElement.style.overflow;
    document.documentElement.style.overflow = "hidden";
    skip.current?.focus({ preventScroll: true });
    const fade = setTimeout(() => setLeaving(true), 1650);
    const finish = setTimeout(dismiss, 2000);
    const preference = window.matchMedia("(prefers-reduced-motion: reduce)");
    const motionChange = () => {
      if (preference.matches) dismiss();
    };
    const key = (e) => {
      if (e.key === "Escape") dismiss();
      if (e.key === "Tab") {
        e.preventDefault();
        skip.current?.focus();
      }
    };
    preference.addEventListener("change", motionChange);
    document.addEventListener("keydown", key);
    return () => {
      clearTimeout(fade);
      clearTimeout(finish);
      document.documentElement.style.overflow = previous;
      preference.removeEventListener("change", motionChange);
      document.removeEventListener("keydown", key);
    };
  }, [visible, dismiss]);
  return (
    <>
      <div
        inert={visible ? "" : undefined}
        aria-hidden={visible ? true : undefined}
      >
        {children}
      </div>
      {visible && (
        <div
          className={"public-site forge-intro" + (leaving ? " is-leaving" : "")}
          role="dialog"
          aria-modal="true"
          aria-label="Welcome to TitanForge"
        >
          <span className="forge-intro-edition">
            TITANFORGE / THE NEXT CHAPTER
          </span>
          <div className="forge-intro-center">
            <div className="forge-brand forge-intro-wordmark">
              <BrandWordmark tagline={false} />
            </div>
            <p>
              Built beyond <em>limits.</em>
            </p>
            <span className="forge-intro-line" aria-hidden="true" />
          </div>
          <button ref={skip} onClick={dismiss} className="forge-intro-skip">
            Skip intro <span aria-hidden="true">↗</span>
          </button>
        </div>
      )}
    </>
  );
}
