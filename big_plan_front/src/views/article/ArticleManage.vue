<script setup>
import {computed, onMounted, onBeforeUnmount, reactive, ref} from 'vue';
import {ElMessage, ElMessageBox} from 'element-plus';
import {Plus, View} from '@element-plus/icons-vue';
import zhCn from 'element-plus/es/locale/lang/zh-cn';
import RichTextEditor from '@/components/RichTextEditor.vue';
import {
  categoryListService, articleListService, articleAddService, articleCoverUploadService, articleDetailService,
  articleUpdateService, articleDeleteService
} from '@/components/api/article.js';

const categories = ref([]);
const articles = ref([]);
const total = ref(0);
const loading = ref(false);
const filters = reactive({categoryId: '', state: ''});
// 控件中的条件与已提交条件分开：选择后点击搜索才生效，分页沿用已提交条件。
const appliedFilters = reactive({categoryId: '', state: ''});
const pageNum = ref(1);
const pageSize = ref(10);
const categoryNames = computed(() => new Map(categories.value.map(item => [item.id, item.categoryName])));
let listRequestId = 0;
let disposed = false;

const deleteArticle = async row => {
  try {
    await ElMessageBox.confirm(
        `确定删除文章“${row.title}”吗？删除后无法恢复。`,
        '删除确认',
        {
          confirmButtonText: '删除',
          cancelButtonText: '取消',
          type: 'warning'
        }
    );
  } catch {
    return; // 取消时不发送删除请求
  }

  try {
    await articleDeleteService(row.id);
    ElMessage.success('删除成功');

    // 当前页最后一条删除后，回到上一页
    if (articles.value.length === 1 && pageNum.value > 1) {
      pageNum.value--;
    }

    await loadArticles();
  } catch (error) {
    console.error('删除文章失败：', error);
  }
};

const loadCategories = async () => {
  try {
    const result = await categoryListService();
    if (!disposed) categories.value = result.data || [];
  } catch (error) {
    // 业务失败、401 和网络错误由 request.js 统一提示，页面不重复弹出。
    console.error('加载文章分类失败：', error);
  }
};

const loadArticles = async () => {
  // 快速切换筛选、页码时，只接收最后一次请求，避免旧响应覆盖新列表。
  const requestId = ++listRequestId;
  loading.value = true;
  try {
    const result = await articleListService({
      pageNum: pageNum.value, pageSize: pageSize.value, ...appliedFilters
    });
    if (disposed || requestId !== listRequestId) return;
    articles.value = result.data.items || [];
    total.value = result.data.total || 0;
  } catch (error) {
    if (!disposed && requestId === listRequestId) {
      articles.value = [];
      total.value = 0;
    }
    console.error('加载文章列表失败：', error);
  } finally {
    if (!disposed && requestId === listRequestId) loading.value = false;
  }
};

const searchArticles = () => {
  Object.assign(appliedFilters, filters);
  pageNum.value = 1;
  return loadArticles();
};
const resetSearch = () => {
  Object.assign(filters, {categoryId: '', state: ''});
  return searchArticles();
};
const changePage = page => {
  pageNum.value = page;
  return loadArticles();
};
const changePageSize = size => {
  pageSize.value = size;
  pageNum.value = 1;
  return loadArticles();
};
const formatTime = value => value ? String(value).replace('T', ' ').slice(0, 19) : '—';

const drawerVisible = ref(false);
const formRef = ref(null);
const uploadRef = ref(null);
const uploading = ref(false);
const submitting = ref(false);
const submitState = ref('');
const form = reactive({id: null, title: '', categoryId: null, coverImg: '', content: ''});
const dirty = computed(() => Boolean(form.title || form.categoryId || form.coverImg || form.content));
const rules = {
  // 与后端 Article.title 的 ^\S{1,10}$ 保持一致，避免前端通过、后端拒绝。
  title: [
    {required: true, message: '请输入文章标题', trigger: 'blur'},
    {pattern: /^\S{1,10}$/, message: '标题须为 1～10 个非空白字符', trigger: 'blur'}
  ],
  categoryId: [{required: true, message: '请选择文章分类', trigger: 'change'}],
  coverImg: [{required: false, message: '请上传文章封面', trigger: 'change'}],
  content: [{required: true, message: '请输入文章内容', trigger: 'blur'}]
};

const openPublish = () => {
  Object.assign(form, {id: null, title: '', categoryId: null, coverImg: '', content: ''});
  drawerVisible.value = true;
  // 刷新分类选项，新增分类后不必刷新整个页面。
  void loadCategories();
};

const openEdit = async row => {
  try {
    // 编辑前查询最新详情，避免直接使用过时的列表数据
    const result = await articleDetailService(row.id);
    const article = result.data;

    Object.assign(form, {
      id: article.id,
      title: article.title,
      categoryId: article.categoryId,
      coverImg: article.coverImg,
      content: article.content
    });

    drawerVisible.value = true;
    await loadCategories();
  } catch (error) {
    // request.js 已统一提示错误
    console.error('获取文章详情失败：', error);
  }
};
const closePublish = async done => {
  if (submitting.value || uploading.value) return;
  if (dirty.value) {
    try {
      await ElMessageBox.confirm('关闭后将丢失尚未保存的文章内容，确定关闭吗？', '关闭确认', {
        type: 'warning', confirmButtonText: '确定关闭', cancelButtonText: '继续编辑'
      });
    } catch {
      return;
    }
  }
  done();
};

const uploadCover = async uploadFile => {
  const file = uploadFile.raw;
  if (!file || uploading.value || submitting.value) return;
  // 前端校验用于及时反馈；后端仍需独立校验文件类型、大小和真实内容。
  if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) {
    ElMessage.warning('请选择 JPG、PNG 或 WebP 图片');
    uploadRef.value?.clearFiles();
    return;
  }
  // 后端配置上传大小10MB 上限限制。
  if (file.size > 1024 * 1024 * 10) {
    ElMessage.warning('封面图片不能超过 10MB');
    uploadRef.value?.clearFiles();
    return;
  }
  uploading.value = true;
  try {
    const result = await articleCoverUploadService(file);
    // 数据库保存上传接口返回的访问 URL，而不是本地路径或 File 对象。
    form.coverImg = result.data;
    await formRef.value?.validateField('coverImg').catch(() => {
    });
  } catch (error) {
    console.error('上传文章封面失败：', error);
  } finally {
    uploading.value = false;
    uploadRef.value?.clearFiles();
  }
};

const submitArticle = async state => {
  if (submitting.value || uploading.value || !formRef.value) return;

  const valid = await formRef.value.validate().catch(() => false);
  if (!valid) return;

  // 异步校验结束后再次检查，避免连续点击重复提交
  if (submitting.value || uploading.value) return;

  submitting.value = true;
  submitState.value = state;

  const editing = form.id != null;

  try {
    const data = {
      title: form.title,
      categoryId: form.categoryId,
      coverImg: form.coverImg,
      content: form.content,
      state
    };

    if (editing) {
      await articleUpdateService({
        id: form.id,
        ...data
      });
    } else {
      await articleAddService(data);
    }

    ElMessage.success(
        editing
            ? '文章修改成功'
            : state === '已发布'
                ? '文章发布成功'
                : '草稿保存成功'
    );
    drawerVisible.value = false;
    if (editing) {
      // 编辑后保持当前筛选和页码
      await loadArticles();
    } else {
      await resetSearch();
    }
  } catch (error) {
    // 失败时保留表单内容，错误提示由拦截器负责
    console.error('保存文章失败：', error);
  } finally {
    submitting.value = false;
    submitState.value = '';
  }
};

const previewArticle = ref(null);
const previewVisible = ref(false);
const openPreview = row => {
  previewArticle.value = row;
  previewVisible.value = true;
};

onMounted(() => {
  void loadCategories();
  void loadArticles();
});
onBeforeUnmount(() => {
  disposed = true;
});
</script>

<template>
  <el-config-provider :locale="zhCn">
    <el-card class="article-page" shadow="never">
      <template #header>
        <div class="page-header">
          <div>
            <h1>文章管理</h1>
            <p>管理文章内容，随时发布或保存草稿</p>
          </div>
          <el-button type="primary" :icon="Plus" @click="openPublish">发布文章</el-button>
        </div>
      </template>

      <el-form :inline="true" class="filter-form" @submit.prevent="searchArticles">
        <el-form-item label="文章分类">
          <el-select v-model="filters.categoryId" placeholder="全部分类" clearable aria-label="筛选文章分类">
            <el-option v-for="item in categories" :key="item.id" :label="item.categoryName" :value="item.id"/>
          </el-select>
        </el-form-item>
        <el-form-item label="发布状态">
          <el-select v-model="filters.state" placeholder="全部状态" clearable aria-label="筛选发布状态">
            <el-option label="已发布" value="已发布"/>
            <el-option label="草稿" value="草稿"/>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="articles" row-key="id" height="100%" class="article-table">
        <el-table-column prop="title" label="文章标题" min-width="220" show-overflow-tooltip/>
        <el-table-column label="分类" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ categoryNames.get(row.categoryId) || '未找到分类' }}</template>
        </el-table-column>
        <el-table-column label="发表时间" min-width="190">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.state === '已发布' ? 'success' : 'info'" effect="light">{{ row.state }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column
            label="操作"
            width="200"
            fixed="right"
            align="center"
        >
          <template #default="{ row }">
            <el-button type="primary" link @click="openPreview(row)">
              查看
            </el-button>

            <el-button type="primary" link @click="openEdit(row)">
              编辑
            </el-button>

            <el-button type="danger" link @click="deleteArticle(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无文章，发布你的第一篇文章吧" :image-size="120"/>
        </template>
      </el-table>

      <div class="pagination-row">
        <el-pagination
            :current-page="pageNum" :page-size="pageSize" :total="total" :page-sizes="[5, 10, 20, 50]"
            background layout="total, sizes, prev, pager, next, jumper"
            @current-change="changePage" @size-change="changePageSize"
        />
      </div>

      <!-- 挂到 body 避免卡片裁剪抽屉；关闭时销毁编辑器，下次打开不会残留正文。 -->
      <el-drawer
          v-model="drawerVisible" :title="form.id == null ? '添加文章' : '编辑文章'" size="min(960px, 100vw)"
          append-to-body destroy-on-close :before-close="closePublish"
          :close-on-click-modal="false" :close-on-press-escape="!submitting && !uploading"
          :show-close="!submitting && !uploading" class="article-drawer"
      >
        <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" :disabled="submitting" @submit.prevent>
          <el-form-item label="文章标题" prop="title">
            <el-input v-model="form.title" placeholder="请输入标题（1～10 个非空白字符）" maxlength="10" show-word-limit/>
          </el-form-item>
          <el-form-item label="文章分类" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择文章分类" style="width: 100%">
              <el-option v-for="item in categories" :key="item.id" :label="item.categoryName" :value="item.id"/>
              <template #empty><p class="select-empty">暂无分类，请先到文章分类页面添加</p></template>
            </el-select>
          </el-form-item>
          <el-form-item label="文章封面" prop="coverImg">
            <div>
              <el-upload
                  ref="uploadRef" class="cover-upload" :show-file-list="false" :auto-upload="false"
                  accept="image/jpeg,image/png,image/webp" :disabled="uploading || submitting" :on-change="uploadCover"
              >
                <div v-loading="uploading" class="cover-box">
                  <img v-if="form.coverImg" :src="form.coverImg" alt="文章封面预览"/>
                  <el-icon v-else :size="30">
                    <Plus/>
                  </el-icon>
                  <span class="cover-caption">{{ form.coverImg ? '点击更换封面' : '上传封面' }}</span>
                </div>
              </el-upload>
              <p class="field-help">支持 JPG、PNG、WebP，大小不超过 10MB</p>
            </div>
          </el-form-item>
          <el-form-item label="文章内容" prop="content">
            <RichTextEditor v-model="form.content" :disabled="submitting"/>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :disabled="uploading || submitting"
                       :loading="submitting && submitState === '已发布'" @click="submitArticle('已发布')">发布
            </el-button>
            <el-button type="info" :disabled="uploading || submitting" :loading="submitting && submitState === '草稿'"
                       @click="submitArticle('草稿')">保存草稿
            </el-button>
          </el-form-item>
        </el-form>
      </el-drawer>

      <el-dialog v-model="previewVisible" title="查看文章" width="min(800px, 94vw)" append-to-body destroy-on-close>
        <article v-if="previewArticle" class="article-preview">
          <h2>{{ previewArticle.title }}</h2>
          <p class="preview-meta">{{ categoryNames.get(previewArticle.categoryId) || '未找到分类' }} ·
            {{ formatTime(previewArticle.createTime) }} · {{ previewArticle.state }}</p>
          <img :src="previewArticle.coverImg" alt="文章封面" class="preview-cover"/>
          <RichTextEditor :model-value="previewArticle.content" readonly/>
        </article>
      </el-dialog>
    </el-card>
  </el-config-provider>
</template>

<style scoped>
.article-page {
  display: flex;
  flex-direction: column;
  flex: 1;
  width: 100%;
  min-width: 0;
  min-height: 480px;
  border: 1px solid #e8edf3;
  border-radius: 14px;
  box-shadow: 0 4px 20px rgb(27 45 75 / 4%);
}

.article-page :deep(.el-card__header) {
  flex-shrink: 0;
  padding: 24px 28px;
  border-color: #edf0f5;
}

.article-page :deep(.el-card__body) {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
  padding: 24px 28px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.page-header h1 {
  margin: 0;
  font-size: 20px;
  color: #253247;
  line-height: 1.5;
}

.page-header p {
  margin: 6px 0 0;
  color: #8590a2;
  font-size: 13px;
}

.page-header .el-button {
  flex-shrink: 0;
  border-radius: 8px;
  height: 38px;
}

.filter-form {
  flex-shrink: 0;
}

.filter-form .el-select {
  width: 200px;
}

.filter-form :deep(.el-form-item) {
  margin-right: 24px;
  margin-bottom: 20px;
}

.article-table {
  flex: 1;
  min-height: 220px;
  --el-table-header-bg-color: #f6f8fb;
  --el-table-header-text-color: #69778c;
  --el-table-text-color: #46546a;
  --el-table-border-color: #edf0f5;
}

.article-table :deep(th.el-table__cell) {
  height: 48px;
}

.article-table :deep(td.el-table__cell) {
  height: 58px;
}

.pagination-row {
  flex-shrink: 0;
  display: flex;
  justify-content: flex-end;
  padding-top: 22px;
  overflow-x: auto;
}

.cover-box {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 178px;
  height: 178px;
  color: #8c939d;
  border: 1px dashed #d9dfe8;
  border-radius: 8px;
  overflow: hidden;
  background: #fafbfd;
}

.cover-box:hover {
  border-color: #409eff;
}

.cover-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-caption {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 7px;
  font-size: 12px;
  background: rgb(245 247 250 / 92%);
  color: #637087;
}

.field-help, .select-empty {
  margin: 8px 0 0;
  color: #909399;
  font-size: 12px;
  line-height: 1.5;
}

.select-empty {
  padding: 12px;
  text-align: center;
}

.article-preview h2 {
  margin: 0 0 12px;
  color: #253247;
  overflow-wrap: anywhere;
}

.preview-meta {
  color: #909399;
  font-size: 13px;
  margin-bottom: 20px;
}

.preview-cover {
  display: block;
  max-width: 100%;
  max-height: 300px;
  object-fit: contain;
  margin-bottom: 24px;
  border-radius: 8px;
}

@media (max-width: 900px) {
  .article-page :deep(.el-card__header), .article-page :deep(.el-card__body) {
    padding: 20px;
  }

  .page-header {
    flex-wrap: wrap;
  }

  .filter-form .el-select {
    width: 170px;
  }

  .pagination-row {
    justify-content: flex-start;
  }
}
</style>
