//导入vue-router
import {createRouter, createWebHistory} from "vue-router";
import {useTokenStore} from '@/stores/token.js';
//导入相关组件 懒加载，防止初始化时后循环依赖
const LoginVue = () => import('@/views/Login.vue');
const LayoutVue = () => import('@/views/Layout.vue');
const ArticleCategoryVue = () => import('@/views/article/ArticleCategory.vue');
const ArticleManageVue = () => import('@/views/article/ArticleManage.vue');
const UserInfoVue = () => import('@/views/user/UserInfo.vue');
const UserAvatarVue = () => import('@/views/user/UserAvatar.vue');
const UserResetPasswordVue = () => import('@/views/user/UserResetPassword.vue');


//定义路由关系
const routes = [
    {path: '/login', component: LoginVue},
    {
        path: '/', component: LayoutVue,
        //重定向
        redirect: '/article/manage',
        //子路由
        children: [
            {path: '/article/category', component: ArticleCategoryVue},
            {path: '/article/manage', component: ArticleManageVue},
            {path: '/user/info', component: UserInfoVue},
            {path: '/user/avatar', component: UserAvatarVue},
            {path: '/user/password', component: UserResetPasswordVue},
        ]
    }
]

//创建路由器
const router = createRouter({
    history: createWebHistory(),
    routes: routes
})
// 本地退出后，返回上一页或直接输入个人中心地址，也必须重新登录。
router.beforeEach(to => {
    if (to.path !== '/login' && !useTokenStore().token) return '/login';
});
export default router
