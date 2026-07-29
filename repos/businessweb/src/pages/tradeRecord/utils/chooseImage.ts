// chooseImage in miniprogram webview
import { device } from '@shuhejs/device';

interface Ioption {
  count: number;
  sizeType: string[];
  sourceType: string[];
  success: Function;
  fail?: Function;
  complete?: Function;
}

const chooseImageInWeWebview = (obj: Ioption) => {
  if (window.wx) {
    window.wx.chooseImage(obj);
  } else {
    console.log('wx is not exist');
  }
};

const chooseImageInDouyinWebview = (obj: Ioption) => {
  if (window.tt) {
    const ttJsSDK = window.tt.miniProgram;
    ttJsSDK.chooseImage(obj);
  } else {
    console.log('tt is not exist');
  }
};

const chooseImageInBaiduWebview = (obj: Ioption) => {
  if (window.swan) {
    window.swan.chooseImage(obj);
  } else {
    console.log('swan is not exist');
  }
};

export const chooseImage = (chooseImageOpt: Ioption) => {
  if (device.weWebview) {
    chooseImageInWeWebview(chooseImageOpt);
  } else if (device.baiduWebview) {
    chooseImageInBaiduWebview(chooseImageOpt);
  } else if (device.douyinWebview) {
    chooseImageInDouyinWebview(chooseImageOpt);
  } else {
    console.log('chooseImage function is disabled in the current environment');
  }
};
