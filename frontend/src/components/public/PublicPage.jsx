import PublicNav from "./PublicNav";
import Footer from "./Footer";
export default function PublicPage({ children, className = "" }) {
  return (
    <div className={"public-site " + className}>
      <PublicNav />
      <main id="public-content" tabIndex={-1}>
        {children}
      </main>
      <Footer />
    </div>
  );
}
