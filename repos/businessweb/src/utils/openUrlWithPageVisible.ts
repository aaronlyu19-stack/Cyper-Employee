import { device } from '@shuhejs/device';
import ShuheApi from '@shuhejs/shuheapi';

import { pageDidBecomeVisible } from '@/lib/adaptAPI';

interface OpenUrlWithPageVisibleParams {
  url: string;
  params?: Record<string, unknown>;
  options?: Record<string, unknown>;
  callback?: () => void;
}

/**
 * 支持打开某个页面时设置回调 会在页面再次可见时会触发。
 */
export const openUrlWithPageVisible = ({
  url,
  params = {},
  options = {},
  callback,
}: OpenUrlWithPageVisibleParams) => {
  // 小程序 webview 环境  页面再次可见检测
  if (callback && (device?.weWebview || device?.taroIframe)) {
    ShuheApi.pageDidBecomeVisible(callback, { once: true });
  }

  // app内 页面再次可见检测（使用 adaptAPI.pageDidBecomeVisible，兼容 mpaas 和 dmlife）
  if (callback && device?.isInApp) {
    pageDidBecomeVisible(callback);
  }

  ShuheApi.openUrl(url, params, options);
};
