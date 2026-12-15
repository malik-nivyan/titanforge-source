import { useEffect, useRef, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import publicApi from "../../api/publicApi";
import PublicNav from "../../components/public/PublicNav";
import PublicIntro from "../../components/public/PublicIntro";
import HeroBackground from "../../components/public/HeroBackground";
import GymCard from "../../components/public/GymCard";
import Footer from "../../components/public/Footer";
import ForgeIcon from "../../components/public/ForgeIcon";
import { useFavorites } from "../../hooks/useFavorites";
import { useMemberAuth } from "../../context/MemberAuthContext";
import { apiErrorMessage } from "../../api/errors";
const VALUES = [
  {
    icon: "pin",
    title: "Find your training ground.",
    text: "Explore real partner gyms. Find the space that fits the way you move.",
  },
  {
    icon: "bolt",
    title: "Make every session count.",
    text: "Discover membership options and check in when you arrive.",
  },
  {
    icon: "heart",
    title: "Keep your favourites close.",
    text: "Save the gyms you love and build your own training shortlist.",
  },
];
export default function Home() {
  const [gyms, setGyms] = useState([]),
    [plans, setPlans] = useState([]),
    [loading, setLoading] = useState(true),
    [error, setError] = useState(""),
    [planError, setPlanError] = useState(""),
    [city, setCity] = useState(""),
    [retry, setRetry] = useState(0);
  const scope = useRef(null),
    navigate = useNavigate();
  const { favoriteIds, toggleFavorite, error: favoriteError } = useFavorites();
  const { member } = useMemberAuth();
  useEffect(() => {
    const controller = new AbortController();
    setLoading(true);
    setError("");
    setPlanError("");
    publicApi
      .get("/gyms", { signal: controller.signal })
      .then((r) => {
        if (!controller.signal.aborted) setGyms(r.data);
      })
      .catch((e) => {
        if (!controller.signal.aborted)
          setError(apiErrorMessage(e, "Could not load partner gyms."));
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
    publicApi
      .get("/plans", { signal: controller.signal })
      .then((r) => {
        if (!controller.signal.aborted) setPlans(r.data);
      })
      .catch(() => {
        if (!controller.signal.aborted)
          setPlanError("Membership plans are temporarily unavailable.");
      });
    return () => controller.abort();
  }, [retry]);
  useEffect(() => {
    if (
      !("IntersectionObserver" in window) ||
      window.matchMedia("(prefers-reduced-motion: reduce)").matches
    )
      return;
    const observer = new IntersectionObserver(
      (entries) =>
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.dataset.reveal = "visible";
            observer.unobserve(entry.target);
          }
        }),
      { threshold: 0.08 },
    );
    scope.current?.querySelectorAll(".forge-reveal").forEach((el) => {
      if (el.getBoundingClientRect().top > window.innerHeight)
        el.dataset.reveal = "pending";
      observer.observe(el);
    });
    return () => observer.disconnect();
  }, [loading, plans.length]);
  const cities = [...new Set(gyms.map((g) => g.city).filter(Boolean))];
  const search = (e) => {
    e.preventDefault();
    navigate(
      city.trim() ? "/gyms?city=" + encodeURIComponent(city.trim()) : "/gyms",
    );
  };
  const favorite = (id) => {
    if (!member) {
      navigate("/member-login", { state: { from: "/" } });
      return;
    }
    return toggleFavorite(id);
  };
  return (
    <PublicIntro>
      <div className="public-site forge-home" ref={scope}>
        <PublicNav />
        <main id="public-content" tabIndex={-1}>
          <section className="forge-hero" aria-labelledby="forge-headline">
            <HeroBackground />
            <div className="forge-shell forge-hero-content">
              <div className="forge-eyebrow">
                <span className="forge-live-dot" /> MORE THAN A PLACE TO TRAIN
              </div>
              <h1 id="forge-headline">
                UNLEASH YOUR
                <br />
                <span className="forge-editorial-accent">Inner Titan.</span>
              </h1>
              <p>
                Discover exceptional gyms. Transform your training.
                <br className="forge-desktop-break" /> Build your legacy.
              </p>
              <div className="forge-hero-actions">
                <Link to="/gyms" className="forge-button forge-button-primary">
                  Find your forge <ForgeIcon />
                </Link>
                <Link to="/plans" className="forge-button forge-button-glass">
                  Explore memberships <ForgeIcon />
                </Link>
              </div>
              <div className="forge-hero-proof">
                <span>
                  <ForgeIcon name="check" size={15} /> Real gyms. Real
                  possibilities.
                </span>
                <span className="forge-hero-proof-detail">
                  YOUR NEXT CHAPTER STARTS HERE
                </span>
              </div>
            </div>
            <div className="forge-hero-side" aria-hidden="true">
              <span>01 / THE BEGINNING</span>
              <span className="forge-line" />
              <span>TRAIN WITH INTENT</span>
            </div>
            <div className="forge-hero-bottom forge-shell">
              <span>DESIGNED FOR THE WAY YOU MOVE</span>
              <a href="#discover">
                DISCOVER MORE <span>↓</span>
              </a>
            </div>
          </section>
          <section
            className="forge-discovery forge-shell forge-reveal"
            id="discover"
            aria-labelledby="discovery-heading"
          >
            <div>
              <span className="forge-eyebrow">YOUR CITY. YOUR PACE.</span>
              <h2 id="discovery-heading">
                Your next great session
                <br />
                is closer than you think.
              </h2>
            </div>
            <form className="forge-search" onSubmit={search}>
              <label htmlFor="forge-city">Where do you want to train?</label>
              <div>
                <ForgeIcon name="pin" />
                <input
                  id="forge-city"
                  list="forge-cities"
                  value={city}
                  onChange={(e) => setCity(e.target.value)}
                  placeholder="Enter your city"
                  autoComplete="off"
                />
                <button
                  className="forge-button forge-button-primary"
                  type="submit"
                >
                  <span>Find gyms</span>
                  <ForgeIcon />
                </button>
              </div>
              <datalist id="forge-cities">
                {cities.map((c) => (
                  <option key={c} value={c} />
                ))}
              </datalist>
              <p>
                {loading
                  ? "Discovering your training options…"
                  : gyms.length
                    ? gyms.length +
                      " partner " +
                      (gyms.length === 1 ? "gym" : "gyms") +
                      " across " +
                      cities.length +
                      " " +
                      (cities.length === 1 ? "city" : "cities")
                    : "Explore the partner gym directory."}
              </p>
            </form>
          </section>
          <section
            className="forge-shell forge-section forge-reveal"
            aria-labelledby="featured-heading"
          >
            <div className="forge-section-heading">
              <div>
                <span className="forge-eyebrow">FIND YOUR FORGE</span>
                <h2 id="featured-heading">
                  Exceptional spaces.
                  <br />
                  <span>Extraordinary potential.</span>
                </h2>
              </div>
              <Link to="/gyms" className="forge-text-link">
                Explore all gyms <ForgeIcon />
              </Link>
            </div>
            {(error || favoriteError) && (
              <div role="alert" className="forge-error">
                {error || favoriteError}{" "}
                {error && (
                  <button onClick={() => setRetry((n) => n + 1)}>
                    Try again
                  </button>
                )}
              </div>
            )}
            <div className="forge-gym-grid">
              {loading
                ? [0, 1, 2].map((n) => (
                    <div
                      key={n}
                      className="forge-skeleton"
                      role="status"
                      aria-label="Loading gym"
                    >
                      <div />
                      <span />
                      <span />
                    </div>
                  ))
                : gyms
                    .slice(0, 6)
                    .map((g) => (
                      <GymCard
                        key={g.gymId}
                        gym={g}
                        isFavorite={favoriteIds.has(g.gymId)}
                        onToggleFavorite={favorite}
                      />
                    ))}
            </div>
            {!loading && !error && !gyms.length && (
              <div className="forge-empty">
                The next chapter is taking shape. Partner gyms will appear here
                when available.
                <Link to="/gyms" className="forge-text-link">
                  Explore the directory <ForgeIcon />
                </Link>
              </div>
            )}
          </section>
          <section className="forge-values-band">
            <div className="forge-shell forge-section forge-reveal">
              <div className="forge-section-heading">
                <div>
                  <span className="forge-eyebrow">BUILT AROUND YOU</span>
                  <h2>
                    Less friction.
                    <br />
                    <span>More forward motion.</span>
                  </h2>
                </div>
                <p>
                  Your ambition is personal.
                  <br />
                  Your training should be too.
                </p>
              </div>
              <div className="forge-values-grid">
                {VALUES.map((v, i) => (
                  <article key={v.title}>
                    <div className="forge-value-top">
                      <ForgeIcon name={v.icon} size={26} />
                      <span>0{i + 1}</span>
                    </div>
                    <h3>{v.title}</h3>
                    <p>{v.text}</p>
                  </article>
                ))}
              </div>
            </div>
          </section>
          <section
            className="forge-shell forge-section forge-reveal"
            aria-labelledby="plans-heading"
          >
            <div className="forge-section-heading">
              <div>
                <span className="forge-eyebrow">
                  INVEST IN YOUR NEXT CHAPTER
                </span>
                <h2 id="plans-heading">
                  Commit to yourself.
                  <br />
                  <span>Find your membership.</span>
                </h2>
              </div>
              <Link to="/plans" className="forge-text-link">
                Compare plans <ForgeIcon />
              </Link>
            </div>
            {planError ? (
              <p className="forge-error" role="status">
                {planError} <Link to="/plans">View membership page</Link>
              </p>
            ) : plans.length ? (
              <div className="forge-plan-grid">
                {plans.slice(0, 3).map((p, i) => (
                  <article
                    className={
                      "forge-plan-preview" + (i === 0 ? " is-highlighted" : "")
                    }
                    key={p.planId}
                  >
                    <span className="forge-plan-index">
                      MEMBERSHIP / 0{i + 1}
                    </span>
                    <h3>{p.name}</h3>
                    <div className="forge-price">
                      <span>PKR</span> {Number(p.monthlyFee).toLocaleString()}
                      <small>/ month</small>
                    </div>
                    <p>{p.description}</p>
                    <div className="forge-plan-feature">
                      <ForgeIcon name="check" size={17} />{" "}
                      {p.checkinsPerMonth
                        ? p.checkinsPerMonth + " check-ins per month"
                        : "Unlimited check-ins"}
                    </div>
                    <Link
                      to="/plans"
                      className="forge-button forge-button-glass"
                    >
                      Explore this plan <ForgeIcon size={17} />
                    </Link>
                  </article>
                ))}
              </div>
            ) : (
              <div className="forge-empty">
                Your membership options will appear here when available.
                <Link to="/plans" className="forge-text-link">
                  Explore memberships <ForgeIcon />
                </Link>
              </div>
            )}
          </section>
          <section className="forge-final-cta forge-reveal">
            <div className="forge-shell">
              <span className="forge-eyebrow">THE NEXT MOVE IS YOURS</span>
              <h2>
                DON'T JUST SHOW UP.
                <br />
                <span>SHOW WHAT YOU'RE MADE OF.</span>
              </h2>
              <Link
                to={member ? "/gyms" : "/signup"}
                className="forge-button forge-button-primary"
              >
                {member ? "Find your next session" : "Start your next chapter"}{" "}
                <ForgeIcon />
              </Link>
            </div>
            <span className="forge-cta-watermark" aria-hidden="true">
              TITAN
            </span>
          </section>
        </main>
        <Footer />
      </div>
    </PublicIntro>
  );
}
