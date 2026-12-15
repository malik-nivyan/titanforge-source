import { useEffect, useState } from 'react';
import ForgeIcon from './ForgeIcon';
const PREFERENCE = 'tf_background_paused';
function readPaused() { try { return localStorage.getItem(PREFERENCE) === '1'; } catch { return false; } }
export default function HeroBackground() {
  const [paused,setPaused] = useState(readPaused);
  const [reduced,setReduced] = useState(() => matchMedia('(prefers-reduced-motion: reduce)').matches);
  const [hidden,setHidden] = useState(() => document.hidden);
  useEffect(() => {
    const preference = matchMedia('(prefers-reduced-motion: reduce)');
    const change = () => setReduced(preference.matches), visibility = () => setHidden(document.hidden);
    preference.addEventListener('change',change); document.addEventListener('visibilitychange',visibility);
    return () => { preference.removeEventListener('change',change); document.removeEventListener('visibilitychange',visibility); };
  },[]);
  const toggle = () => setPaused(value => { const next = !value; try { localStorage.setItem(PREFERENCE,next ? '1' : '0'); } catch {} return next; });
  return <>
    <div className={'forge-live-background forge-abstract-background' + (paused || reduced || hidden ? ' is-paused' : '') + (reduced ? ' is-reduced' : '')} data-background-mode="abstract" aria-hidden="true">
      <div className="forge-abstract-depth" /><div className="forge-aurora" /><div className="forge-light-wave" />
    </div>
    <div className="forge-motion-control">{reduced ? <span><ForgeIcon name="pause" size={13} />Reduced motion</span> : <button type="button" onClick={toggle} aria-label={paused ? 'Resume background motion' : 'Pause background motion'} aria-pressed={paused}><ForgeIcon name={paused ? 'play' : 'pause'} size={14} /><span>{paused ? 'Resume motion' : 'Pause motion'}</span></button>}</div>
  </>;
}
