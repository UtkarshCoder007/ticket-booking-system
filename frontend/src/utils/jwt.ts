type JwtPayload = Record<string, unknown>;

function base64UrlDecode(input: string): string {
  const base64 = input.replace(/-/g, '+').replace(/_/g, '/');
  const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
  return decodeURIComponent(
    atob(padded)
      .split('')
      .map((c) => '%' + c.charCodeAt(0).toString(16).padStart(2, '0'))
      .join('')
  );
}

export function decodeJwt(token: string): JwtPayload | null {
  try {
    const parts = token.split('.');
    if (parts.length !== 3) return null;
    const json = base64UrlDecode(parts[1]);
    return JSON.parse(json) as JwtPayload;
  } catch {
    return null;
  }
}

export function getAuthRole(): string | null {
  const token = localStorage.getItem('token');
  if (!token) return null;
  const payload = decodeJwt(token);
  const role = payload?.role;
  return typeof role === 'string' ? role : null;
}

export function getAuthUserId(): number | null {
  const token = localStorage.getItem('token');
  if (!token) return null;
  const payload = decodeJwt(token);
  const userId = payload?.userId;
  return typeof userId === 'number' ? userId : null;
}

export function isTokenValid(): boolean {
  const token = localStorage.getItem('token');
  if (!token) return false;
  const payload = decodeJwt(token);
  if (!payload) return false;

  // If token has `exp` claim, ensure it's in the future
  const exp = (payload as any).exp;
  if (typeof exp === 'number') {
    // `exp` is in seconds since epoch
    return Math.floor(Date.now() / 1000) < exp;
  }

  // No exp claim — consider token valid if it decodes.
  return true;
}
