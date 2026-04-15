import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { pinia } from '../stores'
import AdminLayout from '../layouts/AdminLayout.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import HomeView from '../views/HomeView.vue'
import FilesView from '../views/FilesView.vue'
import TasksView from '../views/TasksView.vue'
import RecordsView from '../views/RecordsView.vue'
import StatsView from '../views/StatsView.vue'
import ProfileView from '../views/ProfileView.vue'
import AdminUsersView from '../views/admin/AdminUsersView.vue'
import AdminFilesView from '../views/admin/AdminFilesView.vue'
import AdminTasksView from '../views/admin/AdminTasksView.vue'
import AdminLogsView from '../views/admin/AdminLogsView.vue'
import AdminCleanupView from '../views/admin/AdminCleanupView.vue'
import AdminConfigView from '../views/admin/AdminConfigView.vue'
import AdminStatsView from '../views/admin/AdminStatsView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: LoginView,
      meta: { title: '登录', public: true },
    },
    {
      path: '/register',
      name: 'register',
      component: RegisterView,
      meta: { title: '注册', public: true },
    },
    {
      path: '/',
      component: AdminLayout,
      meta: { requiresAuth: true },
      children: [
        { path: '', name: 'home', component: HomeView, meta: { title: '首页' } },
        { path: 'profile', name: 'profile', component: ProfileView, meta: { title: '个人资料' } },
        { path: 'files', name: 'files', component: FilesView, meta: { title: '文件管理' } },
        { path: 'tasks', name: 'tasks', component: TasksView, meta: { title: '转换任务' } },
        { path: 'records', name: 'records', component: RecordsView, meta: { title: '转换记录' } },
        { path: 'stats', name: 'stats', component: StatsView, meta: { title: '统计分析' } },
        { path: 'admin/users', name: 'admin-users', component: AdminUsersView, meta: { title: '用户管理', requiresAdmin: true } },
        { path: 'admin/files', name: 'admin-files', component: AdminFilesView, meta: { title: '文件管理', requiresAdmin: true } },
        { path: 'admin/tasks', name: 'admin-tasks', component: AdminTasksView, meta: { title: '任务管理', requiresAdmin: true } },
        { path: 'admin/logs', name: 'admin-logs', component: AdminLogsView, meta: { title: '日志管理', requiresAdmin: true } },
        { path: 'admin/cleanup', name: 'admin-cleanup', component: AdminCleanupView, meta: { title: '清理任务', requiresAdmin: true } },
        { path: 'admin/config', name: 'admin-config', component: AdminConfigView, meta: { title: '系统参数', requiresAdmin: true } },
        { path: 'admin/stats', name: 'admin-stats', component: AdminStatsView, meta: { title: '统计分析', requiresAdmin: true } },
      ],
    },
  ],
})

router.beforeEach((to) => {
  const authStore = useAuthStore(pinia)

  if (to.meta?.public) {
    if ((to.path === '/login' || to.path === '/register') && authStore.isLoggedIn) {
      return '/'
    }
    return true
  }

  if (!authStore.isLoggedIn) {
    return {
      path: '/login',
      query: { redirect: to.fullPath },
    }
  }

  if (to.meta?.requiresAdmin && !authStore.isAdmin) {
    return '/'
  }

  return true
})

router.afterEach((to) => {
  document.title = `${to.meta?.title || '首页'} - OFD 文档转换系统`
})

export default router
