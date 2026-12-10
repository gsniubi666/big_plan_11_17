<script setup>
import {
  Management,
  Promotion,
  UserFilled,
  User,
  Crop,
  EditPen,
  SwitchButton,
  CaretBottom
} from '@element-plus/icons-vue'
import avatar from '@/assets/default.png'
import {userInfoGetService} from '@/components/api/user.js'
//导入pinia
import {useUserInfoStore} from '@/stores/user.js'
import {useTokenStore} from '@/stores/token.js'
import {clearSession} from '@/components/utils/session.js'
import {useRoute, useRouter} from 'vue-router'
import {ElMessageBox} from 'element-plus'
import {onMounted, onBeforeUnmount} from 'vue'
const userInfoStore = useUserInfoStore();
const tokenStore = useTokenStore();
const route = useRoute();
const router = useRouter();
let active = true;
onBeforeUnmount(() => { active = false; });

//获取个人信息
const getUserInf = async ()=>{
  const token = tokenStore.token;
  const initialInfo = userInfoStore.info;
  try {
    const result = await userInfoGetService();
    // 防止退出后尚未结束的请求把旧用户重新写回 Pinia。
    if (active && token && token === tokenStore.token && userInfoStore.info === initialInfo) {
      userInfoStore.setInfo(result.data || {});
    }
  } catch (error) {
    console.error('获取个人信息失败：', error);
  }
}
onMounted(getUserInf);

const handleCommand = async command => {
  const destinations = { profile: '/user/info', avatar: '/user/avatar', password: '/user/password' };
  if (destinations[command]) {
    await router.push(destinations[command]);
    return;
  }
  if (command !== 'logout') return;
  try {
    await ElMessageBox.confirm('确定退出当前账号吗？', '退出登录', {
      confirmButtonText: '退出登录', cancelButtonText: '取消', type: 'warning'
    });
  } catch { return; }
  await clearSession();
  await router.replace('/login');
};
</script>

<template>
  <el-container class="layout-container">
    <!-- 左侧菜单 -->
    <el-aside width="200px">
      <div class="el-aside__logo"></div>
      <el-menu active-text-color="#ffd04b" background-color="#232323"  text-color="#fff"
               :default-active="route.path" router>
        <el-menu-item index="/article/category">
          <el-icon>
            <Management />
          </el-icon>
          <span>文章分类</span>
        </el-menu-item>
        <el-menu-item index="/article/manage">
          <el-icon>
            <Promotion />
          </el-icon>
          <span>文章管理</span>
        </el-menu-item>
        <el-sub-menu index="/user">
          <template #title>
            <el-icon>
              <UserFilled />
            </el-icon>
            <span>个人中心</span>
          </template>
          <el-menu-item index="/user/info">
            <el-icon>
              <User />
            </el-icon>
            <span>基本资料</span>
          </el-menu-item>
          <el-menu-item index="/user/avatar">
            <el-icon>
              <Crop />
            </el-icon>
            <span>更换头像</span>
          </el-menu-item>
          <el-menu-item index="/user/password">
            <el-icon>
              <EditPen />
            </el-icon>
            <span>重置密码</span>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>
    <!-- 右侧主区域 -->
    <el-container class="workspace">
      <!-- 头部区域 -->
      <el-header>
        <div>程序员：<strong>{{ userInfoStore.info.nickname ? userInfoStore.info.nickname : userInfoStore.info.username }}</strong></div>
        <el-dropdown placement="bottom-end" @command="handleCommand">
                    <span class="el-dropdown__box">
                        <el-avatar :src="userInfoStore.info.userPic ? userInfoStore.info.userPic : avatar" />
                        <el-icon>
                            <CaretBottom />
                        </el-icon>
                    </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile" :icon="User">基本资料</el-dropdown-item>
              <el-dropdown-item command="avatar" :icon="Crop">更换头像</el-dropdown-item>
              <el-dropdown-item command="password" :icon="EditPen">重置密码</el-dropdown-item>
              <el-dropdown-item command="logout" :icon="SwitchButton">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <!-- 中间区域 -->
      <el-main>
        <div class="page-content">
          <router-view></router-view>
        </div>
      </el-main>
      <!-- 底部区域 -->
      <el-footer>大事件 ©2023 Created by 黑马程序员</el-footer>
    </el-container>
  </el-container>
</template>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
  height: 100dvh;
  width: 100%;
  min-width: 0;

  .workspace {
    min-width: 0;
    min-height: 0;
  }

  .el-main {
    display: flex;
    flex-direction: column;
    min-width: 0;
    min-height: 0;
    padding: 24px;
    background: #f4f6f9;
  }

  .page-content {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-width: 0;
    min-height: 0;
  }

  .el-aside {
    background-color: #232323;

    &__logo {
      height: 120px;
      background: url('@/assets/logo.png') no-repeat center / 120px auto;
    }

    .el-menu {
      border-right: none;
    }
  }

  .el-header {
    flex-shrink: 0;
    border-bottom: 1px solid #e8edf3;
    background-color: #fff;
    display: flex;
    align-items: center;
    justify-content: space-between;

    .el-dropdown__box {
      display: flex;
      align-items: center;

      .el-icon {
        color: #999;
        margin-left: 10px;
      }

      &:active,
      &:focus {
        outline: none;
      }
    }
  }

  .el-footer {
    height: 40px;
    flex-shrink: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 12px;
    color: #9099a8;
    background: #f4f6f9;
  }
}

@media (max-width: 900px) {
  .layout-container .el-main {
    padding: 16px;
  }
}
</style>
