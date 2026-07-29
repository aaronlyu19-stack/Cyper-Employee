import { detectEnv, getNavigationBarInfo } from './index';
import { useEffect } from 'react';
import { EVENT_LISTENER } from './event-listener';

/**
 * 监听 软键盘弹出和隐藏
 * ios 监听 focusin 和 focusout, 安卓无法触发 focusout
 * andorid： 监听 resize  导航栏变动的时候 会触发该事件
 * https://www.cnblogs.com/hefenghefeng/p/7003152.html
 *
 */

export function useKeyboardListener(focusein, focuseout) {
  useEffect(() => {
    const { isIos } = detectEnv();

    if (isIos) {
      const focuseinListener = EVENT_LISTENER.addEventListener(document.body, 'focusin', focusein);
      const focuseoutListener = EVENT_LISTENER.addEventListener(document.body, 'focusout', focuseout);

      return () => {
        EVENT_LISTENER.removeEventListener(focuseinListener);
        EVENT_LISTENER.removeEventListener(focuseoutListener);
      };
    }

    let clientHeight = 0;
    let navHeight = 0;
    let resizeListener;

    getNavigationBarInfo().then((result: any) => {
      const { navigationBarHeight = 0 } = result;
      const originalHeight = document.documentElement.clientHeight || document.body.clientHeight;

      navHeight = navigationBarHeight;
      clientHeight = originalHeight;
      resizeListener = EVENT_LISTENER.addEventListener(window, 'resize', () => detectStatus(originalHeight, navigationBarHeight));
    });

    return () => {
      EVENT_LISTENER.removeEventListener(resizeListener);
    };
  }, []);

  const detectStatus = (originalHeight, navigationBarHeight) => {
    const resizeHeight = document.documentElement.clientHeight || document.body.clientHeight;

    // 原始高度 减去 变化后的高度，默认情况等于 导航栏的高度，由于加了 5px 的，所以肯定小于 导航栏的高度，此时软键盘为消失状态，如果大于导航栏的高度，则表示为软键盘 弹起状态
    if (originalHeight - resizeHeight <= navigationBarHeight + 5) {
      focuseout && focuseout();
    } else {
      focusein && focusein();
    }
  };
}
