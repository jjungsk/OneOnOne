import { createRouter, createWebHistory } from 'vue-router';
import Login from '../components/Login.vue';
import Home from '../components/Home.vue';
import OneOnOne from '../components/OneOnOne.vue';
import sessionService from '../services/sessionService';

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login,
  },
  {
    path: '/',
    name: 'Home',
    component: Home,
    meta: { requiresAuth: true },
  },
  {
    path: '/oneonone',
    name: 'OneOnOne',
    component: OneOnOne,
    meta: { requiresAuth: true },
  },
  {
    path: '/oneonone/:id',
    name: 'OneOnOneDetail',
    component: () => import('../components/OneOnOneDetail.vue'),
    meta: { requiresAuth: true },
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  if (to.meta.requiresAuth && !sessionService.isLoggedIn()) {
    next('/login');
  } else if (to.path === '/login' && sessionService.isLoggedIn()) {
    next('/');
  } else {
    next();
  }
});

export default router;

