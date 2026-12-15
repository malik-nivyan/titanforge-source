import { useEffect, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import publicApi from "../../api/publicApi";
import GymCard from "../../components/public/GymCard";
import GymMap from "../../components/public/GymMap";
import PublicPage from "../../components/public/PublicPage";
import ForgeIcon from "../../components/public/ForgeIcon";
import { PageState, CardSkeletons } from "../../components/public/PublicStates";
import { useFavorites } from "../../hooks/useFavorites";
import { useMemberAuth } from "../../context/MemberAuthContext";
import { apiErrorMessage } from "../../api/errors";
export default function GymDirectory() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [gyms, setGyms] = useState([]),
    [cities, setCities] = useState([]),
    [loading, setLoading] = useState(true),
    [error, setError] = useState(""),
    [query, setQuery] = useState(searchParams.get("q") || ""),
    [city, setCity] = useState(searchParams.get("city") || ""),
    [retry, setRetry] = useState(0),
    [showMap, setShowMap] = useState(false);
  const { favoriteIds, toggleFavorite, error: favoriteError } = useFavorites();
  const { member } = useMemberAuth();
  const navigate = useNavigate();
  useEffect(() => {
    const controller = new AbortController();
    publicApi
      .get("/gyms", { signal: controller.signal })
      .then((r) => {
        if (!controller.signal.aborted)
          setCities(
            [...new Set(r.data.map((g) => g.city).filter(Boolean))].sort(
              (a, b) => a.localeCompare(b),
            ),
          );
      })
      .catch(() => {});
    return () => controller.abort();
  }, []);
  useEffect(() => {
    const controller = new AbortController();
    const selectedCity = searchParams.get("city") || "",
      q = searchParams.get("q") || "";
    setQuery(q);
    setCity(selectedCity);
    setLoading(true);
    setError("");
    // The existing API prioritizes city. Name refinement within a city is local.
    publicApi
      .get("/gyms/search", {
        params: selectedCity ? { city: selectedCity } : q ? { q } : {},
        signal: controller.signal,
      })
      .then((r) => {
        if (!controller.signal.aborted)
          setGyms(
            selectedCity && q
              ? r.data.filter((g) =>
                  (g.name || "")
                    .toLocaleLowerCase()
                    .includes(q.toLocaleLowerCase()),
                )
              : r.data,
          );
      })
      .catch((e) => {
        if (!controller.signal.aborted)
          setError(apiErrorMessage(e, "Could not load the gym directory."));
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
    return () => controller.abort();
  }, [searchParams, retry]);
  const submit = (e) => {
    e.preventDefault();
    setSearchParams({
      ...(query.trim() ? { q: query.trim() } : {}),
      ...(city ? { city } : {}),
    });
  };
  const clear = () => {
    setQuery("");
    setCity("");
    setSearchParams({});
  };
  const favorite = (id) => {
    if (!member) {
      navigate("/member-login", {
        state: {
          from:
            "/gyms" + (searchParams.size ? "?" + searchParams.toString() : ""),
        },
      });
      return;
    }
    return toggleFavorite(id);
  };
  return (
    <PublicPage className="forge-directory">
      <div className="forge-shell forge-page-content">
        <header className="forge-page-heading">
          <span className="forge-eyebrow">FIND YOUR FORGE</span>
          <h1>
            A space for
            <br />
            <span>your next chapter.</span>
          </h1>
          <p>Find a gym that fits your city, your routine and your ambition.</p>
        </header>
        <form className="forge-directory-search" onSubmit={submit}>
          <div className="forge-filter-field">
            <label htmlFor="directory-name">Gym name</label>
            <div className="forge-input-wrap">
              <ForgeIcon name="arrow" size={18} />
              <input
                id="directory-name"
                type="search"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Search by gym name"
              />
            </div>
          </div>
          <div className="forge-filter-field">
            <label htmlFor="directory-city">City</label>
            <select
              id="directory-city"
              value={city}
              onChange={(e) => setCity(e.target.value)}
            >
              <option value="">All cities</option>
              {city && !cities.includes(city) && (
                <option value={city}>{city}</option>
              )}
              {cities.map((c) => (
                <option key={c} value={c}>
                  {c}
                </option>
              ))}
            </select>
          </div>
          <button type="submit" className="forge-button forge-button-primary">
            Find gyms <ForgeIcon size={18} />
          </button>
        </form>
        <div className="forge-results-toolbar">
          <p role="status" aria-live="polite">
            {loading
              ? "Finding your training options…"
              : error
                ? "Directory unavailable"
                : gyms.length +
                  " " +
                  (gyms.length === 1 ? "gym" : "gyms") +
                  " found"}
            {!loading && !error && searchParams.get("city")
              ? " in " + searchParams.get("city")
              : ""}
          </p>
          <div>
            {(searchParams.get("q") || searchParams.get("city")) && (
              <button className="forge-filter-reset" onClick={clear}>
                Clear filters
              </button>
            )}
            <button
              className="forge-map-toggle"
              aria-expanded={showMap}
              aria-controls="directory-map"
              onClick={() => setShowMap(!showMap)}
            >
              <ForgeIcon name="pin" size={16} />
              {showMap ? "Hide map" : "Explore map"}
            </button>
          </div>
        </div>
        {favoriteError && (
          <p className="forge-error" role="alert">
            {favoriteError}
          </p>
        )}
        {loading ? (
          <CardSkeletons count={6} />
        ) : error ? (
          <PageState
            title="Let's reconnect."
            onRetry={() => setRetry((n) => n + 1)}
          >
            {error}
          </PageState>
        ) : !gyms.length ? (
          <PageState
            title="No gyms match just yet."
            action={
              <button
                className="forge-button forge-button-glass"
                onClick={clear}
              >
                Clear filters
              </button>
            }
          >
            Try another gym name or city to find your next training ground.
          </PageState>
        ) : (
          <>
            {showMap && (
              <section
                id="directory-map"
                className="forge-directory-map"
                aria-label="Gym locations"
              >
                <GymMap gyms={gyms} height={340} />
              </section>
            )}
            <div className="forge-gym-grid">
              {gyms.map((g) => (
                <GymCard
                  key={g.gymId}
                  gym={g}
                  isFavorite={favoriteIds.has(g.gymId)}
                  onToggleFavorite={favorite}
                />
              ))}
            </div>
          </>
        )}
      </div>
    </PublicPage>
  );
}
