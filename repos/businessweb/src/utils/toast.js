import { Toast } from '@shuhecomp/polyfill-js';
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
