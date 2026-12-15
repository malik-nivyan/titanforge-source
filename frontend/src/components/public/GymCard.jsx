import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import ForgeIcon from "./ForgeIcon";
export default function GymCard({ gym, isFavorite, onToggleFavorite }) {
  const [failed, setFailed] = useState(false);
  const [pending, setPending] = useState(false);
  useEffect(() => setFailed(false), [gym.coverImageUrl]);
  const name = gym.name || "Partner gym";
  const toggle = async () => {
    if (pending) return;
    setPending(true);
    try {
      await onToggleFavorite?.(gym.gymId);
    } finally {
      setPending(false);
    }
  };
  return (
    <article className="gym-card plate forge-gym-card">
      <Link to={"/gyms/" + gym.gymId} className="forge-gym-link">
        <div className="gym-card-photo">
          {gym.coverImageUrl && !failed ? (
            <img
              src={gym.coverImageUrl}
              alt={name}
              loading="lazy"
              decoding="async"
              width="960"
              height="720"
              onError={() => setFailed(true)}
            />
          ) : (
            <div className="forge-image-fallback">
              <span>
                {name
                  .split(" ")
                  .map((w) => w[0])
                  .slice(0, 2)
                  .join("")}
              </span>
              <small>YOUR NEXT TRAINING GROUND</small>
            </div>
          )}
          <span className="forge-gym-tag">
            <span /> PARTNER GYM
          </span>
        </div>
        <div className="forge-gym-body">
          <span className="forge-gym-location">
            <ForgeIcon name="pin" size={14} />
            {gym.city || "Location details available"}
          </span>
          <h3>{name}</h3>
          <div className="forge-gym-bottom">
            <span>Discover this gym</span>
            <span className="forge-card-arrow">
              <ForgeIcon size={18} />
            </span>
          </div>
        </div>
      </Link>
      {onToggleFavorite && (
        <button
          type="button"
          className={
            "gym-card-favorite forge-favorite" +
            (isFavorite ? " is-favorite" : "")
          }
          onClick={toggle}
          disabled={pending}
          aria-pressed={!!isFavorite}
          aria-label={
            isFavorite ? "Remove from favorites" : "Save to favorites"
          }
        >
          <ForgeIcon name="heart" fill={isFavorite ? "currentColor" : "none"} />
        </button>
      )}
    </article>
  );
}
