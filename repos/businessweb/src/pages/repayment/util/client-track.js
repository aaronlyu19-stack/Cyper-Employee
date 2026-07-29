/**
 * This class is a utility to track some H5 behaviors and post track infomation with the API provided by App.
 */
// import ShuheApi from '@shuhejs/shuheapi';
import ShuheAPI from '@shuhejs/shuheapi';
import { device } from '@shuhejs/device';

import { fetchClientCollectPageName } from '../services';

export const PAGE_NAME = {
  RepaymentBill: 'RepaymentBill', // 还款账单页面
};

export const ITrackInfo = {
  behaviorId: '', // 事件行为ID.如果提交节点（申请提交、借款提交）会触发新设备信息采集的上传，则两者的behaviorid保持一致。
  correlationId: '', // 会话ID，目前android可通过getClientConfigByKey获得到，ios没有，202112月发版后都会改为从getCacheFromLocal获取
  pageName: '', // 页面名称
  pageEntryTime: 0, // 进入页面时间
  pageExitTime: 0, // 离开页面时间
  screenCapture: 0, // 页面截屏次数
};

export class ClientTrack {
  static runningMap; // 运行状态的map（不往后台发）
  static trackMap; // 埋点数据map（可直接给后台的数据）

  static currentPageName; // 当前页面名称（track不传pageName时默认使用此值）

  /**
   * @param pageName Known page name in PAGE_NAME
   * @param behaviorId behavior_id在进件环节是law_id（进件号），借款环节是order_no（订单号）(from zhoujiahui)
   */
  static start(pageName) {
    function setHandler(timers) {
      if (window.dmlife && window.dmlife.onScreenShot) {
        window.dmlife.onScreenShot = ClientTrack.onScreenShotHandler;
        console.log(
          `set onScreenShot handler successful after ${timers} attempts`,
        );
        return true;
      }
      if (device.mpaas) {
        document.addEventListener(
          'onScreenShot',
          ClientTrack.onScreenShotHandler,
          false,
        );
        return true;
      }
      return false;
    }

    function injectOnScreenShotHandler() {
      let timers = 0;
      if (!setHandler(0)) {
        const timerId = setInterval(() => {
          timers += 1;
          if (setHandler(timers) || timers > 10) {
            if (timers > 10) console.log('onScreenShot异常 after 10 attempts');
            clearInterval(timerId);
          }
        }, 500);
      }
    }

    ClientTrack.runningMap = {
      [pageName]: true,
    };

    ClientTrack.trackMap = {
      [pageName]: {
        pageName,
        behaviorId: '',
        pageEntryTime: Math.round(new Date().getTime() / 1000),
        pageExitTime: 0,
        correlationId: '',
        screenCapture: 0,
      },
    };

    if (!pageName) {
      console.log(
        '埋点检测器启动失败，请检查参数！！！！！！！！！！！！',
        ClientTrack.trackMap[pageName],
      );
    } else {
      ClientTrack.currentPageName = pageName;
      console.log(
        '埋点检测器已启动，初始数据为',
        ClientTrack.trackMap[pageName],
      );
      injectOnScreenShotHandler();
    }
  }

  static finish(trackInfo, behaviorId) {
    if (!trackInfo) {
      trackInfo = {};
      console.log('trackInfo is null');
    } else {
      console.log('trackinfo and behaviorId is ', trackInfo, behaviorId);
    }

    const allParams = {
      ...ShuheAPI.allParams()?.sh_bizParams,
      ...ShuheAPI.allParams(),
    };
    const params = allParams;
    console.log('通过风险埋点拿到params，', location.search, params);
    const { correlationId = 'correlationId' } = params;
    trackInfo.correlationId = correlationId;

    trackInfo.behaviorId = behaviorId || 'behaviorId';
    trackInfo.pageExitTime = Math.round(new Date().getTime() / 1000);
    console.log('埋点检测器:该埋点喽，', trackInfo);
    const { pageName } = trackInfo; // 有pageName才发风险埋点
    if (pageName) {
      fetchClientCollectPageName(PAGE_NAME.RepaymentBill, trackInfo);
    }
  }

  static track(name, pageName) {
    if (!pageName && ClientTrack.currentPageName) {
      pageName = ClientTrack.currentPageName;
    }
    if (
      !pageName ||
      !ClientTrack.runningMap ||
      !ClientTrack.runningMap[pageName]
    )
      return;

    const trackTask = ClientTrack.trackMap[pageName];
    if (trackTask[name] && Number.isInteger(trackTask[name])) {
      const a = trackTask[name];
      trackTask[name] = a + 1;
    } else {
      trackTask[name] = 1;
    }
    console.log(`埋点检测器检测到：${name}:${trackTask[name]}`);
  }

  static onScreenShotHandler() {
    console.log('收到onScreenShot');

    if (ClientTrack.runningMap[PAGE_NAME.RepaymentBill]) {
      ClientTrack.track('screenCapture', PAGE_NAME.RepaymentBill);
    }
  }
}
