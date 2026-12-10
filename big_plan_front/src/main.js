import { createApp } from 'vue'
import './assets/main.scss'
import App from './App.vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
// index.js可以省略 因为它文件名叫index
import router from '@/router'
import {createPinia} from "pinia";
import {createPersistedState} from "pinia-persistedstate-plugin";

const app  = createApp(App)
const pinia = createPinia()
const persist = createPersistedState()
app.use(ElementPlus)
//pinia使用持久化插件
pinia.use(persist)
app.use(pinia)
app.use(router)
app.mount('#app')
