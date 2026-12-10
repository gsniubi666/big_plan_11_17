<script setup>
import { computed, onBeforeUnmount, ref, shallowRef } from 'vue';
import { ElMessage } from 'element-plus';
import { Plus, Upload } from '@element-plus/icons-vue';
import { useUserInfoStore } from '@/stores/user.js';
import { useTokenStore } from '@/stores/token.js';
import { userAvatarUploadService, userAvatarUpdateService } from '@/components/api/user.js';

const userInfoStore = useUserInfoStore();
const tokenStore = useTokenStore();
const fileInput = ref(null);
const selectedFile = shallowRef(null);
const previewUrl = ref('');
const uploadedUrl = ref('');
const saving = ref(false);
const avatarUrl = computed(() => previewUrl.value || userInfoStore.info.userPic || '');
const releasePreview = () => {
  if (previewUrl.value) URL.revokeObjectURL(previewUrl.value);
  previewUrl.value = '';
};
onBeforeUnmount(releasePreview);
const selectFile = event => {
  const file = event.target.files?.[0];
  event.target.value = ''; // 同一张图片也能再次选择
  if (!file || saving.value) return;
  if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) {
    ElMessage.warning('请选择 JPG、PNG 或 WebP 图片'); return;
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.warning('头像图片不能超过 10MB'); return;
  }
  releasePreview();
  selectedFile.value = file;
  uploadedUrl.value = '';
  // 选择时只做本地预览，点击上传头像后才提交服务器。
  previewUrl.value = URL.createObjectURL(file);
};
const saveAvatar = async () => {
  if (!selectedFile.value || saving.value) return;
  saving.value = true;
  const token = tokenStore.token;
  try {
    // 两步操作：先上传文件拿 URL，再将 URL 保存为当前用户的头像。
    if (!uploadedUrl.value) {
      const result = await userAvatarUploadService(selectedFile.value);
      uploadedUrl.value = result.data;
    }
    if (!token || token !== tokenStore.token) return;
    await userAvatarUpdateService(uploadedUrl.value);
    if (token === tokenStore.token) {
      userInfoStore.setInfo({ ...userInfoStore.info, userPic: uploadedUrl.value });
      selectedFile.value = null;
      releasePreview();
      ElMessage.success('头像修改成功');
    }
  } catch (error) { console.error('修改头像失败：', error); }
  finally { saving.value = false; }
};
</script>

<template>
  <el-card class="user-page" shadow="never">
    <template #header><h1>更换头像</h1><p class="description">选择图片预览，确认后上传并保存</p></template>
    <input ref="fileInput" class="file-input" type="file" accept="image/jpeg,image/png,image/webp" :disabled="saving" aria-label="选择头像图片" @change="selectFile" />
    <div v-loading="saving" class="avatar-preview"><img v-if="avatarUrl" :src="avatarUrl" alt="头像预览" /><span v-else>请选择头像</span></div>
    <p class="avatar-help">支持 JPG、PNG、WebP，大小不超过 10MB</p>
    <div class="avatar-actions">
      <el-button type="primary" :icon="Plus" :disabled="saving" @click="fileInput?.click()">选择图片</el-button>
      <el-button type="success" :icon="Upload" :disabled="!selectedFile || saving" :loading="saving" @click="saveAvatar">上传头像</el-button>
    </div>
  </el-card>
</template>
<style scoped src="./user.css"></style>
<style scoped>
.file-input { display: none; }
.avatar-preview { display: flex; align-items: center; justify-content: center; width: min(280px, 100%); aspect-ratio: 1; border: 1px dashed #d8dfe9; border-radius: 8px; background: #f7f8fa; overflow: hidden; color: #a8abb2; font-size: 24px; }
.avatar-preview img { width: 100%; height: 100%; object-fit: cover; }
.avatar-help { color: #909399; font-size: 12px; margin: 16px 0 24px; }
.avatar-actions { display: flex; flex-wrap: wrap; gap: 12px; }
.avatar-actions .el-button { margin: 0; }
</style>
