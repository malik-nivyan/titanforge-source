import { Component } from "react";
import { useLocation } from "react-router-dom";
import BrandWordmark from "./public/BrandWordmark";
export function RouteLoading() {
  return (
    <div
      className="public-site forge-route-loading"
      role="status"
      aria-label="Opening page"
    >
      <div className="forge-brand">
        <BrandWordmark tagline={false} />
      </div>
      <p>Opening your next chapter…</p>
    </div>
  );
}
class PageLoadBoundary extends Component {
  state = { failed: false };
  static getDerivedStateFromError() {
    return { failed: true };
  }
  componentDidUpdate(previous) {
    if (this.state.failed && previous.path !== this.props.path)
      this.setState({ failed: false });
  }
  render() {
    if (this.state.failed)
      return (
        <div className="public-site forge-route-loading" role="alert">
          <div className="forge-brand">
            <BrandWordmark tagline={false} />
          </div>
          <h1>This page could not open.</h1>
          <p>Check your connection and reload to try again.</p>
          <button
            className="forge-button forge-button-primary"
            onClick={() => window.location.reload()}
          >
            Reload page
          </button>
          <a className="forge-text-link" href="/">
            Back to homepage
          </a>
        </div>
      );
    return this.props.children;
  }
}
export function RouteBoundary({ children }) {
  const location = useLocation();
  return (
    <PageLoadBoundary path={location.pathname}>{children}</PageLoadBoundary>
  );
}
