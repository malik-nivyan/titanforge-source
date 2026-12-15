export function passwordBoundaryError(value){return new TextEncoder().encode(value||'').length>72?'Password must not exceed 72 UTF-8 bytes. No password is truncated.':'';}
