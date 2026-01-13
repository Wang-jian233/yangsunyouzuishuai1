const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    port: 8081, // 前端开发服务器端口
    proxy: {
      '/api': {
        target: 'http://localhost:8107', // 后端服务器地址
        changeOrigin: true,
        pathRewrite: {
          '^/api': '/api' // 保持路径不变
        }
      }
    }
  }
})