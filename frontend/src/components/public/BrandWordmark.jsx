export default function BrandWordmark({ tagline = true }) {
  return (
    <>
      <span className="forge-brand-monogram" aria-hidden="true">
        TF
        <span />
      </span>
      <span className="forge-brand-type">
        TITAN<span className="forge-word">FORGE</span>
        {tagline && <small>BUILT BEYOND LIMITS</small>}
      </span>
    </>
  );
}
