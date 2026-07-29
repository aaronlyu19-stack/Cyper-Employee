import ShuheAPI from '@shuhejs/shuheapi';

import { isDev, isSit } from '@/utils/env';

declare global {
  interface Window {
    /** 调试用 ShuheAPI 快捷入口 */
    S?: typeof ShuheAPI;
  }
}

/** 注入调试快捷能力 */
export const injectShuheAPI = () => {
  try {
    if (isDev || isSit) {
      window.S = ShuheAPI;
    }
  } catch (error) {
    console.warn('injectShuheAPI 注入失败', error);
  }
};
