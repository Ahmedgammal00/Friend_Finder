export function avatarUrl(photoUrl: string | null | undefined, name: string | null | undefined): string {
  if (photoUrl) {
    return photoUrl;
  }

  const initial = (name?.trim().charAt(0) || '?').toUpperCase();
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="240" height="240" viewBox="0 0 240 240"><rect width="240" height="240" fill="#e8f4fb"/><text x="120" y="145" text-anchor="middle" font-family="Arial, sans-serif" font-size="104" font-weight="700" fill="#168dcc">${initial}</text></svg>`;
  return `data:image/svg+xml;charset=UTF-8,${encodeURIComponent(svg)}`;
}
