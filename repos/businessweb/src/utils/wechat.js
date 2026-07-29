// device
// env
// loadJS
import { loadJs } from '@deepjs/load';
import { shareTo } from '@shuhecomp/polyfill-js';
import ShuheAPI from '@shuhejs/shuheapi';

const wx = navigator.userAgent.toLowerCase();
const device = {
  wechat: wx.match(/MicroMessenger/i) == 'micromessenger' ? true : false,
};

let isConfigReady = false;
const fnListCaches = [];

function runReadyFn() {
  for (let i = 0; i < fnListCaches.length; i++) {
    fnListCaches[i](window.wx);
  }
}

const apiList = [
  // https://developers.weixin.qq.com/doc/offiaccount/OA_Web_Apps/JS-SDK.html

  // 分享接口
  'updateAppMessageShareData', // “分享给朋友”及“分享到QQ”
  'updateTimelineShareData', // “分享到朋友圈”及“分享到QQ空间”
  'onMenuShareTimeline', // 即将废弃
  'onMenuShareAppMessage', // 即将废弃
  'onMenuShareQQ', // 即将废弃
  'onMenuShareQZone', // 即将废弃
  // 'onMenuShareWeibo', // 腾讯微博 已下线
  // 图像接口
  'chooseImage',
  'previewImage',
  'uploadImage',
  'downloadImage',
  'getLocalImgData',
  // 音频接口
  'startRecord',
  'stopRecord',
  'onVoiceRecordEnd',
  'playVoice',
  'pauseVoice',
  'stopVoice',
  'onVoicePlayEnd',
  'uploadVoice',
  'downloadVoice',
  'translateVoice',
  // 设备信息
  // 获取网络状态
  'getNetworkType',
  // 地理位置
  'openLocation',
  'getLocation',
  // 摇一摇周边
  'startSearchBeacons',
  'stopSearchBeacons',
  'onSearchBeacons',
  // 界面操作
  'closeWindow',
  'hideMenuItems',
  'showMenuItems',
  'hideAllNonBaseMenuItem',
  'showAllNonBaseMenuItem',
  // 微信扫一扫
  'scanQRCode',
  // 微信小店
  'openProductSpecificView',
  // 微信卡券
  'chooseCard',
  'addCard',
  'openCard',
  // 微信支付
  'chooseWXPay',
  // 快速输入
  'openAddress',
];

// 注意注册要使用 loadUrl 获得签名
// const loadUrl = location.href.split('#')[0];

function jssdkConfig(data) {
  data = data.data || {};

  if (isConfigReady || !device.wechat) return;

  const { wx } = window;
  // console.log('wx.config start')
  wx.config({
    // 开启调试模式,调用的所有api的返回值会在客户端alert出来，若要查看传入的参数，可以在pc端打开，参数信息会通过log打出，仅在pc端时才会打印。
    debug: data.debug || false,
    appId: data.appId,
    timestamp: data.timestamp,
    nonceStr: data.nonceStr,
    signature: data.signature,
    jsApiList: [
      // 所有要调用的 API 都要加到这个列表中
      'checkJsApi',
      ...apiList,
    ],
  });

  wx.ready(() => {
    // 设置分享功能
    wechat.setShare();
    isConfigReady = true;
    console.info('ok: wechat ready');

    // 隐藏菜单
    // wx.hideMenuItems({
    //   // 要隐藏的菜单项，只能隐藏“传播类”和“保护类”按钮，所有menu项见附录3
    //   menuList: [
    //     'menuItem:share:qq',
    //     'menuItem:share:weiboApp',
    //     'menuItem:share:QZone',
    //     'menuItem:share:email',
    //   ],
    // });

    runReadyFn();
  });

  wx.error((res) => {
    console.log('error res:', res);
    isConfigReady = false;
  });
}

const wechat = {
  init(getWxSign) {
    if (!device.wechat) return;
    if (isConfigReady) return;

    // 设计上可以 getWxSign 与 loadJs 并行
    Promise.all([getWxSign(), loadWechatJssdk()])
      .then(([data]) => {
        jssdkConfig(data);
      })
      .catch((err) => {
        console.log(err);
      });
  },

  ready(callback) {
    if (!device.wechat || typeof callback !== 'function') return;

    // 微信自带ready方法，也有事件队列
    if (!isConfigReady) {
      fnListCaches.push(callback);
    } else {
      callback && callback(window.wx);
    }
  },

  setShare(options = {}) {
    const { link, title, description, logo, callback } = options;

    shareTo({
      link: link || location.href,
      title: title || document.title || '还享花',
      description: description || '',
      logo: logo || 'https://lattestatic.lattebank.com/wechat-share-logo-hb.png',
      callback:
        callback ||
        function () {
          ShuheAPI.track({ behaviorName: '分享成功' });
        },
    });
  },
};

function loadWechatJssdk() {
  const wxJSSDKUrl = 'https://res.wx.qq.com/open/js/jweixin-1.6.0.js';
  return loadJs(wxJSSDKUrl, {
    async: true,
  });
}

function jsBridgeReady() {
  console.log('WeixinJSBridge ready.');
}

if (typeof window.WeixinJSBridge !== 'undefined') {
  jsBridgeReady();
} else {
  document.addEventListener('WeixinJSBridgeReady', jsBridgeReady, false);
}

export default wechat;

// Usage
// wechat.init(() => {
//   return getWxSign({
//     url: location.href.split('#')[0],
//     appId: '',
//   })
// })
// wechat.ready(wx => {
//   wx.xxx()
// })
