import ShuheApi from '@shuhejs/shuheapi';

import { EVENT_TYPE } from '@/constant/eventType';
import { onDebugTrack } from '@/utils/track-normal';

export const onDevelopTrack = (params) => {
  const { eventName, eventParams, eventTypeObj = EVENT_TYPE.DEFAULT_RETUREN } = params;
  onDebugTrack({
    eventName,
    eventParams,
  });
};

export const onTrack = (trackParams, pageName) => {
  const { eventKey, eventName, eventParams, eventTypeObj = EVENT_TYPE.CLICK } = trackParams;
  const eventNameArr: string[] = [];
  pageName && eventNameArr.push(pageName);
  eventName && eventNameArr.push(eventName);
  eventNameArr.push(eventTypeObj.label);
  ShuheApi.track({
    eventKey,
    eventName: eventNameArr.join('_'),
    eventParams: {
      ...eventParams,
      pge_nam: pageName,
    },
    eventType: eventTypeObj.val,
  });
};

export const onExposure = (dotArr) => {
  const formatArr = dotArr.map(({ content }) => {
    const { pageName, label, trackName = '', pageData, eventKey } = content;
    let {eventParams} = content;
    let eventName = label;
    if (trackName) {
      eventParams = eventParams && {
        ...eventParams,
        trackName,
      };
      eventName = `${label}_${trackName}`;
    }
    return {
      pageName,
      eventName,
      pageData,
      eventParams: {
        ...eventParams,
        pge_nam: pageName,
      },
      eventTypeObj: EVENT_TYPE.ELE_EXPLOSURE,
      eventKey,
    };
  });
  trackWithPageName(formatArr);
};

/**
 * 发起埋点,支持数组格式，批量发起埋点，减少与客户端的通信
 * @param trackData {Object | Array}
 * @return {* | void}
 */
export const trackWithPageName = (trackData) => {
  if (trackData instanceof Array) {
    const formatTrackList = trackData.map((itm) => formatTrackData(itm));
    ShuheApi.batchTrack(formatTrackList);
  } else {
    const formatTrackObj = formatTrackData(trackData);
    ShuheApi.track(formatTrackObj);
  }
};

/**
 * 格式化埋点数据
 * 埋点前缀：页面名称_
 * @param pageTitle | String
 * @param content | String: {component.label}_{trackName}
 * @param behaviorName | String
 * @param eventParams | Object
 * @param eventKey | String
 * @param pageData | Object
 * @param eventType | Object, EVENT_TYPE
 * @return {Object}
 */
export const formatTrackData = ({ eventKey, eventName, eventParams, eventTypeObj = EVENT_TYPE.CLICK, pageName }) => {
  const eventNameArr: string[] = [];
  pageName && eventNameArr.push(pageName);
  eventName && eventNameArr.push(eventName);
  eventNameArr.push(eventTypeObj.label);
  return {
    eventName: eventNameArr.join('_'),
    eventParams: {
      ...eventParams,
      pge_nam: pageName,
    },
    eventKey,
    eventType: eventTypeObj.val,
  };
};
