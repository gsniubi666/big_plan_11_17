<script setup>
import { onMounted, reactive, ref, watch } from 'vue';
import { ElMessage } from 'element-plus';
import { useUserInfoStore } from '@/stores/user.js';
import { useTokenStore } from '@/stores/token.js';
import { userInfoGetService, userInfoUpdateService } from '@/components/api/user.js';

const userInfoStore = useUserInfoStore();
const tokenStore = useTokenStore();
const formRef = ref(null);
const loading = ref(false);
const saving = ref(false);
const form = reactive({ id: null, username: '', nickname: '', email: '' });
const copyInfo = () => Object.assign(form, {
  id: userInfoStore.info.id ?? null, username: userInfoStore.info.username || '',
  nickname: userInfoStore.info.nickname || '', email: userInfoStore.info.email || ''
});
// 初次进入时布局可能仍在请求用户资料，监听数据到达后再回显。
watch(() => userInfoStore.info, copyInfo, { immediate: true });
const rules = {
  nickname: [
    { required: true, message: '请输入用户昵称', trigger: 'blur' },
    { pattern: /^\S{1,10}$/, message: '昵称为 1～10 个非空白字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
};
onMounted(async () => {
  loading.value = true;
  const token = tokenStore.token;
  const initialInfo = userInfoStore.info;
  try {
    const result = await userInfoGetService();
    if (token && token === tokenStore.token && userInfoStore.info === initialInfo) {
      userInfoStore.setInfo(result.data || {});
    }
  } catch (error) { console.error('获取基本资料失败：', error); }
  finally { loading.value = false; }
});
const saveProfile = async () => {
  if (loading.value || saving.value || !formRef.value) return;
  if (!await formRef.value.validate().catch(() => false)) return;
  if (saving.value) return;
  saving.value = true;
  const token = tokenStore.token;
  const data = { id: form.id, nickname: form.nickname, email: form.email };
  try {
    await userInfoUpdateService(data);
    if (token && token === tokenStore.token) {
      // 保存成功才更新 Pinia，右上角昵称随之更新；失败不污染原资料。
      userInfoStore.setInfo({ ...userInfoStore.info, ...data });
      ElMessage.success('基本资料修改成功');
    }
  } catch (error) { console.error('修改基本资料失败：', error); }
  finally { saving.value = false; }
};
</script>

<template>
  <el-card class="user-page" shadow="never">
    <template #header><h1>基本资料</h1><p class="description">完善昵称和邮箱，用户名暂不支持修改</p></template>
    <el-form ref="formRef" v-loading="loading" :model="form" :rules="rules" label-width="90px" class="profile-form" :disabled="saving || loading" @submit.prevent="saveProfile">
      <el-form-item label="登录名称"><el-input :model-value="form.username" disabled /></el-form-item>
      <el-form-item label="用户昵称" prop="nickname"><el-input v-model="form.nickname" maxlength="10" show-word-limit placeholder="请输入用户昵称" /></el-form-item>
      <el-form-item label="用户邮箱" prop="email"><el-input v-model="form.email" placeholder="请输入邮箱" /></el-form-item>
      <el-form-item><el-button type="primary" native-type="submit" :loading="saving">提交修改</el-button><el-button @click="copyInfo(); formRef?.clearValidate()">重置</el-button></el-form-item>
    </el-form>
  </el-card>
</template>
<style scoped src="./user.css"></style>
