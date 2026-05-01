const errorMessages = {
  400: '请求参数错误',
  401: '登录已过期，请重新登录',
  403: '没有权限访问该资源',
  404: '请求的资源不存在',
  429: '请求过于频繁，请稍后再试',
  500: '服务器异常，请稍后再试',
  502: '网关错误，请稍后再试',
  503: '服务暂时不可用，请稍后再试',
  504: '请求超时，请稍后再试',
  '-1': '网络连接失败',
  network: '网络连接失败，请检查网络设置',
};

const handleError = (error, showToast = true) => {
  const errorCode = error?.code || error?.statusCode || '-1';
  const message = errorMessages[errorCode] || error?.message || '操作失败，请稍后再试';

  if (showToast) {
    wx.showToast({
      title: message,
      icon: 'none',
      duration: 2500,
      mask: true,
    });
  }

  return { code: errorCode, message };
};

const logError = (page, error, context = {}) => {
  const app = getApp();
  const errorInfo = {
    timestamp: new Date().toISOString(),
    page,
    error: {
      message: error?.message || String(error),
      stack: error?.stack || '',
      code: error?.code || '',
    },
    context,
    systemInfo: wx.getSystemInfoSync?.() || {},
    version: app?.globalData?.version || '1.0.0',
  };

  console.error('Global Error:', errorInfo);

  if (app?.globalData?.enableErrorLog) {
    const errorLogs = wx.getStorageSync('errorLogs') || [];
    errorLogs.unshift(errorInfo);
    wx.setStorageSync('errorLogs', errorLogs.slice(0, 50));
  }

  return errorInfo;
};

module.exports = {
  errorMessages,
  handleError,
  logError,
};
