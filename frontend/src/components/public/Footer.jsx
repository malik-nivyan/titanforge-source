import { Link } from "react-router-dom";
import ForgeIcon from "./ForgeIcon";
import BrandWordmark from "./BrandWordmark";
export default function Footer() {
  return (
    <footer className="forge-footer">
      <div className="forge-shell forge-footer-grid">
        <div>
          <Link to="/" className="forge-brand">
            <BrandWordmark />
          </Link>
          <p>
            Extraordinary training starts with
            <br />a place that pushes you further.
          </p>
        </div>
        <div>
          <h3>Explore</h3>
          <Link to="/gyms">Find your gym</Link>
          <Link to="/plans">Membership plans</Link>
          <Link to="/signup">Become a member</Link>
        </div>
        <div>
          <h3>Your TitanForge</h3>
          <Link to="/account">Member account</Link>
          <Link to="/gyms">Find a gym to check in</Link>
          <Link to="/login">
            Staff portal <ForgeIcon size={14} />
          </Link>
        </div>
        <div className="forge-footer-statement">
          <span>THE WORK IS YOURS.</span>
          <strong>
            THE POSSIBILITIES
            <br />
            ARE ENDLESS.
          </strong>
          <Link to="/gyms">
            Find your next session <ForgeIcon size={17} />
          </Link>
        </div>
      </div>
      <div className="forge-shell forge-footer-bottom">
        <span>
          © {new Date().getFullYear()} TitanForge. All rights reserved.
        </span>
        <span>FORGED WITH PURPOSE. BUILT FOR YOU.</span>
      </div>
    </footer>
  );
}
