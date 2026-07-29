import { Loading } from '@shuhecomp/polyfill-js';
import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { request as umiRequest } from 'umi';

// 跳转登录
const goLogin = () => {
  // 存储当前页面地址，待登陆后回调到此地址
  window.sessionStorage.setItem('back_url', window.location.href);
  // 获取登陆页面地址
  const loginPage = window.localStorage.getItem('login_url');
  window.location.replace(loginPage);
};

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
  method = method.toLocaleUpperCase();

  const appVersionKey = window.APP_VERSION_KEY;
  const appVersion = window.APP_VERSION_OFFLINE;

  if (device.mpaas) {
    return new Promise((resolve, reject) => {
      const { options = {} } = rest;

      if (location.href.indexOf('dcp-') > -1) {
        // 还享花开户配置登录成功后是否重新发送网络请求
        options.resendAfterLoginBack = true;
      }

      if (method === 'POST') {
        ShuheAPI.post(
          url,
          { ...body, [appVersionKey]: appVersion },
          (resPromise) => {
            resPromise
              .then((res) => {
                resolve(res);
              })
              .catch((e) => {
                reject(e);
              });
          },
          options,
        );
      } else if (method === 'GET') {
        ShuheAPI.get(
          url,
          { ...params, [appVersionKey]: appVersion },
          (resPromise) => {
            resPromise
              .then((res) => {
                resolve(res);
              })
              .catch((e) => {
                reject(e);
              });
          },
          options,
        );
      }
    });
  }

  // Browser、Wechat等浏览器环境
  const config = {
    method,
    headers,
    params,
    ...rest,
  };
  const { options: { showLoading } = {} } = rest;

  if (method === 'POST') {
    config.body = JSON.stringify(body);
  }

  const p_u = window.localStorage.getItem('p_u');
  const p_s = window.localStorage.getItem('p_s');
  const p_d = window.sessionStorage.getItem('p_d');

  // 添加公共请求参数
  p_u && (params.p_u = p_u);
  p_s && (params.p_s = p_s);
  p_d && (params.p_d = p_d);

  if (!params.r_c) {
    // H5中r_c复用
    params.r_c = 'loanweb';
  }

  if (showLoading) {
    Loading.show();
  }

  if (device?.weWebview || device?.taroIframe) {
    const urlData =
      ShuheAPI.allParams()?.sh_bizParams || ShuheAPI.getUrlParams();
    console.log('params-webView:', params);
    Object.assign(params, urlData);
  }

  return umiRequest(url, config)
    .then((res) => {
      if (showLoading) {
        Loading.hide();
      }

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
      if (showLoading) {
        Loading.hide();
      }

      // 登录态失效，跳转登录
      if (err.code === 1006 || err.code === 1007) {
        goLogin();
      }

      throw err;
    });
};

export { request };
