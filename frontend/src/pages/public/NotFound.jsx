import { Link } from "react-router-dom";
import PublicPage from "../../components/public/PublicPage";
import ForgeIcon from "../../components/public/ForgeIcon";
export default function NotFound() {
  return (
    <PublicPage>
      <section className="forge-shell forge-page-content forge-not-found">
        <span className="forge-eyebrow">404 / OFF THE BEATEN PATH</span>
        <h1>Page not found.</h1>
        <p>
          This page does not exist or has moved. Your next session is still out
          there.
        </p>
        <div className="forge-state-actions">
          <Link to="/" className="forge-button forge-button-primary">
            Back to home <ForgeIcon />
          </Link>
          <Link to="/gyms" className="forge-button forge-button-glass">
            Find a gym
          </Link>
        </div>
      </section>
    </PublicPage>
  );
}
