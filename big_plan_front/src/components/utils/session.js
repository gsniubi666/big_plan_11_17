import { nextTick } from 'vue';
import { useTokenStore } from '@/stores/token.js';
import { useUserInfoStore } from '@/stores/user.js';

// 退出、密码修改成功和登录过期共用：先清内存，再清持久化，防止刷新恢复旧用户。
export const clearSession = async () => {
  useTokenStore().removeToken();
  useUserInfoStore().removeInfo();
  // 持久化插件通过订阅写 localStorage，等待这一轮写入完成后再删除对应 key。
  await nextTick();
  for (const key of ['pinia-token', 'pinia-userInfo', 'token', 'userInfo']) {
    localStorage.removeItem(key);
  }
};
