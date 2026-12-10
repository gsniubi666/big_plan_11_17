import vue from '@vitejs/plugin-vue'
import { defineConfig } from 'vite'
import { resolve } from 'path'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      // 这里就是把 @ 映射成 src
      '@': resolve(__dirname, './src')
    }
  },
  server:{
    proxy:{
      '/api':{//获取路径中包含了/api的请求
        target:"http://localhost:8084",//后台服务所在的源
        changeOrigin:true, //修改源
        rewrite:(path)=>path.replace(/^\/api/,'') //api替换为''
      }
    }
  }
})
