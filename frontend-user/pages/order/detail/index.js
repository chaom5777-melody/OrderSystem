const { API_BASE, formatTime } = require('../../../utils/request');

const STATUS_META = {
  PENDING: { text: '待处理', desc: '订单已提交，等待商家确认。', tone: 'pending' },
  PREPARING: { text: '制作中', desc: '后厨正在制作，请稍等片刻。', tone: 'preparing' },
  COMPLETED: { text: '已完成', desc: '订单已完成，祝您用餐愉快。', tone: 'completed' },
  CANCELLED: { text: '已取消', desc: '订单已取消，如有疑问请联系商家。', tone: 'cancelled' },
};

Page({
  data: {
    order: null,
  },

  onLoad(options) {
    if (options.id) {
      this.loadOrderDetail(options.id);
    }
  },

  normalizeOrder(order) {
    const statusMeta = STATUS_META[order.status] || { text: order.status || '未知状态', desc: '', tone: 'pending' };

    return {
      ...order,
      createdAt: formatTime(order.createdAt),
      items: JSON.parse(order.itemsJson || '[]'),
      displayStatus: statusMeta.text,
      statusDesc: statusMeta.desc,
      statusTone: statusMeta.tone,
    };
  },

  loadOrderDetail(orderId) {
    wx.request({
      url: `${API_BASE}/orders/${orderId}`,
      method: 'GET',
      success: (res) => {
        if (res.data) {
          this.setData({ order: this.normalizeOrder(res.data) });
        }
      },
      fail: () => {
        wx.showToast({ title: '订单详情加载失败', icon: 'none' });
      },
    });
  },

  goBack() {
    wx.navigateBack();
  },

  payOrder() {
    wx.showModal({
      title: '确认支付',
      content: `确认支付 ¥${this.data.order.totalPrice} 吗？`,
      success: (res) => {
        if (!res.confirm) {
          return;
        }

        wx.request({
          url: `${API_BASE}/orders/${this.data.order.id}/pay`,
          method: 'POST',
          data: {
            paymentMethod: 'WECHAT',
            paymentId: `PAY${Date.now()}`,
          },
          header: {
            'Content-Type': 'application/json',
          },
          success: () => {
            wx.showToast({ title: '支付成功', icon: 'success' });
            this.loadOrderDetail(this.data.order.id);
          },
          fail: () => {
            wx.showToast({ title: '支付失败', icon: 'none' });
          },
        });
      },
    });
  },
});
