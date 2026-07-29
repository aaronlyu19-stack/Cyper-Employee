import { device } from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';

const callDmlifeAPI = (callback = () => {}, funcName = '') => {
  try {
    if (window?.head && window?.head?.bridge) {
      callback();
    } else {
      console.log('head is undefined');
    }
  } catch (error) {
    console.log(`call ${funcName} error!`, error);
  }
};

export const updateNavigationBar = (config) => {
  const {
    navTitle: title,
    rightBarItem = {},
    backHandler = () => {},
    ...navBarConfig
  } = config;

  if (device.mpaas) {
    ShuheAPI.onWindowBack(backHandler);
    ShuheAPI.updateNavigationBar({
      navBarHidden: false,
      title,
      rightBarItem,
      ...navBarConfig,
    });
  } else {
    const dmlifeUpdateNavBar = () => {
      window.head.bridge('updateNavigationBar', {
        title,
        backHandler,
        rightBarItem,
        ...navBarConfig,
      });
    };

    callDmlifeAPI(dmlifeUpdateNavBar, 'updateNavigationBar');
  }
};

export const callbackToInvokeModule = () => {
  if (device.mpaas) {
    ShuheAPI.backToInvokeModule();
  } else {
    const dmlifeCallbackToInvokeModule = () => {
      window.head.bridge('callbackToInvokeeModule', null, {
        completeFlow: true,
      });
    };

    callDmlifeAPI(dmlifeCallbackToInvokeModule, 'callbackToInvokeeModule');
  }
};

export const reloadCurrentModule = () => {
  if (device.mpaas) {
    console.log('mpaas reload');
    window.location.reload();
    if (device.android || device.hos) {
      const time = new Date().getTime();
      window.location.href = `${window.location.origin}${window.location.pathname}?time=${time}${window.location.hash}`;
      console.log('window.location.href: ', window.location.href);
    }
  } else {
    const dmlifeReloadCurrentModule = () => {
      window.head.bridge('reloadCurrentModule');
    };
    console.log('dmlife reload');

    callDmlifeAPI(dmlifeReloadCurrentModule, 'reloadCurrentModule');
  }
};

export const login = (callback) => {
  if (device.mpaas) {
    console.log('mpaas login');
    ShuheAPI.openUrl('huanbei://login', null, null, () => {
      callback && callback();
    });
  } else if (device.weWebview || device.taroIframe) {
    ShuheAPI.onReady(ShuheAPI.goLogin);
  } else {
    const dmlifeGoLogin = () =>
      window.head.bridge('openModule', 'login', null, () => {
        callback && callback(); // eslint-disable-line
      });

    callDmlifeAPI(dmlifeGoLogin, 'login');
  }
};

export const pageDidBecomeVisible = (callback = () => {}) => {
  if (device.mpaas) {
    // mpaas会注入resum事件，通知h5页面恢复运行
    // https://help.aliyun.com/document_detail/84994.html?spm=a2c4g.84994.0.0.6db32769xa4mm5
    console.log('Mpaas pageDidBecomeVisible');
    document.removeEventListener('resume', window.__CALLBACK__);
    window.__CALLBACK__ = callback;
    document.addEventListener('resume', callback);
  } else if (device.dmlife) {
    if (window.dmlife) {
      window.dmlife.pageDidBecomeVisible = callback;
      if (device.ios) {
        // ios app的dmlife容器环境下从后台切换回页面不会触发pageDidBecomVisible的回调，例如：从屏锁状态进入该页面
        // enterForegroundNotification事件作为补充
        // android下无论是从屏锁状态进入，或其他页面返回该页都会触发pageDidBecomeVisible的回调
        window.dmlife.enterForegroundNotification = callback;
      }
    }
  }
};

export default {
  updateNavigationBar,
  callbackToInvokeModule,
  reloadCurrentModule,
  login,
  pageDidBecomeVisible,
};
