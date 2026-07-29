/* eslint-disable prefer-rest-params */

/* eslint import/prefer-default-export:0 */
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';

export const modifyUrlByQuery = (u, params) => {
  if (!u) return '';
  const url = u.replace(/\s+/g, '');
  let queryParams = {};
  const paramsToQuery = (obj) => {
    if (!obj) return '';
    return Object.keys(obj).reduce((result, key, index) => {
      if (index !== 0) {
        result = `${result}&${key}=${obj[key]}`;
      } else {
        result = `${key}=${obj[key]}`;
      }
      return result;
    }, '');
  };
  if (url.indexOf('?') > -1) {
    const startPoint = url.indexOf('?');
    const hashPoint = url.indexOf('#');
    const endPoint = hashPoint < startPoint ? url.length + 1 : hashPoint;
    const urlSegment = url.slice(startPoint, endPoint);
    queryParams = urlSegment.split('&').reduce((result, item) => {
      const [key, value] = item.split('=');
      result[key] = value;
      return result;
    }, {});
    queryParams = Object.assign(queryParams, params);
    const replaceQuery = paramsToQuery(queryParams);
    return url.slice(0, startPoint) + replaceQuery + url.slice(endPoint);
  } else if (!params) {
    return `${url}?${paramsToQuery(params)}`;
  }
  return url;
};

export const setStyle = (element, params = {}) => {
  if (!element) return;

  // 修复ios15 beta版 Object.getOwnPropertyDescriptor不支持, 返回null导致页面报错
  // if (Object.getOwnPropertyDescriptor(document.body.style, 'font-size').writable)
  try {
    Object.keys(params).forEach((key) => {
      element.style[key] = params[key];
    });
  } catch (e) {
    const logger = window?.head?.getLogger(
      `${window?.head?.CONTEXT_PATH}logging`,
    );
    const obj = {
      key: 'rsrc-libs-utils-setStyle',
      error: e,
    };
    logger?.log(
      Object.keys(obj)
        .map((val) => `${val}=${obj[val]}`)
        .join('&'),
    );
  }
  const { cssText } = element.style;
  const tmpArr = cssText.split(';');
  const existAttributes = {};
  tmpArr.forEach((item) => {
    const res = item.split(':');
    if (res && res.length > 1) {
      const key = res[0].trim();
      const value = res[1].trim();
      existAttributes[key] = value;
    }
  });
  element.style.cssText = Object.keys(existAttributes)
    .map((key) => `${key}: ${existAttributes[key]}`)
    .join(';');
};

export const gotoLogin = (callback) => {
  window?.head?.bridge('openModule', 'login', null, () => {
    callback && callback(); // eslint-disable-line
  });
};

/**
 * @desc 函数防抖
 * @param func 目标函数
 * @param wait 延迟执行毫秒数
 * @param immediate true - 立即执行， false - 延迟执行
 */
export const debounce = (func, wait = 1500, immediate = true) => {
  let timeout;

  return function () {
    const args = arguments;
    const later = () => {
      timeout = null;
      if (!immediate) func.apply(this, args);
    };
    const callNow = immediate && !timeout;
    clearTimeout(timeout);
    timeout = setTimeout(later, wait);
    if (callNow) func.apply(this, args);
  };
};

/**
 * 日期格式化
 * @param date
 * @param fmt
 * @returns {*}
 */
export const formatDate = (date, fmt) => {
  const o = {
    'M+': date.getMonth() + 1, // 月份
    'd+': date.getDate(), // 日
    'h+': date.getHours(), // 小时
    'm+': date.getMinutes(), // 分
    's+': date.getSeconds(), // 秒
    'q+': Math.floor((date.getMonth() + 3) / 3), // 季度
    S: date.getMilliseconds(), // 毫秒
  };
  if (/(y+)/.test(fmt))
    fmt = fmt.replace(
      RegExp.$1,
      `${date.getFullYear()}`.substr(4 - RegExp.$1.length),
    );
  Object.keys(o).forEach((k) => {
    if (new RegExp(`(${k})`).test(fmt)) {
      fmt = fmt.replace(
        RegExp.$1,
        RegExp.$1.length === 1 ? o[k] : `00${o[k]}`.substr(`${o[k]}`.length),
      );
    }
  });
  return fmt;
};

/**
 * 金额千分位加逗号，保留2位小数，不足补零，否则四舍五入
 * 参数 num：要格式化的数字 string或者number
 * 参数 decimals：保留几位小数
 * 参数 thousandsSep：千分位符号
 * return 金额格式的字符串, 如'1,234,567.45'
 * */
export function formatNumber(num, decimals, thousandsSep) {
  if (isNaN(num) || num === 0) num = '0.00';
  const prec = !isFinite(+decimals) ? 0 : Math.abs(decimals);
  const sep = typeof thousandsSep === 'undefined' ? ',' : thousandsSep;
  const p = parseFloat(num.toString().replace(/,/g, ''));
  const n = isNaN(p) ? 1 : p;
  const formatNum = n
    .toFixed(prec)
    .toString()
    .replace(/(\d)(?=(\d{3})+\.)/g, ($0, $1) => $1 + sep);
  return num ? formatNum : '0.00';
}

export const initBackFunc = (callback) => {
  /**
   * dirty work, 这个地方应该放在@ether/navbar组件里实现,
   * 但是现在客户端对返回拦截的支持不标准而且ios实现不了侧滑拦截.
   */
  if (device.ios) {
    ShuheAPI.setGestureBack(false); // 禁止测滑
  }
  window.__handleCancelModal = callback; // eslint-disable-line
  setTimeout(() => {
    if (
      window.androidWebBridge &&
      window.androidWebBridge.setBackBtnRunJS &&
      typeof window.androidWebBridge.setBackBtnRunJS === 'function'
    ) {
      window.androidWebBridge.setBackBtnRunJS('__handleCancelModal');
    }
  }, 400);
};

/**
 * 判断当前环境是否为IOS
 */
export const isIos = () => {
  const userAgent = navigator.userAgent.toLowerCase();
  const index = userAgent.search(/iphone|ipad|ipod/);
  return index > -1;
};

export const computedVcode = (v) => {
  if (!isIos()) return v;
  const len = v.length;
  if ([12, 16].includes(len)) {
    return v.substr(0, len / 2);
  }
  if (len === 8 && v.substr(0, 4) === v.substr(4, 4)) {
    return v.substr(0, 4);
  }
  return v;
};
