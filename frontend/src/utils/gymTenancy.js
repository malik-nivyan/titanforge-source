// Frontend gate pairs with backend TITANFORGE_MULTIGYM_ENABLED. Both default off
// until the reviewed additive migration and ownership backfill are approved.
export const MULTI_GYM_ENABLED = typeof import.meta.env !== 'undefined' && import.meta.env.VITE_MULTIGYM_ENABLED === 'true';
export function gymScopeHeader(value){const text=String(value??'');return /^\d+$/.test(text)&&Number(text)>0?text:null;}
export function resolveGymSelection(scope,stored){if(!scope?.enabled||!Array.isArray(scope.gyms))return null;const ids=new Set(scope.gyms.map(g=>Number(g.gymId)));const candidate=gymScopeHeader(stored);if(candidate&&ids.has(Number(candidate)))return Number(candidate);const server=Number(scope.selectedGymId);return ids.has(server)?server:scope.gyms.length===1?Number(scope.gyms[0].gymId):null;}
