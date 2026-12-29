const path = require('path');

module.exports = {
  publicPath: '/',
  devServer: {
    host: '127.0.0.1',
    port: 18081,
    proxy: {
      '/api': {
        target: process.env.VUE_APP_PROXY_TARGET || 'http://127.0.0.1:18080',
        changeOrigin: true
      }
    }
  },
  configureWebpack: {
    resolve: {
      alias: {
        '@': path.resolve(__dirname, 'src')
      }
    }
  }
};
