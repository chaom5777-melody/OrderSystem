<template>
  <div class="dashboard">
    <div class="nav-menu">
      <a-button type="text" @click="$router.push('/dashboard')">统计概览</a-button>
      <a-button type="text" @click="$router.push('/')">商品管理</a-button>
      <a-button type="text" @click="$router.push('/orders')">订单管理</a-button>
      <a-button type="text" class="active">门店管理</a-button>
    </div>
    <div class="header">
      <div>
        <h1>门店信息</h1>
        <p>查看并维护当前门店的营业信息。</p>
      </div>
      <a-button type="primary" @click="editStore(store)" v-if="store">
        <template #icon>
          <EditOutlined />
        </template>
        编辑门店信息
      </a-button>
    </div>
    <div class="store-info">
      <a-spin :spinning="loading">
        <div v-if="store" class="info-card">
          <a-descriptions title="门店详情" :column="2" bordered>
            <a-descriptions-item label="门店名称">{{ store.name }}</a-descriptions-item>
            <a-descriptions-item label="联系电话">{{ store.phone }}</a-descriptions-item>
            <a-descriptions-item label="门店地址" :span="2">{{ store.address }}</a-descriptions-item>
            <a-descriptions-item label="营业时间">{{ store.openingHours }}</a-descriptions-item>
            <a-descriptions-item label="营业状态">
              <a-tag :color="store.status ? 'green' : 'red'">
                {{ store.status ? '营业中' : '已关闭' }}
              </a-tag>
            </a-descriptions-item>
            <a-descriptions-item label="门店描述" :span="2">{{ store.description || '暂无描述' }}</a-descriptions-item>
            <a-descriptions-item label="创建时间">{{ store.createdAt || '-' }}</a-descriptions-item>
            <a-descriptions-item label="更新时间">{{ store.updatedAt || '-' }}</a-descriptions-item>
          </a-descriptions>
        </div>
        <div v-else class="no-store">
          <a-empty description="暂无门店信息" />
        </div>
      </a-spin>
    </div>

    <a-modal
      v-model:visible="showEditModal"
      title="编辑门店信息"
      @ok="handleEdit"
      @cancel="handleCancel"
      :width="600"
    >
      <a-form :model="form" layout="vertical">
        <a-form-item label="门店名称">
          <a-input v-model:value="form.name" placeholder="请输入门店名称" />
        </a-form-item>
        <a-form-item label="地址">
          <a-input v-model:value="form.address" placeholder="请输入门店地址" />
        </a-form-item>
        <a-form-item label="电话">
          <a-input v-model:value="form.phone" placeholder="请输入联系电话" />
        </a-form-item>
        <a-form-item label="营业状态">
          <a-switch v-model:checked="form.status" />
        </a-form-item>
        <a-form-item label="描述">
          <a-textarea v-model:value="form.description" placeholder="请输入门店描述" />
        </a-form-item>
        <a-form-item label="营业时间">
          <a-input v-model:value="form.openingHours" placeholder="例如: 09:00-22:00" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { EditOutlined } from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';
import { fetchStores, updateStore } from '../api.js';

const store = ref(null);
const loading = ref(false);
const showEditModal = ref(false);
const form = ref({
  id: null,
  name: '',
  address: '',
  phone: '',
  status: true,
  description: '',
  openingHours: '',
});

function buildForm(record) {
  return {
    id: record?.id ?? null,
    name: record?.name ?? '',
    address: record?.address ?? '',
    phone: record?.phone ?? '',
    status: !!record?.status,
    description: record?.description ?? '',
    openingHours: record?.openingHours ?? '',
  };
}

async function loadStore() {
  loading.value = true;
  try {
    const data = await fetchStores();
    if (data && data.length > 0) {
      store.value = data[0];
      form.value = buildForm(data[0]);
    } else {
      store.value = null;
      form.value = buildForm(null);
    }
  } catch (error) {
    console.error('获取门店信息失败:', error);
    message.error('获取门店信息失败');
  } finally {
    loading.value = false;
  }
}

function editStore(record) {
  form.value = buildForm(record);
  showEditModal.value = true;
}

async function handleEdit() {
  if (!form.value.id) {
    message.error('未找到可编辑的门店记录');
    return;
  }

  loading.value = true;
  try {
    await updateStore(form.value.id, form.value);
    message.success('更新成功');
    showEditModal.value = false;
    await loadStore();
  } catch (error) {
    console.error('更新失败:', error);
    message.error('更新失败');
  } finally {
    loading.value = false;
  }
}

function handleCancel() {
  showEditModal.value = false;
  form.value = buildForm(store.value);
}

onMounted(() => {
  loadStore();
});
</script>

<style scoped>
.dashboard {
  padding: 20px;
  background: #f5f5f5;
  min-height: 100vh;
}

.nav-menu {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e8e8e8;
}

.nav-menu .active {
  color: #1890ff;
  border-bottom: 2px solid #1890ff;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header h1 {
  margin: 0;
  color: #333;
}

.header p {
  margin: 8px 0 0 0;
  color: #666;
}

.store-info {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.info-card {
  max-width: 800px;
}

.no-store {
  padding: 60px 0;
  text-align: center;
}

@media (max-width: 768px) {
  .header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .nav-menu {
    flex-wrap: wrap;
  }
}
</style>
