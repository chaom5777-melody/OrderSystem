const error = require('./utils/error');
const request = require('./utils/request');
const { showStoreClosedModal } = require('./utils/store');

App({
  globalData: {
    version: '1.0.0',
    enableErrorLog: true,
    storeInfo: null,
    storeOpen: true,
  },

  onLaunch() {
    this.initErrorHandler();
    this.checkStoreStatus();
  },

  onShow() {
    this.checkStoreStatus();
  },

  onError(err) {
    error.logError('app', err, { source: 'app.onError' });
  },

  initErrorHandler() {
    wx.onError((err) => {
      error.logError('app', err, { source: 'wx.onError' });
    });
  },

  checkStoreStatus() {
    request
      .get('/stores', {}, { loading: false })
      .then((res) => {
        if (!(res && res.length > 0)) {
          return;
        }

        const store = res[0];
        const wasOpen = this.globalData.storeOpen;

        this.globalData.storeInfo = store;
        this.globalData.storeOpen = Boolean(store.status);

        if (wasOpen && !this.globalData.storeOpen) {
          showStoreClosedModal();
        }
      })
      .catch((err) => {
        console.error('检查门店状态失败:', err);
      });
  },
});
