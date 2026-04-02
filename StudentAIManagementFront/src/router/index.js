import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '仪表盘' }
      },
      {
        path: 'org',
        name: 'OrgManagement',
        component: () => import('@/views/org/OrgManagement.vue'),
        meta: { title: '组织架构' }
      },
      {
        path: 'management',
        name: 'Management',
        component: () => import('@/views/Management.vue'),
        meta: { title: '学生管理' }
      },
      {
        path: 'course',
        name: 'CourseManagement',
        component: () => import('@/views/CourseManagement.vue'),
        meta: { title: '课程管理' }
      },
      {
        path: 'student-course',
        name: 'StudentCourseManagement',
        component: () => import('@/views/StudentCourseManagement.vue'),
        meta: { title: '选课管理' }
      },
      {
        path: 'enum',
        name: 'EnumManagement',
        component: () => import('@/views/enum/EnumManagement.vue'),
        meta: { title: '枚举管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
