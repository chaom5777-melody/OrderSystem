<template>
  <div class="login-container">
    <div class="login-box">
      <h1>餐厅订单系统</h1>
      <h2>管理员登录</h2>

      <a-form :model="loginForm" @finish="handleLogin">
        <a-form-item name="username" :rules="[{ required: true, message: '请输入用户名' }]">
          <a-input v-model:value="loginForm.username" placeholder="用户名" size="large">
            <template #prefix>
              <UserOutlined />
            </template>
          </a-input>
        </a-form-item>

        <a-form-item name="password" :rules="[{ required: true, message: '请输入密码' }]">
          <a-input-password v-model:value="loginForm.password" placeholder="密码" size="large">
            <template #prefix>
              <LockOutlined />
            </template>
          </a-input-password>
        </a-form-item>

        <a-form-item>
          <a-button type="primary" html-type="submit" size="large" block :loading="loading">
            登录
          </a-button>
        </a-form-item>
      </a-form>

      <div class="register-link">
        <span>还没有账号？</span>
        <a-button type="link" @click="showRegister = true">立即注册</a-button>
      </div>
    </div>

    <a-modal v-model:open="showRegister" title="注册管理员" @ok="handleRegister" :confirmLoading="registerLoading">
      <a-form :model="registerForm" layout="vertical">
        <a-form-item label="用户名" name="username" :rules="[{ required: true, message: '请输入用户名' }]">
          <a-input v-model:value="registerForm.username" placeholder="请输入用户名" />
        </a-form-item>

        <a-form-item label="密码" name="password" :rules="[{ required: true, message: '请输入密码' }, { min: 6, message: '密码至少6位' }]">
          <a-input-password v-model:value="registerForm.password" placeholder="请输入密码" />
        </a-form-item>

        <a-form-item label="昵称" name="nickname">
          <a-input v-model:value="registerForm.nickname" placeholder="请输入昵称（可选）" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { message } from 'ant-design-vue';
import { UserOutlined, LockOutlined } from '@ant-design/icons-vue';
import { adminLogin, adminRegister } from '../api.js';
import { useRouter } from 'vue-router';

const router = useRouter();

const loginForm = reactive({
  username: '',
  password: '',
});

const registerForm = reactive({
  username: '',
  password: '',
  nickname: '',
});

const loading = ref(false);
const registerLoading = ref(false);
const showRegister = ref(false);

const handleLogin = async () => {
  loading.value = true;
  try {
    await adminLogin(loginForm.username, loginForm.password);
    message.success('登录成功');
    router.push('/dashboard');
  } catch (error) {
    message.error(error.message || '登录失败');
  } finally {
    loading.value = false;
  }
};

const handleRegister = async () => {
  if (!registerForm.username || !registerForm.password) {
    message.error('请填写完整信息');
    return;
  }

  if (registerForm.password.length < 6) {
    message.error('密码至少6位');
    return;
  }

  registerLoading.value = true;
  try {
    await adminRegister(registerForm.username, registerForm.password, registerForm.nickname);
    message.success('注册成功，请登录');
    showRegister.value = false;
    loginForm.username = registerForm.username;
    loginForm.password = '';
    registerForm.username = '';
    registerForm.password = '';
    registerForm.nickname = '';
  } catch (error) {
    message.error(error.message || '注册失败');
  } finally {
    registerLoading.value = false;
  }
};
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #ffffff;
}

.login-box {
  background: white;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  width: 400px;
}

.login-box h1 {
  text-align: center;
  color: #333;
  margin-bottom: 8px;
  font-size: 24px;
}

.login-box h2 {
  text-align: center;
  color: #666;
  margin-bottom: 30px;
  font-size: 16px;
  font-weight: normal;
}

.register-link {
  text-align: center;
  margin-top: 16px;
  color: #666;
}
</style>