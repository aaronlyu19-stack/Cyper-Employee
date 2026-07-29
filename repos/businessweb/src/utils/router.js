import ShuheAPI from '@shuhejs/shuheapi';
import { device } from '@shuhejs/device';
import Router from '@shuhejs/router';

// 非App环境中用到的路由表配置，一般配置Schema（huanbei://xxx）地址到HTTP地址的映射，但地址形式不限于此，支持任意格式
// 建议统一配置到小程序中，方便管理，确定只会在当前项目中用到的地址可在当前项目中配置
const routerConfig = [];

const oldOpenUrl = ShuheAPI.openUrl;
// 跳转未发现页面
const jumpNotFound = (...args) => {
  oldOpenUrl(...args);
};

export const initRouter = () => {
  const emptyFunc = () => console.log('emptyFunc');
  // 小程序/公众号webview H5环境才需要注册路由，App mPaaS环境由App处理路由
  if (device.weWebview) {
    const router = new Router({
      urlMap: routerConfig,
      checkLogin: ShuheAPI.checkLogin || emptyFunc,
      jumpLogin: ShuheAPI.goLogin || emptyFunc,
      jumpNotFound,
    });
    // 替换 ShuheAPI.openUrl，使其具有路由匹配能录
    router.replace(ShuheAPI, 'openUrl', oldOpenUrl);
  }
};
