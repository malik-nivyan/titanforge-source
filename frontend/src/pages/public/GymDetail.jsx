import { useEffect, useState } from "react";
import { useParams, Link, useNavigate } from "react-router-dom";
import { QRCodeSVG } from "qrcode.react";
import publicApi from "../../api/publicApi";
import PublicPage from "../../components/public/PublicPage";
import GymMap from "../../components/public/GymMap";
import ForgeIcon from "../../components/public/ForgeIcon";
import { PageState, CardSkeletons } from "../../components/public/PublicStates";
import { useFavorites } from "../../hooks/useFavorites";
import { useMemberAuth } from "../../context/MemberAuthContext";
import { apiErrorMessage } from "../../api/errors";
export default function GymDetail() {
  const { id } = useParams();
  const [gym, setGym] = useState(null),
    [trainers, setTrainers] = useState([]),
    [loading, setLoading] = useState(true),
    [notFound, setNotFound] = useState(false),
    [error, setError] = useState(""),
    [trainerError, setTrainerError] = useState(""),
    [imageFailed, setImageFailed] = useState(false),
    [retry, setRetry] = useState(0),
    [saving, setSaving] = useState(false);
  const { favoriteIds, toggleFavorite, error: favoriteError } = useFavorites();
  const { member } = useMemberAuth();
  const navigate = useNavigate();
  useEffect(() => {
    const controller = new AbortController();
    setLoading(true);
    setNotFound(false);
    setGym(null);
    setError("");
    setTrainerError("");
    setImageFailed(false);
    Promise.allSettled([
      publicApi.get("/gyms/" + id, { signal: controller.signal }),
      publicApi.get("/gyms/" + id + "/trainers", { signal: controller.signal }),
    ]).then(([g, t]) => {
      if (controller.signal.aborted) return;
      if (g.status === "fulfilled") setGym(g.value.data);
      else if (g.reason.response?.status === 404) setNotFound(true);
      else setError(apiErrorMessage(g.reason, "Could not load this gym."));
      if (t.status === "fulfilled") setTrainers(t.value.data);
      else {
        setTrainers([]);
        setTrainerError("Trainer information is temporarily unavailable.");
      }
      setLoading(false);
    });
    return () => controller.abort();
  }, [id, retry]);
  const favorite = async () => {
    if (!member) {
      navigate("/member-login", { state: { from: "/gyms/" + id } });
      return;
    }
    if (saving) return;
    setSaving(true);
    try {
      await toggleFavorite(gym.gymId);
    } finally {
      setSaving(false);
    }
  };
  const back = (
    <Link to="/gyms" className="forge-text-link">
      <span aria-hidden="true">←</span> All gyms
    </Link>
  );
  if (loading)
    return (
      <PublicPage>
        <div className="forge-shell forge-page-content">
          {back}
          <CardSkeletons count={1} label="Loading gym details" />
        </div>
      </PublicPage>
    );
  if (error || notFound || !gym)
    return (
      <PublicPage>
        <div className="forge-shell forge-page-content">
          <PageState
            title={
              notFound
                ? "This gym is not available."
                : "Could not load this gym."
            }
            onRetry={!notFound ? () => setRetry((n) => n + 1) : undefined}
            action={back}
          >
            {error || "Explore the directory to find another training space."}
          </PageState>
        </div>
      </PublicPage>
    );
  const saved = favoriteIds.has(gym.gymId);
  return (
    <PublicPage className="forge-detail">
      <div className="forge-shell forge-page-content">
        {back}
        <section className="forge-detail-hero" aria-labelledby="gym-name">
          {gym.coverImageUrl && !imageFailed ? (
            <img
              src={gym.coverImageUrl}
              alt=""
              fetchpriority="high"
              width="1400"
              height="700"
              onError={() => setImageFailed(true)}
            />
          ) : (
            <div className="forge-detail-image-fallback" aria-hidden="true">
              {gym.name
                ?.split(" ")
                .map((w) => w[0])
                .slice(0, 2)
                .join("")}
            </div>
          )}
          <div className="forge-detail-hero-content">
            <span className="forge-eyebrow">
              <ForgeIcon name="pin" size={16} />
              {gym.city || "PARTNER GYM"}
            </span>
            <h1 id="gym-name">{gym.name}</h1>
            {gym.address && <p>{gym.address}</p>}
          </div>
          <span className="forge-detail-partner">TITANFORGE / PARTNER GYM</span>
        </section>
        <div className="forge-detail-actions">
          <span className="forge-detail-caption">
            YOUR NEXT TRAINING GROUND
          </span>
          <div>
            {gym.phone && (
              <a
                href={"tel:" + gym.phone}
                className="forge-button forge-button-glass"
              >
                Call the gym <ForgeIcon size={16} />
              </a>
            )}
            <button
              className={
                "forge-button forge-button-glass" + (saved ? " is-saved" : "")
              }
              aria-pressed={saved}
              disabled={saving}
              onClick={favorite}
            >
              <ForgeIcon
                name="heart"
                fill={saved ? "currentColor" : "none"}
                size={17}
              />
              {saving ? "Saving…" : saved ? "Saved gym" : "Save gym"}
            </button>
          </div>
        </div>
        {favoriteError && (
          <p className="forge-error" role="alert">
            {favoriteError}
          </p>
        )}
        <div className="forge-detail-layout">
          <div className="forge-detail-information">
            <section className="forge-info-panel">
              <span className="forge-eyebrow">THE SPACE</span>
              <h2>Make yourself at home.</h2>
              <p className="forge-detail-description">
                {gym.description ||
                  "More information will appear here when provided by the gym."}
              </p>
              <dl className="forge-visit-facts">
                <div>
                  <dt>Opening hours</dt>
                  <dd>{gym.timings || "Opening hours not listed."}</dd>
                </div>
                {gym.address && (
                  <div>
                    <dt>Address</dt>
                    <dd>{gym.address}</dd>
                  </div>
                )}
                {gym.phone && (
                  <div>
                    <dt>Gym contact</dt>
                    <dd>
                      <a href={"tel:" + gym.phone}>{gym.phone}</a>
                    </dd>
                  </div>
                )}
              </dl>
            </section>
            <section className="forge-info-panel">
              <span className="forge-eyebrow">
                PEOPLE WHO HELP YOU PROGRESS
              </span>
              <h2>Meet the trainers.</h2>
              {trainerError ? (
                <div className="forge-inline-status" role="status">
                  <p>{trainerError}</p>
                  <button
                    onClick={() => setRetry((n) => n + 1)}
                    className="forge-text-button"
                  >
                    Try again
                  </button>
                </div>
              ) : trainers.length ? (
                <div className="forge-trainer-grid">
                  {trainers.map((t) => (
                    <article className="forge-trainer" key={t.trainerId}>
                      <span className="forge-trainer-avatar" aria-hidden="true">
                        {(t.firstName?.[0] || "") + (t.lastName?.[0] || "")}
                      </span>
                      <div>
                        <h3>
                          {[t.firstName, t.lastName].filter(Boolean).join(" ")}
                        </h3>
                        {t.specialization && <p>{t.specialization}</p>}
                      </div>
                    </article>
                  ))}
                </div>
              ) : (
                <p className="forge-muted">
                  No trainers are listed at this location yet.
                </p>
              )}
            </section>
            <section className="forge-info-panel">
              <span className="forge-eyebrow">FIND YOUR WAY HERE</span>
              <h2>Location.</h2>
              {gym.latitude != null && gym.longitude != null ? (
                <GymMap gyms={[gym]} height={320} />
              ) : (
                <p className="forge-muted">
                  {gym.address ||
                    "Map coordinates have not been provided by this gym."}
                </p>
              )}
            </section>
          </div>
          <aside className="forge-visit-card">
            <span className="forge-eyebrow">THE NEXT MOVE IS YOURS</span>
            <h2>
              Ready for
              <br />
              your next session?
            </h2>
            <p>
              Explore available memberships or check in when you arrive at this
              gym.
            </p>
            <Link to="/plans" className="forge-button forge-button-primary">
              Explore memberships <ForgeIcon size={16} />
            </Link>
            <Link
              to={"/checkin/" + gym.gymId}
              className="forge-button forge-button-glass"
            >
              Check in here <ForgeIcon size={16} />
            </Link>
            <div className="forge-checkin-qr">
              <QRCodeSVG
                value={window.location.origin + "/checkin/" + gym.gymId}
                size={132}
              />
            </div>
            <p className="forge-qr-caption">
              Scan to open this gym's check-in page.
            </p>
          </aside>
        </div>
      </div>
    </PublicPage>
  );
}
