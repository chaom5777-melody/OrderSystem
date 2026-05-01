Page({
  goToOrders() {
    wx.switchTab({
      url: '/pages/order/index',
    });
  },

  goToSettings() {
    wx.showToast({
      title: '设置功能整理中',
      icon: 'none',
    });
  },

  showAbout() {
    wx.showModal({
      title: '关于项目',
      content: '餐厅点单系统 v1.0.0\n提供菜单浏览、下单、订单追踪与管理端协同能力。',
      showCancel: false,
    });
  },
});
