const { getWsOrigin } = require('./url');

const WS_BASE = `${getWsOrigin()}/ws/orders`;
const RECONNECT_INTERVAL = 3000;
const MAX_RECONNECT_ATTEMPTS = 5;
const PING_INTERVAL = 30000;

let socket = null;
let reconnectAttempts = 0;
let pingTimer = null;
let reconnectTimer = null;
const listeners = {};

const emit = (event, payload) => {
  (listeners[event] || []).forEach((callback) => {
    try {
      callback(payload);
    } catch (error) {
      console.error(`执行 ${event} 监听器失败:`, error);
    }
  });
};

const isConnected = () => Boolean(socket);

const startPing = () => {
  clearInterval(pingTimer);
  pingTimer = setInterval(() => {
    if (!socket) {
      return;
    }

    wx.sendSocketMessage({
      data: JSON.stringify({ type: 'PING' }),
    });
  }, PING_INTERVAL);
};

const stopPing = () => {
  clearInterval(pingTimer);
  pingTimer = null;
};

const scheduleReconnect = (userId) => {
  clearTimeout(reconnectTimer);

  if (reconnectAttempts >= MAX_RECONNECT_ATTEMPTS) {
    emit('maxReconnectAttempts', { type: 'maxReconnectAttempts' });
    return;
  }

  reconnectAttempts += 1;
  reconnectTimer = setTimeout(() => connect(userId), RECONNECT_INTERVAL);
};

const handleMessage = (message) => {
  const type = message.type || message.messageType;

  if (type === 'ORDER_UPDATE') {
    emit('orderUpdate', message);
    return;
  }

  if (type === 'CONNECTED') {
    emit('connected', message);
  }
};

const connect = (userId = '') => {
  if (socket) {
    return;
  }

  const url = userId ? `${WS_BASE}?userId=${userId}` : WS_BASE;
  socket = wx.connectSocket({ url });

  socket.onOpen(() => {
    reconnectAttempts = 0;
    startPing();
    emit('connected', { type: 'connected' });
  });

  socket.onMessage((res) => {
    try {
      handleMessage(JSON.parse(res.data));
    } catch (error) {
      console.error('解析 WebSocket 消息失败:', error);
    }
  });

  socket.onError((error) => {
    emit('error', error);
  });

  socket.onClose(() => {
    stopPing();
    socket = null;
    emit('closed', { type: 'closed' });
    scheduleReconnect(userId);
  });
};

const disconnect = () => {
  reconnectAttempts = MAX_RECONNECT_ATTEMPTS;
  clearTimeout(reconnectTimer);
  reconnectTimer = null;
  stopPing();

  if (socket) {
    socket.close();
    socket = null;
  }
};

const subscribeOrder = (orderId) => {
  if (!socket) {
    return;
  }

  wx.sendSocketMessage({
    data: JSON.stringify({
      type: 'SUBSCRIBE_ORDER',
      orderId,
    }),
  });
};

const on = (event, callback) => {
  if (!listeners[event]) {
    listeners[event] = [];
  }

  listeners[event].push(callback);
};

const off = (event, callback) => {
  if (!listeners[event]) {
    return;
  }

  listeners[event] = callback
    ? listeners[event].filter((item) => item !== callback)
    : [];
};

module.exports = {
  WS_BASE,
  connect,
  disconnect,
  isConnected,
  off,
  on,
  subscribeOrder,
};
