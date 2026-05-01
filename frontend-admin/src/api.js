const API_BASE = '/api';

export function getAuthHeaders() {
  const token = localStorage.getItem('adminToken');
  return token ? { Authorization: `Bearer ${token}` } : {};
}

export function getApiOrigin() {
  if (typeof window === 'undefined' || !window.location) {
    return '';
  }
  return window.location.origin;
}

export function normalizeImageUrl(url) {
  if (!url || !String(url).trim()) {
    return '';
  }

  const normalized = String(url).trim().replace(/\\/g, '/');
  if (/^https?:\/\//i.test(normalized)) {
    return normalized;
  }

  const origin = getApiOrigin();
  if (!origin) {
    return normalized;
  }

  return normalized.startsWith('/') ? `${origin}${normalized}` : `${origin}/${normalized}`;
}

const ERROR_MESSAGES = {
  400: '请求参数错误，请检查输入内容',
  401: '登录已过期，请重新登录',
  403: '您没有权限执行此操作',
  404: '请求的资源不存在',
  500: '服务器内部错误，请稍后再试',
  502: '网关错误，请稍后再试',
  503: '服务暂时不可用，请稍后再试',
  NETWORK: '网络连接失败，请检查网络设置',
  TIMEOUT: '请求超时，请稍后再试',
};

function getFriendlyErrorMessage(status, fallbackMessage) {
  return ERROR_MESSAGES[status] || ERROR_MESSAGES[fallbackMessage] || fallbackMessage;
}

async function handleError(error, operation) {
  console.error(`${operation}失败:`, error);

  if (error.response) {
    const status = error.response.status;
    try {
      const data = await error.response.json();
      const serverMessage = data.message || data.error || data.msg;
      throw new Error(serverMessage || getFriendlyErrorMessage(status, `服务器错误(${status})`));
    } catch (parseError) {
      if (parseError instanceof Error && parseError.message) {
        throw parseError;
      }
      throw new Error(getFriendlyErrorMessage(status, `服务器错误(${status})`));
    }
  }

  if (error.request) {
    throw new Error(ERROR_MESSAGES.NETWORK);
  }

  if (error.message && error.message.includes('timeout')) {
    throw new Error(ERROR_MESSAGES.TIMEOUT);
  }

  throw new Error(error.message || '请求错误');
}

async function parseJsonResponse(response) {
  if (!response.ok) {
    throw { response };
  }
  return response.json();
}

async function parseVoidResponse(response) {
  if (!response.ok) {
    throw { response };
  }
}

export async function adminLogin(username, password) {
  try {
    const response = await fetch(`${API_BASE}/auth/admin/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password }),
    });

    const data = await response.json();
    if (!response.ok) {
      throw new Error(data.message || '登录失败');
    }

    localStorage.setItem('adminToken', data.token);
    localStorage.setItem('adminInfo', JSON.stringify({
      adminId: data.adminId,
      username: data.username,
      nickname: data.nickname,
    }));

    return data;
  } catch (error) {
    return handleError(error, '管理员登录');
  }
}

export async function adminRegister(username, password, nickname) {
  try {
    const response = await fetch(`${API_BASE}/auth/admin/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password, nickname }),
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '管理员注册');
  }
}

export function logout() {
  localStorage.removeItem('adminToken');
  localStorage.removeItem('adminInfo');
}

export function getAdminInfo() {
  const info = localStorage.getItem('adminInfo');
  return info ? JSON.parse(info) : null;
}

export function isLoggedIn() {
  return !!localStorage.getItem('adminToken');
}

export async function fetchProducts(params = {}) {
  try {
    const queryParams = new URLSearchParams();
    if (params.isNew !== undefined) queryParams.append('isNew', params.isNew);
    if (params.categoryId && params.categoryId !== 'all') queryParams.append('categoryId', params.categoryId);
    if (params.page) queryParams.append('page', params.page);
    if (params.pageSize) queryParams.append('pageSize', params.pageSize);

    const url = queryParams.toString() ? `${API_BASE}/products?${queryParams.toString()}` : `${API_BASE}/products`;
    const response = await fetch(url, { headers: { ...getAuthHeaders() } });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '获取商品');
  }
}

export async function saveProduct(product) {
  try {
    const payload = {
      ...product,
      imageUrl: product.imageUrl ? product.imageUrl.replace(/\\/g, '/') : '',
    };

    const response = await fetch(product.id ? `${API_BASE}/products/${product.id}` : `${API_BASE}/products`, {
      method: product.id ? 'PUT' : 'POST',
      headers: { 'Content-Type': 'application/json', ...getAuthHeaders() },
      body: JSON.stringify(payload),
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, product.id ? '更新商品' : '创建商品');
  }
}

export async function removeProduct(id) {
  try {
    const response = await fetch(`${API_BASE}/products/${id}`, {
      method: 'DELETE',
      headers: getAuthHeaders()
    });
    await parseVoidResponse(response);
  } catch (error) {
    return handleError(error, '删除商品');
  }
}

export async function fetchProductById(id) {
  try {
    const response = await fetch(`${API_BASE}/products/${id}`, {
      headers: getAuthHeaders()
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '获取商品详情');
  }
}

export async function fetchOrders() {
  try {
    const response = await fetch(`${API_BASE}/orders`, {
      headers: getAuthHeaders()
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '获取订单');
  }
}

export async function fetchOrderById(orderId) {
  try {
    const response = await fetch(`${API_BASE}/orders/${orderId}`, {
      headers: getAuthHeaders()
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '获取订单详情');
  }
}

export async function updateOrderStatus(orderId, payload) {
  try {
    const response = await fetch(`${API_BASE}/orders/${orderId}/status`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json', ...getAuthHeaders() },
      body: JSON.stringify(payload),
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '更新订单状态');
  }
}

export async function exportOrders(searchId, status) {
  try {
    const params = new URLSearchParams();
    if (searchId) params.append('searchId', searchId);
    if (status) params.append('status', status);
    const response = await fetch(`${API_BASE}/orders/export?${params.toString()}`, {
      headers: getAuthHeaders()
    });
    if (!response.ok) throw { response };
    return response.blob();
  } catch (error) {
    return handleError(error, '导出订单');
  }
}

export async function exportOrdersExcel(searchId, status, startDate, endDate, selectedIds) {
  try {
    const params = new URLSearchParams();
    if (searchId) params.append('searchId', searchId);
    if (status) params.append('status', status);
    if (startDate) params.append('startDate', startDate);
    if (endDate) params.append('endDate', endDate);
    if (selectedIds?.length) {
      selectedIds.forEach(id => params.append('selectedIds', id));
    }
    const response = await fetch(`${API_BASE}/orders/export/excel?${params.toString()}`, {
      headers: getAuthHeaders()
    });
    if (!response.ok) throw { response };
    return response.blob();
  } catch (error) {
    return handleError(error, '导出订单 Excel');
  }
}

export async function fetchStatistics() {
  try {
    const response = await fetch(`${API_BASE}/orders/statistics`, {
      headers: getAuthHeaders()
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '获取统计');
  }
}

export async function uploadImage(file) {
  try {
    const rawFile = file?.originFileObj || file;
    const formData = new FormData();
    formData.append('file', rawFile);

    const response = await fetch(`${API_BASE}/upload/image`, {
      method: 'POST',
      headers: { ...getAuthHeaders() },
      body: formData
    });

    const data = await parseJsonResponse(response);
    return {
      ...data,
      url: data?.url ? data.url.replace(/\\/g, '/') : ''
    };
  } catch (error) {
    return handleError(error, '上传图片');
  }
}

export async function deleteImage(url) {
  try {
    const response = await fetch(`${API_BASE}/upload/image`, {
      method: 'DELETE',
      headers: { 'Content-Type': 'application/json', ...getAuthHeaders() },
      body: JSON.stringify({ url })
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '删除图片');
  }
}

export async function fetchCategories() {
  try {
    const response = await fetch(`${API_BASE}/categories`, {
      headers: getAuthHeaders()
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '获取分类');
  }
}

export async function createCategory(name, description) {
  try {
    const response = await fetch(`${API_BASE}/categories`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', ...getAuthHeaders() },
      body: JSON.stringify({ name, description })
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '创建分类');
  }
}

export async function updateCategory(id, name, description) {
  try {
    const response = await fetch(`${API_BASE}/categories/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json', ...getAuthHeaders() },
      body: JSON.stringify({ name, description })
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '更新分类');
  }
}

export async function deleteCategory(id) {
  try {
    const response = await fetch(`${API_BASE}/categories/${id}`, {
      method: 'DELETE',
      headers: getAuthHeaders()
    });
    await parseVoidResponse(response);
  } catch (error) {
    return handleError(error, '删除分类');
  }
}

export async function updateAdminProfile(adminId, nickname) {
  try {
    const response = await fetch(`${API_BASE}/auth/admin/profile`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json', ...getAuthHeaders() },
      body: JSON.stringify({ adminId: String(adminId), nickname })
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '更新昵称');
  }
}

export async function updateAdminPassword(adminId, oldPassword, newPassword) {
  try {
    const response = await fetch(`${API_BASE}/auth/admin/password`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json', ...getAuthHeaders() },
      body: JSON.stringify({ adminId: String(adminId), oldPassword, newPassword })
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '更新密码');
  }
}

export async function fetchStores() {
  try {
    const response = await fetch(`${API_BASE}/stores`, {
      headers: getAuthHeaders()
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '获取门店');
  }
}

export async function createStore(store) {
  try {
    const response = await fetch(`${API_BASE}/stores`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', ...getAuthHeaders() },
      body: JSON.stringify(store),
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '创建门店');
  }
}

export async function updateStore(id, store) {
  try {
    const response = await fetch(`${API_BASE}/stores/${id}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json', ...getAuthHeaders() },
      body: JSON.stringify(store),
    });
    return await parseJsonResponse(response);
  } catch (error) {
    return handleError(error, '更新门店');
  }
}

export async function deleteStore(id) {
  try {
    const response = await fetch(`${API_BASE}/stores/${id}`, {
      method: 'DELETE',
      headers: getAuthHeaders()
    });
    await parseVoidResponse(response);
  } catch (error) {
    return handleError(error, '删除门店');
  }
}
