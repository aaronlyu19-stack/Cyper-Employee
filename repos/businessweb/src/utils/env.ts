import ShuheAPI from '@shuhejs/shuheapi';

/** 当前是否为本地开发环境 */
export const isDev = process.env.NODE_ENV === 'development';

/** 当前是否为 SIT 环境 */
export const isSit = UI_RUNTIME_ENV === 'sit';

interface INavigationBarInfo {
  /** 标题样式 */
  titleStyle: Record<string, string | number>;
  /** 状态栏高度 */
  statusBarHeight: string | number;
  /** 标题栏高度 */
  titleBarHeight: string | number;
  /** 导航栏总高度 */
  navigationBarHeight: number;
}

/**
 * 在 mpass 容器，获取导航栏高度
 * @returns promise对象
 */
const getNavigationBarInMpass = (): Promise<INavigationBarInfo> => {
  const resultP = new Promise<INavigationBarInfo>((resolve) => {
    const {
      sh_statusBarHeight: rawStatusBarHeight = 0,
      sh_titleBarHeight: titleBarHeight = 0,
      sh_titleFont: titleFont = {},
      sh_isTranslucentStatusBar: isTranslucentStatusBar = true,
      p_o: po,
    } = ShuheAPI.allParams();
    let statusBarHeight = rawStatusBarHeight;

    const fontKeys: Record<string, string> = {
      'font-size': 'fontSize',
      'font-style': 'fontStyle',
      'font-family': 'fontFamily',
    };

    const titleStyle: Record<string, string | number> = {};
    Object.keys(fontKeys).forEach((itm) => {
      if (titleFont[itm]) {
        titleStyle[fontKeys[itm]] = titleFont[itm];
      }
    });
    if (titleBarHeight) {
      titleStyle.lineHeight = `${titleBarHeight}px`;
    }
    const size = titleStyle.fontSize;
    if (typeof size === 'string' && size.indexOf('px') > 0) {
      titleStyle.fontSize = size.substring(0, size.length - 2);
    }

    if (po === 'a' && !isTranslucentStatusBar) {
      statusBarHeight = 0;
    }

    resolve({
      titleStyle,
      statusBarHeight,
      titleBarHeight,
      navigationBarHeight: Number(statusBarHeight) + Number(titleBarHeight),
    });
  });
  return resultP;
};

/**
 * 在 dmlife 容器， 获取导航栏高度
 * @returns promise对象
 */
const getNavigationBarInDmlife = (): Promise<INavigationBarInfo> => {
  const {
    p_o: po,
    p_i: pi,
    navHeight = 0, // 整个导航栏区域
    statusBarHeight: rawStatusBarHeight = 0, // 刘海屏及时间电量区域
  } = ShuheAPI.getUrlParams();
  let statusBarHeight = rawStatusBarHeight;

  const dpi = window.devicePixelRatio;
  let titleBarHeight = Number(navHeight);

  if (po === 'i' && pi > 1040105) {
    ShuheAPI.updateNavigationBar({
      navBarHidden: true,
      showWebFullScreen: true,
    });
    titleBarHeight = Number(navHeight) - Number(statusBarHeight);
  } else if (po === 'a' && pi > 111) {
    statusBarHeight = 0;
  }
  const resultP = new Promise<INavigationBarInfo>((resolve) => {
    resolve({
      titleStyle: {},
      statusBarHeight: Number(statusBarHeight / dpi),
      titleBarHeight: Number(titleBarHeight / dpi),
      navigationBarHeight:
        (Number(statusBarHeight) + Number(titleBarHeight)) / dpi,
    });
  });
  return resultP;
};

const getNavigationBarInBrowser = (): Promise<INavigationBarInfo> => {
  return Promise.resolve({
    titleStyle: {},
    statusBarHeight: 0,
    titleBarHeight: 44,
    navigationBarHeight: 44,
  });
};

export const getNavigationBarInfo = (): Promise<INavigationBarInfo> => {
  const { isApp } = ShuheAPI.detectEnv();

  if ((window as any)?.AlipayJSBridge) {
    return getNavigationBarInMpass();
  }

  if (isApp) {
    return getNavigationBarInDmlife();
  }

  return getNavigationBarInBrowser();
};
