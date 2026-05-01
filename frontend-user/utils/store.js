const STORE_CLOSED_TITLE = '门店暂时休息';
const STORE_CLOSED_CONTENT = '当前门店暂停营业，请稍后再来看看。';

const getAppInstance = () => {
  try {
    return getApp();
  } catch (error) {
    return null;
  }
};

const isStoreOpen = () => {
  const app = getAppInstance();
  return app ? Boolean(app.globalData.storeOpen) : true;
};

const showStoreClosedModal = () => {
  wx.showModal({
    title: STORE_CLOSED_TITLE,
    content: STORE_CLOSED_CONTENT,
    showCancel: false,
    confirmText: '知道了',
  });
};

const ensureStoreOpen = () => {
  if (isStoreOpen()) {
    return true;
  }

  showStoreClosedModal();
  return false;
};

const getStoreInfo = () => {
  const app = getAppInstance();
  return app ? app.globalData.storeInfo || {} : {};
};

module.exports = {
  ensureStoreOpen,
  getStoreInfo,
  isStoreOpen,
  showStoreClosedModal,
};
