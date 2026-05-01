const websocket = require('../../utils/websocket');
const { API_BASE, formatTime } = require('../../utils/request');

const ORDER_STATUS_MAP = {
  PENDING: { text: '待支付', tone: 'pending' },
  PAID: { text: '已支付', tone: 'pending' },
  PREPARING: { text: '制作中', tone: 'preparing' },
  COMPLETED: { text: '已完成', tone: 'completed' },
  CANCELLED: { text: '已取消', tone: 'cancelled' },
};

const ORDER_CACHE_KEY = 'orders';
const ORDER_CACHE_TIME_KEY = 'ordersTime';
const ORDER_CACHE_VERSION_KEY = 'ordersVersion';
const ORDER_CACHE_VERSION = 'server-only-v3';
const CACHE_TTL = 5 * 60 * 1000;

Page({
  data: {
    orders: [],
    loading: true,
  },

  onLoad() {
    this.handleOrderUpdateRef = this.handleOrderUpdate.bind(this);
    this.handleWebSocketConnectedRef = this.handleWebSocketConnected.bind(this);
    this.loadOrders(true);
    this.initWebSocket();
  },

  onShow() {
    this.loadOrders(true);
  },

  onUnload() {
    websocket.off('orderUpdate', this.handleOrderUpdateRef);
    websocket.off('connected', this.handleWebSocketConnectedRef);
    websocket.disconnect();
  },

  initWebSocket() {
    websocket.on('orderUpdate', this.handleOrderUpdateRef);
    websocket.on('connected', this.handleWebSocketConnectedRef);
    websocket.connect();
  },

  handleWebSocketConnected() {
    this.loadOrders(true);
  },

  handleOrderUpdate(payload) {
    if (!(payload && payload.data && payload.data.orderId)) {
      return;
    }

    const orderId = payload.data.orderId;
    const newStatus = payload.data.status;
    const currentOrders = this.data.orders || [];
    const hasOrder = currentOrders.some((order) => order.id === orderId);

    if (!hasOrder) {
      this.loadOrders(true);
      return;
    }

    const orders = currentOrders.map((order) => {
      if (order.id !== orderId) {
        return order;
      }

      return this.decorateOrder({
        ...order,
        status: newStatus,
      });
    });

    this.persistOrders(this.sortDecoratedOrders(orders));
  },

  onPullDownRefresh() {
    wx.showLoading({ title: '正在刷新...' });
    this.loadOrders(true).finally(() => {
      wx.hideLoading();
      wx.stopPullDownRefresh();
    });
  },

  decorateOrder(order) {
    const statusInfo = ORDER_STATUS_MAP[order.status] || { text: order.status || '未知状态', tone: 'pending' };

    return {
      ...order,
      createdAt: formatTime(order.createdAt),
      displayStatus: statusInfo.text,
      statusTone: statusInfo.tone,
      itemSummary: (order.items || [])
        .slice(0, 3)
        .map((item) => `${item.name} x${item.quantity}`)
        .join(' / '),
    };
  },

  persistOrders(orders) {
    this.setData({ orders, loading: false });
    wx.setStorageSync(ORDER_CACHE_KEY, orders);
    wx.setStorageSync(ORDER_CACHE_TIME_KEY, Date.now());
    wx.setStorageSync(ORDER_CACHE_VERSION_KEY, ORDER_CACHE_VERSION);
  },

  sortDecoratedOrders(orders) {
    return (orders || []).sort((a, b) => Number(a.id || 0) - Number(b.id || 0));
  },

  sortOrders(orders) {
    return this.sortDecoratedOrders((orders || []).map((order) => this.decorateOrder(order)));
  },

  loadOrders(forceRefresh = false) {
    this.setData({ loading: true });

    const cachedData = wx.getStorageSync(ORDER_CACHE_KEY) || [];
    const cachedTime = wx.getStorageSync(ORDER_CACHE_TIME_KEY);
    const cachedVersion = wx.getStorageSync(ORDER_CACHE_VERSION_KEY);

    if (!forceRefresh && cachedVersion === ORDER_CACHE_VERSION && cachedData.length && cachedTime && Date.now() - cachedTime < CACHE_TTL) {
      this.setData({ orders: cachedData, loading: false });
      return Promise.resolve(cachedData);
    }

    return new Promise((resolve) => {
      wx.request({
        url: `${API_BASE}/orders`,
        method: 'GET',
        success: (res) => {
          if (res.statusCode >= 200 && res.statusCode < 300) {
            const serverOrders = Array.isArray(res.data) ? res.data : [];
            const orders = this.sortOrders(serverOrders);
            this.persistOrders(orders);
            resolve(orders);
            return;
          }

          this.setData({ orders: cachedData, loading: false });
          if (!cachedData.length) {
            wx.showToast({ title: '订单加载失败', icon: 'none' });
          }
          resolve(cachedData);
        },
        fail: () => {
          this.setData({ orders: cachedData, loading: false });

          if (!cachedData.length) {
            wx.showToast({ title: '订单加载失败', icon: 'none' });
          }

          resolve(cachedData);
        },
      });
    });
  },

  viewDetail(event) {
    wx.navigateTo({ url: `/pages/order/detail/index?id=${event.currentTarget.dataset.id}` });
  },
});
