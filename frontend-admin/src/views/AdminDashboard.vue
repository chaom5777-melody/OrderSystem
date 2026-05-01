<template>
  <div class="admin-dashboard">
    <div class="nav-menu">
      <a-button type="text" @click="$router.push('/dashboard')">统计概览</a-button>
      <a-button type="text" class="active">菜品管理</a-button>
      <a-button type="text" @click="$router.push('/orders')">订单管理</a-button>
      <a-button type="text" @click="$router.push('/stores')">门店管理</a-button>
    </div>

    <div class="header-row">
      <div>
        <h1>菜品管理</h1>
        <p>在这里维护菜品资料、分类和图片资源。</p>
      </div>
      <div class="header-actions">
        <a-select v-model:value="categoryFilter" style="width: 140px" @change="handleFilterChange">
          <a-select-option :value="ALL_CATEGORY">全部分类</a-select-option>
          <a-select-option v-for="category in categories" :key="category.id" :value="category.id">
            {{ category.name }}
          </a-select-option>
        </a-select>
        <a-select v-model:value="filterType" style="width: 140px" @change="handleFilterChange">
          <a-select-option value="all">全部菜品</a-select-option>
          <a-select-option value="new">仅新品</a-select-option>
          <a-select-option value="normal">非新品</a-select-option>
        </a-select>
        <a-button type="default" @click="openCategoryModal()">
          <PlusOutlined /> 分类管理
        </a-button>
        <a-button type="primary" @click="openModal()">新增菜品</a-button>
      </div>
    </div>

    <div class="table-wrapper">
      <a-spin :spinning="loading">
        <table class="product-table">
          <thead>
            <tr>
              <th>图片</th>
              <th>名称</th>
              <th>描述</th>
              <th>分类</th>
              <th>价格</th>
              <th>新品</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="product in products" :key="product.id">
              <td>
                <div class="table-image">
                  <img v-if="product.imageUrl" :src="getPreviewUrl(product.imageUrl)" :alt="product.name" />
                  <span v-else>暂无</span>
                </div>
              </td>
              <td>{{ product.name }}</td>
              <td class="description-cell">{{ product.description || '暂无描述' }}</td>
              <td>{{ product.categoryName || '未分类' }}</td>
              <td>¥{{ product.price }}</td>
              <td>
                <a-badge :status="product.isNew ? 'success' : 'default'" :text="product.isNew ? '是' : '否'" />
              </td>
              <td>
                <a-button type="link" @click="openModal(product)">编辑</a-button>
                <a-button type="link" danger @click="deleteItem(product.id)">删除</a-button>
              </td>
            </tr>
          </tbody>
        </table>
      </a-spin>
    </div>

    <div class="pagination-wrapper">
      <a-pagination
        v-model:current="currentPage"
        :total="totalProducts"
        :pageSize="pageSize"
        :show-size-changer="false"
        :show-total="(total) => `共 ${total} 条 / 每页 ${pageSize} 条`"
        show-quick-jumper
        @change="handlePageChange"
      />
    </div>

    <a-modal v-model:open="modalVisible" :confirm-loading="saving" title="菜品信息" @ok="submitForm" @cancel="closeModal">
      <a-form layout="vertical">
        <a-form-item label="名称">
          <a-input v-model:value="form.name" placeholder="请输入菜品名称" />
        </a-form-item>
        <a-form-item label="描述">
          <a-textarea v-model:value="form.description" rows="3" placeholder="请输入菜品描述" />
        </a-form-item>
        <a-form-item label="价格">
          <a-input-number v-model:value="form.price" :min="0.01" :precision="2" style="width: 100%" />
        </a-form-item>
        <a-form-item label="分类">
          <a-select v-model:value="form.categoryId" allow-clear placeholder="请选择分类" style="width: 100%">
            <a-select-option v-for="category in categories" :key="category.id" :value="category.id">
              {{ category.name }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="图片">
          <div class="image-upload-container">
            <div v-if="form.imageUrl" class="image-preview-card">
              <img :src="getPreviewUrl(form.imageUrl)" alt="菜品图片" />
              <div class="image-preview-meta">
                <span class="image-path">{{ form.imageUrl }}</span>
                <a-space>
                  <a-upload :show-upload-list="false" :before-upload="beforeUpload" :custom-request="handleUploadRequest">
                    <a-button>重新上传</a-button>
                  </a-upload>
                  <a-button danger @click="removeImage" :loading="uploading">删除图片</a-button>
                </a-space>
              </div>
            </div>
            <div v-else class="upload-area">
              <a-upload :show-upload-list="false" :before-upload="beforeUpload" :custom-request="handleUploadRequest">
                <button class="upload-trigger" type="button" :disabled="uploading">
                  <upload-outlined />
                  <span>{{ uploading ? '上传中...' : '点击上传菜品图片' }}</span>
                </button>
              </a-upload>
              <p class="upload-hint">支持 JPG、PNG 格式，图片会保存到服务器并把访问路径写入数据库。</p>
            </div>
          </div>
        </a-form-item>
        <a-form-item label="新品">
          <a-checkbox v-model:checked="form.isNew">标记为新品</a-checkbox>
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal v-model:open="categoryModalVisible" title="分类管理" @ok="handleCategoryOk" @cancel="closeCategoryModal">
      <div class="category-list-section">
        <h3>现有分类</h3>
        <div v-if="categories.length > 0" class="category-list">
          <div v-for="category in categories" :key="category.id" class="category-item">
            <div class="category-info">
              <span class="category-name">{{ category.name }}</span>
              <span class="category-desc">{{ category.description || '暂无描述' }}</span>
            </div>
            <div class="category-actions">
              <a-button type="link" @click="editCategory(category)">
                <EditOutlined />
              </a-button>
              <a-button type="link" danger @click="deleteCategoryItem(category.id)">
                <DeleteOutlined />
              </a-button>
            </div>
          </div>
        </div>
        <a-empty v-else description="暂无分类" />

        <div v-if="!showCategoryForm" style="margin-top: 16px;">
          <a-button type="primary" block @click="showAddCategoryForm">
            <PlusOutlined /> 新增分类
          </a-button>
        </div>

        <div v-if="showCategoryForm" class="category-form">
          <a-divider />
          <a-form layout="vertical">
            <a-form-item label="分类名称">
              <a-input v-model:value="categoryForm.name" placeholder="请输入分类名称" />
            </a-form-item>
            <a-form-item label="分类描述">
              <a-textarea v-model:value="categoryForm.description" rows="3" placeholder="请输入分类描述" />
            </a-form-item>
            <a-form-item>
              <a-space>
                <a-button type="primary" @click="submitCategoryForm">确定</a-button>
                <a-button @click="cancelCategoryForm">取消</a-button>
              </a-space>
            </a-form-item>
          </a-form>
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { message } from 'ant-design-vue';
import { UploadOutlined, PlusOutlined, DeleteOutlined, EditOutlined } from '@ant-design/icons-vue';
import {
  fetchProducts,
  saveProduct,
  removeProduct,
  uploadImage,
  deleteImage,
  fetchCategories,
  createCategory,
  updateCategory,
  deleteCategory,
  normalizeImageUrl
} from '../api';

const ALL_CATEGORY = 'all';

const products = ref([]);
const categories = ref([]);
const loading = ref(false);
const saving = ref(false);
const uploading = ref(false);
const modalVisible = ref(false);
const categoryModalVisible = ref(false);
const showCategoryForm = ref(false);
const form = ref(createEmptyForm());
const categoryForm = ref({ id: null, name: '', description: '' });
const filterType = ref('all');
const categoryFilter = ref(ALL_CATEGORY);
const currentPage = ref(1);
const pageSize = ref(10);
const totalProducts = ref(0);

function createEmptyForm() {
  return {
    id: null,
    name: '',
    description: '',
    price: 0,
    imageUrl: '',
    isNew: true,
    categoryId: null
  };
}

function resetForm() {
  form.value = createEmptyForm();
}

function resetCategoryForm() {
  categoryForm.value = { id: null, name: '', description: '' };
  showCategoryForm.value = false;
}

function getPreviewUrl(url) {
  return normalizeImageUrl(url);
}

function handlePageChange(page) {
  currentPage.value = page;
  loadProducts();
}

function handleFilterChange() {
  currentPage.value = 1;
  loadProducts();
}

function showAddCategoryForm() {
  categoryForm.value = { id: null, name: '', description: '' };
  showCategoryForm.value = true;
}

function editCategory(category) {
  categoryForm.value = { ...category };
  showCategoryForm.value = true;
}

function cancelCategoryForm() {
  resetCategoryForm();
}

function handleCategoryOk() {
  if (showCategoryForm.value) {
    submitCategoryForm();
    return;
  }
  categoryModalVisible.value = false;
}

async function loadProducts() {
  loading.value = true;
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value
    };

    if (filterType.value === 'new') {
      params.isNew = true;
    } else if (filterType.value === 'normal') {
      params.isNew = false;
    }

    if (categoryFilter.value !== ALL_CATEGORY) {
      params.categoryId = categoryFilter.value;
    }

    const response = await fetchProducts(params);
    totalProducts.value = response.total || 0;
    products.value = (response.data || []).map(item => ({
      ...item,
      imageUrl: item.imageUrl ? item.imageUrl.replace(/\\/g, '/') : ''
    }));
  } catch (error) {
    message.error(error.message || '加载菜品失败');
  } finally {
    loading.value = false;
  }
}

async function loadCategories() {
  try {
    categories.value = await fetchCategories();
  } catch (error) {
    message.error(error.message || '加载分类失败');
  }
}

function openModal(product = null) {
  if (product) {
    form.value = {
      id: product.id,
      name: product.name,
      description: product.description || '',
      price: Number(product.price) || 0,
      imageUrl: product.imageUrl || '',
      isNew: !!product.isNew,
      categoryId: product.categoryId ?? null
    };
  } else {
    resetForm();
  }
  modalVisible.value = true;
}

function openCategoryModal() {
  showCategoryForm.value = false;
  categoryModalVisible.value = true;
}

function closeCategoryModal() {
  categoryModalVisible.value = false;
  resetCategoryForm();
}

function closeModal() {
  modalVisible.value = false;
  uploading.value = false;
  resetForm();
}

async function submitForm() {
  if (!form.value.name || form.value.price == null || form.value.price <= 0) {
    message.warning('请填写菜品名称和有效价格');
    return;
  }

  saving.value = true;
  try {
    const submitData = {
      ...form.value,
      imageUrl: form.value.imageUrl ? form.value.imageUrl.replace(/\\/g, '/') : '',
      categoryId: form.value.categoryId || null
    };
    await saveProduct(submitData);
    message.success('保存成功');
    closeModal();
    await loadProducts();
  } catch (error) {
    message.error(error.message || '保存菜品失败');
  } finally {
    saving.value = false;
  }
}

async function deleteItem(id) {
  try {
    await removeProduct(id);
    message.success('删除成功');
    await loadProducts();
  } catch (error) {
    message.error(error.message || '删除失败');
  }
}

async function submitCategoryForm() {
  if (!categoryForm.value.name) {
    message.warning('请填写分类名称');
    return;
  }

  try {
    if (categoryForm.value.id) {
      await updateCategory(categoryForm.value.id, categoryForm.value.name, categoryForm.value.description);
      message.success('分类更新成功');
    } else {
      await createCategory(categoryForm.value.name, categoryForm.value.description);
      message.success('分类创建成功');
    }
    closeCategoryModal();
    await loadCategories();
  } catch (error) {
    message.error(error.message || (categoryForm.value.id ? '更新分类失败' : '创建分类失败'));
  }
}

async function deleteCategoryItem(id) {
  try {
    await deleteCategory(id);
    message.success('分类删除成功');
    await loadCategories();
    await loadProducts();
  } catch (error) {
    message.error(error.message || '删除分类失败');
  }
}

function beforeUpload(file) {
  const isAllowedType = ['image/jpeg', 'image/png', 'image/jpg'].includes(file.type);
  if (!isAllowedType) {
    message.error('只能上传 JPG 或 PNG 图片');
    return false;
  }

  const isLt5M = file.size / 1024 / 1024 < 5;
  if (!isLt5M) {
    message.error('图片大小不能超过 5MB');
    return false;
  }

  return true;
}

async function handleUploadRequest(options) {
  const { file, onSuccess, onError } = options;
  uploading.value = true;
  try {
    const result = await uploadImage(file);
    form.value.imageUrl = result.url;
    message.success('图片上传成功，保存菜品后将写入数据库');
    onSuccess?.(result);
  } catch (error) {
    message.error(error.message || '图片上传失败');
    onError?.(error);
  } finally {
    uploading.value = false;
  }
}

async function removeImage() {
  if (!form.value.imageUrl) {
    return;
  }

  try {
    await deleteImage(form.value.imageUrl);
    form.value.imageUrl = '';
    message.success('图片删除成功');
  } catch (error) {
    form.value.imageUrl = '';
    message.warning(error.message || '图片删除失败，但已从表单中移除');
  }
}

onMounted(async () => {
  await loadCategories();
  await loadProducts();
});
</script>

<style scoped>
.admin-dashboard {
  padding: 24px;
}

.nav-menu {
  margin-bottom: 24px;
}

.nav-menu .active {
  background: #1677ff;
  color: #fff;
}

.header-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 24px;
  margin-bottom: 20px;
}

.header-row h1 {
  margin: 0 0 8px;
}

.header-row p {
  margin: 0;
  color: #64748b;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.table-wrapper {
  background: #fff;
  border-radius: 18px;
  padding: 18px;
  box-shadow: 0 14px 40px rgba(15, 23, 42, 0.08);
}

.product-table {
  width: 100%;
  border-collapse: collapse;
}

.product-table th,
.product-table td {
  padding: 14px 10px;
  border-bottom: 1px solid #eef2f7;
  text-align: left;
  vertical-align: middle;
}

.product-table th {
  background: #f8fafc;
  color: #334155;
}

.description-cell {
  max-width: 280px;
  color: #64748b;
}

.table-image {
  width: 64px;
  height: 64px;
  border-radius: 14px;
  overflow: hidden;
  background: linear-gradient(135deg, #fff7ed, #ffedd5);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #f97316;
  font-size: 12px;
}

.table-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-upload-container {
  width: 100%;
}

.image-preview-card {
  display: flex;
  gap: 16px;
  padding: 14px;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  background: #f8fafc;
}

.image-preview-card img {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 14px;
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.12);
}

.image-preview-meta {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 12px;
}

.image-path {
  color: #64748b;
  word-break: break-all;
  font-size: 12px;
}

.upload-area {
  border: 1px dashed #cbd5e1;
  border-radius: 18px;
  padding: 18px;
  background: linear-gradient(180deg, #fff, #f8fafc);
}

.upload-trigger {
  width: 100%;
  border: none;
  border-radius: 14px;
  padding: 18px 16px;
  background: linear-gradient(135deg, #1677ff, #0ea5e9);
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  cursor: pointer;
}

.upload-trigger:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.upload-hint {
  margin: 12px 0 0;
  font-size: 12px;
  color: #64748b;
}

.category-list {
  margin-top: 16px;
}

.category-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  margin-bottom: 8px;
}

.category-list-section {
  max-height: 400px;
  overflow-y: auto;
}

.category-form {
  margin-top: 16px;
}

.category-info {
  flex: 1;
}

.category-name {
  font-weight: 700;
  margin-right: 16px;
}

.category-desc {
  color: #64748b;
  font-size: 12px;
}

.category-actions {
  display: flex;
  gap: 8px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
