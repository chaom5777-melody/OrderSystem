const { API_BASE } = require('../../utils/request');
const { normalizeImageUrl } = require('../../utils/url');
const { ensureStoreOpen, getStoreInfo, isStoreOpen } = require('../../utils/store');
const { getCartSummary } = require('../../utils/cart');

const normalizeProducts = (products = []) =>
  products.map((product) => ({
    ...product,
    imageUrl: normalizeImageUrl(product.imageUrl),
  }));

const getListPayload = (res) => {
  if (!res || res.statusCode < 200 || res.statusCode >= 300) {
    return null;
  }

  return Array.isArray(res.data)
    ? res.data
    : Array.isArray(res.data?.data)
      ? res.data.data
      : null;
};

Page({
  data: {
    newProducts: [],
    popularProducts: [],
    businessStatus: null,
    cartCount: 0,
  },

  onLoad() {
    this.loadPopularProducts();
    this.loadNewProducts();
    this.refreshBusinessStatus();
  },

  onShow() {
    this.loadNewProducts();
    this.refreshBusinessStatus();
    this.setData({ cartCount: getCartSummary().cartCount });
  },

  loadNewProducts() {
    if (!isStoreOpen()) {
      return;
    }

    wx.request({
      url: `${API_BASE}/products/new`,
      method: 'GET',
      success: (res) => {
        const payload = getListPayload(res);
        if (!payload) {
          const cachedData = wx.getStorageSync('newProducts') || [];
          this.setData({ newProducts: normalizeProducts(cachedData) });
          return;
        }

        const newProducts = normalizeProducts(payload);
        this.setData({ newProducts });
        wx.setStorageSync('newProducts', newProducts);
        wx.setStorageSync('newProductsTime', Date.now());
      },
      fail: () => {
        const cachedData = wx.getStorageSync('newProducts') || [];
        this.setData({ newProducts: normalizeProducts(cachedData) });
      },
    });
  },

  loadPopularProducts() {
    if (!isStoreOpen()) {
      return;
    }

    wx.request({
      url: `${API_BASE}/recommendations/popular`,
      method: 'GET',
      data: { limit: 4 },
      success: (res) => {
        const payload = getListPayload(res);
        if (!payload) {
          return;
        }

        this.setData({ popularProducts: normalizeProducts(payload) });
      },
    });
  },

  refreshBusinessStatus() {
    const storeInfo = getStoreInfo();
    const openingHours = storeInfo.openingHours || '09:00-22:00';
    const [openTime = '09:00', closeTime = '22:00'] = openingHours.split('-');

    this.setData({
      businessStatus: {
        isOpen: isStoreOpen(),
        openTime,
        closeTime,
        storeName: storeInfo.name || '今日餐厅',
      },
    });
  },

  goToMenu() {
    if (!ensureStoreOpen()) {
      return;
    }

    wx.switchTab({ url: '/pages/menu/index' });
  },

  goToOrders() {
    wx.switchTab({ url: '/pages/order/index' });
  },

  goToProduct(e) {
    if (!ensureStoreOpen()) {
      return;
    }

    const productId = e.currentTarget.dataset.id;
    if (productId) {
      wx.navigateTo({ url: `/pages/product/detail/index?id=${productId}` });
    }
  },
});
