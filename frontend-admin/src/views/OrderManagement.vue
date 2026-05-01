<template>
  <div class="order-management">
    <div class="nav-menu">
      <a-button type="text" @click="$router.push('/dashboard')">统计概览</a-button>
      <a-button type="text" @click="$router.push('/')">商品管理</a-button>
      <a-button type="text" class="active">订单管理</a-button>
      <a-button type="text" @click="$router.push('/stores')">门店管理</a-button>
    </div>
    <div class="header-row">
      <div>
        <h1>订单管理</h1>
        <p>查看当前用户订单并修改订单状态。</p>
      </div>
      <div class="filter-row">
        <a-input-search
          v-model:value="searchId"
          placeholder="按订单号搜索"
          enter-button
          @search="onSearch"
        />
        <a-select
          v-model:value="statusFilter"
          style="width: 180px;"
          @change="onFilterChange"
          placeholder="按状态筛选"
        >
          <a-select-option value="">全部状态</a-select-option>
          <a-select-option value="待支付">待支付</a-select-option>
          <a-select-option value="备餐中">备餐中</a-select-option>
          <a-select-option value="已完成">已完成</a-select-option>
          <a-select-option value="已取消">已取消</a-select-option>
        </a-select>
        <a-range-picker v-model:value="dateRange" style="width: 260px;" />
        <a-button type="default" @click="exportCsv">导出 CSV</a-button>
        <a-button type="default" @click="exportExcel">导出 Excel</a-button>
        <a-button type="primary" @click="exportSelectedExcel" :disabled="selectedIds.length === 0">
          导出已选订单
        </a-button>
      </div>
    </div>

    <div class="table-wrapper">
      <a-spin :spinning="loading">
        <table class="order-table">
          <thead>
            <tr>
              <th><a-checkbox :checked="selectAll" @change="toggleSelectAll" /></th>
              <th>订单编号</th>
              <th>总价</th>
              <th>状态</th>
              <th>创建时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="order in filteredOrders" :key="order.id">
              <td>
                <a-checkbox :checked="selectedIds.includes(order.id)" @change="onSelectChange(order.id, $event)" />
              </td>
              <td>{{ order.id }}</td>
              <td>¥{{ order.totalPrice }}</td>
              <td>{{ getStatusText(order.status) }}</td>
              <td>{{ formatDate(order.createdAt) }}</td>
              <td>
                <a-button type="link" @click="goToDetail(order.id)">查看</a-button>
                <template v-if="order.status !== 'COMPLETED'">
                  <a-select v-model:value="order.status" class="status-select" @change="(value) => setStatus(order.id, value)">
                    <a-select-option value="PREPARING">备餐中</a-select-option>
                    <a-select-option value="COMPLETED">已完成</a-select-option>
                  </a-select>
                  <a-button type="link" danger @click="setStatus(order.id, 'CANCELLED')">取消</a-button>
                </template>
              </td>
            </tr>
          </tbody>
        </table>
      </a-spin>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { message } from 'ant-design-vue';
import { fetchOrders, updateOrderStatus, exportOrders, exportOrdersExcel } from '../api';

const router = useRouter();
const orders = ref([]);
const loading = ref(false);
const searchId = ref('');
const statusFilter = ref('');
const dateRange = ref([]);
const selectedIds = ref([]);

const STATUS_TEXT_MAP = {
  PENDING: '待支付',
  PREPARING: '备餐中',
  COMPLETED: '已完成',
  CANCELLED: '已取消',
};

const STATUS_VALUE_MAP = {
  待支付: 'PENDING',
  备餐中: 'PREPARING',
  已完成: 'COMPLETED',
  已取消: 'CANCELLED',
};

const filteredOrders = computed(() => {
  return orders.value.filter((order) => {
    const matchesId = searchId.value ? String(order.id).includes(searchId.value) : true;
    const matchesStatus = statusFilter.value
      ? getStatusText(order.status) === statusFilter.value
      : (order.status === 'PREPARING' || order.status === 'COMPLETED');
    return matchesId && matchesStatus;
  });
});

const selectAll = computed(() => filteredOrders.value.length > 0 && selectedIds.value.length === filteredOrders.value.length);

function formatDate(value) {
  if (!value) return '-';
  return value.replace('T', ' ').split('.')[0];
}

function getStatusText(status) {
  return STATUS_TEXT_MAP[status] || status || '-';
}

function getStatusValue(statusText) {
  return STATUS_VALUE_MAP[statusText] || statusText || '';
}

async function loadOrders() {
  loading.value = true;
  try {
    orders.value = await fetchOrders();
  } catch (error) {
    message.error('加载订单失败');
  } finally {
    loading.value = false;
  }
}

async function setStatus(orderId, status) {
  try {
    await updateOrderStatus(orderId, { status });
    message.success('订单状态已更新');
    loadOrders();
  } catch (error) {
    message.error('状态更新失败');
  }
}

function goToDetail(orderId) {
  router.push({ name: 'OrderDetail', params: { id: orderId } });
}

function onSearch() {
  loadOrders();
}

function onFilterChange() {}

function formatRangeDate(value) {
  if (!value) return '';
  if (typeof value === 'string') return value;
  if (value.format) return value.format('YYYY-MM-DD');
  if (value.toISOString) return value.toISOString().slice(0, 10);
  return '';
}

function onSelectChange(orderId, event) {
  const checked = event.target?.checked;
  if (checked) {
    if (!selectedIds.value.includes(orderId)) {
      selectedIds.value.push(orderId);
    }
  } else {
    selectedIds.value = selectedIds.value.filter((id) => id !== orderId);
  }
}

function toggleSelectAll(event) {
  const checked = event.target?.checked;
  if (checked) {
    selectedIds.value = filteredOrders.value.map((order) => order.id);
  } else {
    selectedIds.value = [];
  }
}

async function exportCsv() {
  try {
    const blob = await exportOrders(searchId.value, getStatusValue(statusFilter.value));
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'orders_export.csv';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
    message.success('CSV 导出成功');
  } catch (error) {
    message.error('CSV 导出失败');
  }
}

async function exportExcel() {
  try {
    const startDate = formatRangeDate(dateRange.value?.[0]);
    const endDate = formatRangeDate(dateRange.value?.[1]);
    const blob = await exportOrdersExcel(searchId.value, getStatusValue(statusFilter.value), startDate, endDate);
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'orders_export.xlsx';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
    message.success('Excel 导出成功');
  } catch (error) {
    message.error('Excel 导出失败');
  }
}

async function exportSelectedExcel() {
  if (!selectedIds.value.length) {
    message.warning('请先选择要导出的订单');
    return;
  }

  try {
    const startDate = formatRangeDate(dateRange.value?.[0]);
    const endDate = formatRangeDate(dateRange.value?.[1]);
    const blob = await exportOrdersExcel(
      searchId.value,
      getStatusValue(statusFilter.value),
      startDate,
      endDate,
      selectedIds.value
    );
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'orders_export_selected.xlsx';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
    message.success('已选订单 Excel 导出成功');
  } catch (error) {
    message.error('已选订单导出失败');
  }
}

onMounted(loadOrders);
</script>

<style scoped>
.order-management {
  padding: 24px;
}

.nav-menu {
  margin-bottom: 24px;
}

.nav-menu .active {
  background: #1890ff;
  color: #fff;
}

.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.filter-row {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.table-wrapper {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.order-table {
  width: 100%;
  border-collapse: collapse;
}

.order-table th,
.order-table td {
  padding: 12px 10px;
  border-bottom: 1px solid #f0f0f0;
  text-align: left;
}

.order-table th {
  background: #f9fafb;
}

.status-select {
  width: 100px;
  margin: 0 8px;
}

.status-select :deep(.ant-select-selector) {
  font-size: 13px;
  padding: 2px 8px;
  border-radius: 4px;
  border-color: #d9d9d9;
}

.status-select :deep(.ant-select-selection-item) {
  font-weight: 500;
  color: #1890ff;
}

.status-select :deep(.ant-select-arrow) {
  color: #1890ff;
}
</style>
