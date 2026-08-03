// The dev server and nginx both proxy /api to Spring Boot, so the browser keeps
// one origin for API calls and media URLs in every environment.
export const API_BASE_URL = '/api/v1';
export const API_ORIGIN = '';
