import Vue from 'vue';
import Vant from 'vant';
import 'vant/lib/index.css';
import '@/styles/variables.css';
import '@/styles/common.css';
import App from './App.vue';
import router from './router';
import store from './store';
import { getMe } from '@/api/auth';

Vue.use(Vant);
Vue.config.productionTip = false;

async function bootstrap() {
  if (store.getters.isLogin) {
    try {
      const user = await getMe();
      store.commit('SET_USER_INFO', user);
    } catch (error) {
      store.commit('CLEAR_AUTH');
    }
  }
  new Vue({
    router,
    store,
    render: (h) => h(App)
  }).$mount('#app');
}

bootstrap();
