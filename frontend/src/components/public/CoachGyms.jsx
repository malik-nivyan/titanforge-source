import {useEffect,useState} from 'react';
import {Link} from 'react-router-dom';
import publicApi from '../../api/publicApi';
import {useFavorites} from '../../hooks/useFavorites';
import {matchingGyms} from '../../utils/intelligence';
import GymCard from './GymCard';
export default function CoachGyms({goal}){
 const [gyms,setGyms]=useState([]),[city,setCity]=useState(''),[error,setError]=useState(''),[loading,setLoading]=useState(true),[retry,setRetry]=useState(0);
 const {favoriteIds,toggleFavorite,error:favoriteError}=useFavorites();
 useEffect(()=>{const c=new AbortController();setLoading(true);setError('');publicApi.get('/gyms',{signal:c.signal}).then(r=>{if(!c.signal.aborted)setGyms(r.data);}).catch(()=>{if(!c.signal.aborted)setError('Gym recommendations could not be loaded.');}).finally(()=>{if(!c.signal.aborted)setLoading(false);});return()=>c.abort();},[retry]);
 const cities=[...new Set(gyms.map(g=>g.city).filter(Boolean))].sort();const matches=matchingGyms(gyms,city,goal);
 return <section className="forge-intel-plan forge-intel-gyms" aria-labelledby="coach-gyms-title"><div className="forge-intel-section-label"><span>05 / YOUR TRAINING GROUND</span><span>DIRECTORY FACTS</span></div><h2 id="coach-gyms-title">Find your <em>place.</em></h2><p className="forge-intel-footnote">Matches use the listed city and published description. Equipment, package prices, budget and distance cannot be verified from these listings. Confirm facilities with the gym.</p><div className="forge-intel-field"><label htmlFor="coach-city">Preferred city</label><select id="coach-city" value={city} onChange={e=>setCity(e.target.value)}><option value="">All listed cities</option>{cities.map(v=><option key={v}>{v}</option>)}</select></div>
 {loading?<p role="status">Loading listed gyms…</p>:error?<div role="alert"><p>{error}</p><button type="button" className="forge-text-button" onClick={()=>setRetry(v=>v+1)}>Retry gyms</button></div>:!matches.length?<p>No gym listings match this city.</p>:<div className="forge-intel-gym-grid">{matches.map(({gym,reason})=><div key={gym.gymId}><GymCard gym={gym} isFavorite={favoriteIds.has(gym.gymId)} onToggleFavorite={toggleFavorite}/><p className="forge-intel-footnote">{reason}</p></div>)}</div>}
 {favoriteError&&<p role="alert">{favoriteError}</p>}<Link className="forge-text-button" to={'/gyms'+(city?'?city='+encodeURIComponent(city):'')}>Explore the gym directory →</Link></section>;
}
