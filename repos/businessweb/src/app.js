// https://github.com/umijs/umi-request
// import { extend } from 'umi-request';
import ShuheAPI from '@shuhejs/shuheapi';

// import adaptAPI from '@/lib/adaptAPI';
import { dmlifeInit } from '@/lib/dmlife';
import { initBridgeExec } from '@/lib/repaymentRouter';
import { getWxSign } from '@/services/api';
import { accessArms } from '@/utils';
import { injectShuheAPI } from '@/utils/debugUtils';
import errorHandler from '@/utils/error-handler';
import wechat from '@/utils/wechat';

import { setGaPageProperties } from './utils/ga-page-properties';
import { initRouter } from './utils/router';

setGaPageProperties();

injectShuheAPI();

// TODO: 测试用api，上线前需要删除
// window.testAPI = ShuheAPI;
// window.testAdaptAPI = adaptAPI;

// load wechat jsssdk
const appId =
  location.host.indexOf('.sit') > -1
    ? 'wx8f0a1d97bdf916c8'
    : 'wx4d25c0bf61fc27fb';

// dev环境下不请求密钥,也不请求wxjssdk
// 没有wxjsssdk，window上不挂载wx，微信小程序环境下ShuheAPI.onReady的callback不会执行
if (process.env.NODE_ENV === 'development') {
  console.log('process.env.NODE_ENV: ', process.env.NODE_ENV);
} else {
  wechat.init(() => {
    return getWxSign({
      appId,
      url: location.href.split('#')[0],
    }).then((data) => {
      return {
        ...data,
      };
    });
  });
}

initRouter();
initBridgeExec();
dmlifeInit();

// 使用app.ts配置RequestConfig 就不能使用extend来配置
// 不然 errorConfig.adaptor 不会起作用
export const request = {
  prefix: process.env.NODE_ENV === 'production' ? '' : '/apimock',
  credentials: 'include',
  errorHandler,
  // 自定义端口规范
  errorConfig: {
    adaptor: (res = {}) => {
      return {
        code: 0,
        success: true,
        data: res.data,
        errorCode: res.code,
        errorMessage: res.msg,
      };
    },
  },
  middlewares: [],
};

export const onRouteChange = ({ location }) => {
  window.__bl?.setPage(location.pathname);
};

export function render(oldRender) {
  ShuheAPI.onReady(() => {
    // arms 监控初始化：依赖 jsBridge 的注入，因此放在 onReady 的回调中
    accessArms();
    oldRender();

    // 动态加载同屏辅助
    import('@/utils/copilotRecord')
      .then(({ initCopilotRecord }) => {
        // 初始化同屏辅助
        initCopilotRecord();
      })
      .catch((e) => {
        ShuheAPI.debugTrack({
          eventName: `copilot_record_import_error`,
          eventParams: {
            error: e,
          },
        });
      });
  });
}
