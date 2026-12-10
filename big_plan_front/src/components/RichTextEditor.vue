<script setup>
import { onMounted, onBeforeUnmount, ref, watch } from 'vue';
import Quill from 'quill';
import 'quill/dist/quill.snow.css';

const props = defineProps({
  modelValue: { type: String, default: '' },
  disabled: Boolean,
  readonly: Boolean
});
const emit = defineEmits(['update:modelValue']);
const editorElement = ref(null);
let editor;

const syncContent = () => {
  // 空编辑器也包含 <p><br></p>，根据实际文本判断必填，而不是仅判断 HTML 长度。
  const hasText = editor.getText().replace(/[\s\u200B\uFEFF]/g, '').length > 0;
  emit('update:modelValue', hasText ? editor.getSemanticHTML() : '');
};

onMounted(() => {
  // 必须等 DOM 挂载后初始化；抽屉销毁时释放事件监听。
  editor = new Quill(editorElement.value, {
    theme: 'snow',
    readOnly: props.readonly || props.disabled,
    placeholder: props.readonly ? '' : '请输入文章内容…',
    formats: ['header', 'bold', 'italic', 'underline', 'link', 'list'],
    modules: {
      toolbar: props.readonly ? false : [
        [{ header: [1, 2, 3, false] }],
        ['bold', 'italic', 'underline', 'link'],
        [{ list: 'ordered' }, { list: 'bullet' }],
        ['clean']
      ]
    }
  });
  // 通过编辑器解析受支持的格式，不直接使用 v-html 插入后端正文。
  editor.setContents(editor.clipboard.convert({ html: props.modelValue }), 'silent');
  editor.on('text-change', syncContent);
});

watch(() => props.modelValue, value => {
  if (editor && value !== (editor.getText().trim() ? editor.getSemanticHTML() : '')) {
    editor.setContents(editor.clipboard.convert({ html: value }), 'silent');
  }
});
watch(() => props.disabled, value => editor?.enable(!value && !props.readonly));
onBeforeUnmount(() => {
  editor?.off('text-change', syncContent);
  editor = null;
});
</script>

<template>
  <div class="rich-text" :class="{ 'is-readonly': readonly }">
    <div ref="editorElement"></div>
  </div>
</template>

<style scoped>
.rich-text { width: 100%; min-width: 0; }
.rich-text :deep(.ql-toolbar) { border-color: #dcdfe6; border-radius: 6px 6px 0 0; line-height: 1.5; }
.rich-text :deep(.ql-container) { border-color: #dcdfe6; border-radius: 0 0 6px 6px; font-family: inherit; font-size: 14px; }
.rich-text :deep(.ql-editor) { min-height: 240px; max-height: 48vh; overflow-y: auto; line-height: 1.8; }
.rich-text :deep(.ql-editor.ql-blank::before) { color: #a8abb2; font-style: normal; }
.is-readonly :deep(.ql-container) { border: 0; }
.is-readonly :deep(.ql-editor) { min-height: 120px; max-height: none; padding: 0; }
</style>
