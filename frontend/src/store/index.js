import Vue from 'vue';
import Vuex from 'vuex';
import { getToken, getUserInfo, setToken, setUserInfo, clearAuth } from '@/utils/auth';

Vue.use(Vuex);

export default new Vuex.Store({
  state: {
    token: getToken(),
    userInfo: getUserInfo()
  },
  getters: {
    role: (state) => (state.userInfo && state.userInfo.role) || 'terminal',
    isLogin: (state) => !!state.token
  },
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token;
      setToken(token);
    },
    SET_USER_INFO(state, user) {
      state.userInfo = user;
      setUserInfo(user);
    },
    CLEAR_AUTH(state) {
      state.token = '';
      state.userInfo = null;
      clearAuth();
    }
  },
  actions: {
    /** 登录成功后同步保存 token 与用户信息 */
    LoginSuccess({ commit }, payload) {
      if (!payload || typeof payload.token !== 'string' || !payload.token.trim()
          || !payload.user || !['terminal', 'promoter'].includes(payload.user.role)) {
        throw new Error('登录响应异常，请稍后重试');
      }
      commit('SET_TOKEN', payload.token);
      commit('SET_USER_INFO', payload.user);
    },
    Logout({ commit }) {
      commit('CLEAR_AUTH');
    }
  }
});
