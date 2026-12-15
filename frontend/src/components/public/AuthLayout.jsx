import { Link } from "react-router-dom";
import PublicPage from "./PublicPage";
import BrandWordmark from "./BrandWordmark";

const IMAGE = "/auth-atmosphere.svg";
export default function AuthLayout({
  eyebrow,
  title,
  accent,
  description,
  storyTitle,
  storyAccent,
  children,
  switchContent,
  staff = false,
}) {
  return (
    <PublicPage
      className={
        "forge-auth-page forge-editorial-auth" + (staff ? " is-staff" : "")
      }
    >
      <div className="forge-shell forge-auth-shell">
        <aside className="forge-auth-story" aria-label="TitanForge">
          <img src={IMAGE} alt="" width="900" height="1200" decoding="async" />
          <div className="forge-auth-story-top">
            <span className="forge-eyebrow">TRAIN WITH INTENT</span>
            <span>TF / 01</span>
          </div>
          <div className="forge-auth-story-copy">
            <span className="forge-auth-rule" />
            <h2>
              {storyTitle}
              <em>{storyAccent}</em>
            </h2>
            <p>
              Extraordinary training starts with a place that pushes you
              further.
            </p>
          </div>
          <span className="forge-auth-story-bottom">
            YOUR AMBITION. YOUR NEXT CHAPTER.
          </span>
        </aside>
        <section
          className="forge-auth-form-panel"
          aria-labelledby="auth-heading"
        >
          <Link
            to="/"
            className="forge-brand forge-auth-brand"
            aria-label="TitanForge home"
          >
            <BrandWordmark tagline={false} />
          </Link>
          <header>
            <span className="forge-eyebrow">{eyebrow}</span>
            <h1 id="auth-heading">
              {title} <em>{accent}</em>
            </h1>
            <p>{description}</p>
          </header>
          {children}
          <p className="forge-auth-switch">{switchContent}</p>
          <div className="forge-auth-context-link">
            {staff ? (
              <Link to="/member-login">
                Looking for your member account?{" "}
                <span aria-hidden="true">↗</span>
              </Link>
            ) : (
              <Link to="/login">
                Team TitanForge? Staff portal <span aria-hidden="true">↗</span>
              </Link>
            )}
          </div>
        </section>
      </div>
    </PublicPage>
  );
}
