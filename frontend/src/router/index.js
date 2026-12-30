import Vue from 'vue';
import VueRouter from 'vue-router';
import store from '@/store';

import Login from '@/views/Login.vue';
import Home from '@/views/Home.vue';
import Workbench from '@/views/Workbench.vue';
import Mall from '@/views/Mall.vue';
import Mine from '@/views/Mine.vue';
import Profile from '@/views/Profile.vue';
import ChangePwd from '@/views/ChangePwd.vue';
import ForgotPassword from '@/views/ForgotPassword.vue';
import ChannelActivityList from '@/views/ChannelActivityList.vue';
import ChannelActivityDetail from '@/views/ChannelActivityDetail.vue';
import PlaceholderPage from '@/components/PlaceholderPage.vue';

Vue.use(VueRouter);

/** 原型 VIEWS 中尚未实现业务的页面统一指向占位组件 */
const PLACEHOLDER_ROUTES = [
  ['allFn', '全部功能'],
  ['fees', '费用明细'],
  ['wallet', '我的钱包'],
  ['couponDetail', '卡券详情'],
  ['redpacket', '红包记录'],
  ['redDetail', '红包详情'],
  ['proWithdraw', '促销员提现'],
  ['proWdDetail', '提现详情'],
  ['signList', '签收列表'],
  ['signDetail', '签收详情'],
  ['redeem', '兑付列表'],
  ['scanRedeem', '扫码兑奖'],
  ['outbound', '扫码出库'],
  ['result', '操作结果'],
  ['actList', '活动列表'],
  ['actDetail', '活动详情'],
  ['chAwardList', '渠道兑奖记录'],
  ['capList', '集盖活动'],
  ['capDetail', '集盖详情'],
  ['capForm', '兑奖扫码录入'],
  ['capScan', '扫码录入'],
  ['proScan', '促销员扫码'],
  ['scanResult', '扫码信息'],
  ['scanLog', '扫码记录'],
  ['withdraw', '提现'],
  ['withdrawProgress', '提现进度'],
  ['feeWithdraw', '费用提取'],
  ['feeWithdrawDetail', '费用提取详情']
].map(([name, title]) => ({ path: '/' + name, name, component: PlaceholderPage, meta: { title } }));

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', name: 'login', component: Login, meta: { title: '登录' } },
  { path: '/forgot-password', name: 'forgotPassword', component: ForgotPassword, meta: { title: '忘记密码' } },
  { path: '/home', name: 'home', component: Home, meta: { title: '首页', tabbar: true } },
  { path: '/workbench', name: 'workbench', component: Workbench, meta: { title: '工作台', tabbar: true } },
  { path: '/mall', name: 'mall', component: Mall, meta: { title: '商城', tabbar: true } },
  { path: '/mine', name: 'mine', component: Mine, meta: { title: '我的', tabbar: true } },
  { path: '/profile', name: 'profile', component: Profile, meta: { title: '修改名称' } },
  { path: '/changePwd', name: 'changePwd', component: ChangePwd, meta: { title: '修改密码' } },
  { path: '/chActList', name: 'chActList', component: ChannelActivityList, meta: { title: '渠道扫码活动' } },
  { path: '/chActDetail/:id', name: 'chActDetail', component: ChannelActivityDetail, meta: { title: '渠道活动详情' } },
  ...PLACEHOLDER_ROUTES,
  { path: '*', redirect: '/login' }
];

const router = new VueRouter({
  mode: 'hash',
  routes
});

/** 未登录时统一跳登录页；骨架阶段不做角色级权限拦截 */
router.beforeEach((to, from, next) => {
  if (!['login', 'forgotPassword'].includes(to.name) && !store.getters.isLogin) {
    next({ name: 'login' });
    return;
  }
  if (to.name === 'login' && store.getters.isLogin) {
    next({ name: 'home', replace: true });
    return;
  }
  next();
});

export default router;
