const { API_BASE } = require('./config');

const getApiOrigin = () => {
  if (!API_BASE) {
    return '';
  }

  const apiIndex = API_BASE.indexOf('/api');
  return apiIndex >= 0 ? API_BASE.slice(0, apiIndex) : API_BASE;
};

const normalizeImageUrl = (imageUrl) => {
  if (!imageUrl || !String(imageUrl).trim()) {
    return '';
  }

  const normalized = String(imageUrl).trim().replace(/\\/g, '/');
  if (/^https?:\/\//i.test(normalized)) {
    return normalized;
  }

  if (normalized.startsWith('//')) {
    return `http:${normalized}`;
  }

  const origin = getApiOrigin();
  if (!origin) {
    return normalized;
  }

  return normalized.startsWith('/') ? `${origin}${normalized}` : `${origin}/${normalized}`;
};

const getWsOrigin = () => {
  const apiOrigin = getApiOrigin();
  if (!apiOrigin) {
    return '';
  }

  if (apiOrigin.startsWith('https://')) {
    return apiOrigin.replace('https://', 'wss://');
  }

  if (apiOrigin.startsWith('http://')) {
    return apiOrigin.replace('http://', 'ws://');
  }

  return apiOrigin;
};

module.exports = {
  getApiOrigin,
  getWsOrigin,
  normalizeImageUrl,
};
