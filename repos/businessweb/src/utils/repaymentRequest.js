import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { eventInterceptor, parseUrl } from '@shuhejs/utils';
import { request as umiRequest } from 'umi';

import { isDev } from '@/utils/env';
import { debounce } from '@/utils/repaymentUtils';
import { onMonitorTrack } from '@/utils/track-normal';

import adaptAPI from '../lib/adaptAPI';

const getViewId = () => {
  const { viewId, t_v } = ShuheAPI.allParams();
  return viewId || t_v;
};

// 添加全埋点请求参数
const formatUrl = (url) => {
  const params = {
    t_a: eventInterceptor.getActionId() || getViewId(),
  };
  // 仅在开发环境下添加 mock 场景参数
  if (isDev) {
    // 解析当前页面 URL，提取查询参数对象
    const { queryObj } = parseUrl(window.location.href);
    // 将 mock 开头的调试参数添加到本地接口中
    Object.keys(queryObj || {}).forEach((key) => {
      if (key.indexOf('mock') === 0) {
        params[key] = queryObj[key];
      }
    });
  }

  // 将参数附加到原始 URL 上，生成新的 URL
  const { url: newUrl } = parseUrl(url, params);

  return newUrl;
};

// 跳转登录
const goLogin = () => {
  // 存储当前页面地址，待登陆后回调到此地址
  window.sessionStorage.setItem('back_url', window.location.href);
  // 获取登陆页面地址
  const loginPage = window.localStorage.getItem('login_url');
  window.location.replace(loginPage);
};

// checkLogin
const checkLogin = debounce((response) => {
  const { status = 0, code = 0 } = response || {};
  const loginCodes = [1006, 1007, 6008];
  const cb = adaptAPI.reloadCurrentModule;
  if (status === 422 && loginCodes.includes(code)) {
    if (device.mpaas) {
      //  mpaas环境下，让客户端登陆页返回后重新刷新页面
      adaptAPI.pageDidBecomeVisible(cb);
    } else {
      // mpaas环境下 客户端会帮我们发送http请求
      // 客户端会检查登陆状态然后跳转登陆页，不用我们自己跳转登陆页
      adaptAPI.login(cb);
    }
  }
}, 500);

const request = (
  url,
  {
    method = 'GET',
    headers = {
      Accept: 'application/json',
      'Content-Type': 'application/json; charset=utf-8',
    },
    params = {},
    body = {},
    ...rest
  } = {},
) => {
  method = method.toLocaleLowerCase();

  const appVersionKey = window.APP_VERSION_KEY;
  const appVersion = window.APP_VERSION_OFFLINE;
  const { options = {} } = rest;

  const isOfficialAccounts = device.wechat && !device.weWebview;

  // 公众号内，从本地取登陆信息
  if (isOfficialAccounts) {
    const reqMethod = method.toLocaleUpperCase();

    const config = {
      method: reqMethod,
      headers,
      params,
      ...rest,
    };

    if (reqMethod === 'POST') {
      config.body = JSON.stringify(body);
    }

    const p_u = window.localStorage.getItem('p_u');
    const p_s = window.localStorage.getItem('p_s');
    const p_d = window.sessionStorage.getItem('p_d');

    // 添加公共请求参数
    p_u && (params.p_u = p_u);
    p_s && (params.p_s = p_s);
    p_d && (params.p_d = p_d);
    params.p_i = '0'; // 公众号无此参数，后台会报错，参考以前设置为0

    if (!params.r_c) {
      // H5中r_c复用
      params.r_c = 'loanweb';
    }
    return umiRequest(url, config)
      .then((res) => {
        const data = res || {};

        // 登录态失效，跳转登录
        if (data.code === 1006 || data.code === 1007) {
          goLogin();
          throw res;
        }

        if (data instanceof Object) {
          if (
            Object.prototype.hasOwnProperty.call(data, 'code') &&
            Object.prototype.hasOwnProperty.call(data, 'message')
          ) {
            return data;
          }
        }
        return {
          code: 0,
          message: 'ok',
          data: res,
        };
      })
      .catch((err) => {
        // 登录态失效，跳转登录
        if (err.code === 1006 || err.code === 1007) {
          goLogin();
        }
        if (err?.code === 403) {
          onMonitorTrack({
            eventName: '监控告警_次数_接口403',
            eventParams: {
              content: `接口:${url || '-'}, 域名:${
                window?.location?.origin || ''
              }`,
            },
          });
        }
        throw err;
      });
  }

  let reqParams = { ...params, [appVersionKey]: appVersion };

  if (method === 'post') {
    reqParams = { ...body, [appVersionKey]: appVersion };
  }

  const newUrl = formatUrl(url);

  return new Promise((resolve, reject) => {
    ShuheAPI[method](
      newUrl,
      reqParams,
      (resPromise) => {
        resPromise
          .then((res) => {
            checkLogin(res);
            resolve(res);
          })
          .catch((e) => {
            checkLogin(e);
            reject(e);
          });
      },
      options,
    );
  });
};

export { request };
