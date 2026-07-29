import adaptAPI from '@/lib/adaptAPI';
import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';

export const setPageDidVisibleCallback = (
  callback = () => {},
  option = { once: false },
) => {
  if (device.isInApp) {
    // 延迟注入事件，解决ios和安卓pageDidBecomeVisible两端不一致问题
    setTimeout(() => {
      adaptAPI.pageDidBecomeVisible(callback);
    }, 2000);
  } else {
    ShuheAPI.pageDidBecomeVisible(callback, option);
  }
};