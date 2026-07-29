/* eslint-disable radix */
/* eslint-disable no-mixed-operators */
import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { eventInterceptor } from '@shuhejs/utils';

import { onDebugTrack } from '@/utils/track-normal';

const bizTrack = (eventName, bizData) => {
  const actionId = eventInterceptor.getActionId();
  const obj = {
    ...bizData,
    eventName,
    actionId,
  };
  ShuheAPI.track(obj);
};

const checkBinding = (e, callback) => {
  const bindingId = window.localStorage.getItem('repayment-binding-id');
  if (e?.status === 422 && (e?.code === 1006 || e?.code === 1007)) {
    if (device.weWebview || device.taroIframe) {
      ShuheAPI.onReady(ShuheAPI.goLogin);
    } else if (bindingId) {
      // 有bindingId表明在微信公众号环境下
      ShuheAPI.openUrl(
        `${window.location.origin}/loanweb/binding/${bindingId}${location.search}`,
      );
    }
  } else {
    callback && callback();
  }
};

const getBillTagByType = (data, type, idx = undefined) => {
  if (!data) return [];

  const resultArr = data.filter((itm) => itm?.type === type);
  if (typeof idx === 'number') {
    return resultArr[idx] ? resultArr[idx]?.desc : '';
  }

  return resultArr;
};

const timeFilter = (seconds) => {
  let ss = parseInt(seconds);
  let mm = 0;
  let hh = 0;
  if (ss > 60) {
    mm = parseInt(ss / 60);
    ss = parseInt(ss % 60);
  }
  if (mm > 60) {
    hh = parseInt(mm / 60);
    mm = parseInt(mm % 60);
  }
  let result = `00${parseInt(ss)}`.slice(-2);
  if (mm > 0) {
    result = `${`00${parseInt(mm)}`.slice(-2)}:${result}`;
  } else {
    result = `00:${result}`;
  }
  if (hh > 0) {
    result = `${`00${parseInt(hh)}`.slice(-2)}:${result}`;
  }
  return result;
};

const onDevelopTrack = (developEventName, developData) => {
  onDebugTrack({
    eventName: developEventName,
    eventParams: developData,
  });
};

// const composeParams = () => {
//   const allParams = {
//     ...ShuheAPI.allParams()?.sh_bizParams,
//     ...ShuheAPI.allParams(),
//   };
//   return allParams;
// };

export {
  bizTrack,
  checkBinding,
  // composeParams,
  getBillTagByType,
  onDevelopTrack,
  timeFilter,
};
