<template>
  <div class="dashboard">
    <div class="nav-menu">
      <a-button type="text" class="active">统计概览</a-button>
      <a-button type="text" @click="$router.push('/')">商品管理</a-button>
      <a-button type="text" @click="$router.push('/orders')">订单管理</a-button>
      <a-button type="text" @click="$router.push('/stores')">门店管理</a-button>
    </div>
    <div class="header">
      <h1>统计概览</h1>
      <p>查看餐厅运营数据</p>
    </div>
    <div class="stats-grid">
      <div class="stat-card">
        <h3>总订单数</h3>
        <div class="value">{{ stats.totalOrders }}</div>
      </div>
      <div class="stat-card">
        <h3>总收入</h3>
        <div class="value">¥{{ stats.totalRevenue }}</div>
      </div>
      <div class="stat-card">
        <h3>今日订单</h3>
        <div class="value">{{ stats.todayOrders }}</div>
      </div>
      <div class="stat-card">
        <h3>今日收入</h3>
        <div class="value">¥{{ stats.todayRevenue }}</div>
      </div>
    </div>

    <div class="chart-section">
      <a-spin :spinning="loading">
      <h2>菜品销量统计</h2>
      <div class="charts-container">
        <div class="chart-item">
          <div id="salesChart" ref="chartRef" class="chart"></div>
        </div>
        <div class="chart-item">
          <div id="salesBarChart" ref="barChartRef" class="chart"></div>
        </div>
      </div>
      <div class="top-products-list">
        <div class="top-product-item" v-for="(product, index) in topProducts" :key="product.productId" @click="showProductDetail(product.productId)">
          <div class="product-rank">{{ index + 1 }}</div>
          <div class="product-info">
            <div class="product-name">{{ product.productName }}</div>
            <div class="product-stats">
              <span class="stat-item">下单: {{ product.salesCount }}次</span>
              <span class="stat-item">销售额: ¥{{ product.totalSales }}</span>
            </div>
          </div>
        </div>
      </div>
      </a-spin>
    </div>

    <a-modal v-model:open="productModalVisible" title="菜品详情" :footer="null" width="600px" class="product-modal">
      <a-spin :spinning="productLoading">
        <div v-if="productDetail" class="product-detail">
          <div class="detail-header">
            <h2>{{ productDetail.name }}</h2>
            <a-tag :color="productDetail.isNew ? 'green' : 'default'" class="type-tag">
              {{ productDetail.isNew ? '新品' : '常规' }}
            </a-tag>
          </div>
          <div class="detail-content">
            <div class="info-card">
              <div class="info-row">
                <span class="label">价格</span>
                <span class="value price">¥{{ productDetail.price }}</span>
              </div>
              <div class="info-row">
                <span class="label">分类</span>
                <span class="value">{{ productDetail.categoryName || '-' }}</span>
              </div>
              <div class="info-row">
                <span class="label">描述</span>
                <span class="value description">{{ productDetail.description || '暂无描述' }}</span>
              </div>
              <div class="info-row">
                <span class="label">下单量</span>
                <span class="value sales-count">{{ productDetail.salesCount || 0 }}次</span>
              </div>
              <div class="info-row">
                <span class="label">销售额</span>
                <span class="value sales-amount">¥{{ productDetail.totalSales || 0 }}</span>
              </div>
              <div v-if="productDetail.status === 'ACTIVE'" class="info-row">
                <span class="label">状态</span>
                <a-tag color="green" class="status-tag">
                  在售
                </a-tag>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="empty-detail">暂无菜品信息</div>
      </a-spin>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import { message } from 'ant-design-vue';
import { fetchOrders, fetchProductById, getAuthHeaders } from '../api';
import * as echarts from 'echarts';

const stats = ref({
  totalOrders: 0,
  totalRevenue: 0,
  todayOrders: 0,
  todayRevenue: 0,
});

const topProducts = ref([]);
const loading = ref(false);

const productModalVisible = ref(false);
const productLoading = ref(false);
const productDetail = ref(null);
const chartRef = ref(null);
let chartInstance = null;
const barChartRef = ref(null);
let barChartInstance = null;

function formatDate(value) {
  if (!value) return '-';
  return value.replace('T', ' ').split('.')[0];
}

async function showProductDetail(productId) {
  productModalVisible.value = true;
  productLoading.value = true;
  productDetail.value = null;
  try {
    const response = await fetch(`/api/products/${productId}`, {
      headers: { ...getAuthHeaders() }
    });
    if (response.ok) {
      const productData = await response.json();
      // 从 topProducts 中查找对应的销量数据
      const productStats = topProducts.value.find(p => p.productId == productId);
      if (productStats) {
        productData.salesCount = productStats.salesCount;
        productData.totalSales = productStats.totalSales;
      }
      productDetail.value = productData;
    } else {
      message.error('获取菜品详情失败');
    }
  } catch (error) {
    console.error('获取菜品详情失败:', error);
    message.error('获取菜品详情失败');
  } finally {
    productLoading.value = false;
  }
}

async function loadStats() {
  loading.value = true;
  try {
    const orders = await fetchOrders();

    const totalOrders = orders.length;
    const totalRevenue = orders.reduce((sum, order) => sum + order.totalPrice, 0);

    const today = new Date().toISOString().split('T')[0];
    const todayOrders = orders.filter(order => order.createdAt && order.createdAt.startsWith(today)).length;
    const todayRevenue = orders.filter(order => order.createdAt && order.createdAt.startsWith(today))
      .reduce((sum, order) => sum + order.totalPrice, 0);

    stats.value = { totalOrders, totalRevenue, todayOrders, todayRevenue };
  } catch (error) {
    console.error('加载订单统计数据失败:', error);
  }

  try {
    const popularResponse = await fetch('/api/analysis/popular-products?limit=10', {
      headers: { ...getAuthHeaders() }
    });
    if (popularResponse.ok) {
      const popularData = await popularResponse.json();
      topProducts.value = popularData;
    }
  } catch (error) {
    console.error('获取菜品销量数据失败:', error);
    topProducts.value = [];
  } finally {
    loading.value = false;
  }
}

function initChart() {
  if (chartRef.value) {
    chartInstance = echarts.init(chartRef.value);
    updateChart();
  }
  if (barChartRef.value) {
    barChartInstance = echarts.init(barChartRef.value);
    updateBarChart();
  }
}

function updateChart() {
  if (!chartInstance) return;
  
  // 获取销量前五的菜品数据
  const top5Products = topProducts.value.slice(0, 5);
  
  const option = {
    title: {
      text: '销量前五菜品',
      left: 'center'
    },
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}次 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      data: top5Products.map(p => p.productName)
    },
    series: [
      {
        name: '销量',
        type: 'pie',
        radius: '70%',
        center: ['50%', '60%'],
        data: top5Products.map(p => ({
          value: p.salesCount,
          name: p.productName
        })),
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  };
  
  chartInstance.setOption(option);
}

function updateBarChart() {
  if (!barChartInstance) return;
  
  // 获取销量前五的菜品数据
  const top5Products = topProducts.value.slice(0, 5);
  
  const option = {
    title: {
      text: '销量前五菜品',
      left: 'center'
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: top5Products.map(p => p.productName),
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value',
      name: '销量（次）'
    },
    series: [
      {
        name: '销量',
        type: 'bar',
        data: top5Products.map(p => p.salesCount),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        },
        label: {
          show: true,
          position: 'top'
        }
      }
    ]
  };
  
  barChartInstance.setOption(option);
}

// 监听topProducts变化，更新图表
watch(topProducts, () => {
  updateChart();
  updateBarChart();
}, { deep: true });

onMounted(() => {
  loadStats();
  // 延迟初始化图表，确保DOM已渲染
  setTimeout(() => {
    initChart();
  }, 100);
});

// 窗口大小变化时，重新调整图表大小
window.addEventListener('resize', () => {
  if (chartInstance) {
    chartInstance.resize();
  }
  if (barChartInstance) {
    barChartInstance.resize();
  }
});
</script>

<style scoped>
.dashboard {
  padding: 24px;
}
.nav-menu {
  margin-bottom: 24px;
}
.nav-menu .active {
  background: #1890ff;
  color: #fff;
}
.header {
  margin-bottom: 24px;
}
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 32px;
}
.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}
.stat-card h3 {
  margin: 0 0 12px 0;
  color: #666;
}
.value {
  font-size: 32px;
  font-weight: bold;
  color: #1890ff;
}
.chart-section {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.charts-container {
  display: flex;
  gap: 20px;
  margin-bottom: 32px;
  height: 400px;
}

.chart-item {
  flex: 1;
  height: 100%;
}

.chart {
  width: 100%;
  height: 100%;
}

.top-products-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.top-product-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background: #fafafa;
  border-radius: 8px;
  transition: all 0.3s ease;
}
.top-product-item:hover {
  background: #f0f0f0;
  transform: translateX(4px);
}
.product-rank {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ffd93d, #ff9500);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 18px;
  margin-right: 12px;
  flex-shrink: 0;
}
.product-info {
  flex: 1;
}
.product-name {
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
  font-size: 16px;
}
.product-stats {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}
.stat-item {
  font-size: 12px;
  color: #666;
  background: #e8f4ff;
  padding: 4px 8px;
  border-radius: 4px;
}

.top-product-item {
  cursor: pointer;
  transition: all 0.3s ease;
}

.top-product-item:hover {
  transform: translateX(8px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.product-modal {
  border-radius: 12px;
  overflow: hidden;
}

.product-detail {
  padding: 24px 0;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 2px solid #f0f0f0;
}

.detail-header h2 {
  margin: 0;
  color: #333;
  font-size: 20px;
  font-weight: 600;
}

.type-tag {
  font-size: 14px;
  padding: 4px 12px;
  border-radius: 12px;
}

.detail-content {
  display: flex;
  justify-content: center;
}

.info-card {
  width: 100%;
  max-width: 480px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.info-row {
  display: flex;
  align-items: flex-start;
  margin-bottom: 20px;
  gap: 24px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-row .label {
  width: 80px;
  color: #666;
  font-weight: 500;
  flex-shrink: 0;
  font-size: 14px;
}

.info-row .value {
  color: #333;
  flex: 1;
  font-size: 16px;
  line-height: 1.4;
}

.info-row .price {
  color: #ff4d4f;
  font-size: 24px;
  font-weight: bold;
  font-family: 'Arial', sans-serif;
}

.info-row .description {
  color: #555;
  font-size: 15px;
  line-height: 1.6;
}

.info-row .sales-count, .info-row .sales-amount {
  color: #1890ff;
  font-weight: 500;
  font-size: 16px;
}

.info-row .sales-amount {
  color: #52c41a;
  font-weight: 600;
}

.status-tag {
  font-size: 14px;
  padding: 6px 16px;
  border-radius: 16px;
  font-weight: 500;
}

.empty-detail {
  text-align: center;
  color: #999;
  padding: 60px 0;
  font-size: 16px;
}

@media (max-width: 768px) {
  .info-card {
    padding: 24px;
  }
  
  .info-row {
    flex-direction: column;
    gap: 8px;
  }
  
  .info-row .label {
    width: auto;
    font-size: 13px;
  }
  
  .info-row .value {
    font-size: 15px;
  }
  
  .info-row .price {
    font-size: 20px;
  }
}
</style>