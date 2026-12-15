export const DEFAULT_FITNESS_PROFILE=Object.freeze({goal:'GENERAL_FITNESS',experience:'BEGINNER',days:2,minutes:30,equipment:Object.freeze(['BODYWEIGHT']),preferences:Object.freeze([]),style:'BALANCED',location:'HOME'});
export const COACH_SUGGESTIONS=['Hello','I want to build muscle','Generate a beginner workout','What can you help with?'];
export const newConversation=()=>({step:'READY',turn:0,variation:0,hasPlan:false});
export function newFitnessProfile(){return {...DEFAULT_FITNESS_PROFILE,equipment:[...DEFAULT_FITNESS_PROFILE.equipment],preferences:[]};}
export function coachSource(source){return source==='SAFETY_GUIDANCE'?'Fitness safety guidance':'Offline fitness coach';}
export function currentCoachRequest(snapshot,current){return snapshot.owner===current.owner&&snapshot.epoch===current.epoch&&snapshot.generation===current.generation;}
export function coachError(error){const status=error?.response?.status;if(status===429)return error.response.data?.message||'The coach is busy. Wait before trying again.';if(status===401)return 'Your member session has expired. Sign in again to continue.';if(status===403)return 'This feature requires a member session and a valid security token.';if(status===503)return 'The coach is unavailable right now. Your other TitanForge features are still available.';return error?.response?.data?.message||'Your request could not be completed. You can retry this same request.';}

// Rank published facts only. No inferred prices, distances, facilities or reviews.
export function matchingGyms(gyms,city,goal){
 const words={STRENGTH:['strength','weights'],MUSCLE:['strength','resistance'],ENDURANCE:['cardio','endurance'],MOBILITY:['mobility','yoga']}[goal]||[];
 return gyms.filter(g=>!city||(g.city||'').toLowerCase()===city.toLowerCase()).map(g=>{
  const text=(g.description||'').toLowerCase();const matches=words.filter(w=>new RegExp('\\b'+w+'\\b').test(text));
  const reason=[city?'Located in '+g.city:'Listed in '+(g.city||'the gym directory'),matches.length?'Published description mentions '+matches.join(' and '):'Open the listing to review its published details'].join('. ')+'.';
  return {gym:g,reason,score:matches.length};
 }).sort((a,b)=>b.score-a.score||(a.gym.name||'').localeCompare(b.gym.name||'')).slice(0,3);
}
