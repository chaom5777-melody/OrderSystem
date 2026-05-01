<template>
  <div class="order-detail">
    <div class="header-row">
      <div>
        <h1>订单详情</h1>
        <p>查看订单明细和当前状态。</p>
      </div>
      <a-button type="default" @click="goBack">返回</a-button>
    </div>

    <div class="info-card">
      <a-spin :spinning="loading">
        <div class="info-item"><span>订单编号：</span>{{ order.id }}</div>
        <div class="info-item"><span>状态：</span>{{ getStatusText(order.status) }}</div>
        <div class="info-item"><span>总价：</span>¥{{ order.totalPrice }}</div>
        <div class="info-item"><span>创建时间：</span>{{ formatDate(order.createdAt) }}</div>
      </a-spin>
    </div>

    <div class="items-card">
      <h2>商品明细</h2>
      <div v-if="items.length === 0" class="empty">暂无商品信息</div>
      <div v-else>
        <div class="item-row" v-for="item in items" :key="item.productId">
          <div>{{ item.name }}</div>
          <div>¥{{ item.price }} × {{ item.quantity }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { message } from 'ant-design-vue';
import { fetchOrderById } from '../api';

const router = useRouter();
const route = useRoute();
const order = ref({ id: null, status: '', totalPrice: 0, createdAt: '', itemsJson: '[]' });
const items = ref([]);
const loading = ref(false);

const STATUS_TEXT_MAP = {
  PENDING: '待支付',
  PREPARING: '备餐中',
  COMPLETED: '已完成',
  CANCELLED: '已取消',
};

function formatDate(value) {
  if (!value) return '-';
  return value.replace('T', ' ').split('.')[0];
}

function getStatusText(status) {
  return STATUS_TEXT_MAP[status] || status || '-';
}

async function loadOrder() {
  const id = route.params.id;
  if (!id) return;

  loading.value = true;
  try {
    const data = await fetchOrderById(id);
    order.value = data;
    items.value = JSON.parse(data.itemsJson || '[]');
  } catch (error) {
    message.error('加载订单详情失败');
  } finally {
    loading.value = false;
  }
}

function goBack() {
  router.back();
}

onMounted(loadOrder);
</script>

<style scoped>
.order-detail {
  padding: 24px;
}

.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.info-card,
.items-card {
  background: #fff;
  border-radius: 8px;
  padding: 18px;
  margin-bottom: 18px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.info-item {
  margin-bottom: 12px;
}

.info-item span {
  font-weight: 600;
}

.item-row {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.item-row:last-child {
  border-bottom: none;
}

.empty {
  color: #999;
}
</style>
