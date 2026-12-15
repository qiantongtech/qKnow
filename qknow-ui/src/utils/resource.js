

/**
 * @file src/utils/resource.js
 * @description Provides shared resource utility functions.
 * @author chuhongen
 * @created 2026-12-02
 */

const baseApi = (import.meta.env.VITE_APP_BASE_API || '').replace(/\/$/, '');

export function normalizeStoredResourceUrl(url) {
    if (!url || typeof url !== 'string') return url;
    if (/^\/\d{4}\/\d{2}\/\d{2}\//.test(url)) return `/profile${url}`;
    return url;
}

export function normalizeResourceUrl(url) {
    if (!url || typeof url !== 'string') return url;
    const resourceUrl = normalizeStoredResourceUrl(url);
    if (/^(https?:)?\/\//i.test(resourceUrl) || /^(data|blob):/i.test(resourceUrl)) return resourceUrl;
    if (baseApi && resourceUrl.startsWith(baseApi)) return resourceUrl;
    return resourceUrl.startsWith('/profile/') ? `${baseApi}${resourceUrl}` : resourceUrl;
}
