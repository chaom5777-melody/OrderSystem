<template>
  <a-layout class="app-layout">
    <a-layout-header class="header-bar" v-if="!isLoginPage">
      <div class="logo">餐厅管理后台</div>
      <div class="user-info">
        <a-dropdown>
          <span class="username">
            {{ adminInfo?.nickname || adminInfo?.username }}
            <DownOutlined />
          </span>
          <template #overlay>
            <a-menu @click="handleMenuClick">
              <a-menu-item key="profile">
                <UserOutlined /> 个人信息
              </a-menu-item>
              <a-menu-item key="nickname">
                <EditOutlined /> 修改昵称
              </a-menu-item>
              <a-menu-item key="password">
                <LockOutlined /> 修改密码
              </a-menu-item>
              <a-menu-divider />
              <a-menu-item key="logout">
                <LogoutOutlined /> 退出登录
              </a-menu-item>
            </a-menu>
          </template>
        </a-dropdown>
      </div>
    </a-layout-header>
    <a-layout-content class="app-content" :class="{ 'login-content': isLoginPage }">
      <router-view />
    </a-layout-content>

    <a-modal v-model:open="profileModalVisible" title="个人信息" :footer="null">
      <a-descriptions :column="1" bordered>
        <a-descriptions-item label="用户名">{{ adminInfo?.username }}</a-descriptions-item>
        <a-descriptions-item label="昵称">{{ adminInfo?.nickname || '未设置' }}</a-descriptions-item>
      </a-descriptions>
    </a-modal>

    <a-modal v-model:open="nicknameModalVisible" title="修改昵称" @ok="submitNickname">
      <a-form layout="vertical">
        <a-form-item label="新昵称">
          <a-input v-model:value="nicknameForm.nickname" placeholder="请输入新昵称" />
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal v-model:open="passwordModalVisible" title="修改密码" @ok="submitPassword">
      <a-form layout="vertical">
        <a-form-item label="原密码">
          <a-input-password v-model:value="passwordForm.oldPassword" placeholder="请输入原密码" />
        </a-form-item>
        <a-form-item label="新密码">
          <a-input-password v-model:value="passwordForm.newPassword" placeholder="请输入新密码（至少6位）" />
        </a-form-item>
        <a-form-item label="确认新密码">
          <a-input-password v-model:value="passwordForm.confirmPassword" placeholder="请再次输入新密码" />
        </a-form-item>
      </a-form>
    </a-modal>
  </a-layout>
</template>

<script setup>
import { ref, reactive, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { getAdminInfo, logout, updateAdminProfile, updateAdminPassword } from './api.js';
import { message } from 'ant-design-vue';
import { DownOutlined, UserOutlined, EditOutlined, LockOutlined, LogoutOutlined } from '@ant-design/icons-vue';

const route = useRoute();
const router = useRouter();

const adminInfo = ref(getAdminInfo());

const isLoginPage = computed(() => route.path === '/login');

const profileModalVisible = ref(false);
const nicknameModalVisible = ref(false);
const passwordModalVisible = ref(false);

const nicknameForm = reactive({ nickname: '' });
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' });

const handleMenuClick = ({ key }) => {
  switch (key) {
    case 'profile':
      profileModalVisible.value = true;
      break;
    case 'nickname':
      nicknameForm.nickname = adminInfo.value?.nickname || '';
      nicknameModalVisible.value = true;
      break;
    case 'password':
      passwordForm.oldPassword = '';
      passwordForm.newPassword = '';
      passwordForm.confirmPassword = '';
      passwordModalVisible.value = true;
      break;
    case 'logout':
      handleLogout();
      break;
  }
};

const submitNickname = async () => {
  if (!nicknameForm.nickname.trim()) {
    message.warning('请输入昵称');
    return;
  }
  try {
    await updateAdminProfile(adminInfo.value.adminId, nicknameForm.nickname);
    const newInfo = { ...adminInfo.value, nickname: nicknameForm.nickname };
    localStorage.setItem('adminInfo', JSON.stringify(newInfo));
    adminInfo.value = newInfo;
    message.success('昵称修改成功');
    nicknameModalVisible.value = false;
  } catch (error) {
    message.error(error.message || '修改昵称失败');
  }
};

const submitPassword = async () => {
  if (!passwordForm.oldPassword) {
    message.warning('请输入原密码');
    return;
  }
  if (!passwordForm.newPassword) {
    message.warning('请输入新密码');
    return;
  }
  if (passwordForm.newPassword.length < 6) {
    message.warning('新密码长度不能少于6位');
    return;
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    message.warning('两次输入的新密码不一致');
    return;
  }
  try {
    await updateAdminPassword(adminInfo.value.adminId, passwordForm.oldPassword, passwordForm.newPassword);
    message.success('密码修改成功，请重新登录');
    passwordModalVisible.value = false;
    handleLogout();
  } catch (error) {
    message.error(error.message || '修改密码失败');
  }
};

const handleLogout = () => {
  logout();
  message.success('已退出登录');
  router.push('/login');
};
</script>

<style>
html, body, #app {
  margin: 0;
  padding: 0;
  min-height: 100%;
}
.app-layout {
  min-height: 100vh;
}
.header-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  background: #001529;
}
.logo {
  color: #fff;
  font-size: 18px;
  font-weight: bold;
}
.user-info {
  display: flex;
  align-items: center;
  color: #fff;
}
.username {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
}
.username:hover {
  opacity: 0.8;
}
.app-content {
  padding: 24px;
  background: #f0f2f5;
}
.login-content {
  padding: 0;
}
</style>