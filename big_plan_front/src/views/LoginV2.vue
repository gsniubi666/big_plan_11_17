<script setup>
// 输入框前面的用户、锁形图标。
import { User, Lock } from '@element-plus/icons-vue'
// Element Plus 的消息提示，用于显示校验通过等反馈。
import { ElMessage } from 'element-plus'
// reactive：让对象中的数据具有响应性；ref：保存单个状态或组件实例；watch：监听数据变化。
import { reactive, ref, watch } from 'vue'

// 默认显示登录表单，两个表单分别保存自己的数据和校验状态。
const isRegister = ref(false)
// 与模板中 el-form 的 ref 对应，挂载后可通过 .value 调用表单的校验、重置方法。
const loginFormRef = ref(null)
const registerFormRef = ref(null)
// 表单数据：通过输入框的 v-model 双向绑定，输入内容改变时，这里的数据也会改变。
const loginData = reactive({ username: '', password: '' })
const registerData = reactive({ username: '', password: '', confirmPassword: '' })
// 只记录复选框是否勾选，当前不会保存账号或密码到浏览器。
const rememberMe = ref(false)

// 登录和注册共用的规则，字段名要与表单数据的属性名、el-form-item 的 prop 一致。
// required：必填；message：不符合规则时的提示；pattern：需要匹配的正则表达式。
// trigger 中 blur 表示失去焦点时校验，change 表示输入值变化时校验。

const accountRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: ['blur', 'change'] },
    { pattern: /^\S{5,16}$/u, message: '用户名必须为5～16位非空字符，不能包含空白字符', trigger: ['blur', 'change'] }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: ['blur', 'change'] },
    { pattern: /^\S{5,16}$/u, message: '密码必须为5～16位非空字符，不能包含空白字符', trigger: ['blur', 'change'] }
  ]
}

const registerRules = {
  // 展开公共规则，使注册表单也具有用户名和密码校验。
  ...accountRules,
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: ['blur', 'change'] },
    {
      // 自定义校验：value 是确认密码的当前值，_rule 是本次规则（这里未使用）。
      // callback 必须调用：传入 Error 表示失败，不传参数表示通过。
      validator: (_rule, value, callback) => {
        if (value !== registerData.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: ['blur', 'change']
    }
  ]
}

// 修改原密码后，及时更新确认密码的校验结果。
// 第一个函数读取要监听的数据，第二个函数在该数据发生变化后执行。
watch(() => registerData.password, () => {
  // 只有已经填写确认密码时才重新校验，避免用户还没填就出现提示。
  if (registerData.confirmPassword) {
    // validateField 只校验指定字段；?. 在表单尚未挂载时跳过调用。
    // 校验失败会返回被拒绝的 Promise，提示由表单展示，这里捕获以免产生未处理异常。
    registerFormRef.value?.validateField('confirmPassword').catch(() => {})
  }
})

const switchForm = (showRegister) => {
  // resetFields 将字段恢复到初始值，同时清除校验提示。
  // v-if/v-else 只挂载其中一个表单，所以用 ?. 跳过当前不存在的表单。
  loginFormRef.value?.resetFields()
  registerFormRef.value?.resetFields()
  rememberMe.value = false
  // true 显示注册，false 显示登录。
  isRegister.value = showRegister
}

// 两个表单共用提交函数：formRef 是当前表单实例，action 用于区分提示文案。
const submitForm = async (formRef, action) => {
  // 表单实例不存在时直接结束，避免调用方法报错。
  if (!formRef) return
  // await 等待整张表单校验完成；通过得到 true，失败时通过 catch 转为 false。
  // validate 会检查所有配置了 prop 的字段，即使用户还没有点击过输入框。
  const valid = await formRef.validate().catch(() => false)
  if (valid) {
    // 当前仅演示前端校验，不发送登录或注册请求。
    ElMessage.success(`${action}表单校验通过，暂未连接后台接口`)
  }
}

const showForgotPassword = () => {
  // 找回密码功能的占位交互，暂未接入接口。
  ElMessage.info('找回密码功能暂未开放')
}
</script>

<template>
  <!-- Element Plus 栅格一行共24份：左侧背景占12份，右侧表单占6份并向右偏移3份。 -->
  <el-row class="login-page">
    <el-col :span="12" class="bg"></el-col>
    <el-col :span="6" :offset="3" class="form">
      <!-- 注册表单：isRegister 为 true 时显示。
           ref 获取表单组件实例；:model 绑定数据对象；:rules 绑定校验规则。
           @submit.prevent 拦截原生提交，防止刷新页面，再执行前端校验。
           key 用于明确区分登录和注册这两个表单组件。 -->
      <el-form v-if="isRegister" key="register" ref="registerFormRef" :model="registerData" :rules="registerRules"
               size="large" autocomplete="off" @submit.prevent="submitForm(registerFormRef, '注册')">
        <el-form-item>
          <h1>注册</h1>
        </el-form-item>
        <!-- prop 指定这个表单项校验哪个字段，需要对应 model 和 rules 中的 username。 -->
        <el-form-item prop="username">
          <!-- v-model 双向绑定用户名；:prefix-icon 设置前缀图标；aria-label 提供无障碍名称。 -->
          <el-input v-model="registerData.username" name="username" :prefix-icon="User" placeholder="请输入用户名" aria-label="注册用户名"></el-input>
        </el-form-item>
        <!-- type="password" 隐藏密码；show-password 提供显示/隐藏密码按钮。
             autocomplete="new-password" 告知浏览器这里填写的是新密码。 -->
        <el-form-item prop="password">
          <el-input v-model="registerData.password" name="password" :prefix-icon="Lock" type="password" show-password autocomplete="new-password" placeholder="请输入密码" aria-label="注册密码"></el-input>
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input v-model="registerData.confirmPassword" name="confirmPassword" :prefix-icon="Lock" type="password" show-password autocomplete="new-password" placeholder="请再次输入密码" aria-label="确认密码"></el-input>
        </el-form-item>
        <!-- native-type="submit" 让按钮触发表单的 submit 事件，按回车也可提交。
             type="primary" 控制按钮外观；auto-insert-space 在两个中文字之间自动留空。 -->
        <el-form-item>
          <el-button class="button" type="primary" native-type="submit" auto-insert-space>
            注册
          </el-button>
        </el-form-item>
        <el-form-item class="flex">
          <!-- 点击返回：清空表单并切换到登录。 -->
          <el-link type="info" :underline="false" @click="switchForm(false)">
            ← 返回
          </el-link>
        </el-form-item>
      </el-form>
      <!-- 登录表单：v-else 与上面的 v-if 配合，默认显示；使用独立的数据和表单引用。 -->
      <el-form v-else key="login" ref="loginFormRef" :model="loginData" :rules="accountRules"
               size="large" autocomplete="off" @submit.prevent="submitForm(loginFormRef, '登录')">
        <el-form-item>
          <h1>登录</h1>
        </el-form-item>
        <el-form-item prop="username">
          <el-input v-model="loginData.username" name="username" :prefix-icon="User" placeholder="请输入用户名" aria-label="登录用户名"></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="loginData.password" name="password" :prefix-icon="Lock" type="password" show-password placeholder="请输入密码" aria-label="登录密码"></el-input>
        </el-form-item>
        <el-form-item class="flex">
          <div class="flex">
            <!-- 复选框通过 v-model 将勾选状态绑定到 rememberMe（true/false）。 -->
            <el-checkbox v-model="rememberMe">记住我</el-checkbox>
            <el-link type="primary" :underline="false" @click="showForgotPassword">忘记密码？</el-link>
          </div>
        </el-form-item>
        <!-- 登录按钮 -->
        <el-form-item>
          <el-button class="button" type="primary" native-type="submit" auto-insert-space>登录</el-button>
        </el-form-item>
        <el-form-item class="flex">
          <!-- 点击注册：清空表单并切换到注册。 -->
          <el-link type="info" :underline="false" @click="switchForm(true)">
            注册 →
          </el-link>
        </el-form-item>
      </el-form>
    </el-col>
  </el-row>
</template>

<style lang="scss" scoped>
/* lang="scss" 允许嵌套书写样式；scoped 将样式作用范围限制在当前组件内。 */
.login-page {
  /* 100vh 表示整个浏览器视口的高度。 */
  height: 100vh;
  background-color: #fff;

  .bg {
    /* 多层背景：前面的 logo 覆盖在后面的背景图上；cover 让背景图铺满区域。 */
    background: url('@/assets/logo2.png') no-repeat 60% center / 240px auto,
    url('@/assets/login_bg.jpg') no-repeat center / cover;
    border-radius: 0 20px 20px 0;
  }

  .form {
    /* 使用纵向弹性布局，并让表单在竖直方向居中。 */
    display: flex;
    flex-direction: column;
    justify-content: center;
    user-select: none;

    .title {
      margin: 0 auto;
    }

    .button {
      /* 按钮占满表单宽度。 */
      width: 100%;
    }

    .flex {
      /* 横向排列子元素，space-between 将两端的元素分别贴向左右两侧。 */
      width: 100%;
      display: flex;
      justify-content: space-between;
    }
  }
}
</style>
