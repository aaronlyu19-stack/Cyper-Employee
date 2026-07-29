import device from '@shuhejs/device';
import ShuheAPI from '@shuhejs/shuheapi';
import { eventInterceptor } from '@shuhejs/utils';

import ComponentEventMap from './componentEventMap';
import E2E from './endToEndComponets';
import EventType from './eventType';

const { EVENT_TYPE } = EventType;
const { COMPONENT_EVENT_MAP } = ComponentEventMap;
const { e2e } = E2E;

/**
 * @description: 获取APP中大前端组件埋点开关 http://wiki.caijj.net:8090/pages/viewpage.action?pageId=217285474
 */
const getComponentTrackConfigFromApp = () => {
  // console.log('getComponentTrackConfigFromApp');
  return new Promise((resolve) => {
    ShuheAPI.openModule({
      name: 'trackConfig',
      params: {},
      callback: (resp) => {
        resolve(resp);
      },
    });
  });
};

/**
 * @description: 从链接中取参数，保持与APP获取的数据格式一致
 */
const getComponentTrackConfigFromUrl = () => {
  return new Promise((resolve) => {
    const { componentTrackOn } = ShuheAPI.allParams() || {}; // 链接上取值未0,1
    const numerTrackVal = Number(componentTrackOn);
    resolve({
      componentTrackOn: !!numerTrackVal,
    });
  });
};

/**
 * @description: 可对外提供的方法：获取大前端组件埋点开关，不关心环境
 */
const getComponentTrackConfig = async () => {
  if (device.isInApp) {
    return await getComponentTrackConfigFromApp();
  }
  return await getComponentTrackConfigFromUrl();
};

/**
 * @description: 设置埋点开关
 */
export const componentTrackSwitchInit = async () => {
  const cacheTrackConfig = await getComponentTrackConfig();
  window.CacheTrackConfig = cacheTrackConfig;
};

/**
 * @description: 获取埋点开关
 * @return {*}
 */
const getComponentTrackSwitch = () => window.CacheTrackConfig;

/**
 * @description: 组件埋点的event，不拼接pageName，是因为外层已有pageName
 * - content 是个对象
 * - 无论开关状态，都需要额外添加 isComponentTrack 属性
 */
const componentTrackFormat = (content) => {
  const {
    eventName,
    eventTypeObj = EVENT_TYPE.CLICK,
    eventParams = {},
  } = content || {};

  // 补全actionId
  let actionId;
  if (eventParams.componentName) {
    actionId = eventInterceptor.updActionId(eventParams.componentName);
  }

  const obj = {
    eventParams,
    eventName,
    eventType: eventTypeObj.val,
    isComponentTrack: true,
    actionId,
  };
  ShuheAPI.track(obj);
  // console.log('发出的埋点', obj);
};

// 后续组件埋点
const COMP_TRACK_EVNET = { ...e2e };

/**
 * @description: 业务中直接使用的组件埋点方法
 */
const onComponentTrack = (actionKey, tracktData) => {
  const resp = getComponentTrackSwitch();
  if (resp && !resp.componentTrackOn) {
    return;
  }
  // 触发单次埋点
  COMPONENT_EVENT_MAP.get(actionKey).forEach((v) => {
    const trackEventCb = COMP_TRACK_EVNET[v]; // 函数

    // 触发埋点请求
    if (Object.prototype.toString.call(trackEventCb) === '[object Function]') {
      componentTrackFormat(trackEventCb(tracktData || {}));
    }
  });
};

export default {
  onComponentTrack,
};
