import axios from 'axios';
import { Toast } from 'vant';
import router from '@/router';
import store from '@/store';
import { getToken } from './auth';
import { getErrorMessage } from './errorCode';

/** 统一请求封装：携带自定义 jwt 请求头、解包 data、按契约错误码 Toast */
const service = axios.create({
  baseURL: process.env.VUE_APP_API_BASE_URL || '/api/fxh/v1',
  timeout: 15000
});

service.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers = config.headers || {};
    config.headers.jwt = token;
  }
  return config;
}, (error) => Promise.reject(error));

/** 按统一返回结构处理结果；成功仅返回 data，失败统一提示 */
function handleResult(res) {
  if (!res || typeof res.code !== 'number') {
    Toast(getErrorMessage(50001));
    return Promise.reject(Object.assign(new Error('响应格式异常'), { notified: true }));
  }
  if (res.code === 0 || res.code === 200) {
    return res.data;
  }
  if (res.code === 40102) {
    store.commit('CLEAR_AUTH');
    if (router.currentRoute.name && router.currentRoute.name !== 'login') {
      router.replace({ name: 'login' });
    }
  }
  Toast(getErrorMessage(res.code, res.message));
  return Promise.reject(Object.assign(new Error(res.message), res, { notified: true }));
}

service.interceptors.response.use(
  (response) => handleResult(response.data),
  (error) => {
    const res = error.response && error.response.data;
    if (res && typeof res.code === 'number') {
      return handleResult(res);
    }
    Toast('网络异常，请稍后重试');
    error.notified = true;
    return Promise.reject(error);
  }
);

export default service;
