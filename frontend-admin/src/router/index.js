import { createRouter, createWebHistory } from 'vue-router';
import { isLoggedIn } from '../api.js';

const Login = () => import('../views/Login.vue');
const AdminDashboard = () => import('../views/AdminDashboard.vue');
const Dashboard = () => import('../views/Dashboard.vue');
const OrderManagement = () => import('../views/OrderManagement.vue');
const OrderDetail = () => import('../views/OrderDetail.vue');
const StoreManagement = () => import('../views/StoreManagement.vue');

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { requiresAuth: false },
  },
  {
    path: '/',
    name: 'AdminDashboard',
    component: AdminDashboard,
    meta: { requiresAuth: true },
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: Dashboard,
    meta: { requiresAuth: true },
  },
  {
    path: '/orders',
    name: 'Orders',
    component: OrderManagement,
    meta: { requiresAuth: true },
  },
  {
    path: '/orders/:id',
    name: 'OrderDetail',
    component: OrderDetail,
    props: true,
    meta: { requiresAuth: true },
  },
  {
    path: '/stores',
    name: 'Stores',
    component: StoreManagement,
    meta: { requiresAuth: true },
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  const loggedIn = isLoggedIn();

  if (to.meta.requiresAuth && !loggedIn) {
    next('/login');
  } else if (to.path === '/login' && loggedIn) {
    next('/dashboard');
  } else {
    next();
  }
});

export default router;