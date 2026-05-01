const { API_BASE } = require('../../../utils/request');
const { normalizeImageUrl } = require('../../../utils/url');
const { addCartItem } = require('../../../utils/cart');
const { ensureStoreOpen } = require('../../../utils/store');

Page({
  data: {
    product: {},
    loading: true,
    quantity: 1,
  },

  onLoad(options) {
    if (options.id) {
      this.loadProductDetail(options.id);
    }
  },

  loadProductDetail(productId) {
    this.setData({ loading: true });

    wx.request({
      url: `${API_BASE}/products/${productId}`,
      method: 'GET',
      success: (res) => {
        if (res.data) {
          this.setData({
            product: {
              ...res.data,
              imageUrl: normalizeImageUrl(res.data.imageUrl),
            },
          });
        }
      },
      fail: () => {
        wx.showToast({ title: '商品详情加载失败', icon: 'none' });
      },
      complete: () => {
        this.setData({ loading: false });
      },
    });
  },

  decreaseQuantity() {
    if (this.data.quantity > 1) {
      this.setData({ quantity: this.data.quantity - 1 });
    }
  },

  increaseQuantity() {
    this.setData({ quantity: this.data.quantity + 1 });
  },

  addToCart() {
    if (!ensureStoreOpen()) {
      return;
    }

    const { product, quantity } = this.data;
    if (!product.id) {
      return;
    }

    addCartItem({
      id: product.id,
      productId: product.id,
      name: product.name,
      price: product.price,
      quantity,
    });

    wx.showToast({ title: '已加入购物车', icon: 'success' });
  },

  payNow() {
    if (!ensureStoreOpen()) {
      return;
    }

    const { product, quantity } = this.data;
    if (!product.id) {
      return;
    }

    const items = [
      {
        id: product.id,
        productId: product.id,
        name: product.name,
        price: product.price,
        quantity,
      },
    ];
    const totalPrice = (Number(product.price) * quantity).toFixed(2);

    wx.showModal({
      title: '确认支付',
      content: `确认支付 ￥${totalPrice} 吗？`,
      success: (modalRes) => {
        if (!modalRes.confirm) {
          return;
        }

        this.createAndPayOrder(items, totalPrice);
      },
    });
  },

  createAndPayOrder(items, totalPrice) {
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
});
