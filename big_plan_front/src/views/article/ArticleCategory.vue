<script setup>
import {ref, reactive, nextTick, onMounted} from 'vue';
import {ElMessage, ElMessageBox} from 'element-plus';
import {Edit, Delete, Plus} from '@element-plus/icons-vue';
import request from '@/components/utils/request.js';

// 分类列表
const categoryList = ref([]);
const loading = ref(false);

// 弹窗与表单
const dialogVisible = ref(false);
const isEdit = ref(false);
const saving = ref(false);
const formRef = ref(null);

const categoryForm = reactive({
  id: null,
  categoryName: '',
  categoryAlias: ''
});

// 表单校验规则
const rules = {
  categoryName: [
    {
      required: true,
      whitespace: true,
      message: '请输入分类名称',
      trigger: 'blur'
    }
  ],
  categoryAlias: [
    {
      required: true,
      whitespace: true,
      message: '请输入分类别名',
      trigger: 'blur'
    }
  ]
};

// 查询分类列表
const getCategoryList = async () => {
  loading.value = true;

  try {
    const result = await request.get('/category');
    categoryList.value = result.data || [];
  } catch (error) {
    // 业务错误和请求异常由 request.js 统一提示
    console.error('获取分类失败：', error);
  } finally {
    loading.value = false;
  }
};

// 打开添加或编辑弹窗
const openDialog = async (row = null) => {
  isEdit.value = row !== null;

  // 复制字段，避免编辑表单时直接改变表格数据
  categoryForm.id = row ? row.id : null;
  categoryForm.categoryName = row ? row.categoryName : '';
  categoryForm.categoryAlias = row ? row.categoryAlias : '';

  dialogVisible.value = true;

  await nextTick();
  formRef.value?.clearValidate();
};

// 保存分类
const saveCategory = async () => {
  if (saving.value || !formRef.value) return;

  // 校验不通过时，不发送请求
  const valid = await formRef.value.validate().catch(() => false);
  if (!valid) return;

  saving.value = true;

  try {
    const data = {
      categoryName: categoryForm.categoryName.trim(),
      categoryAlias: categoryForm.categoryAlias.trim()
    };

    if (isEdit.value) {
      await request.put(
          '/category',
          {id: categoryForm.id, ...data}
      );
    } else {
      await request.post(
          '/category',
          data
      );
    }

    ElMessage.success(isEdit.value ? '修改成功' : '添加成功');
    dialogVisible.value = false;
    await getCategoryList();
  } catch (error) {
    console.error('保存分类失败：', error);
  } finally {
    saving.value = false;
  }
};

// 删除分类
const deleteCategory = async (row) => {
  try {
    await ElMessageBox.confirm(
        `确定删除分类“${row.categoryName}”吗？`,
        '删除确认',
        {
          confirmButtonText: '删除',
          cancelButtonText: '取消',
          type: 'warning'
        }
    );
  } catch {
    // 用户取消，不发送删除请求
    return;
  }

  try {
    await request.delete('/category', {
      params: {id: row.id}
    });

    ElMessage.success('删除成功');
    await getCategoryList();
  } catch (error) {
    console.error('删除分类失败：', error);
  }
};

// 页面打开时加载数据
onMounted(getCategoryList);
</script>

<template>
  <el-card class="category-page" shadow="never">
    <template #header>
      <div class="card-header">
        <div class="page-heading">
          <div class="title-row">
            <h1>文章分类</h1>
            <span class="category-count">共 {{ categoryList.length }} 个分类</span>
          </div>
          <p>管理文章的分类名称与别名，让内容井然有序</p>
        </div>
        <el-button type="primary" :icon="Plus" @click="openDialog()">
          添加分类
        </el-button>
      </div>
    </template>

    <!-- 分类列表 -->
    <el-table
        v-loading="loading"
        :data="categoryList"
        class="category-table"
        height="100%"
        row-key="id"
        empty-text="暂无分类，请添加分类"
        style="width: 100%"
    >
      <el-table-column
          type="index"
          label="序号"
          width="88"
          align="center"
      />

      <el-table-column
          prop="categoryName"
          label="分类名称"
          min-width="180"
          show-overflow-tooltip
      />

      <el-table-column
          prop="categoryAlias"
          label="分类别名"
          min-width="160"
          show-overflow-tooltip
      />
      <el-table-column
          prop="createTime"
          label="创建时间"
          min-width="200"
      />

      <el-table-column label="操作" width="140" align="center" fixed="right">
        <template #default="{ row }">
          <el-button
              type="primary"
              :icon="Edit"
              circle
              plain
              aria-label="编辑分类"
              @click="openDialog(row)"
          />

          <el-button
              type="danger"
              :icon="Delete"
              circle
              plain
              aria-label="删除分类"
              @click="deleteCategory(row)"
          />
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加、编辑共用弹窗 -->
    <el-dialog
        v-model="dialogVisible"
        :title="isEdit ? '编辑分类' : '添加分类'"
        width="min(460px, 92vw)"
        :close-on-click-modal="false"
        :close-on-press-escape="!saving"
        :show-close="!saving"
    >
      <el-form
          ref="formRef"
          :model="categoryForm"
          :rules="rules"
          label-width="90px"
          :disabled="saving"
          @submit.prevent="saveCategory"
      >
        <el-form-item label="分类名称" prop="categoryName">
          <el-input
              v-model="categoryForm.categoryName"
              placeholder="请输入分类名称"
              clearable
          />
        </el-form-item>

        <el-form-item label="分类别名" prop="categoryAlias">
          <el-input
              v-model="categoryForm.categoryAlias"
              placeholder="请输入分类别名"
              clearable
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button
            :disabled="saving"
            @click="dialogVisible = false"
        >
          取消
        </el-button>

        <el-button
            type="primary"
            :loading="saving"
            @click="saveCategory"
        >
          确定
        </el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<style scoped>
.category-page {
  display: flex;
  flex-direction: column;
  flex: 1;
  width: 100%;
  min-width: 0;
  min-height: 420px;
  box-sizing: border-box;
  border: 1px solid #e8edf3;
  border-radius: 14px;
  box-shadow: 0 4px 20px rgb(27 45 75 / 4%);
}

.category-page :deep(.el-card__header) {
  flex-shrink: 0;
  padding: 24px 28px;
  border-bottom-color: #edf0f5;
}

.category-page :deep(.el-card__body) {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
  padding: 20px 28px 24px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.card-header > .el-button {
  flex-shrink: 0;
  height: 38px;
  border-radius: 8px;
}

.title-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.page-heading h1 {
  margin: 0;
  color: #253247;
  font-size: 20px;
  font-weight: 600;
  line-height: 1.5;
}

.page-heading p {
  margin: 6px 0 0;
  color: #8590a2;
  font-size: 13px;
  line-height: 1.6;
}

.category-count {
  padding: 3px 10px;
  border-radius: 20px;
  background: #edf5ff;
  color: #4285d4;
  font-size: 12px;
}

.category-table {
  flex: 1;
  min-height: 220px;
  --el-table-header-bg-color: #f6f8fb;
  --el-table-header-text-color: #69778c;
  --el-table-text-color: #46546a;
  --el-table-border-color: #edf0f5;
  --el-table-row-hover-bg-color: #f5f9ff;
}

.category-table :deep(th.el-table__cell) {
  height: 48px;
  font-size: 13px;
}

.category-table :deep(td.el-table__cell) {
  height: 60px;
}

.category-table :deep(.el-table__empty-text) {
  color: #9099a8;
}

@media (max-width: 900px) {
  .category-page :deep(.el-card__header) {
    padding: 20px;
  }

  .category-page :deep(.el-card__body) {
    padding: 16px 20px 20px;
  }

  .card-header {
    flex-wrap: wrap;
    gap: 12px;
  }
}
</style>
