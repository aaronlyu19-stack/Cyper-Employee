// 为loanweb迁移离线包处理路由的配置文件
import { Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import Router from '@shuhejs/router';
import ShuheAPI from '@shuhejs/shuheapi';

import actionRouterConfig from './actions';
import routerConfig from './routerConfig';

const oldOpenUrl = ShuheAPI.openUrl;

// 跳转未发现页面
const jumpNotFound = (...args) => {
  oldOpenUrl(...args);
};

const reloadPage = () => {
  window.location.reload();
};

const goOnlineConsult = () => {
  oldOpenUrl('huanbei://onlineConsult');
};

const dataCollect = (params, callback) => {
  ShuheAPI.appNotify(
    {
      name: 'DATA_COLLECT',
      params,
    },
    callback,
  );
};

// 初始化微信（公众号/小程序webview）环境的bridge
const initBridge = () => {
  const isWechatAccount = device.wechat && !device.weWebview;
  const emptyFunc = () => console.log('Router: ', Router);

  const map = isWechatAccount
    ? routerConfig
    : [...routerConfig, ...actionRouterConfig];

  // 初始化路由
  const router = new Router({
    domain: location.origin,
    urlMap: map,
    checkLogin: ShuheAPI.checkLogin || emptyFunc,
    jumpLogin: ShuheAPI.goLogin || emptyFunc,
    jumpNotFound,
  });
  router.replace(ShuheAPI, 'openUrl', oldOpenUrl);

  const openWebModule = (url, params, callback, options) => {
    router.openUrl(url, params, options, callback);
  };

  const callbackToInvokeeModule = (params, options) => {
    ShuheAPI.popWindow(options);
  };

  const openModule = (name, params, callback) => {
    if (name === 'DATA_COLLECT') {
      dataCollect(params, callback);
    }
  };

  // 和hb环境内提供相同的API
  window.head = window.head || {};
  window.head.bridge = function (method, ...args) {
    // console.log(`${method} is called`);
    // 每个方法接收的参数不同，参数在每个方法内部结构
    switch (method) {
      case 'openURLInNative':
        break;
      case 'openWebModule':
        openWebModule(...args);
        break;
      case 'reloadCurrentModule':
        reloadPage();
        break;
      case 'dismissCurrentModule':
      case 'callbackToInvokeeModule':
        callbackToInvokeeModule(...args);
        break;
      case 'showToast':
        Toast.info(args.shift());
        break;
      case 'login':
        ShuheAPI.onReady(ShuheAPI.goLogin);
        break;
      case 'onlineConsult':
        goOnlineConsult();
        break;
      case 'openModule':
        openModule(...args);
        break;
      default:
        break;
    }
  };
};

// 非hb环境，且是微信环境，注册路由功能
export const initBridgeExec = () => {
  // repayment模块才注册该路由
  const isRepayment = /repayment/gi.test(window.location?.pathname);
  if (!isRepayment) return;

  if (device.wechat || device.weWebview || device.taroIframe) {
    // console.log('repayment路由注册');
    initBridge();
  } else {
    console.log('***** initBridge failed because env in app *****');
  }
};
