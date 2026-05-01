const { API_BASE } = require('./config');
const MAX_RETRY_COUNT = 2;
const requestQueue = [];
let isProcessingQueue = false;

const generateUUID = () =>
  'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (char) => {
    const random = Math.floor(Math.random() * 16);
    const value = char === 'x' ? random : (random & 0x3) | 0x8;
    return value.toString(16);
  });

const finishRequest = () => {
  isProcessingQueue = false;
  processQueue();
};

const handleUnauthorized = () => {
  wx.removeStorageSync('token');
  wx.showToast({ title: '登录已过期，请重新登录', icon: 'none' });
};

const executeRequest = (options, resolve, reject, retryCount) => {
  const token = wx.getStorageSync('token');
  const header = {
    'Content-Type': 'application/json',
    'X-Request-ID': generateUUID(),
    ...options.header,
  };

  if (token) {
    header.Authorization = `Bearer ${token}`;
  }

  if (options.loading !== false) {
    wx.showLoading({ title: '加载中...', mask: true });
  }

  wx.request({
    url: `${API_BASE}${options.url}`,
    method: options.method || 'GET',
    data: options.data,
    header,
    success: (res) => {
      if (options.loading !== false) {
        wx.hideLoading();
      }

      if (res.statusCode >= 200 && res.statusCode < 300) {
        resolve(res.data);
        finishRequest();
        return;
      }

      if (res.statusCode === 401) {
        handleUnauthorized();
      }

      if ((res.statusCode === 429 || res.statusCode >= 500) && retryCount < MAX_RETRY_COUNT) {
        const delay = res.statusCode === 429 ? (retryCount + 1) * 1000 : (retryCount + 1) * 2000;
        setTimeout(() => executeRequest(options, resolve, reject, retryCount + 1), delay);
        return;
      }

      const message = (res.data && res.data.message) || '请求失败';
      wx.showToast({ title: message, icon: 'none' });
      reject(res.data || { code: res.statusCode, message });
      finishRequest();
    },
    fail: () => {
      if (options.loading !== false) {
        wx.hideLoading();
      }

      if (retryCount < MAX_RETRY_COUNT) {
        setTimeout(() => executeRequest(options, resolve, reject, retryCount + 1), (retryCount + 1) * 1000);
        return;
      }

      wx.showToast({ title: '网络连接失败', icon: 'none' });
      reject({ code: -1, message: '网络连接失败' });
      finishRequest();
    },
  });
};

function processQueue() {
  if (isProcessingQueue || !requestQueue.length) {
    return;
  }

  isProcessingQueue = true;
  const task = requestQueue.shift();
  executeRequest(task.options, task.resolve, task.reject, task.retryCount || 0);
}

const request = (options) =>
  new Promise((resolve, reject) => {
    requestQueue.push({ options, resolve, reject });
    processQueue();
  });

const get = (url, data, options = {}) => request({ url, method: 'GET', data, ...options });
const post = (url, data, options = {}) => request({ url, method: 'POST', data, ...options });
const put = (url, data, options = {}) => request({ url, method: 'PUT', data, ...options });
const del = (url, data, options = {}) => request({ url, method: 'DELETE', data, ...options });

const showToast = (title, icon = 'none', duration = 2000) => {
  wx.showToast({ title, icon, duration });
};

const formatTime = (date) => {
  if (!date) {
    return '';
  }

  return String(date).replace('T', ' ').split('.')[0];
};

const formatPrice = (price) => (typeof price === 'number' ? price.toFixed(2) : price);

module.exports = {
  API_BASE,
  del,
  formatPrice,
  formatTime,
  get,
  post,
  put,
  request,
  showToast,
};
