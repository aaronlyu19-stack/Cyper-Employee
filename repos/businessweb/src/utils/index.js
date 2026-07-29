import * as EtherPolyfill from '@shuhecomp/polyfill-js';
import { accessArms } from './arms';
import { back } from './back';
import { copy } from './clipboard';
import { showDialog } from './dialog';
import { getNavigationBarInfo } from './env';
import { jump, jumpHome } from './jump';
import { setPageDidVisibleCallback } from './setPageDidVisibleCallback';
import { showToast } from './toast';
import { useTrack } from './track';

const { jumpTo } = EtherPolyfill;

/**
 * 埋点前缀：页面名称_
 * 如：
 * 【发现】_曝光
 * 【发现】_公告栏_【埋点名】_点击
 * 【发现】_公告栏_【埋点名】_曝光
 * @param content | String
 * @return {*|void}}
 */
const trackWithPageName = (content) => {
  content && window?.h5a('send', 'track', `${content}`);
};

/**
 * 跳转 并 埋点
 * @param url | String
 * @param trackContent | String
 * @return Void
 */
const jumpAndTrack = (url, trackContent) => {
  trackWithPageName(trackContent);
  url && jumpTo(url);
};

/**
 * 手机号校验
 */
const validateMobile = (phone) => {
  var myreg = /^1[3-9]\d{9}$/;
  if (!myreg.test(phone)) {
    return false;
  } else {
    return true;
  }
};

/**
 * 手机号格式化（344）
 * v 当前输入值
 * realTel 实际使用手机号
 * name input名称
 */
const formatTel = (v, realTel, name) => {
  const _v = v;
  let _len = 0;
  let _input = '';
  let _f = '';

  if (name) {
    //获取文本框光标位置
    _input = document.querySelector(name);
    _len = _input.selectionStart;
  }

  let _tel = _v.replace(/\s+/g, ''); //过滤空格获取当前手机号

  if (realTel) {
    //对比当前和历史手机号不同，判断是加手机号还是减手机号
    _f = _tel.length > realTel.length ? 1 : 2;
  }

  const _n = _len > 7 ? 2 : 1;
  if (_f == 1 && (_len == 4 || _len == 9)) {
    //加手机号时处理光标位置
    _len = _len + 1;
  }

  if (_f == 2 && (_len == 3 || _len == 8)) {
    //减手机号时拼接手机号
    if (_len < _tel.length) {
      _tel =
        _tel.substring(0, _len - _n) +
        _tel.substring(_len - _n + 1, _tel.length);
    } else {
      _tel = _tel.substring(0, _tel.length - 1);
    }
  }

  let _str = _tel;
  if (_tel.length < 7) {
    _str = _tel.replace(/(\d{3})/, '$1 ');
  }
  if (_tel.length >= 7) {
    _str = _tel.replace(/(\d{3})(\d{4})/, '$1 $2 ');
  }

  if (_input) {
    setTimeout(() => {
      _input.setSelectionRange(_len, _len);
    }, 0);
  }

  return { changeTel: _str, realTel: _tel };
};

/**
 * 分组
 * subGroupLength 按照多少个分组
 */
const group = (array, subGroupLength) => {
  var index = 0;
  var newArray = [];

  while (index < array.length) {
    newArray.push(array.slice(index, (index += subGroupLength)));
  }

  return newArray;
};

/**
 * 获取url参数
 */
const getUrlQueries = (url) => {
  // eslint-disable-line import/prefer-default-export
  // 去除url 中的空格
  url = url.replace(/\s+/g, '');
  if (!(url && url.includes('?'))) return {};
  const startPoint = url.indexOf('?') + 1;
  // 注意React使用hash router
  const endPoint = url.indexOf('#') > -1 ? url.indexOf('#') : url.length + 1;
  const urlSegment = url.slice(startPoint, endPoint);
  const queries = urlSegment.split('&').reduce((result, item) => {
    const tmp = item.split('=');
    result[tmp[0]] = tmp[1];
    return result;
  }, {});
  return queries;
};

const generateUuid = () => {
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function (c) {
    var r = (Math.random() * 16) | 0,
      v = c == 'x' ? r : (r & 0x3) | 0x8;
    return v.toString(16);
  });
};

const generateTimestamp = () => new Date().getTime();

/**
 * 将数组拆分成每 num 个 为一组
 * @param arr | Array
 * @param num | Int
 * @return Array
 */
const splitArray = (arr, num) => {
  const temp = arr.reduce(
    (acc, cur, idx, origin) => {
      const { count } = acc;
      if (count === idx) {
        acc.result.push(origin.slice(count, count + num));
        acc.count = count + num;
      }
      return acc;
    },
    {
      result: [],
      count: 0,
    },
  );
  return temp.result;
};

/**
 * @description: 滚动组件到可视区域
 */
const scrollNodeToView = (elementNode) => {
  elementNode &&
    elementNode.scrollIntoView({
      behavior: 'smooth', // 平滑过渡
      block: 'start', // 上边框与视窗顶部平齐。默认值
    });
};

const allowBodyScrolling = () => {
  setStyle(document.body, { top: '0px' });
  document.body.classList.remove('page-hidden');
  if (document.body.children[0]) {
    document.body.children[0].classList.remove('page-hidden'); // 对蒙层背景 body的主元素，禁止滑动
  }
  /**
   * 弹窗关闭时，背景页面滑动到之前的位置
   * */
  if (scrollTop > 0) {
    document.body.scrollTop = scrollTop;
    document.documentElement.scrollTop = scrollTop;
    document.scrollingElement.scrollTop = scrollTop;
  }
};

const forbidBodyScrolling = () => {
  let top = document.scrollingElement
    ? document.scrollingElement.scrollTop
    : Math.max(
        window.pageYOffset,
        document.documentElement.scrollTop,
        document.body.scrollTop,
      );
  setScrollTop(top);
  setStyle(document.body, { top: `${-top}px` });
  /**
   * 弹窗关闭时，背景页面滑动到之前的位置
   *
   * 对body添加样式，禁止滑动，使用fixed，在ios上，当input被focus时，容易整个弹窗会向下降，无法正确定位
   *
   * 对body包含的主元素（有长文会导致滑动），添加样式，禁止滑动，统一使用absolute
   *
   * */
  document.body.classList.add('page-hidden'); // 对蒙层背景 body，禁止滑动
  if (document.body.children[0]) {
    document.body.children[0].classList.add('page-hidden'); // 对蒙层背景 body的主元素，禁止滑动
  }
};
export {
  accessArms,
  allowBodyScrolling,
  back,
  copy,
  forbidBodyScrolling,
  formatTel,
  generateTimestamp,
  generateUuid,
  getNavigationBarInfo,
  getUrlQueries,
  group,
  jump,
  jumpAndTrack,
  jumpHome,
  scrollNodeToView,
  setPageDidVisibleCallback,
  showDialog,
  showToast,
  splitArray,
  trackWithPageName,
  useTrack,
  validateMobile,
};
