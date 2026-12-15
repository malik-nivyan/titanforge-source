import { useEffect, useRef, useState } from "react";
import { useParams, Link } from "react-router-dom";
import publicApi from "../../api/publicApi";
import memberApi from "../../api/memberApi";
import { useMemberAuth } from "../../context/MemberAuthContext";
import { apiErrorMessage } from "../../api/errors";
import PublicPage from "../../components/public/PublicPage";

export default function CheckIn() {
  const { gymId } = useParams();
  const attempt = useRef(null);
  const { member } = useMemberAuth();
  const [gym, setGym] = useState(null);
  const [loading, setLoading] = useState(true);
  const [result, setResult] = useState(null);
  const [error, setError] = useState("");
  const [checkingIn, setCheckingIn] = useState(false);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setGym(null);
    attempt.current = null;
    setResult(null);
    setError("");
    publicApi
      .get(`/gyms/${gymId}`)
      .then((res) => {
        if (active) setGym(res.data);
      })
      .catch((failure) => {
        if (active)
          setError(apiErrorMessage(failure, "Could not load this gym."));
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [gymId]);

  const handleCheckIn = async () => {
    if(checkingIn || result) return;
    setError("");
    setCheckingIn(true);
    try {
      attempt.current ||= crypto.randomUUID();
      const res = await memberApi.post("/checkins", { gymId: Number(gymId) }, { headers: { "Idempotency-Key": attempt.current } });
      setResult(res.data);
    } catch (err) {
      setError(apiErrorMessage(err, "Could not check in right now."));
    } finally {
      setCheckingIn(false);
    }
  };

  return (
    <PublicPage className="forge-checkin-page">
      <div className="public-section" style={{ maxWidth: 460 }}>
        <div className="auth-card plate" style={{ textAlign: "center" }}>
          {loading ? (
            <div className="loader">Loading gym…</div>
          ) : !gym ? (
            <div className="empty-state">
              {error || "Couldn't find that gym."}
            </div>
          ) : result ? (
            <>
              <div className="checkin-success-icon">✓</div>
              <h1 className="panel-title" style={{ fontSize: 22 }}>
                Checked in at {result.gymName}!
              </h1>
              <p className="panel-desc" style={{ marginTop: 6 }}>
                {result.checkinsPerMonth != null
                  ? `${result.checkinsUsedThisMonth} of ${result.checkinsPerMonth} check-ins used this month`
                  : "Unlimited check-ins on your plan"}
              </p>
              <Link
                to="/account"
                className="pub-btn pub-btn-primary"
                style={{ marginTop: 20 }}
              >
                Go to My Account
              </Link>
            </>
          ) : (
            <>
              <div className="public-eyebrow-sm">Check In</div>
              <h1 className="panel-title" style={{ fontSize: 22 }}>
                {gym.name}
              </h1>
              <p className="panel-desc" style={{ marginBottom: 24 }}>
                {gym.city}
              </p>

              {error && (
                <div
                  className="alert alert-error"
                  style={{ textAlign: "left", marginBottom: 16 }}
                >
                  {error}
                </div>
              )}

              {member ? (
                <button
                  className="pub-btn pub-btn-primary"
                  onClick={handleCheckIn}
                  disabled={checkingIn}
                  style={{ width: "100%" }}
                >
                  {checkingIn ? "Checking in…" : `Confirm Check-In`}
                </button>
              ) : (
                <>
                  <p className="forge-muted" style={{ marginBottom: 16 }}>
                    Log in to check in here.
                  </p>
                  <div className="forge-checkin-auth-actions">
                    <Link
                      to="/member-login"
                      state={{ from: `/checkin/${gymId}` }}
                      className="pub-btn pub-btn-outline"
                      style={{ flex: 1 }}
                    >
                      Log In
                    </Link>
                    <Link
                      to="/signup"
                      className="pub-btn pub-btn-primary"
                      style={{ flex: 1 }}
                    >
                      Sign Up
                    </Link>
                  </div>
                </>
              )}
            </>
          )}
        </div>
      </div>
    </PublicPage>
  );
}
