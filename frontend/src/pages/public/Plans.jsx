import { useEffect, useState } from "react";
import { useNavigate, Link, useSearchParams } from "react-router-dom";
import publicApi from "../../api/publicApi";
import memberApi from "../../api/memberApi";
import { useMemberAuth } from "../../context/MemberAuthContext";
import PublicPage from "../../components/public/PublicPage";
import ForgeIcon from "../../components/public/ForgeIcon";
import { PageState, CardSkeletons } from "../../components/public/PublicStates";
import { apiErrorMessage } from "../../api/errors";
export default function Plans() {
  const [search] = useSearchParams();
  const renewing = search.get("renew") === "1";
  const [workflowReady,setWorkflowReady] = useState(false);
  const [plans, setPlans] = useState([]),
    [loading, setLoading] = useState(true),
    [subscribingId, setSubscribingId] = useState(null),
    [error, setError] = useState(""),
    [loadError, setLoadError] = useState(""),
    [retry, setRetry] = useState(0);
  const [businessReady, setBusinessReady] = useState(false);
  const { member } = useMemberAuth();
  const navigate = useNavigate();
  useEffect(() => {
    const controller = new AbortController();
    setLoading(true);
    setLoadError("");
    publicApi
      .get("/plans", { signal: controller.signal })
      .then((r) => {
        if (!controller.signal.aborted) {setPlans(r.data);setWorkflowReady(r.headers["x-titanforge-workflow"] === "4C");setBusinessReady(r.headers["x-titanforge-business"] === "4A");}
      })
      .catch((e) => {
        if (!controller.signal.aborted)
          setLoadError(apiErrorMessage(e, "Could not load membership plans."));
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
    return () => controller.abort();
  }, [retry]);
  const subscribe = async (planId) => {
    if (!member) {
      navigate("/signup");
      return;
    }
    if (subscribingId !== null) return;
    if (!businessReady) {setError("Membership requests are temporarily unavailable. Please contact the gym.");return;}
    if(renewing && !workflowReady){setError("The renewal workflow is updating. Please refresh shortly.");return;}
    setError("");
    setSubscribingId(planId);
    try {
      await memberApi.post(renewing ? "/subscriptions/renew" : "/subscriptions/subscribe", { planId });
      navigate("/account");
    } catch (e) {
      setError(apiErrorMessage(e, "Could not subscribe right now. Try again."));
    } finally {
      setSubscribingId(null);
    }
  };
  return (
    <PublicPage className="forge-memberships">
      <div className="forge-shell forge-page-content">
        <header className="forge-page-heading forge-page-heading-centered">
          <span className="forge-eyebrow">COMMIT TO YOUR NEXT CHAPTER</span>
          <h1>
            Your ambition.
            <br />
            <span>Your membership.</span>
          </h1>
          <p>
            Compare the available plans and find the right fit for your
            training.
          </p>
        </header>
        <p className="forge-muted">Paid plans await staff confirmation of received payment before benefits begin. No online charge is made here.</p>
        {renewing && <p className="forge-member-notice">Renewal keeps previous membership history and requires verified payment. Early renewal is unavailable until an unused-time policy is approved; your current access remains unchanged.</p>}
        {error && (
          <p className="forge-error" role="alert">
            {error}
          </p>
        )}
        {loading ? (
          <CardSkeletons label="Loading membership plans" />
        ) : loadError ? (
          <PageState
            title="Your plans are worth the wait."
            onRetry={() => setRetry((n) => n + 1)}
          >
            {loadError}
          </PageState>
        ) : !plans.length ? (
          <PageState
            title="Memberships are being prepared."
            action={
              <Link to="/gyms" className="forge-button forge-button-glass">
                Explore gyms <ForgeIcon size={16} />
              </Link>
            }
          >
            Available plans will appear here when published.
          </PageState>
        ) : (
          <div className="forge-membership-grid">
            {plans.map((p, i) => (
              <article
                key={p.planId}
                className={
                  "forge-membership-card" + (i === 0 ? " is-highlighted" : "")
                }
              >
                <div className="forge-membership-top">
                  <span className="forge-eyebrow">
                    MEMBERSHIP / {String(i + 1).padStart(2, "0")}
                  </span>
                  <ForgeIcon name="bolt" size={22} />
                </div>
                <h2>{p.name}</h2>
                <div className="forge-membership-price">
                  <span>PKR</span>
                  <strong>{Number(p.monthlyFee).toLocaleString()}</strong>
                  <small>per month</small>
                </div>
                {p.description && (
                  <p className="forge-membership-description">
                    {p.description}
                  </p>
                )}
                <div className="forge-membership-benefit">
                  <ForgeIcon name="check" size={18} />
                  <span>
                    {p.checkinsPerMonth != null
                      ? p.checkinsPerMonth + " check-ins per month"
                      : "Unlimited check-ins"}
                  </span>
                </div>
                <button
                  className={
                    "forge-button " +
                    (i === 0 ? "forge-button-primary" : "forge-button-glass")
                  }
                  onClick={() => subscribe(p.planId)}
                  disabled={subscribingId !== null}
                >
                  {subscribingId === p.planId
                    ? "Subscribing…"
                    : member
                      ? "Choose " + p.name
                      : "Sign up to subscribe"}
                  <ForgeIcon size={17} />
                </button>
              </article>
            ))}
          </div>
        )}
        <section className="forge-plan-discovery">
          <div>
            <span className="forge-eyebrow">FIND YOUR TRAINING GROUND</span>
            <h2>
              Your next session starts
              <br />
              with the right space.
            </h2>
          </div>
          <Link to="/gyms" className="forge-button forge-button-glass">
            Explore partner gyms <ForgeIcon />
          </Link>
        </section>
      </div>
    </PublicPage>
  );
}
