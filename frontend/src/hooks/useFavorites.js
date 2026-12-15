import { useState, useEffect, useCallback, useRef } from 'react';
import memberApi from '../api/memberApi';
import { useMemberAuth } from '../context/MemberAuthContext';
import { apiErrorMessage } from '../api/errors';

// Shared favorites logic used across Home, GymDirectory, and GymDetail -
// one place to fetch which gyms are saved and toggle them, instead of
// each page reimplementing it.
export function useFavorites() {
  const { member } = useMemberAuth();
  const [favoriteIds, setFavoriteIds] = useState(new Set());
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [loadedFor, setLoadedFor] = useState(null);
  const owner = member?.memberId ?? null;
  const currentOwner = useRef(owner);
  currentOwner.current = owner;
  const ids = useRef(favoriteIds);
  ids.current = favoriteIds;
  const pending = useRef(new Set());

  useEffect(() => {
    const controller = new AbortController();
    setFavoriteIds(new Set());
    setError('');
    setLoadedFor(null);
    if (owner === null) { setLoading(false); return; }
    setLoading(true);
    memberApi.get('/favorites/me/ids', { signal: controller.signal })
      .then((res) => {
        if (!controller.signal.aborted) {
          setFavoriteIds(new Set(res.data));
          setLoadedFor(owner);
        }
      })
      .catch((failure) => {
        if (!controller.signal.aborted) setError(apiErrorMessage(failure, 'Could not load saved gyms.'));
      })
      .finally(() => { if (!controller.signal.aborted) setLoading(false); });
    return () => controller.abort();
  }, [owner]);

  const toggleFavorite = useCallback(async (gymId) => {
    if (owner === null || loadedFor !== owner) return false;
    const key = `${owner}:${gymId}`;
    if (pending.current.has(key)) return false;
    pending.current.add(key);
    setError('');
    const wasSaved = ids.current.has(gymId);
    try {
      if (wasSaved) await memberApi.delete(`/favorites/${gymId}`);
      else await memberApi.post(`/favorites/${gymId}`);
      if (currentOwner.current !== owner) return false;
      setFavoriteIds((prev) => {
        const next = new Set(prev);
        if (wasSaved) next.delete(gymId);
        else next.add(gymId);
        ids.current = next;
        return next;
      });
      return true;
    } catch (failure) {
      if (currentOwner.current === owner) setError(apiErrorMessage(failure, 'Could not update saved gyms.'));
      return false;
    } finally {
      pending.current.delete(key);
    }
  }, [owner, loadedFor]);

  return { favoriteIds: loadedFor === owner ? favoriteIds : new Set(), toggleFavorite, loggedIn: !!member, error, loading };
}
