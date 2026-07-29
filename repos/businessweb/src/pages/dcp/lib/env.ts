import ShuheAPI from '@shuhejs/shuheapi';

const getNavigationBarInMpass = () => {
  const resultP = new Promise((resolve) => {
    const { sh_statusBarHeight: statusBarHeight = 0, sh_titleBarHeight: titleBarHeight = 0, sh_titleFont: titleFont = {} } = ShuheAPI.allParams();
    const fontKeys = {
      'font-size': 'fontSize',
      'font-style': 'fontStyle',
      'font-family': 'fontFamily',
    };

    let titleStyle = {};
    Object.keys(fontKeys).forEach((itm) => {
      if (titleFont[itm]) {
        titleStyle[fontKeys[itm]] = titleFont[itm];
      }
    });
    if (titleBarHeight) {
      titleStyle.lineHeight = `${titleBarHeight}px`;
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

const getNavigationBarInDmlife = () => {
  let { p_o: po, p_i: pi, navHeight = 0, statusBarHeight = 0 } = ShuheAPI.getUrlParams();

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
  const resultP = new Promise((resolve) => {
    resolve({
      statusBarHeight: statusBarHeight / dpi,
      titleBarHeight: titleBarHeight / dpi,
      navigationBarHeight: (Number(statusBarHeight) + Number(titleBarHeight)) / dpi,
    });
  });
  return resultP;
};

export const getNavigationBarInfo = () => {
  const alipayJSBridge = (window as any).AlipayJSBridge;
  const result = alipayJSBridge ? getNavigationBarInMpass() : getNavigationBarInDmlife();
  return result;
};

export const detectEnv = () => ShuheAPI.detectEnv();
