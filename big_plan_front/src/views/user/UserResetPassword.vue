<script setup>
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { userPasswordUpdateService } from '@/components/api/user.js';
import { clearSession } from '@/components/utils/session.js';
import { useTokenStore } from '@/stores/token.js';

const router = useRouter();
const tokenStore = useTokenStore();
const formRef = ref(null);
const saving = ref(false);
// 字段名与后端 Map<String, String> 读取的 key 保持一致。
const form = reactive({ old_pwd: '', new_pwd: '', re_pwd: '' });
const passwordRule = message => [
  { required: true, message, trigger: 'blur' },
  { pattern: /^\S{5,16}$/, message: '密码为 5～16 位非空白字符', trigger: 'blur' }
];
const rules = {
  old_pwd: passwordRule('请输入原密码'),
  new_pwd: [...passwordRule('请输入新密码'), {
    validator: (_rule, value, callback) => callback(value === form.old_pwd ? new Error('新密码不能与原密码相同') : undefined), trigger: 'blur'
  }],
  re_pwd: [{ required: true, message: '请确认新密码', trigger: 'blur' }, {
    validator: (_rule, value, callback) => callback(value !== form.new_pwd ? new Error('两次新密码不一致') : undefined), trigger: 'blur'
  }]
};
const resetForm = () => {
  Object.assign(form, { old_pwd: '', new_pwd: '', re_pwd: '' });
  formRef.value?.clearValidate();
};
const savePassword = async () => {
  if (saving.value || !formRef.value) return;
  if (!await formRef.value.validate().catch(() => false)) return;
  if (saving.value) return;
  saving.value = true;
  const token = tokenStore.token;
  try {
    await userPasswordUpdateService({ ...form });
    if (token && token === tokenStore.token) {
      // 后端已删除 Redis 中的旧 token，前端也必须清除登录资料并重新登录。
      await clearSession();
      resetForm();
      ElMessage.success('密码修改成功，请重新登录');
      await router.replace('/login');
    }
  } catch (error) { console.error('修改密码失败：', error); }
  finally { saving.value = false; }
};
</script>

<template>
  <el-card class="user-page" shadow="never">
    <template #header><h1>重置密码</h1><p class="description">修改密码后需要重新登录，请妥善保管新密码</p></template>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="profile-form" :disabled="saving" @submit.prevent="savePassword">
      <el-form-item label="原密码" prop="old_pwd"><el-input v-model="form.old_pwd" type="password" show-password autocomplete="current-password" placeholder="请输入原密码" /></el-form-item>
      <el-form-item label="新密码" prop="new_pwd"><el-input v-model="form.new_pwd" type="password" show-password autocomplete="new-password" placeholder="请输入新密码" /></el-form-item>
      <el-form-item label="确认新密码" prop="re_pwd"><el-input v-model="form.re_pwd" type="password" show-password autocomplete="new-password" placeholder="请再次输入新密码" /></el-form-item>
      <el-form-item><el-button type="primary" native-type="submit" :loading="saving">修改密码</el-button><el-button @click="resetForm">重置</el-button></el-form-item>
    </el-form>
  </el-card>
</template>
<style scoped src="./user.css"></style>
