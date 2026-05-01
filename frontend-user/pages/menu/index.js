const { API_BASE } = require('../../utils/request');
const { normalizeImageUrl } = require('../../utils/url');
const { ensureStoreOpen } = require('../../utils/store');
const {
  addCartItem,
  clearCart,
  getCart,
  getCartSummary,
  removeCartItem,
  updateCartItemQuantity,
} = require('../../utils/cart');

const MENU_CACHE_KEY = 'menu';
const MENU_CACHE_TIME_KEY = 'menuTime';
const CATEGORY_CACHE_KEY = 'categories';
const CATEGORY_CACHE_TIME_KEY = 'categoriesTime';
const CACHE_TTL = 10 * 60 * 1000;

const normalizeMenu = (products = []) =>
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
    menu: [],
    filteredMenu: [],
    categories: [],
    cart: [],
    cartTotal: '0.00',
    cartCount: 0,
    showCart: false,
    loading: true,
    searchKey: '',
    currentCategory: 'all',
  },

  onLoad() {
    this.loadCategories();
    this.loadMenu();
    this.syncCart();
  },

  onShow() {
    this.syncCart();
  },

  onPullDownRefresh() {
    if (!ensureStoreOpen()) {
      wx.stopPullDownRefresh();
      return;
    }

    wx.showLoading({ title: '正在刷新...' });
    Promise.all([this.loadCategories(true), this.loadMenu(true)]).finally(() => {
      wx.hideLoading();
      wx.stopPullDownRefresh();
    });
  },

  getCachedData(dataKey, timeKey) {
    const data = wx.getStorageSync(dataKey);
    const cachedTime = wx.getStorageSync(timeKey);

    if (data && cachedTime && Date.now() - cachedTime < CACHE_TTL) {
      return data;
    }

    return null;
  },

  loadCategories(forceRefresh = false) {
    if (!ensureStoreOpen()) {
      return Promise.resolve();
    }

    if (!forceRefresh) {
      const cachedCategories = this.getCachedData(CATEGORY_CACHE_KEY, CATEGORY_CACHE_TIME_KEY);
      if (cachedCategories) {
        this.setData({ categories: cachedCategories }, () => this.applyFilters());
        return Promise.resolve(cachedCategories);
      }
    }

    return new Promise((resolve) => {
      wx.request({
        url: `${API_BASE}/categories`,
        method: 'GET',
        success: (res) => {
          const categories = getListPayload(res) || [];
          this.setData({ categories }, () => this.applyFilters());
          wx.setStorageSync(CATEGORY_CACHE_KEY, categories);
          wx.setStorageSync(CATEGORY_CACHE_TIME_KEY, Date.now());
          resolve(categories);
        },
        fail: () => {
          const cachedCategories = wx.getStorageSync(CATEGORY_CACHE_KEY) || [];
          this.setData({ categories: cachedCategories }, () => this.applyFilters());
          resolve(cachedCategories);
        },
      });
    });
  },

  loadMenu(forceRefresh = false) {
    if (!ensureStoreOpen()) {
      this.setData({ loading: false });
      return Promise.resolve();
    }

    if (!forceRefresh) {
      const cachedMenu = this.getCachedData(MENU_CACHE_KEY, MENU_CACHE_TIME_KEY);
      if (cachedMenu) {
        this.setData({ menu: cachedMenu, loading: false }, () => this.applyFilters());
        return Promise.resolve(cachedMenu);
      }
    }

    this.setData({ loading: true });

    return new Promise((resolve) => {
      wx.request({
        url: `${API_BASE}/products`,
        method: 'GET',
        data: { pageSize: 1000 },
        success: (res) => {
          const payload = getListPayload(res);
          const menu = normalizeMenu(payload || []);
          this.setData({ menu, loading: false }, () => this.applyFilters());

          if (payload) {
            wx.setStorageSync(MENU_CACHE_KEY, menu);
            wx.setStorageSync(MENU_CACHE_TIME_KEY, Date.now());
          } else if (!menu.length) {
            wx.showToast({ title: '菜单返回数据异常', icon: 'none' });
          }

          resolve(menu);
        },
        fail: () => {
          const cachedMenu = wx.getStorageSync(MENU_CACHE_KEY) || [];
          this.setData({ menu: cachedMenu, loading: false }, () => this.applyFilters());

          if (!cachedMenu.length) {
            wx.showToast({ title: '菜单加载失败', icon: 'none' });
          }

          resolve(cachedMenu);
        },
      });
    });
  },

  syncCart() {
    const summary = getCartSummary(getCart());
    this.setData({
      ...summary,
      cart: summary.cart.map((item) => ({
        ...item,
        lineTotal: (Number(item.price || 0) * Number(item.quantity || 0)).toFixed(2),
      })),
    });
  },

  onSearchInput(e) {
    this.setData({ searchKey: e.detail.value }, () => this.applyFilters());
  },

  clearSearch() {
    this.setData({ searchKey: '' }, () => this.applyFilters());
  },

  onCategoryChange(e) {
    this.setData({ currentCategory: e.currentTarget.dataset.category }, () => this.applyFilters());
  },

  applyFilters() {
    const keyword = (this.data.searchKey || '').trim().toLowerCase();
    const currentCategory = this.data.currentCategory;
    const category = this.data.categories.find((item) => item.name === currentCategory);

    const filteredMenu = this.data.menu.filter((item) => {
      const matchKeyword =
        !keyword ||
        (item.name && item.name.toLowerCase().includes(keyword)) ||
        (item.description && item.description.toLowerCase().includes(keyword));

      const matchCategory =
        currentCategory === 'all' || !category || Number(item.categoryId) === Number(category.id);

      return matchKeyword && matchCategory;
    });

    this.setData({ filteredMenu });
  },

  addToCart(event) {
    if (!ensureStoreOpen()) {
      return;
    }

    const { id, name, price } = event.currentTarget.dataset;
    addCartItem({ id, productId: id, name, price, quantity: 1 });
    this.syncCart();
    wx.showToast({ title: '已加入购物车', icon: 'success' });
  },

  toggleCart() {
    if (!this.data.cartCount) {
      return;
    }

    this.setData({ showCart: !this.data.showCart });
  },

  decreaseQty(event) {
    const { id } = event.currentTarget.dataset;
    const current = this.data.cart.find((item) => item.id === id);
    if (!current) {
      return;
    }

    updateCartItemQuantity(id, current.quantity - 1);
    this.syncCart();
  },

  increaseQty(event) {
    const { id } = event.currentTarget.dataset;
    const current = this.data.cart.find((item) => item.id === id);
    if (!current) {
      return;
    }

    updateCartItemQuantity(id, current.quantity + 1);
    this.syncCart();
  },

  removeItem(event) {
    removeCartItem(event.currentTarget.dataset.id);
    this.syncCart();
  },

  payCartOrder() {
    if (!ensureStoreOpen()) {
      return;
    }

    if (!this.data.cart.length) {
      wx.showToast({ title: '购物车还是空的', icon: 'none' });
      return;
    }

    wx.showModal({
      title: '确认支付',
      content: `确认支付 ￥${this.data.cartTotal} 吗？`,
      success: (modalRes) => {
        if (!modalRes.confirm) {
          return;
        }

        this.createAndPayOrder(this.data.cart, this.data.cartTotal, () => {
          clearCart();
          this.syncCart();
          this.setData({ showCart: false });
        });
      },
    });
  },

  createAndPayOrder(items, totalPrice, afterPaid) {
    wx.request({
      url: `${API_BASE}/orders`,
      method: 'POST',
      data: { items, totalPrice },
      header: { 'Content-Type': 'application/json' },
      success: (orderRes) => {
        const orderId = orderRes.data && orderRes.data.id;
        if (!orderId) {
          wx.showToast({ title: '订单创建失败', icon: 'none' });
          return;
        }

        wx.request({
          url: `${API_BASE}/orders/${orderId}/pay`,
          method: 'POST',
          data: {
            paymentMethod: 'WECHAT',
            paymentId: `PAY${Date.now()}`,
          },
          header: { 'Content-Type': 'application/json' },
          success: () => {
            if (typeof afterPaid === 'function') {
              afterPaid();
            }
            wx.showToast({ title: '支付成功', icon: 'success' });
            wx.switchTab({ url: '/pages/order/index' });
          },
          fail: () => {
            wx.showToast({ title: '支付失败', icon: 'none' });
          },
        });
      },
      fail: () => {
        wx.showToast({ title: '提交订单失败', icon: 'none' });
      },
    });
  },

  clearCart() {
    clearCart();
    this.syncCart();
    this.setData({ showCart: false });
  },

  viewProductDetail(event) {
    if (!ensureStoreOpen()) {
      return;
    }

    wx.navigateTo({
      url: `/pages/product/detail/index?id=${event.currentTarget.dataset.id}`,
    });
  },
});
