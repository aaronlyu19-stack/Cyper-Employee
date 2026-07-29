import { Toast } from '@shuhecomp/polyfill-js';
import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';

/**
 *
 * @param {String} message toast消息
 * @param {Object?} param toast参数
 * @param {Number?} param.duration toast关闭时间，默认2000ms
 * @param {Function?} param.callback toast关闭后的回调函数
 */
export function showToast(message, param = {}) {
  const { isApp } = ShuheAPI.detectEnv();

  if (isApp) {
    // App中走mPaaS的Toast
    ShuheAPI.showToast(message, param);
  } else {
    // H5中走自定义的Toast
    Toast.info(message, param.duration);
  }
}

// 获取人脸重试的次数
export const getCurrentRetryTimes = () => {
  if (!window.currentRetryTimes) {
    window.currentRetryTimes = 0;
  }
  return window.currentRetryTimes;
};

// 累加人脸重试次数
export const accumulateCurrentRetryTimes = () => {
  if (!window.currentRetryTimes) {
    window.currentRetryTimes = 0;
  }
  window.currentRetryTimes++;
  return window.currentRetryTimes;
};

// 重置人脸次数
export const resetCurrentRetryTimes = () => {
  window.currentRetryTimes = 0;
};

/**
 * 富文本的地方，都需要加上此段代码
 * 全局添加 点击监听
 * 富文本中配置 <a><span></span></a>时需要拦截，并使用openUrl
 */
export const onRichTextClick = (e, stopPropagation, beginFlow) => {
  let el = e.target;
  while (el?.tagName !== 'A') {
    el = el?.parentNode;

    if (el?.tagName === 'BODY') {
      el = null;
      break;
    }
  }
  if (!el) {
    return;
  }
  // 点击了 a 标签
  e.preventDefault();
  stopPropagation && e.stopPropagation();
  const { href } = el;
  ShuheAPI.openUrl(href);
};

export const onTrack = (content, bizData) => {
  const trackData = {
    eventName: content,
    ...bizData,
  };
  ShuheAPI.track(trackData);
};

// 与各端小程序通信
export const postMessage = (data) => {
  if (device?.weWebview && window.wx?.miniProgram) {
    window.wx?.miniProgram?.postMessage({
      data,
    });
  } else if (device?.baiduWebview && window.swan?.webView.postMessage) {
    window.swan?.webView?.postMessage({
      data,
    });
  } else if (device?.douyinWebview && window.tt?.miniProgram) {
    window.tt.miniProgram.postMessage({
      data,
    });
  } else if (device?.taroIframe) {
    window.parent?.postMessage({
      data,
    });
  }
};

// 给微信公众号使用
export const onPageShow = (callback, once = true) => {
  const visibilityChange = () => {
    console.log('visibilityChange 1');
    if (document.visibilityState === 'visible') {
      console.log('visibilityChange 2');
      callback && callback({});

      if (once) {
        document.removeEventListener('visibilitychange', visibilityChange);
      }
    }
  };

  document.addEventListener('visibilitychange', visibilityChange);
};
