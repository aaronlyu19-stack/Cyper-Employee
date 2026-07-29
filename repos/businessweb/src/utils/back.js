import ShuheAPI from '@shuhejs/shuheapi';

/**
 * 跨平台后退（在App内通过ShuheAPI.popWindow()后退，浏览器端通过history.back()后退，通过此方法屏蔽差异）
 * @param {Object?} options
 * @returns
 */
export const back = (options) => {
  const { isApp } = ShuheAPI.detectEnv();

  if (isApp) {
    ShuheAPI.popWindow(options);
  } else {
    history.back();
  }
};
